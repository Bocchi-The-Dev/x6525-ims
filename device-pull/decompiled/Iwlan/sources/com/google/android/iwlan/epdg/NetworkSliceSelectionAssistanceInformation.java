package com.google.android.iwlan.epdg;

import android.telephony.data.NetworkSliceInfo;
import android.util.Log;
import java.util.Arrays;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public abstract class NetworkSliceSelectionAssistanceInformation {
    private static final String TAG = "NetworkSliceSelectionAssistanceInformation";
    static final List VALID_LENGTHS = Arrays.asList(1, 2, 4, 5, 8);

    public static NetworkSliceInfo getSliceInfo(byte[] bArr) {
        if (bArr == null) {
            return null;
        }
        NetworkSliceInfo.Builder builder = new NetworkSliceInfo.Builder();
        int length = bArr.length;
        if (!VALID_LENGTHS.contains(Integer.valueOf(length))) {
            Log.d(TAG, "Invalid S-NSSAI length : " + bArr.length);
            return null;
        }
        if (length == 1) {
            builder.setSliceServiceType(getSST(bArr, 0));
        } else if (length == 2) {
            builder.setSliceServiceType(getSST(bArr, 0));
            builder.setMappedHplmnSliceServiceType(getSST(bArr, 1));
        } else if (length == 4) {
            builder.setSliceServiceType(getSST(bArr, 0));
            builder.setSliceDifferentiator(getSD(bArr, 1));
        } else if (length == 5) {
            builder.setSliceServiceType(getSST(bArr, 0));
            builder.setSliceDifferentiator(getSD(bArr, 1));
            builder.setMappedHplmnSliceServiceType(getSST(bArr, 4));
        } else if (length == 8) {
            builder.setSliceServiceType(getSST(bArr, 0));
            builder.setSliceDifferentiator(getSD(bArr, 1));
            builder.setMappedHplmnSliceServiceType(getSST(bArr, 4));
            builder.setMappedHplmnSliceDifferentiator(getSD(bArr, 5));
        }
        return builder.build();
    }

    private static int getSST(byte[] bArr, int i) {
        if (i < 0 || bArr.length < i + 1) {
            return 0;
        }
        return Byte.toUnsignedInt(bArr[i]);
    }

    private static int getSD(byte[] bArr, int i) {
        if (i < 0 || bArr.length < i + 3) {
            return 0;
        }
        return (bArr[i + 2] & 255) | ((bArr[i] & 255) << 16) | ((bArr[i + 1] & 255) << 8);
    }
}
