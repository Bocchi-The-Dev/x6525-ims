package com.android.unisoc.telephony;

/* JADX INFO: loaded from: /tmp/imsx/classes2.dex */
public class Sib24StatusIndication {
    int status;
    int type;

    public Sib24StatusIndication() {
    }

    public Sib24StatusIndication(int type, int status) {
        this.type = type;
        this.status = status;
    }

    public int getType() {
        return this.type;
    }

    public int getStatus() {
        return this.status;
    }

    public String toString() {
        return "Sib24StatusIndication (type =" + this.type + ", status=" + this.status + ")";
    }
}
