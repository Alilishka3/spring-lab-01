package kz.iitu.springlab.lab11;

import com.nimbusds.jose.JOSEObjectType;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lab 11, classroom only. Hands out synthetic tokens so that the API can be tried with curl
 * or the IDEA HTTP client. It replaces the Authorization Code + PKCE flow of a real
 * authorization server and exists only when app.lab11.training-issuer=true (never in prod).
 * <p>
 * The kind parameter produces the negative cases of task B:
 * valid, untrusted-key, wrong-issuer, wrong-audience, expired, no-scope, id-token.
 */
@RestController
@ConditionalOnProperty(name = "app.lab11.training-issuer", havingValue = "true")
public class TrainingTokenController {

    private final TrainingAuthorizationServer server;
    private final Lab11Properties props;

    public TrainingTokenController(TrainingAuthorizationServer server, Lab11Properties props) {
        this.server = server;
        this.props = props;
    }

    @GetMapping(value = "/lab11/token", produces = "text/plain")
    public String token(@RequestParam(defaultValue = "user-1042") String sub,
                        @RequestParam(defaultValue = "finance-analyst") List<String> roles,
                        @RequestParam(defaultValue = "finance") String department,
                        @RequestParam(defaultValue = "true") boolean deviceManaged,
                        @RequestParam(defaultValue = "valid") String kind) {
        Instant now = Instant.now();
        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("iss", props.issuer());
        claims.put("sub", sub);
        claims.put("aud", props.audience());
        claims.put("client_id", "finance-portal");
        claims.put("nbf", now);
        claims.put("exp", now.plusSeconds(3600));
        claims.put("scope", "invoices:read profile");
        claims.put("roles", roles);
        claims.put("department", department);
        claims.put("device_managed", deviceManaged);

        JOSEObjectType type = new JOSEObjectType(InvoiceSecurityConfiguration.ACCESS_TOKEN_TYPE);
        switch (kind) {
            case "valid" -> { }
            case "untrusted-key" -> {
                return server.signWithUntrustedKey(type, claims);
            }
            case "wrong-issuer" -> claims.put("iss", "https://evil-idp.example.com");
            case "wrong-audience" -> claims.put("aud", "https://hr-api.example.edu");
            case "expired" -> {
                claims.put("iat", now.minusSeconds(7200));
                claims.put("nbf", now.minusSeconds(7200));
                claims.put("exp", now.minusSeconds(3600));
            }
            case "no-scope" -> claims.put("scope", "profile");
            case "id-token" -> {
                // an ID Token: for the client, not for the API
                type = JOSEObjectType.JWT;
                claims.put("aud", "finance-portal");
                claims.put("nonce", "n-0S6_WzA2Mj");
                claims.remove("scope");
            }
            default -> throw new IllegalArgumentException("unknown kind " + kind);
        }
        return server.sign(type, claims);
    }
}
