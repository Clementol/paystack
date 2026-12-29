package com.codingshuttle.paystack.common.util;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Random;

public class RandomizerUtil {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public static String randomBase64(int length) {
        byte[] buf = new byte[length]; // * 4/3
        SECURE_RANDOM.nextBytes(buf);
        return Base64.getEncoder().withoutPadding().encodeToString(buf);

    }
}
