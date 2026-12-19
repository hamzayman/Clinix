package hospital.util;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.HexFormat;
//pass -->salted SHA-256 hash
//fel haae'a da mesh kefaya feeh tor' secure aktr zy PBKDF2,bcrypt,scrypt or argon2
/** Salted SHA-256. Stored format: saltHex:hashHex. */
public final class PasswordHasher {
    private static final SecureRandom RANDOM = new SecureRandom();
    private PasswordHasher() { }

    public static String hash(String password) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return HexFormat.of().formatHex(salt) + ":" + digest(salt, password);
    }
    //formatHex de hawlt el 16 bit le 32 lowercase HEX : + 64 hex hash
    public static boolean matches(String password, String stored) {
        if (password == null || stored == null) return false;
        String[] parts = stored.split(":");
        if (parts.length != 2) return false;
        try {
            byte[] salt = HexFormat.of().parseHex(parts[0]);
            return MessageDigest.isEqual(digest(salt, password).getBytes(StandardCharsets.UTF_8),
                    parts[1].getBytes(StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            return false; // corrupted salt
        }
    }

    private static String digest(byte[] salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            return HexFormat.of().formatHex(md.digest(password.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
