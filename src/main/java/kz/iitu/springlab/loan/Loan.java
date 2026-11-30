package kz.iitu.springlab.loan;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

/** Lab 13: a book lent to a member. The book is referenced by id only; the loan never needs it loaded. */
@Entity
@Table(name = "loan")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "book_id", nullable = false)
    private Long bookId;

    @Column(nullable = false, length = 60)
    private String member;

    @Column(name = "loaned_on", nullable = false)
    private LocalDate loanedOn;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(nullable = false)
    private boolean returned;

    protected Loan() {
        // for JPA
    }

    public Loan(Long bookId, String member, LocalDate loanedOn, LocalDate dueDate) {
        this.bookId = bookId;
        this.member = member;
        this.loanedOn = loanedOn;
        this.dueDate = dueDate;
    }

    public Long getId() { return id; }

    public Long getBookId() { return bookId; }

    public String getMember() { return member; }

    public LocalDate getLoanedOn() { return loanedOn; }

    public LocalDate getDueDate() { return dueDate; }

    public boolean isReturned() { return returned; }
}
