package kz.iitu.springlab.lab11;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.JwtTypeValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

/**
 * Lab 11. A second SecurityFilterChain, only for the invoice API.
 * The lab 10 chain (form login, session, CSRF) stays as it is for the site;
 * this one is stateless and reads a bearer token from the Authorization header.
 * Order 1 puts it in front of the lab 10 chain, which has no order and therefore comes last.
 */
@Configuration
@EnableConfigurationProperties(Lab11Properties.class)
public class InvoiceSecurityConfiguration {

    /** Access tokens carry typ at+jwt (RFC 9068). An ID Token carries typ JWT and is refused. */
    static final String ACCESS_TOKEN_TYPE = "at+jwt";

    @Bean
    @Order(1)
    SecurityFilterChain invoiceApiChain(HttpSecurity http, Lab11Properties props) throws Exception {
        http
            .securityMatcher("/api/invoices/**", "/lab11/**")
            .authorizeHttpRequests(auth -> {
                if (props.trainingIssuer()) {
                    auth.requestMatchers(HttpMethod.GET, "/lab11/token").permitAll();
                }
                auth
                    // scope check at the URL level: a token without invoices:read never reaches the controller
                    .requestMatchers(HttpMethod.GET, "/api/invoices/**").hasAuthority("SCOPE_invoices:read")
                    .anyRequest().denyAll();
            })
            .oauth2ResourceServer(rs -> rs.jwt(jwt -> { }))  // uses the JwtDecoder bean below
            // no cookies and no session: the token is sent with every request, so CSRF does not apply
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(csrf -> csrf.disable());
        return http.build();
    }

    /**
     * Everything the resource server checks before it believes a single claim:
     * signature with the trusted key, allowed algorithm (RS256 only), typ at+jwt,
     * iss, aud, exp and nbf (with the default 60 s clock skew), and the token purpose.
     */
    @Bean
    JwtDecoder invoiceJwtDecoder(TrainingAuthorizationServer keys, Lab11Properties props) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(keys.publicKey())
                .signatureAlgorithm(SignatureAlgorithm.RS256)          // alg none or HS256 are refused
                .build();

        OAuth2TokenValidator<Jwt> audience = new JwtClaimValidator<List<String>>(
                "aud", aud -> aud != null && aud.contains(props.audience()));
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                new JwtTypeValidator(ACCESS_TOKEN_TYPE),             // typ at+jwt, not JWT (ID Token)
                new JwtTimestampValidator(),                          // exp and nbf, 60 s clock skew
                new JwtIssuerValidator(props.issuer()),               // iss
                audience,                                             // aud
                InvoiceSecurityConfiguration::notAnIdToken));         // token purpose
        return decoder;
    }

    /** Second line of defence for token purpose: an ID Token has a nonce and no scope. */
    static OAuth2TokenValidatorResult notAnIdToken(Jwt jwt) {
        if (jwt.hasClaim("nonce") || !jwt.hasClaim("scope")) {
            return OAuth2TokenValidatorResult.failure(new OAuth2Error(
                    "invalid_token", "an ID Token cannot be used as an access token", null));
        }
        return OAuth2TokenValidatorResult.success();
    }
}
