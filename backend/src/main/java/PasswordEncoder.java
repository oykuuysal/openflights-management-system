package com.openflights;

import java.security.SecureRandom;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Arrays;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordEncoder implements
        org.springframework.security.crypto.password.PasswordEncoder {

    private static final int ITERATIONS = 600000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    @Override
    public String encode(CharSequence rawPassword) {

        byte[] salt = new byte[SALT_LENGTH];

        new SecureRandom().nextBytes(salt);

        byte[] hash = generateHash(
                rawPassword,
                salt,
                ITERATIONS
        );

        return "pbkdf2_sha256$"
                + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt)
                + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    @Override
    public boolean matches(
            CharSequence rawPassword,
            String encodedPassword
    ) {

        if (rawPassword == null
                || encodedPassword == null) {
            return false;
        }

        try {

            String[] parts = encodedPassword.split("\\$");

            if (parts.length != 4
                    || !parts[0].equals("pbkdf2_sha256")) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            if (iterations != ITERATIONS) {
                return false;
            }

            byte[] salt =
                    Base64.getDecoder().decode(parts[2]);

            byte[] expectedHash =
                    Base64.getDecoder().decode(parts[3]);

            if (salt.length != SALT_LENGTH
                    || expectedHash.length != KEY_LENGTH / 8) {
                return false;
            }

            byte[] actualHash = generateHash(
                    rawPassword,
                    salt,
                    iterations
            );

            return MessageDigest.isEqual(
                    expectedHash,
                    actualHash
            );

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private byte[] generateHash(
            CharSequence password,
            byte[] salt,
            int iterations
    ) {

        char[] chars = password.toString().toCharArray();

        PBEKeySpec spec = new PBEKeySpec(
                chars,
                salt,
                iterations,
                KEY_LENGTH
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            return factory.generateSecret(spec).getEncoded();

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                    "Password hashing failed.",
                    e
            );

        } finally {

            spec.clearPassword();
            Arrays.fill(chars, '\0');
        }
    }
}