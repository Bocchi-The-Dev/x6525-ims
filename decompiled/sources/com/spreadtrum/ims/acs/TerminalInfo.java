package com.spreadtrum.ims.acs;

import android.os.Build;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class TerminalInfo {
    private static final String CLIENT_VERSION_PREFIX = "RCSAndr-";
    private static final char FORWARD_SLASH = '/';
    private static final char HYPHEN = '-';
    private static final String UNKNOWN = "unknown";
    private static final String productName = "RCS-client";
    private static String sBuildInfo;
    private static String sClientInfo;
    private static String sClientVersion;
    private static String sProductVersion;

    public static String getProductName() {
        return productName;
    }

    public static String getClientVendor() {
        return Build.MANUFACTURER != null ? Build.MANUFACTURER : UNKNOWN;
    }

    public static String getTerminalVendor() {
        return Build.MANUFACTURER != null ? Build.MANUFACTURER : UNKNOWN;
    }

    public static String getTerminalModel() {
        return Build.DEVICE != null ? Build.DEVICE : UNKNOWN;
    }

    public static String getTerminalSoftwareVersion() {
        return Build.DISPLAY != null ? Build.DISPLAY : UNKNOWN;
    }

    public static String getBuildInfo() {
        if (sBuildInfo == null) {
            String buildVersion = getTerminalModel() + HYPHEN + getTerminalSoftwareVersion();
            sBuildInfo = getTerminalVendor() + FORWARD_SLASH + buildVersion;
        }
        String buildVersion2 = sBuildInfo;
        return buildVersion2;
    }
}
