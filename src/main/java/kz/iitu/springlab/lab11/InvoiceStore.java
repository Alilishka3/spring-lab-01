package kz.iitu.springlab.lab11;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import static kz.iitu.springlab.lab11.Invoice.Classification.CONFIDENTIAL;
import static kz.iitu.springlab.lab11.Invoice.Classification.INTERNAL;
import static kz.iitu.springlab.lab11.Invoice.Classification.PUBLIC;

/**
 * Lab 11. Synthetic invoices kept in memory. The lab is about the access decision,
 * so there is no table and no migration for them.
 * Invoices 1, 3 and 4 match the resources of ABAC cases 1, 3 and 4 in task E.
 */
@Component
public class InvoiceStore {

    private final Map<Long, Invoice> invoices = Map.of(
            1L, new Invoice(1, "INV-2026-0001", "finance", INTERNAL, new BigDecimal("125000.00")),
            2L, new Invoice(2, "INV-2026-0002", "sales", INTERNAL, new BigDecimal("48000.00")),
            3L, new Invoice(3, "INV-2026-0003", "finance", CONFIDENTIAL, new BigDecimal("990000.00")),
            4L, new Invoice(4, "INV-2026-0004", "finance", PUBLIC, new BigDecimal("15000.00")));

    public Optional<Invoice> findById(long id) {
        return Optional.ofNullable(invoices.get(id));
    }
}
