package kz.iitu.springlab.lab11;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.stereotype.Component;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

/**
 * Lab 11. A very small stand-in for the authorization server, for the classroom only.
 * It holds an RSA key pair that is created at start-up and never leaves memory,
 * and it signs synthetic tokens. In a real system this is a separate service
 * (Keycloak, Entra ID, Okta and so on), and the API only knows its public key (JWKS).
 */
@Component
public class TrainingAuthorizationServer {

    public static final String KEY_ID = "training-key-01";

    private final KeyPair keyPair;

    public TrainingAuthorizationServer() {
        this.keyPair = newRsaKeyPair();
    }

    /** The public half: the only thing the resource server needs to check a signature. */
    public RSAPublicKey publicKey() {
        return (RSAPublicKey) keyPair.getPublic();
    }

    /**
     * Signs a token with RS256.
     *
     * @param type   at+jwt for an access token (RFC 9068), JWT for an ID Token
     * @param claims the payload; iat and jti are added here
     */
    public String sign(JOSEObjectType type, Map<String, Object> claims) {
        return sign(type, claims, keyPair);
    }

    /** Negative test: the same token, signed with a key the API does not trust. */
    public String signWithUntrustedKey(JOSEObjectType type, Map<String, Object> claims) {
        return sign(type, claims, newRsaKeyPair());
    }

    private static String sign(JOSEObjectType type, Map<String, Object> claims, KeyPair keys) {
        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.RS256)
                .type(type)
                .keyID(KEY_ID)
                .build();
        JWTClaimsSet.Builder payload = new JWTClaimsSet.Builder()
                .issueTime(Date.from(Instant.now()))
                .jwtID(UUID.randomUUID().toString());
        claims.forEach((name, value) -> payload.claim(name, value instanceof Instant i ? Date.from(i) : value));
        try {
            SignedJWT jwt = new SignedJWT(header, payload.build());
            jwt.sign(new RSASSASigner(keys.getPrivate()));
            return jwt.serialize();
        } catch (JOSEException e) {
            throw new IllegalStateException("cannot sign the training token", e);
        }
    }

    private static KeyPair newRsaKeyPair() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
