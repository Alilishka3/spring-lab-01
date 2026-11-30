package kz.iitu.springlab.loan;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

/**
 * Lab 13, task 3, variant 1: the overdue report every 30 seconds.
 * fixedDelay, not fixedRate: the next run starts 30 s after the previous one has finished, so a slow
 * database can never make two runs overlap or pile up. No cron is used, so no zone is needed.
 */
@Component
public class OverdueLoanReport {

    private static final Logger log = LoggerFactory.getLogger(OverdueLoanReport.class);

    private final LoanRepository loans;

    public OverdueLoanReport(LoanRepository loans) {
        this.loans = loans;
    }

    @Scheduled(fixedDelay = 30, initialDelay = 5, timeUnit = TimeUnit.SECONDS)
    void reportOverdueLoans() {
        long n = loans.countByDueDateBeforeAndReturnedFalse(LocalDate.now());
        log.info("{} overdue loans (thread {})", n, Thread.currentThread().getName());
    }
}
