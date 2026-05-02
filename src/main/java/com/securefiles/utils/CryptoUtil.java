package com.securefiles.utils;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.security.*;
import java.util.Base64;

/**
 * CryptoUtil — Real AES-256-GCM password-based encryption.
 *
 * Algorithm:   AES-256 in GCM (Galois/Counter Mode) — authenticated encryption.
 * Key derivation: PBKDF2WithHmacSHA256 — derives a 256-bit key from the user password + random salt.
 * Salt:        16 random bytes, stored per-file (base64).
 * IV:          12 random bytes, prepended to the ciphertext (base64).
 * Password hash: SHA-256 of the raw password, stored for quick verification before attempting decrypt.
 */
@SuppressWarnings("unused")
public class CryptoUtil {

    private static final String ALGORITHM  = "AES/GCM/NoPadding";
    private static final String KEY_ALGO   = "PBKDF2WithHmacSHA256";
    private static final int    ITERATIONS = 65536;
    private static final int    KEY_BITS   = 256;
    private static final int    SALT_BYTES = 16;
    private static final int    IV_BYTES   = 12;
    private static final int    GCM_TAG    = 128; // bits

    private CryptoUtil() {}

    /** Derive a 256-bit AES key from the user password and a salt. */
    private static SecretKey deriveKey(String password, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_BITS);
        SecretKeyFactory factory = SecretKeyFactory.getInstance(KEY_ALGO);
        byte[] keyBytes = factory.generateSecret(spec).getEncoded();
        spec.clearPassword();
        return new SecretKeySpec(keyBytes, "AES");
    }

    /** Generate a random salt for a new file encryption. */
    public static String generateSalt() {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Encrypt plaintext with the given password and pre-generated salt.
     * Returns base64( IV || ciphertext+tag ).
     */
    public static String encrypt(String plaintext, String password, String saltBase64)
            throws GeneralSecurityException {
        byte[] salt = Base64.getDecoder().decode(saltBase64);
        byte[] iv   = new byte[IV_BYTES];
        new SecureRandom().nextBytes(iv);

        SecretKey key = deriveKey(password, salt);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG, iv));

        byte[] cipherBytes = cipher.doFinal(plaintext.getBytes(java.nio.charset.StandardCharsets.UTF_8));

        // Prepend IV to ciphertext so we can extract it during decrypt
        byte[] combined = new byte[IV_BYTES + cipherBytes.length];
        System.arraycopy(iv, 0, combined, 0, IV_BYTES);
        System.arraycopy(cipherBytes, 0, combined, IV_BYTES, cipherBytes.length);

        return Base64.getEncoder().encodeToString(combined);
    }

    /**
     * Decrypt base64( IV || ciphertext+tag ) with the given password and salt.
     * Throws AEADBadTagException if the password is wrong (GCM authentication fails).
     */
    public static String decrypt(String cipherBase64, String password, String saltBase64)
            throws GeneralSecurityException {
        byte[] salt     = Base64.getDecoder().decode(saltBase64);
        byte[] combined = Base64.getDecoder().decode(cipherBase64);

        byte[] iv          = new byte[IV_BYTES];
        byte[] cipherBytes = new byte[combined.length - IV_BYTES];
        System.arraycopy(combined, 0, iv, 0, IV_BYTES);
        System.arraycopy(combined, IV_BYTES, cipherBytes, 0, cipherBytes.length);

        SecretKey key = deriveKey(password, salt);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG, iv));

        byte[] plainBytes = cipher.doFinal(cipherBytes);
        return new String(plainBytes, java.nio.charset.StandardCharsets.UTF_8);
    }

    /**
     * Return a SHA-256 hex hash of the password.
     * Stored in the DB so the server can quickly reject wrong passwords
     * before attempting decryption.
     */
    public static String hashPassword(String password) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    /** Quick constant-time check: does the given password match the stored hash? */
    public static boolean verifyPassword(String password, String storedHash)
            throws NoSuchAlgorithmException {
        return MessageDigest.isEqual(
            hashPassword(password).getBytes(java.nio.charset.StandardCharsets.UTF_8),
            storedHash.getBytes(java.nio.charset.StandardCharsets.UTF_8)
        );
    }
}
