package com.android.imsstack.imsservice.mmtel.base;

import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public abstract class ImsApp {
    private final int mPhoneId;

    public abstract boolean isConnected(int i, int i2);

    public ImsApp(int i) {
        this.mPhoneId = i;
    }

    public final int getPhoneId() {
        return this.mPhoneId;
    }

    protected static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }
}
