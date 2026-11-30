package kz.iitu.springlab.loan;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.LocalDate;

/** Lab 13, task 2: the endpoint that triggers the asynchronous confirmation e-mail. */
@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    /** POST /api/loans?bookId=1, answers as soon as the loan is saved. */
    @PostMapping
    public ResponseEntity<LoanResponse> borrow(@RequestParam long bookId, Authentication who) {
        return created(service.borrow(bookId, who.getName(), false));
    }

    /** POST /api/loans/self-invocation?bookId=1, the broken variant: @Async bypassed, about 2 s. */
    @PostMapping("/self-invocation")
    public ResponseEntity<LoanResponse> borrowSelfInvocation(@RequestParam long bookId, Authentication who) {
        return created(service.borrow(bookId, who.getName(), true));
    }

    private static ResponseEntity<LoanResponse> created(Loan loan) {
        return ResponseEntity.created(URI.create("/api/loans/" + loan.getId()))
                .body(new LoanResponse(loan.getId(), loan.getBookId(), loan.getMember(), loan.getDueDate(),
                        Thread.currentThread().getName()));
    }

    public record LoanResponse(Long id, Long bookId, String member, LocalDate dueDate, String requestThread) { }
}
