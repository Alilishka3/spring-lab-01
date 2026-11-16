package kz.iitu.springlab.lab11;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

/**
 * Lab 11, task F. GET /api/invoices/{id}.
 * By the time this method runs, the filter chain has already checked the signature, the algorithm,
 * typ, iss, aud, exp, nbf, the token purpose and the scope invoices:read.
 * Here come the application rules: RBAC (role grants invoices:read), then ABAC
 * (department, classification, managed device). Every decision is audited.
 */
@RestController
@RequestMapping("/api/invoices")
public class InvoiceApiController {

    static final String ACTION = "invoices:read";

    private final InvoiceStore store;
    private final RolePermissions rbac;
    private final InvoiceAccessPolicy abac;
    private final AccessAuditLog audit;
    private final Lab11Properties props;
    private final Clock clock = Clock.system(ZoneId.of("Asia/Almaty"));

    public InvoiceApiController(InvoiceStore store, RolePermissions rbac, InvoiceAccessPolicy abac,
                                AccessAuditLog audit, Lab11Properties props) {
        this.store = store;
        this.rbac = rbac;
        this.abac = abac;
        this.audit = audit;
        this.props = props;
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> read(@PathVariable long id, @AuthenticationPrincipal Jwt token) {
        String resource = "invoice/" + id;

        Optional<Invoice> found = store.findById(id);
        if (found.isEmpty()) {
            audit(token, resource, AccessDecision.deny("no such invoice"));
            return problem(HttpStatus.NOT_FOUND, "Invoice not found", "no invoice " + id);
        }
        Invoice invoice = found.get();

        List<String> roles = token.getClaimAsStringList("roles");
        AccessDecision decision = rbac.check(roles, ACTION);
        if (decision.allowed()) {
            Boolean managed = token.getClaimAsBoolean("device_managed");
            decision = abac.canRead(token.getClaimAsString("department"), invoice,
                    Boolean.TRUE.equals(managed), LocalTime.now(clock));
        }
        audit(token, resource, decision);

        if (!decision.allowed()) {
            return problem(HttpStatus.FORBIDDEN, "Access denied", decision.reason());
        }
        return ResponseEntity.ok(invoice);
    }

    private void audit(Jwt token, String resource, AccessDecision decision) {
        audit.record(new AccessAuditLog.Entry(Instant.now(clock), token.getSubject(), token.getId(),
                token.getClaimAsString("client_id"), ACTION, resource,
                decision.label(), decision.reason(), props.policyVersion()));
    }

    private static ResponseEntity<ProblemDetail> problem(HttpStatus status, String title, String detail) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, detail);
        body.setTitle(title);
        return ResponseEntity.status(status).body(body);
    }
}
