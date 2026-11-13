package com.android.telephony.qns;

import android.os.Handler;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
class QnsRegistrantList {
    protected final ArrayList mRegistrants = new ArrayList();

    QnsRegistrantList() {
    }

    synchronized void addUnique(Handler handler, int i, Object obj) {
        remove(handler);
        add(new QnsRegistrant(handler, i, obj));
    }

    synchronized void add(QnsRegistrant qnsRegistrant) {
        removeCleared();
        this.mRegistrants.add(qnsRegistrant);
    }

    synchronized void removeCleared() {
        for (int size = this.mRegistrants.size() - 1; size >= 0; size--) {
            if (((QnsRegistrant) this.mRegistrants.get(size)).mRefH == null) {
                this.mRegistrants.remove(size);
            }
        }
    }

    synchronized void removeAll() {
        this.mRegistrants.clear();
    }

    synchronized int size() {
        return this.mRegistrants.size();
    }

    private synchronized void internalNotifyRegistrants(Object obj, Throwable th) {
        ArrayList arrayList = this.mRegistrants;
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            Object obj2 = arrayList.get(i);
            i++;
            ((QnsRegistrant) obj2).internalNotifyRegistrant(obj, th);
        }
    }

    void notifyRegistrants() {
        internalNotifyRegistrants(null, null);
    }

    void notifyResult(Object obj) {
        internalNotifyRegistrants(obj, null);
    }

    void notifyRegistrants(QnsAsyncResult qnsAsyncResult) {
        internalNotifyRegistrants(qnsAsyncResult.mResult, qnsAsyncResult.mException);
    }

    synchronized void remove(Handler handler) {
        try {
            ArrayList arrayList = this.mRegistrants;
            int size = arrayList.size();
            int i = 0;
            while (i < size) {
                Object obj = arrayList.get(i);
                i++;
                QnsRegistrant qnsRegistrant = (QnsRegistrant) obj;
                Handler handler2 = qnsRegistrant.getHandler();
                if (handler2 == null || handler2 == handler) {
                    qnsRegistrant.clear();
                }
            }
            removeCleared();
        } catch (Throwable th) {
            throw th;
        }
    }
}
