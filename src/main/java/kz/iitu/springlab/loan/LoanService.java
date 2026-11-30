package kz.iitu.springlab.loan;

import kz.iitu.springlab.catalog.BookRepository;
import kz.iitu.springlab.service.BookNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class LoanService {

    private static final Logger log = LoggerFactory.getLogger(LoanService.class);

    private final LoanRepository loans;
    private final BookRepository books;
    private final LoanNotificationService notifications;

    public LoanService(LoanRepository loans, BookRepository books, LoanNotificationService notifications) {
        this.loans = loans;
        this.books = books;
        this.notifications = notifications;
    }

    /**
     * Saves the loan and asks for the confirmation e-mail. With selfInvocation = false the call goes
     * through the proxy and returns at once; with true it goes through confirmViaSelfInvocation and
     * blocks for two seconds.
     */
    @Transactional
    public Loan borrow(long bookId, String member, boolean selfInvocation) {
        if (!books.existsById(bookId)) {
            throw new BookNotFoundException(bookId);
        }
        LocalDate today = LocalDate.now();
        Loan loan = loans.save(new Loan(bookId, member, today, today.plusWeeks(2)));
        log.info("loan {} saved for book {} on {}", loan.getId(), bookId, Thread.currentThread().getName());
        if (selfInvocation) {
            notifications.confirmViaSelfInvocation(loan.getId());
        } else {
            notifications.loanConfirmed(loan.getId());
        }
        return loan;
    }
}
