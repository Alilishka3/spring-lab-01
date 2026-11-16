package kz.iitu.springlab.lab11;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

/**
 * Lab 11, task A. Reads the teaching sample from the handout offline.
 * The header and payload are Base64URL-encoded the way a real JWT carries them,
 * then decoded back. Nothing is sent anywhere: a token is never pasted into an online decoder.
 * Run it from IntelliJ (the green arrow next to main).
 */
public final class JwtSampleInspector {

    static final String HEADER = """
            {"alg":"RS256","typ":"JWT","kid":"training-key-01"}""";

    static final String PAYLOAD = """
            {"iss":"https://identity.example.edu","sub":"user-1042","aud":"https://api.example.edu",\
            "iat":1794301200,"exp":1794304800,"scope":"invoices:read profile",\
            "roles":["finance-analyst"],"department":"finance"}""";

    private JwtSampleInspector() {
    }

    public static void main(String[] args) {
        Base64.Encoder enc = Base64.getUrlEncoder().withoutPadding();
        String compact = enc.encodeToString(HEADER.getBytes(StandardCharsets.UTF_8)) + "."
                + enc.encodeToString(PAYLOAD.getBytes(StandardCharsets.UTF_8)) + ".";   // no signature

        String[] parts = compact.split("\\.", -1);
        System.out.println("Compact form: " + compact);
        System.out.println("Number of parts: " + parts.length);
        System.out.println("1 header    = " + decode(parts[0]));
        System.out.println("2 payload   = " + decode(parts[1]));
        System.out.println("3 signature = \"" + parts[2] + "\" (empty: the sample is unsigned)");

        System.out.println("iat = " + Instant.ofEpochSecond(1794301200L));
        System.out.println("exp = " + Instant.ofEpochSecond(1794304800L));
        System.out.println("lifetime = " + (1794304800L - 1794301200L) / 60 + " minutes");
        System.out.println("expired now? " + Instant.now().isAfter(Instant.ofEpochSecond(1794304800L)));
    }

    static String decode(String part) {
        return new String(Base64.getUrlDecoder().decode(part), StandardCharsets.UTF_8);
    }
}
