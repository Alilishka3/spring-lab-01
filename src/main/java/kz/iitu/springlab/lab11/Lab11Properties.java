package kz.iitu.springlab.lab11;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Lab 11. What the resource server trusts: one issuer and one audience.
 * A token from another identity provider, or a token made for another API, is rejected.
 *
 * @param issuer          the expected value of the iss claim
 * @param audience        the expected value in the aud claim (this API)
 * @param trainingIssuer  true only on a teaching machine: the application also plays
 *                        the authorization server and signs synthetic tokens at /lab11/token
 * @param workingHoursOnly ABAC extension: read invoices only between 08:00 and 20:00
 * @param policyVersion   written into every audit record together with the decision
 */
@ConfigurationProperties(prefix = "app.lab11")
public record Lab11Properties(
        String issuer,
        String audience,
        boolean trainingIssuer,
        boolean workingHoursOnly,
        String policyVersion) {
}
