package com.android.imsstack.imsservice.mmtel.sms;

/* JADX INFO: loaded from: classes.dex */
public abstract class SmsUtils {
    public static final String[] FORMAT_STRING = {"inavlid", "3gpp", "3gpp2"};

    public static String getFormatString(int i) {
        if (i == 1) {
            return "3gpp";
        }
        if (i == 2) {
            return "3gpp2";
        }
        return "invalid";
    }
}
