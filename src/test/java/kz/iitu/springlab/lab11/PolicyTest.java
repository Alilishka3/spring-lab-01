package kz.iitu.springlab.lab11;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Lab 11, tasks D and E: the RBAC table and the ABAC cases from the handout, without HTTP. */
class PolicyTest {

    private final RolePermissions rbac = new RolePermissions();
    private final InvoiceAccessPolicy abac = new InvoiceAccessPolicy(false);
    private static final LocalTime NOON = LocalTime.NOON;

    @ParameterizedTest(name = "D: {0} ({1}) {2} -> {3}")
    @CsvSource({
            "Alex,  viewer,          invoices:read,   ALLOW",
            "Alex,  viewer,          invoices:update, DENY",
            "Sam,   finance-analyst, reports:read,    ALLOW",
            "Riley, billing-admin,   users:manage,    ALLOW"})
    void rbacTable(String user, String role, String action, String expected) {
        AccessDecision d = rbac.check(List.of(role), action);
        System.out.printf("D  %-6s %-16s %-16s %-5s %s%n", user, role, action, d.label(), d.reason());
        assertThat(d.label()).isEqualTo(expected);
    }

    @ParameterizedTest(name = "E{0}: {1} reads {2}/{3}, managed={4} -> {5}")
    @CsvSource({
            "1, finance, finance, INTERNAL,     true,  ALLOW",
            "2, sales,   finance, INTERNAL,     true,  DENY",
            "3, finance, finance, CONFIDENTIAL, true,  DENY",
            "4, finance, finance, PUBLIC,       false, DENY"})
    void abacCases(int n, String userDept, String invDept, Invoice.Classification cls,
                   boolean managed, String expected) {
        Invoice invoice = new Invoice(n, "INV-" + n, invDept, cls, BigDecimal.TEN);
        AccessDecision d = abac.canRead(userDept, invoice, managed, NOON);
        System.out.printf("E%d %-7s %-7s/%-12s managed=%-5s %-5s %s%n",
                n, userDept, invDept, cls, managed, d.label(), d.reason());
        assertThat(d.label()).isEqualTo(expected);
    }

    @Test
    void extensionTimeWindow() {
        InvoiceAccessPolicy withWindow = new InvoiceAccessPolicy(true);
        Invoice invoice = new Invoice(1, "INV-1", "finance", Invoice.Classification.INTERNAL, BigDecimal.TEN);
        assertThat(withWindow.canRead("finance", invoice, true, NOON).allowed()).isTrue();
        AccessDecision night = withWindow.canRead("finance", invoice, true, LocalTime.of(23, 30));
        System.out.println("E+ finance at 23:30 " + night.label() + " " + night.reason());
        assertThat(night.allowed()).isFalse();
    }
}
