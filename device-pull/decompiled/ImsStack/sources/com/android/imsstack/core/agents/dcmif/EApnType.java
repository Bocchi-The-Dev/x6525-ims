package com.android.imsstack.core.agents.dcmif;

import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public enum EApnType {
    IMS(1, "mobile_ims", 4),
    INTERNET(2, "mobile_internet", 12),
    XCAP(3, "mobile_xcap", 9),
    EMERGENCY(9, "mobile_emergency", 10),
    WIFI(21, "wifi", 12);

    private final int mNetCapability;
    private final String mStrType;
    private final int mType;

    EApnType(int i, String str, int i2) {
        this.mType = i;
        this.mStrType = str;
        this.mNetCapability = i2;
    }

    public static String getApnSettingTypeFromType(int i) {
        if (IMS.getType() == i) {
            return "ims";
        }
        if (INTERNET.getType() == i) {
            return "default";
        }
        if (EMERGENCY.getType() == i) {
            return "emergency";
        }
        if (XCAP.getType() == i) {
            return "xcap";
        }
        ImsLog.w("Not-Exist-Type=" + i);
        return null;
    }

    public int getType() {
        return this.mType;
    }

    public String getString() {
        return this.mStrType;
    }
}
