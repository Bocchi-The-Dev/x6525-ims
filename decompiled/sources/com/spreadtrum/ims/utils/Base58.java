package com.spreadtrum.ims.utils;

import android.util.Log;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class Base58 {
    private static final String ALPHABET = "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz";
    private static final BigInteger BASE58 = BigInteger.valueOf(58);
    private static final Pattern BASE58_PATTERN = Pattern.compile("^[1-9A-HJ-NP-Za-km-z]+$");
    private static final Pattern BASE64_PATTERN = Pattern.compile("^[A-Za-z0-9+/]*={0,2}$");
    private static final String TAG = "Base58";

    public static String encode(byte[] input) {
        if (input.length == 0) {
            return "";
        }
        int zeroCount = 0;
        while (zeroCount < input.length && input[zeroCount] == 0) {
            zeroCount++;
        }
        byte[] copy = Arrays.copyOf(input, input.length);
        BigInteger bigInt = new BigInteger(1, copy);
        StringBuilder sb = new StringBuilder();
        while (bigInt.compareTo(BigInteger.ZERO) > 0) {
            BigInteger[] divRem = bigInt.divideAndRemainder(BASE58);
            bigInt = divRem[0];
            sb.append(ALPHABET.charAt(divRem[1].intValue()));
        }
        for (int i = 0; i < zeroCount; i++) {
            sb.append(ALPHABET.charAt(0));
        }
        return sb.reverse().toString();
    }

    public static String encodeBase58(String input) {
        if (input == null) {
            return null;
        }
        try {
            byte[] encodeBytes = input.getBytes(StandardCharsets.UTF_8);
            return encode(encodeBytes);
        } catch (Exception e) {
            return null;
        }
    }

    public static byte[] decode(String input) {
        if (input.length() == 0) {
            return new byte[0];
        }
        int zeroCount = 0;
        while (zeroCount < input.length() && input.charAt(zeroCount) == ALPHABET.charAt(0)) {
            zeroCount++;
        }
        BigInteger bigInt = BigInteger.ZERO;
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            int digit = ALPHABET.indexOf(c);
            if (digit != -1) {
                bigInt = bigInt.multiply(BASE58).add(BigInteger.valueOf(digit));
            }
        }
        byte[] bytes = bigInt.toByteArray();
        if (bytes[0] == 0) {
            bytes = Arrays.copyOfRange(bytes, 1, bytes.length);
        }
        byte[] result = new byte[bytes.length + zeroCount];
        System.arraycopy(bytes, 0, result, zeroCount, bytes.length);
        return result;
    }

    public static String decodeBase58(String input) {
        if (input == null) {
            return null;
        }
        try {
            byte[] decodedBytes = decode(input);
            return new String(decodedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isBase58(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }
        if (BASE58_PATTERN.matcher(input).matches()) {
            Log.d(TAG, "isBase58");
            return true;
        }
        if (!isBase64(input)) {
            return false;
        }
        Log.d(TAG, "isBase64");
        return false;
    }

    public static boolean isBase64(String input) {
        if (input == null || input.isEmpty() || input.length() % 4 != 0) {
            return false;
        }
        boolean isStandard = BASE64_PATTERN.matcher(input).matches();
        if (!isStandard) {
            return false;
        }
        int paddingIndex = input.indexOf(61);
        if (paddingIndex != -1) {
            if (paddingIndex < input.length() - 2) {
                return false;
            }
            for (int i = paddingIndex + 1; i < input.length(); i++) {
                if (input.charAt(i) != '=') {
                    return false;
                }
            }
            return true;
        }
        return true;
    }
}
