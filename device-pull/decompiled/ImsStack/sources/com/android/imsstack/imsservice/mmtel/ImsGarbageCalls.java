package com.android.imsstack.imsservice.mmtel;

import android.telephony.ims.stub.ImsCallSessionImplBase;
import com.android.imsstack.util.ImsLog;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class ImsGarbageCalls {
    private static ImsGarbageCalls sGarbageCalls = new ImsGarbageCalls();
    private final List mCalls = new ArrayList(4);

    private ImsGarbageCalls() {
    }

    public static ImsGarbageCalls getInstance() {
        return sGarbageCalls;
    }

    public void add(int i, ImsCallSessionImplBase imsCallSessionImplBase) {
        if (imsCallSessionImplBase == null) {
            return;
        }
        String callId = getCallId(imsCallSessionImplBase);
        if (contains(callId)) {
            log("ImsGarbageCalls :: add(constains)=" + callId);
        } else {
            this.mCalls.add(new Call(i, imsCallSessionImplBase));
            log("ImsGarbageCalls :: add=" + callId);
        }
    }

    public boolean contains(ImsCallSessionImplBase imsCallSessionImplBase) {
        if (imsCallSessionImplBase != null) {
            return contains(getCallId(imsCallSessionImplBase));
        }
        return false;
    }

    public int getCount(int i) {
        int i2 = 0;
        for (int i3 = 0; i3 < this.mCalls.size(); i3++) {
            if (i == ((Call) this.mCalls.get(i3)).mSlotId) {
                i2++;
            }
        }
        return i2;
    }

    public void remove(ImsCallSessionImplBase imsCallSessionImplBase) {
        if (imsCallSessionImplBase == null) {
            return;
        }
        String callId = getCallId(imsCallSessionImplBase);
        for (int i = 0; i < this.mCalls.size(); i++) {
            if (callId.equals(getCallId(((Call) this.mCalls.get(i)).mSession))) {
                this.mCalls.remove(i);
                log("ImsGarbageCalls :: remove=".concat(callId));
                return;
            }
        }
    }

    public void removeAll(int i) {
        log("ImsGarbageCalls :: removeAll=" + this.mCalls.size());
        for (int size = this.mCalls.size() + (-1); size >= 0; size--) {
            Call call = (Call) this.mCalls.get(size);
            if (i == call.mSlotId) {
                this.mCalls.remove(size);
                log("ImsGarbageCalls :: slotId=" + i + ", remove=" + getCallId(call.mSession));
            }
        }
    }

    private boolean contains(String str) {
        Iterator it = this.mCalls.iterator();
        while (it.hasNext()) {
            if (str.equals(getCallId(((Call) it.next()).mSession))) {
                return true;
            }
        }
        return false;
    }

    private static String getCallId(ImsCallSessionImplBase imsCallSessionImplBase) {
        if (imsCallSessionImplBase != null) {
            try {
                return imsCallSessionImplBase.getCallId();
            } catch (Throwable th) {
                th.printStackTrace();
            }
        }
        return "";
    }

    private static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    class Call {
        public ImsCallSessionImplBase mSession;
        public int mSlotId;

        public Call(int i, ImsCallSessionImplBase imsCallSessionImplBase) {
            this.mSlotId = i;
            this.mSession = imsCallSessionImplBase;
        }
    }
}
