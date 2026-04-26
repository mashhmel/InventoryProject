package inventory;

import java.util.Objects;

public class User {

    private final String userId;
    private final String username;
    private String passwordHash;

    public User(String userId, String username, String password) {
        validateField(userId,   "User ID");
        validateField(username, "Username");
        if (password == null || password.length() < 4)
            throw new IllegalArgumentException(
                    "Password must be at least 4 characters.");
        this.userId       = userId.trim();
        this.username     = username.trim();
        this.passwordHash = hashPassword(password);
    }

    User(String userId, String username, String passwordHash, boolean alreadyHashed) {
        this.userId       = userId.trim();
        this.username     = username.trim();
        this.passwordHash = passwordHash;
    }

    private static void validateField(String value, String label) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(label + " cannot be empty.");
    }

    private static String hashPassword(String password) {
        return Integer.toHexString(Objects.hashCode(password + "INV_SALT"));
    }

    public boolean authenticate(String password) {
        return Objects.equals(this.passwordHash, hashPassword(password));
    }

    public String toFileLine() {
        return String.join("|", userId, username, passwordHash);
    }

    public static User fromFileLine(String line) {
        if (line == null || line.isBlank())
            throw new IllegalArgumentException("Cannot parse empty user line.");
        String[] parts = line.split("\\|", -1);
        if (parts.length != 3)
            throw new IllegalArgumentException(
                    "Malformed user record (expected 3 fields): " + line);
        return new User(parts[0].trim(), parts[1].trim(), parts[2].trim(), true);
    }

    public String getUserId()   { return userId; }
    public String getUsername() { return username; }

    @Override
    public String toString() {
        return String.format("User[id=%-8s username=%s]", userId, username);
    }
}