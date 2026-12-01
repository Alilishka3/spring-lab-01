package kz.iitu.springlab.lab9.repository;

import kz.iitu.springlab.lab9.entity.AuditRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditRepository extends JpaRepository<AuditRecord, Long> {
}
