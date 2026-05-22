package com.websitemonitor.auth;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AuthService {
    private static final int SALT_BYTES = 16;
    private static final int HASH_BYTES = 32;
    private static final int ITERATIONS = 65536;
    private final File userFile;

    public AuthService(String filePath) {
        this.userFile = new File(filePath);
    }

    public boolean register(String username, String password) {
        validateCredentials(username, password);
        if (userExists(username)) {
            return false;
        }

        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        byte[] hash = hashPassword(password.toCharArray(), salt);

        String line = username + "|"
            + Base64.getEncoder().encodeToString(salt) + "|"
            + Base64.getEncoder().encodeToString(hash);

        try (FileWriter writer = new FileWriter(userFile, true)) {
            writer.write(line + System.lineSeparator());
            return true;
        } catch (IOException ex) {
            throw new RuntimeException("Failed to save user: " + ex.getMessage(), ex);
        }
    }

    public boolean authenticate(String username, String password) {
        validateCredentials(username, password);

        try (BufferedReader reader = new BufferedReader(new FileReader(userFile,
            StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length != 3 || !parts[0].equals(username)) {
                    continue;
                }

                byte[] salt = Base64.getDecoder().decode(parts[1]);
                byte[] expectedHash = Base64.getDecoder().decode(parts[2]);
                byte[] givenHash = hashPassword(password.toCharArray(), salt);
                return constantTimeEquals(expectedHash, givenHash);
            }
            return false;
        } catch (IOException ex) {
            if (!userFile.exists()) {
                return false;
            }
            throw new RuntimeException("Failed to read users: " + ex.getMessage(), ex);
        }
    }

    public boolean userExists(String username) {
        if (!userFile.exists()) {
            return false;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(userFile,
            StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 1 && parts[0].equals(username)) {
                    return true;
                }
            }
            return false;
        } catch (IOException ex) {
            throw new RuntimeException("Failed to read users: " + ex.getMessage(), ex);
        }
    }

    private static void validateCredentials(String username, String password) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be blank.");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password cannot be blank.");
        }
    }

    private static byte[] hashPassword(char[] password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, HASH_BYTES * 8);
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return skf.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException ex) {
            throw new RuntimeException("Password hashing unavailable: " + ex.getMessage(), ex);
        }
    }

    private static boolean constantTimeEquals(byte[] a, byte[] b) {
        if (a.length != b.length) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < a.length; i++) {
            result |= a[i] ^ b[i];
        }
        return result == 0;
    }
}