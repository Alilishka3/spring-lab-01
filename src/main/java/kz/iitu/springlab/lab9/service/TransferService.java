package kz.iitu.springlab.lab9.service;

import kz.iitu.springlab.lab9.entity.Account;
import kz.iitu.springlab.lab9.repository.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransferService {

    private static final Logger log = LoggerFactory.getLogger(TransferService.class);

    private final AccountRepository repository;

    public TransferService(AccountRepository repository) {
        this.repository = repository;
    }

    // Task A - normal transfer
    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        Account from = repository.findById(fromId).orElseThrow();
        Account to = repository.findById(toId).orElseThrow();

        from.debit(amount);
        to.credit(amount);
        repository.save(from);
        repository.save(to);
        log.info("Transfer {} from {} to {} done", amount, from.getOwnerName(), to.getOwnerName());
    }

    // Task A, case 3 - unchecked exception between debit and credit
    @Transactional
    public void transferWithFailure(Long fromId, Long toId, BigDecimal amount) {
        Account from = repository.findById(fromId).orElseThrow();
        Account to = repository.findById(toId).orElseThrow();

        from.debit(amount);
        repository.save(from);
        log.info("Debited {} from {}, now throwing RuntimeException before credit", amount, from.getOwnerName());

        if (true) {
            throw new IllegalStateException("Simulated failure after debit");
        }

        to.credit(amount);
        repository.save(to);
    }

    // Task A, case 4 - checked exception, default rollback rules (no rollback!)
    @Transactional
    public void transferWithCheckedException(Long fromId, Long toId, BigDecimal amount) throws TransferException {
        Account from = repository.findById(fromId).orElseThrow();
        repository.findById(toId).orElseThrow();

        from.debit(amount);
        repository.save(from);
        log.info("Debited {} from {}, now throwing checked TransferException", amount, from.getOwnerName());
        throw new TransferException("Checked failure after debit");
    }

    // Task A, case 4 - same thing but with rollbackFor
    @Transactional(rollbackFor = TransferException.class)
    public void transferWithCheckedExceptionRollbackFor(Long fromId, Long toId, BigDecimal amount) throws TransferException {
        Account from = repository.findById(fromId).orElseThrow();
        repository.findById(toId).orElseThrow();

        from.debit(amount);
        repository.save(from);
        log.info("Debited {} from {}, now throwing checked TransferException (rollbackFor set)", amount, from.getOwnerName());
        throw new TransferException("Checked failure after debit");
    }
}
