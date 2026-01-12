package com.fabiogomesrocha.applicationTokenModule.crypto;


public class Base64Url {
    public static String encode(byte[] b) {
        return java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }
}
