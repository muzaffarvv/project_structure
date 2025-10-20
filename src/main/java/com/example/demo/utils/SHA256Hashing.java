package com.example.demo.utils;

import com.example.demo.exceptions.TokenException;
import lombok.experimental.UtilityClass;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Random;

@UtilityClass
public final class SHA256Hashing {

    private static final Random RANDOM = new Random();

    public static String generateSHA256Hash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                String hex = String.format("%02x", b);

                for (char c : hex.toCharArray()) {
                    if (Character.isLetter(c) && RANDOM.nextBoolean()) {
                        hexString.append(Character.toUpperCase(c));
                    } else {
                        hexString.append(c);
                    }
                }
            }

            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new TokenException("Error generating SHA-256 hash: " + e.getMessage());
        }
    }
}

