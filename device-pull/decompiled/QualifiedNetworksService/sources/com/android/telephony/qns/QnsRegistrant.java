package com.android.telephony.qns;

import android.os.Handler;
import android.os.Message;
import java.lang.ref.WeakReference;

/* JADX INFO: loaded from: classes.dex */
class QnsRegistrant {
    protected WeakReference mRefH;
    protected Object mUserObj;
    protected int mWhat;

    QnsRegistrant(Handler handler, int i, Object obj) {
        this.mRefH = new WeakReference(handler);
        this.mWhat = i;
        this.mUserObj = obj;
    }

    void clear() {
        this.mRefH = null;
        this.mUserObj = null;
    }

    void notifyResult(Object obj) {
        internalNotifyRegistrant(obj, null);
    }

    void notifyRegistrant(QnsAsyncResult qnsAsyncResult) {
        internalNotifyRegistrant(qnsAsyncResult.mResult, qnsAsyncResult.mException);
    }

    protected void internalNotifyRegistrant(Object obj, Throwable th) {
        Handler handler = getHandler();
        if (handler == null) {
            clear();
            return;
        }
        Message messageObtain = Message.obtain();
        messageObtain.what = this.mWhat;
        messageObtain.obj = new QnsAsyncResult(this.mUserObj, obj, th);
        handler.sendMessage(messageObtain);
    }

    Handler getHandler() {
        WeakReference weakReference = this.mRefH;
        if (weakReference == null) {
            return null;
        }
        return (Handler) weakReference.get();
    }
}
