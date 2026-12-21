package users;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Factory that validates a stored role and creates the authenticated user. */
public final class UserFactory {
    private static final Map<String, String> ROLES = Map.of(
            "administrator", "Administrator",
            "receptionist", "Receptionist",
            "doctor", "Doctor",
            "pharmacist", "Pharmacist",
            "accountant", "Accountant");

    private UserFactory() { }

    public static HospitalUser create(String username, String roleFromStorage) {
        String key = roleFromStorage == null ? "" : roleFromStorage.trim().toLowerCase(Locale.ROOT);
        String role = ROLES.get(key);
        if (username == null || username.isBlank() || role == null) {
            throw new IllegalArgumentException("Unknown user or role.");
        }
        return new HospitalUser(username.trim(), role);
    }

    public static Set<String> supportedRoles() {
        return Set.copyOf(ROLES.values());
    }
}
