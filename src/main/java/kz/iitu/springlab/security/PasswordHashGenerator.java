package kz.iitu.springlab.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Task 2.2. Run this main (green arrow in IntelliJ) to produce BCrypt hashes for V5__security.sql.
 * Run it twice: the same password gives a different hash each time, because the salt is random.
 */
public class PasswordHashGenerator {

    public static void main(String[] args) {
        var encoder = new BCryptPasswordEncoder();
        System.out.println(encoder.encode("user123"));
        System.out.println(encoder.encode("admin123"));
        System.out.println(encoder.encode("user123"));      // same password again: a different hash
        String hash = encoder.encode("user123");
        System.out.println("matches(user123): " + encoder.matches("user123", hash));
        System.out.println("matches(wrong):   " + encoder.matches("wrong", hash));
    }
}
