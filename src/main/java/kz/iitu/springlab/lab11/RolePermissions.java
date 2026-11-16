package kz.iitu.springlab.lab11;

import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Lab 11, task D. RBAC: a role is a named set of permissions, and the user gets
 * the permissions of every role assigned to him. The table is the one from the handout.
 */
@Component
public class RolePermissions {

    private final Map<String, Set<String>> permissions = Map.of(
            "viewer", Set.of("invoices:read"),
            "finance-analyst", Set.of("invoices:read", "reports:read"),
            "billing-admin", Set.of("invoices:read", "invoices:update", "users:manage"));

    public AccessDecision check(Collection<String> roles, String permission) {
        for (String role : roles == null ? List.<String>of() : roles) {
            if (permissions.getOrDefault(role, Set.of()).contains(permission)) {
                return AccessDecision.allow("role " + role + " grants " + permission);
            }
        }
        return AccessDecision.deny("no assigned role " + roles + " grants " + permission);
    }
}
