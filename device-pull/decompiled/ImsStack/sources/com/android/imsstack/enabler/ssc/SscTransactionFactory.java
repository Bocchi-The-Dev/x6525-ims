package com.android.imsstack.enabler.ssc;

import android.os.Handler;

/* JADX INFO: loaded from: classes.dex */
public class SscTransactionFactory {
    public SscTransaction getSscTransaction(int i, Handler handler) {
        return new SscTransaction(i, handler);
    }
}
