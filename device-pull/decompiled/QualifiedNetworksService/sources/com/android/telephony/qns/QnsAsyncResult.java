package com.android.telephony.qns;

/* JADX INFO: loaded from: classes.dex */
class QnsAsyncResult {
    Throwable mException;
    Object mResult;
    Object mUserObj;

    QnsAsyncResult(Object obj, Object obj2, Throwable th) {
        this.mUserObj = obj;
        this.mResult = obj2;
        this.mException = th;
    }
}
