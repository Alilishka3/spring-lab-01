package kz.iitu.springlab.lab9;

import kz.iitu.springlab.lab9.entity.Account;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Task D
class OptimisticLockingTest extends BaseLabTest {

    @Autowired
    private PlatformTransactionManager txManager;

    // variant 1: two separate persistence contexts, the second copy becomes stale
    @Test
    void staleDetachedCopy_isRejected() {
        TransactionTemplate tx = new TransactionTemplate(txManager);

        Account copy1 = tx.execute(s -> accountRepository.findById(aliceId).orElseThrow());
        Account copy2 = tx.execute(s -> accountRepository.findById(aliceId).orElseThrow());
        System.out.println(">>> loaded twice: " + copy1 + " / " + copy2);

        copy1.credit(new BigDecimal("10.00"));
        accountRepository.save(copy1);
        System.out.println(">>> first copy saved, DB now: " + accountRepository.findById(aliceId).orElseThrow());

        copy2.credit(new BigDecimal("20.00"));
        ObjectOptimisticLockingFailureException ex = assertThrows(ObjectOptimisticLockingFailureException.class,
                () -> accountRepository.save(copy2));
        System.out.println(">>> second copy rejected: " + ex.getMessage());

        Account fromDb = accountRepository.findById(aliceId).orElseThrow();
        assertThat(fromDb.getBalance()).isEqualByComparingTo("1010.00");
        assertThat(fromDb.getVersion()).isEqualTo(1L);
    }

    // variant 2: two transactions running at the same time in two threads
    @Test
    void concurrentTransactions_secondCommitFails() throws Exception {
        TransactionTemplate tx = new TransactionTemplate(txManager);
        CountDownLatch bothLoaded = new CountDownLatch(2);
        CountDownLatch firstCommitted = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);

        Future<?> first = pool.submit(() -> {
            tx.executeWithoutResult(s -> {
                Account a = accountRepository.findById(aliceId).orElseThrow();
                bothLoaded.countDown();
                await(bothLoaded);
                a.credit(new BigDecimal("10.00"));
                accountRepository.saveAndFlush(a);
            });
            System.out.println(">>> T1 committed");
            firstCommitted.countDown();
        });

        Future<?> second = pool.submit(() -> tx.executeWithoutResult(s -> {
            Account a = accountRepository.findById(aliceId).orElseThrow();
            bothLoaded.countDown();
            await(bothLoaded);
            await(firstCommitted);
            System.out.println(">>> T2 still has version " + a.getVersion() + ", trying to save");
            a.credit(new BigDecimal("20.00"));
            accountRepository.saveAndFlush(a);
        }));

        first.get();
        ExecutionException ex = assertThrows(ExecutionException.class, second::get);
        System.out.println(">>> T2 failed with " + ex.getCause().getClass().getSimpleName());
        assertThat(ex.getCause()).isInstanceOf(ObjectOptimisticLockingFailureException.class);

        Account fromDb = accountRepository.findById(aliceId).orElseThrow();
        System.out.println(">>> final state: " + fromDb);
        assertThat(fromDb.getBalance()).isEqualByComparingTo("1010.00");
        pool.shutdown();
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
}
