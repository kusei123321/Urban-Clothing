package config;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Base64;

/**
 * Password hashing and verification using PBKDF2-HMAC-SHA256.
 * Passwords are never stored in plain text.
 */
public class PasswordHash {

    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String DELIMITER = "$";

    /**
     * Hash a plain-text password for storage.
     * Returns a string in the form: iterations$salt$hash (all base64 where applicable).
     */
    public static String hash(String plainPassword) {
        if (plainPassword == null) plainPassword = "";
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        byte[] hash = pbkdf2(plainPassword.toCharArray(), salt, ITERATIONS);
        String saltB64 = Base64.getEncoder().encodeToString(salt);
        String hashB64 = Base64.getEncoder().encodeToString(hash);
        return ITERATIONS + DELIMITER + saltB64 + DELIMITER + hashB64;
    }

    /**
     * Verify a plain-text password against a stored hash.
     * Supports both new hashed format and legacy plain-text (for existing DB rows).
     */
    public static boolean verify(String plainPassword, String stored) {
        if (plainPassword == null) plainPassword = "";
        if (stored == null || stored.isEmpty()) return false;
        if (stored.contains(DELIMITER)) {
            String[] parts = stored.split("\\" + DELIMITER, 3);
            if (parts.length != 3) return false;
            try {
                int iters = Integer.parseInt(parts[0]);
                byte[] salt = Base64.getDecoder().decode(parts[1]);
                byte[] expectedHash = Base64.getDecoder().decode(parts[2]);
                byte[] actualHash = pbkdf2(plainPassword.toCharArray(), salt, iters);
                return java.security.MessageDigest.isEqual(expectedHash, actualHash);
            } catch (Exception e) {
                return false;
            }
        }
        return plainPassword.equals(stored);
    }

    /**
     * One-time migration: convert any plain-text passwords in tbl_register
     * to hashed form. Safe to call many times; it only updates rows that
     * are not yet hashed (no delimiter present).
     */
    public static void migrateLegacyPasswords() {
        try (Connection conn = DBConnection.connectDB()) {
            if (conn == null) return;
            String sql = "SELECT r_id, password FROM tbl_register";
            try (PreparedStatement pst = conn.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    String stored = rs.getString("password");
                    int id = rs.getInt("r_id");
                    if (stored != null && !stored.isEmpty() && !stored.contains(DELIMITER)) {
                        String newHash = hash(stored);
                        try (PreparedStatement up = conn.prepareStatement(
                                "UPDATE tbl_register SET password=? WHERE r_id=?")) {
                            up.setString(1, newHash);
                            up.setInt(2, id);
                            up.executeUpdate();
                        }
                    }
                }
            }
        } catch (Exception ignored) {
            // If migration fails, we still allow login using legacy plain-text
        }
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, KEY_LENGTH);
            SecretKeyFactory f = SecretKeyFactory.getInstance(ALGORITHM);
            return f.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Password hashing failed", e);
        }
    }
}
