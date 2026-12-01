package kz.iitu.springlab.lab9.service;

import kz.iitu.springlab.lab9.entity.AuditRecord;
import kz.iitu.springlab.lab9.repository.AuditRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

// separate bean on purpose: if these methods were in the same class as the outer
// method, the call would not go through the proxy and propagation would be ignored
@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private final AuditRepository auditRepository;

    public AuditService(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void logRequired(String message) {
        auditRepository.save(new AuditRecord(message));
        log.info("Audit saved with REQUIRED: {}", message);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logRequiresNew(String message) {
        auditRepository.save(new AuditRecord(message));
        log.info("Audit saved with REQUIRES_NEW: {}", message);
    }
}
