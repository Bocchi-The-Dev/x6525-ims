package com.android.imsstack.core.agents;

import android.content.Intent;

/* JADX INFO: loaded from: classes.dex */
public interface Sim {

    public interface IsimListener {
        void onIsimStateChanged();
    }

    public interface Listener {
        default void onSimCardStateChanged() {
        }

        default void onSimStateChanged() {
        }
    }

    static int getSimStateFromTelephonySimState(int i) {
        switch (i) {
            case 0:
            case 8:
            case 9:
                return 0;
            case 1:
                return 1;
            case 2:
            case 3:
            case 4:
            case 7:
                return 21;
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
            case 6:
                return 6;
            case 10:
                return 10;
            case 11:
                return 11;
            default:
                return -1;
        }
    }

    static int getSimCardStateFromTelephonySimState(int i) {
        int simStateFromTelephonySimState = getSimStateFromTelephonySimState(i);
        if (simStateFromTelephonySimState == 0) {
            return 1;
        }
        if (simStateFromTelephonySimState == 1 || simStateFromTelephonySimState == 11) {
            return simStateFromTelephonySimState;
        }
        return -1;
    }

    static int getExtraSimState(Intent intent) {
        return intent.getIntExtra("android.telephony.extra.SIM_STATE", -1);
    }

    static int getExtraSlotIndex(Intent intent) {
        return getExtraSlotIndex(intent, -1);
    }

    static int getExtraSlotIndex(Intent intent, int i) {
        return intent.getIntExtra("android.telephony.extra.SLOT_INDEX", i);
    }

    static int getExtraSubscriptionIndex(Intent intent) {
        return getExtraSubscriptionIndex(intent, -1);
    }

    static int getExtraSubscriptionIndex(Intent intent, int i) {
        return intent.getIntExtra("android.telephony.extra.SUBSCRIPTION_INDEX", i);
    }

    static String stateToString(int i) {
        if (i != 21) {
            switch (i) {
                case 0:
                    return "UNKNOWN";
                case 1:
                    return "ABSENT";
                case 2:
                    return "PIN_REQUIRED";
                case 3:
                    return "PUK_REQUIRED";
                case 4:
                    return "NETWORK_LOCKED";
                case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                    return "READY";
                case 6:
                    return "NOT_READY";
                case 7:
                    return "PERM_DISABLED";
                case 8:
                    return "CARD_IO_ERROR";
                case 9:
                    return "CARD_RESTRICTED";
                case 10:
                    return "LOADED";
                case 11:
                    return "PRESENT";
                default:
                    return "INVALID";
            }
        }
        return "LOCKED";
    }

    static String isimFileIdToString(int i) {
        if (i != 28425) {
            switch (i) {
                case 28418:
                    return "IMPI";
                case 28419:
                    return "DOMAIN";
                case 28420:
                    return "IMPU";
                default:
                    return "UNKNOWN";
            }
        }
        return "PCSCF";
    }

    static String isimStateToString(int i) {
        if (i == 0) {
            return "NOT_PRESENT";
        }
        if (i == 1) {
            return "NOT_READY";
        }
        if (i == 2) {
            return "LOADED";
        }
        if (i == 3) {
            return "REFRESH_STARTED";
        }
        if (i == 4) {
            return "REFRESH_COMPLETED";
        }
        if (i == 5) {
            return "SIM_REMOVED";
        }
        return "UNKNOWN";
    }
}
