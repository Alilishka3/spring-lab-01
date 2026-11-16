package kz.iitu.springlab.lab11;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Lab 11, tasks B and F, through the real filter chain.
 * Tokens come from the training issuer: the same code that serves GET /lab11/token.
 * Needs the springlab database running, like the application itself.
 */
@SpringBootTest
@AutoConfigureMockMvc
class InvoiceApiSecurityTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    TrainingTokenController tokens;

    @Autowired
    AccessAuditLog audit;

    private String token(String kind) {
        return tokens.token("user-1042", java.util.List.of("finance-analyst"), "finance", true, kind);
    }

    private MvcResult call(String path, String bearer, int expected) throws Exception {
        var request = get(path);
        if (bearer != null) {
            request.header("Authorization", "Bearer " + bearer);
        }
        MvcResult r = mvc.perform(request).andExpect(status().is(expected)).andReturn();
        System.out.printf("%-28s %d  %s %s%n", path, r.getResponse().getStatus(),
                String.valueOf(r.getResponse().getHeader("WWW-Authenticate")),
                r.getResponse().getContentAsString());
        return r;
    }

    // ---------- task B: token validation ----------

    @Test
    void validTokenIsAccepted() throws Exception {
        call("/api/invoices/1", token("valid"), 200);
    }

    @Test
    void signatureFromUntrustedKeyIsRejected() throws Exception {
        call("/api/invoices/1", token("untrusted-key"), 401);
    }

    @Test
    void foreignIssuerIsRejected() throws Exception {
        call("/api/invoices/1", token("wrong-issuer"), 401);
    }

    @Test
    void tokenForAnotherApiIsRejected() throws Exception {
        call("/api/invoices/1", token("wrong-audience"), 401);
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        call("/api/invoices/1", token("expired"), 401);
    }

    @Test
    void missingScopeIsDenied() throws Exception {
        call("/api/invoices/1", token("no-scope"), 403);
    }

    @Test
    void idTokenIsNotAnAccessToken() throws Exception {
        call("/api/invoices/1", token("id-token"), 401);
    }

    @Test
    void unsignedHandoutSampleIsRejected() throws Exception {
        String sample = java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString(JwtSampleInspector.HEADER.getBytes()) + "."
                + java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString(JwtSampleInspector.PAYLOAD.getBytes()) + ".";
        call("/api/invoices/1", sample, 401);
    }

    @Test
    void noTokenAtAll() throws Exception {
        call("/api/invoices/1", null, 401);
    }

    // ---------- task F: RBAC + ABAC on top of the token, and the audit log ----------

    @Test
    void otherDepartmentIsDeniedAndAudited() throws Exception {
        String sales = tokens.token("user-2001", java.util.List.of("viewer"), "sales", true, "valid");
        call("/api/invoices/1", sales, 403);
        assertThat(audit.last().decision()).isEqualTo("DENY");
        assertThat(audit.last().reason()).contains("department mismatch");
    }

    @Test
    void unmanagedDeviceIsDenied() throws Exception {
        String laptop = tokens.token("user-1042", java.util.List.of("finance-analyst"), "finance", false, "valid");
        call("/api/invoices/4", laptop, 403);
        assertThat(audit.last().reason()).isEqualTo("device is not managed");
    }

    @Test
    void confidentialInvoiceIsDenied() throws Exception {
        call("/api/invoices/3", token("valid"), 403);
        assertThat(audit.last().reason()).contains("classification not permitted");
    }

    @Test
    void roleWithoutReadPermissionIsDenied() throws Exception {
        String guest = tokens.token("user-3003", java.util.List.of("guest"), "finance", true, "valid");
        call("/api/invoices/1", guest, 403);
        assertThat(audit.last().reason()).contains("no assigned role");
    }

    @Test
    void auditRecordHoldsNoToken() throws Exception {
        String bearer = token("valid");
        call("/api/invoices/1", bearer, 200);
        AccessAuditLog.Entry e = audit.last();
        assertThat(e.subject()).isEqualTo("user-1042");
        assertThat(e.decision()).isEqualTo("ALLOW");
        assertThat(e.policyVersion()).isEqualTo("invoices-v1");
        assertThat(e.toString()).doesNotContain(bearer).doesNotContain(bearer.split("\\.")[2]);
    }

    @Test
    void writeMethodsAreClosed() throws Exception {
        MvcResult r = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete("/api/invoices/1").header("Authorization", "Bearer " + token("valid")))
                .andExpect(status().isForbidden()).andReturn();
        System.out.println("DELETE /api/invoices/1      " + r.getResponse().getStatus());
    }
}
