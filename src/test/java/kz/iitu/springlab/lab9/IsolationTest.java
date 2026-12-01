package kz.iitu.springlab.lab9;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;

// Task C. Database: H2 2.2.224 (in-memory, MVStore engine).
// Balances are read with plain SQL (JdbcTemplate) on purpose: with findById() the second read
// would come from the JPA persistence context and we would not see the database behavior at all.
class IsolationTest extends BaseLabTest {

    @Autowired
    private PlatformTransactionManager txManager;

    private final ExecutorService otherThread = Executors.newSingleThreadExecutor();

    @Test
    void readCommitted_secondReadSeesNewValue() throws Exception {
        BigDecimal[] reads = readTwiceWithConcurrentUpdate(TransactionDefinition.ISOLATION_READ_COMMITTED);

        System.out.println(">>> READ_COMMITTED: first read=" + reads[0] + ", second read=" + reads[1]);
        assertThat(reads[0]).isEqualByComparingTo("1000.00");
        assertThat(reads[1]).isEqualByComparingTo("1050.00");   // non-repeatable read happened
    }

    @Test
    void repeatableRead_secondReadSeesSameValue() throws Exception {
        BigDecimal[] reads = readTwiceWithConcurrentUpdate(TransactionDefinition.ISOLATION_REPEATABLE_READ);

        System.out.println(">>> REPEATABLE_READ: first read=" + reads[0] + ", second read=" + reads[1]
                + ", value in DB after both commits=" + readBalance());
        assertThat(reads[0]).isEqualByComparingTo("1000.00");
        assertThat(reads[1]).isEqualByComparingTo("1000.00");   // same snapshot inside the transaction
        assertThat(readBalance()).isEqualByComparingTo("1050.00");
    }

    private BigDecimal[] readTwiceWithConcurrentUpdate(int isolation) {
        TransactionTemplate reader = new TransactionTemplate(txManager);
        reader.setIsolationLevel(isolation);

        TransactionTemplate writer = new TransactionTemplate(txManager);

        return reader.execute(status -> {
            BigDecimal first = readBalance();

            // second transaction in another thread: +50 to Alice and commit
            try {
                otherThread.submit(() -> writer.executeWithoutResult(s ->
                        jdbcTemplate.update("UPDATE accounts SET balance = balance + 50 WHERE id = ?", aliceId)
                )).get();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            BigDecimal second = readBalance();
            return new BigDecimal[]{first, second};
        });
    }

    private BigDecimal readBalance() {
        return jdbcTemplate.queryForObject("SELECT balance FROM accounts WHERE id = ?", BigDecimal.class, aliceId);
    }
}
