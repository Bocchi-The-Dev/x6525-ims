package com.android.imsstack.imsservice.mmtel;

import android.telephony.ims.ImsSuppServiceNotification;

/* JADX INFO: loaded from: classes.dex */
public abstract class ImsSuppServiceUtils {
    public static ImsSuppServiceNotification createNotification(int i, int i2) {
        return createNotification(i, i2, -1);
    }

    public static ImsSuppServiceNotification createNotification(int i, int i2, int i3) {
        return new ImsSuppServiceNotification(i, i2, i3, -1, (String) null, (String[]) null);
    }

    public static ImsSuppServiceNotification createNotification(int i, int i2, String str, String[] strArr) {
        return new ImsSuppServiceNotification(i, i2, -1, -1, str, strArr);
    }

    public abstract class MO {
        public static ImsSuppServiceNotification getCallForwarded() {
            return ImsSuppServiceUtils.createNotification(0, 2);
        }

        public static ImsSuppServiceNotification getCallIsWaiting() {
            return ImsSuppServiceUtils.createNotification(0, 3);
        }

        public static ImsSuppServiceNotification getOutgoingCallsBarred() {
            return ImsSuppServiceUtils.createNotification(0, 5);
        }
    }

    public abstract class MT {
        public static ImsSuppServiceNotification getForwardedCall(int i, String str, String[] strArr) {
            return ImsSuppServiceUtils.createNotification(1, 0, str, strArr);
        }

        public static ImsSuppServiceNotification getCallOnHold() {
            return ImsSuppServiceUtils.createNotification(1, 2);
        }

        public static ImsSuppServiceNotification getCallRetrieved() {
            return ImsSuppServiceUtils.createNotification(1, 3);
        }

        public static ImsSuppServiceNotification getMultipartyCall() {
            return ImsSuppServiceUtils.createNotification(1, 4);
        }
    }
}
