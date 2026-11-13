package com.android.unisoc.telephony;

/* JADX INFO: loaded from: /tmp/imsx/classes2.dex */
public class ModemStatusIndication {
    String assertInfo;
    int status;

    public ModemStatusIndication() {
    }

    public ModemStatusIndication(int status, String assertInfo) {
        this.status = status;
        this.assertInfo = assertInfo;
    }

    public int getStatus() {
        return this.status;
    }

    public String getAssertInfo() {
        return this.assertInfo;
    }

    public String toString() {
        return "ModemStatusIndication (status=" + this.status + ", assertInfo=" + this.assertInfo + ")";
    }
}
