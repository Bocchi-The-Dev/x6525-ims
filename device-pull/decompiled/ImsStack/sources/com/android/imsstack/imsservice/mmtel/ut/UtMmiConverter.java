package com.android.imsstack.imsservice.mmtel.ut;

import android.text.TextUtils;

/* JADX INFO: loaded from: classes.dex */
public abstract class UtMmiConverter {
    private static final String[] ACTION_CODE = {"#", "*", null, "**", "##", "*#"};
    private static final String[][] SERVICE_CODE = {new String[]{null, "35", "33", "331", "332", "351", "157"}, new String[]{"21", "67", "61", "62", "002", "004"}, new String[]{"43"}, new String[]{"31"}, new String[]{"30"}, new String[]{"77"}, new String[]{"76"}};

    public static String getMmiCode(int i, int i2) {
        return getMmiCode(i, i2, 0);
    }

    public static String getMmiCode(int i, int i2, int i3) {
        return (getActionCode(i2) + getServiceCode(i, i3)).concat("#");
    }

    public static String getMmiCodeSia(int i, int i2, int i3) {
        String str;
        String str2 = getActionCode(i2) + getServiceCode(i, 0);
        if (i3 == 1) {
            str = "*11";
        } else if (i3 != 80) {
            str = "";
        } else {
            str = "*22";
        }
        return str2 + str + "#";
    }

    public static String getMmiCodeSiaSib(int i, int i2, int i3, String str, int i4) {
        return getMmiCodeSiaSibSic(i, i2, i3, str, i4, 0);
    }

    public static String getMmiCodeSiaSibSic(int i, int i2, int i3, String str, int i4, int i5) {
        String strConcat;
        String str2 = getActionCode(i2) + getServiceCode(i, i3);
        if (TextUtils.isEmpty(str)) {
            str = "";
        }
        if (i4 == 1) {
            strConcat = "11";
        } else {
            strConcat = i4 == 80 ? "22" : "";
        }
        String string = i5 > 0 ? Integer.toString(i5) : "";
        if (!TextUtils.isEmpty(str) || !TextUtils.isEmpty(strConcat) || !TextUtils.isEmpty(string)) {
            str = "*" + str;
            if (!TextUtils.isEmpty(strConcat) || !TextUtils.isEmpty(string)) {
                strConcat = "*".concat(strConcat);
                if (!TextUtils.isEmpty(string)) {
                    string = "*" + string;
                }
            }
        }
        return str2 + str + strConcat + string + "#";
    }

    private static String getActionCode(int i) {
        if (i >= 0) {
            String[] strArr = ACTION_CODE;
            if (i >= strArr.length) {
                return "";
            }
            return strArr[i];
        }
        return "";
    }

    private static String getServiceCode(int i, int i2) {
        if (i >= 0 && i <= 6 && i2 >= 0) {
            String[] strArr = SERVICE_CODE[i];
            if (i2 < strArr.length) {
                return strArr[i2];
            }
        }
        return "";
    }
}
