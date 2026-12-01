package kz.iitu.springlab.lab9.service;

import kz.iitu.springlab.lab9.entity.Account;
import kz.iitu.springlab.lab9.repository.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

// Task B - outer transaction calls the audit service and then fails
@Service
public class PropagationDemoService {

    private static final Logger log = LoggerFactory.getLogger(PropagationDemoService.class);

    private final AccountRepository accountRepository;
    private final AuditService auditService;

    public PropagationDemoService(AccountRepository accountRepository, AuditService auditService) {
        this.accountRepository = accountRepository;
        this.auditService = auditService;
    }

    @Transactional
    public void outerWithRequired(Long accountId) {
        Account account = accountRepository.findById(accountId).orElseThrow();
        account.debit(new BigDecimal("50.00"));
        accountRepository.save(account);

        auditService.logRequired("withdraw 50 from " + account.getOwnerName() + " (REQUIRED)");

        log.info("Outer method: inner returned, now failing");
        throw new IllegalStateException("Outer transaction failed after audit (REQUIRED)");
    }

    @Transactional
    public void outerWithRequiresNew(Long accountId) {
        Account account = accountRepository.findById(accountId).orElseThrow();
        account.debit(new BigDecimal("50.00"));
        accountRepository.save(account);

        auditService.logRequiresNew("withdraw 50 from " + account.getOwnerName() + " (REQUIRES_NEW)");

        log.info("Outer method: inner returned, now failing");
        throw new IllegalStateException("Outer transaction failed after audit (REQUIRES_NEW)");
    }
}
