package kz.iitu.springlab.lab11;

/** Lab 11. The result of a policy check together with the reason, so it can be audited. */
public record AccessDecision(boolean allowed, String reason) {

    public static AccessDecision allow(String reason) {
        return new AccessDecision(true, reason);
    }

    public static AccessDecision deny(String reason) {
        return new AccessDecision(false, reason);
    }

    public String label() {
        return allowed ? "ALLOW" : "DENY";
    }
}
