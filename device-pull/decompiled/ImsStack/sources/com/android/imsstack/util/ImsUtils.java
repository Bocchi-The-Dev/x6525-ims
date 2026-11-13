package com.android.imsstack.util;

import android.net.MacAddress;
import android.os.Build;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;

/* JADX INFO: loaded from: classes.dex */
public abstract class ImsUtils {
    public static final boolean IS_USER = "user".equals(Build.TYPE);
    private static final char[] HEX_DIGITS = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};
    private static final char[] HEX_LOWERCASE_DIGITS = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};

    abstract class UuidHolder {
        static final SecureRandom sSecureRandom = new SecureRandom();
        static final Random sRandom = new Random();
    }

    public static void closeQuietly(AutoCloseable autoCloseable) {
        if (autoCloseable != null) {
            try {
                autoCloseable.close();
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e2) {
                Log.e(ImsUtils.class, "close: " + e2);
            }
        }
    }

    public static String calculateMessageDigest(String str, String str2) {
        byte[] bArrDigest;
        try {
            bArrDigest = MessageDigest.getInstance(str).digest(str2.getBytes());
        } catch (NoSuchAlgorithmException e) {
            ImsLog.e(e.toString());
            e.printStackTrace();
            bArrDigest = null;
        } catch (Exception e2) {
            ImsLog.e(e2.toString());
            e2.printStackTrace();
            bArrDigest = null;
        }
        if (bArrDigest != null) {
            return bytesToHexString(bArrDigest, false);
        }
        return null;
    }

    public static String getUtcTimeFormat(long j) {
        return Instant.ofEpochMilli(j).atZone(ZoneId.of("UTC")).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US));
    }

    public static int hexStringToInt(String str) {
        Integer numDecode;
        if (str == null || str.isEmpty()) {
            return -1;
        }
        try {
            numDecode = Integer.decode(str);
        } catch (NumberFormatException unused) {
            numDecode = null;
        }
        if (numDecode == null) {
            return -1;
        }
        return (int) numDecode.longValue();
    }

    public static String bytesToHexString(byte[] bArr) {
        return bytesToHexString(bArr, true);
    }

    public static String bytesToHexString(byte[] bArr, boolean z) {
        if (bArr == null) {
            return null;
        }
        char[] cArr = z ? HEX_DIGITS : HEX_LOWERCASE_DIGITS;
        StringBuilder sb = new StringBuilder(bArr.length * 2);
        for (byte b : bArr) {
            sb.append(cArr[(b >> 4) & 15]);
            sb.append(cArr[b & 15]);
        }
        return sb.toString();
    }

    public static byte[] hexStringToBytes(String str) {
        if (str == null) {
            return null;
        }
        int length = str.length();
        byte[] bArr = new byte[length / 2];
        for (int i = 0; i < length; i += 2) {
            bArr[i / 2] = (byte) ((hexCharToInt(str.charAt(i)) << 4) | hexCharToInt(str.charAt(i + 1)));
        }
        return bArr;
    }

    public static int hexCharToInt(char c) {
        if (c >= '0' && c <= '9') {
            return c - '0';
        }
        if (c >= 'A' && c <= 'F') {
            return c - '7';
        }
        if (c >= 'a' && c <= 'f') {
            return c - 'W';
        }
        throw new RuntimeException("invalid hex char '" + c + "'");
    }

    public static String stringToBcdString(String str) {
        if (str == null) {
            return null;
        }
        if (str.length() == 0) {
            return "";
        }
        if (str.length() % 2 != 0) {
            str = str.concat("F");
        }
        StringBuilder sb = new StringBuilder(str);
        for (int i = 0; i < sb.length(); i += 2) {
            char cCharAt = sb.charAt(i);
            int i2 = i + 1;
            sb.setCharAt(i, sb.charAt(i2));
            sb.setCharAt(i2, cCharAt);
        }
        return sb.toString();
    }

    public static boolean hasWildValueForDialString(String str) {
        if (str != null && !str.isEmpty()) {
            for (int i = 0; i < str.length(); i++) {
                char cCharAt = str.charAt(i);
                if (cCharAt == ',' || cCharAt == 'N' || cCharAt == ';') {
                    return true;
                }
            }
        }
        return false;
    }

    public static String getUuid1(String str) {
        byte[] byteArray;
        if (str != null) {
            byteArray = MacAddress.fromString(str).toByteArray();
        } else {
            byteArray = new byte[6];
            UuidHolder.sSecureRandom.nextBytes(byteArray);
            byteArray[0] = (byte) (byteArray[0] | 1);
            Log.d("ImsStack", "random-node-id=" + bytesToHexString(byteArray));
        }
        long jCurrentTimeMillis = (System.currentTimeMillis() * 10000) + 122192928000000000L;
        long j = (4294967295L & jCurrentTimeMillis) << 32;
        long j2 = ((jCurrentTimeMillis >> 32) & 65535) << 16;
        long j3 = (jCurrentTimeMillis >> 48) & 4095;
        long jNextDouble = (((long) ((short) (UuidHolder.sRandom.nextDouble() * 32767.0d))) & 16383) << 48;
        long length = 0;
        for (int i = 0; i < byteArray.length; i++) {
            length |= (((long) byteArray[i]) & 255) << (((byteArray.length - 1) - i) * 8);
        }
        return new UUID(j | j2 | 4096 | j3, Long.MIN_VALUE | jNextDouble | length).toString();
    }

    public static String getUuid3(String str) {
        Objects.requireNonNull(str, "name must not be null");
        return UUID.nameUUIDFromBytes(str.getBytes()).toString();
    }

    public static String getUuid4() {
        return UUID.randomUUID().toString();
    }
}
