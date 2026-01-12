package com.fabiogomesrocha.applicationTokenModule.crypto;


import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class Sha256 {
    public static String hex(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : dig) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
