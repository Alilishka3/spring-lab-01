package kz.iitu.springlab.lab11;

import java.math.BigDecimal;

/**
 * Lab 11. The protected resource. department and classification are the resource
 * attributes the ABAC policy reads.
 */
public record Invoice(
        long id,
        String number,
        String department,
        Classification classification,
        BigDecimal amount) {

    public enum Classification { PUBLIC, INTERNAL, CONFIDENTIAL }
}
