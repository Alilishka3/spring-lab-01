package kz.iitu.springlab.loan;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

/**
 * Lab 13, task 2, variant 1: the loan confirmation e-mail, moved off the request thread.
 * (Named LoanNotificationService because kz.iitu.springlab.notify.NotificationService from lab 2
 * already owns the bean name notificationService.)
 */
@Service
public class LoanNotificationService {

    private static final Logger log = LoggerFactory.getLogger(LoanNotificationService.class);

    /**
     * Takes the loan id, not the Loan entity: this method runs on another thread, after the caller's
     * transaction may already be committed and its persistence context closed, so an entity passed in
     * would be detached (lazy fields would throw) and could be stale.
     */
    @Async
    public CompletableFuture<Void> loanConfirmed(long loanId) {
        log.info("sending confirmation for loan {} on {}", loanId, Thread.currentThread().getName());
        sleep(Duration.ofSeconds(2));          // stands in for a mail server
        log.info("confirmation for loan {} sent on {}", loanId, Thread.currentThread().getName());
        return CompletableFuture.completedFuture(null);
    }

    /**
     * The deliberate mistake of task 2: a call from another method of the same class. "this" is the
     * target object, not the Spring proxy, so @Async is never applied and the two seconds are spent on
     * the request thread.
     */
    public void confirmViaSelfInvocation(long loanId) {
        log.info("self-invocation: calling loanConfirmed({}) through 'this' on {}", loanId,
                Thread.currentThread().getName());
        loanConfirmed(loanId);
    }

    private static void sleep(Duration duration) {
        try {
            Thread.sleep(duration);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
