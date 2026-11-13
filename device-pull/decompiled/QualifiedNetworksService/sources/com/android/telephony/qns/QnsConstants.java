package com.android.telephony.qns;

/* JADX INFO: loaded from: classes.dex */
abstract class QnsConstants {
    static int networkTypeToAccessNetworkType(int i) {
        switch (i) {
            case 1:
            case 2:
            case 16:
                return 1;
            case 3:
            case 8:
            case 9:
            case 10:
            case 15:
            case 17:
                return 2;
            case 4:
            case 5:
            case 6:
            case 7:
            case 12:
            case 14:
                return 4;
            case 11:
            default:
                return 0;
            case 13:
            case 19:
                return 3;
            case 18:
                return 5;
            case 20:
                return 6;
        }
    }

    static String callTypeToString(int i) {
        if (i == 0) {
            return "IDLE";
        }
        if (i == 1) {
            return "VOICE";
        }
        if (i == 2) {
            return "VIDEO";
        }
        if (i == 3) {
            return "SOS";
        }
        return "";
    }

    static String coverageToString(int i) {
        if (i == 0) {
            return "HOME";
        }
        if (i == 1) {
            return "ROAM";
        }
        return "";
    }

    static String preferenceToString(int i) {
        if (i == 0) {
            return "WIFI_ONLY";
        }
        if (i == 1) {
            return "CELL_PREF";
        }
        if (i == 2) {
            return "WIFI_PREF";
        }
        return "";
    }

    static String directionToString(int i) {
        if (i == 1) {
            return "ROVE_IN";
        }
        return "ROVE_OUT";
    }

    static String guardingToString(int i) {
        if (i == 0) {
            return "GUARDING_NONE";
        }
        if (i == 1) {
            return "GUARDING_CELL";
        }
        if (i == 2) {
            return "GUARDING_WIFI";
        }
        return "";
    }

    static String callStateToString(int i) {
        if (i == 0) {
            return "CALL_STATE_IDLE";
        }
        if (i == 1) {
            return "CALL_STATE_RINGING";
        }
        if (i == 2) {
            return "CALL_STATE_OFFHOOK";
        }
        return "CALL_STATE_UNKNOWN_" + i;
    }

    static String imsRegistrationEventToString(int i) {
        if (i == 0) {
            return "IMS_REGISTRATION_CHANGED_UNREGISTERED";
        }
        if (i == 1) {
            return "IMS_REGISTRATION_CHANGED_ACCESS_NETWORK_CHANGE_FAILED";
        }
        if (i == 2) {
            return "IMS_REGISTRATION_CHANGED_REGISTERED";
        }
        return "";
    }

    static String accessNetworkTypeToString(int i) {
        switch (i) {
            case 0:
                return "UNKNOWN";
            case 1:
                return "GERAN";
            case 2:
                return "UTRAN";
            case 3:
                return "EUTRAN";
            case 4:
                return "CDMA2000";
            case 5:
                return "IWLAN";
            case 6:
                return "NGRAN";
            default:
                return Integer.toString(i);
        }
    }

    static int accessNetworkTypeFromString(String str) {
        String upperCase = str.toUpperCase();
        upperCase.hashCode();
        switch (upperCase) {
            case "CDMA2000":
                return 4;
            case "GERAN":
                return 1;
            case "IWLAN":
                return 5;
            case "NGRAN":
                return 6;
            case "UTRAN":
                return 2;
            case "EUTRAN":
                return 3;
            default:
                return 0;
        }
    }

    static String transportTypeToString(int i) {
        if (i == -1) {
            return "INVALID";
        }
        if (i == 1) {
            return "WWAN";
        }
        if (i == 2) {
            return "WLAN";
        }
        return Integer.toString(i);
    }

    static String dataStateToString(int i) {
        switch (i) {
            case -1:
                return "UNKNOWN";
            case 0:
                return "DISCONNECTED";
            case 1:
                return "CONNECTING";
            case 2:
                return "CONNECTED";
            case 3:
                return "SUSPENDED";
            case 4:
                return "DISCONNECTING";
            case 5:
                return "HANDOVERINPROGRESS";
            default:
                return "UNKNOWN(" + i + ")";
        }
    }

    static String qnsSipDialogSessionPolicyToString(int i) {
        if (i == 0) {
            return "POLICY_NONE";
        }
        if (i == 1) {
            return "POLICY_VOICE";
        }
        if (i == 2) {
            return "POLICY_VIDEO";
        }
        return "NONE";
    }
}
