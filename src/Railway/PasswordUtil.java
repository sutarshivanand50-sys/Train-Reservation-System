package Railway;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    public static boolean matches(String password, String storedValue) {
        if (storedValue == null) {
            return false;
        }
        if (storedValue.startsWith("$2a$") || storedValue.startsWith("$2b$")
                || storedValue.startsWith("$2y$")) {
            try {
                return BCrypt.checkpw(password, storedValue);
            } catch (IllegalArgumentException ex) {
                return false;
            }
        }
        return storedValue.equals(password);
    }
}
