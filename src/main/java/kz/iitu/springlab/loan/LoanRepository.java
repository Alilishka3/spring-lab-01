package kz.iitu.springlab.loan;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    /** Loans whose due date has passed and which are still out. */
    long countByDueDateBeforeAndReturnedFalse(LocalDate date);
}
