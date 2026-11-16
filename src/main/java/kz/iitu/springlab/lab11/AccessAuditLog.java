package kz.iitu.springlab.lab11;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Lab 11, task F. One audit record per access decision.
 * What is recorded: who (sub), which token (jti, not the token itself), the action, the resource,
 * the decision with its reason, the time and the policy version.
 * What is never recorded: the bearer token, the Authorization header, the signature.
 * Whoever reads the log must not be able to replay a request with what he found there.
 */
@Component
public class AccessAuditLog {

    private static final Logger log = LoggerFactory.getLogger("AUDIT");

    public record Entry(Instant timestamp, String subject, String tokenId, String clientId,
                        String action, String resource, String decision, String reason,
                        String policyVersion) {
    }

    private final List<Entry> entries = Collections.synchronizedList(new ArrayList<>());

    public void record(Entry entry) {
        entries.add(entry);
        log.info("ts={} sub={} jti={} client={} action={} resource={} decision={} reason=\"{}\" policy={}",
                entry.timestamp(), entry.subject(), entry.tokenId(), entry.clientId(), entry.action(),
                entry.resource(), entry.decision(), entry.reason(), entry.policyVersion());
    }

    /** For the tests: the last record written. */
    public Entry last() {
        synchronized (entries) {
            return entries.isEmpty() ? null : entries.getLast();
        }
    }
}
