package com.android.imsstack.enabler.ssc;

import android.os.Looper;
import com.android.imsstack.util.ImsLog;
import java.util.HashMap;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class SscServiceStateAgent {
    private static final SscServiceStateAgent sSscServiceStateAgent = new SscServiceStateAgent();
    private final HashMap mSscServiceState = new HashMap();

    protected static SscServiceStateAgent getInstance() {
        return sSscServiceStateAgent;
    }

    protected void init(int i, Looper looper) {
        setSscServiceState(i, new SscServiceState(i, looper));
    }

    protected void deInit(int i) {
        SscServiceState sscServiceState = getSscServiceState(i);
        if (sscServiceState != null) {
            sscServiceState.deInit();
            removeSscServiceState(i);
        }
    }

    protected SscServiceState getSscServiceState(int i) {
        if (this.mSscServiceState.containsKey(Integer.valueOf(i))) {
            return (SscServiceState) this.mSscServiceState.get(Integer.valueOf(i));
        }
        return null;
    }

    public void setSscServiceState(int i, SscServiceState sscServiceState) {
        deInit(i);
        sscServiceState.init();
        this.mSscServiceState.put(Integer.valueOf(i), sscServiceState);
    }

    void removeSscServiceState(int i) {
        this.mSscServiceState.remove(Integer.valueOf(i));
    }

    protected boolean isUtAvailable(int i) {
        SscServiceState sscServiceState = getSscServiceState(i);
        if (sscServiceState == null) {
            ImsLog.e(i, "serviceState is null");
            return false;
        }
        return sscServiceState.isUtAvailable();
    }

    protected void changeCapabilities(int i, List list, List list2) {
        SscServiceState sscServiceState = getSscServiceState(i);
        if (sscServiceState == null) {
            ImsLog.e(i, "serviceState is null");
        } else {
            sscServiceState.changeCapabilities(list, list2);
        }
    }

    protected void setErrorResponseCode(int i, int i2) {
        SscServiceState sscServiceState = getSscServiceState(i);
        if (sscServiceState == null) {
            ImsLog.e(i, "serviceState is null");
        } else {
            sscServiceState.setErrorResponseCode(i2);
        }
    }

    protected void setPdnConnectionFailed(int i, int i2) {
        SscServiceState sscServiceState = getSscServiceState(i);
        if (sscServiceState == null) {
            ImsLog.e(i, "serviceState is null");
        } else {
            sscServiceState.setPdnConnectionFailed(i2);
        }
    }

    protected void setDnsQueryFailed(int i, boolean z) {
        SscServiceState sscServiceState = getSscServiceState(i);
        if (sscServiceState == null) {
            ImsLog.e(i, "serviceState is null");
        } else {
            sscServiceState.setDnsQueryFailed(z);
        }
    }

    protected void setGbaRequestFailed(int i, boolean z) {
        SscServiceState sscServiceState = getSscServiceState(i);
        if (sscServiceState == null) {
            ImsLog.e(i, "serviceState is null");
        } else {
            sscServiceState.setGbaRequestFailed(z);
        }
    }

    protected void setPdnConnectionTimeout(int i, boolean z) {
        SscServiceState sscServiceState = getSscServiceState(i);
        if (sscServiceState == null) {
            ImsLog.e(i, "serviceState is null");
        } else {
            sscServiceState.setPdnConnectionTimeout(z);
        }
    }

    protected void setSocketConnectionExpired(int i, boolean z) {
        SscServiceState sscServiceState = getSscServiceState(i);
        if (sscServiceState == null) {
            ImsLog.e(i, "serviceState is null");
        } else {
            sscServiceState.setSocketConnectionExpired(z);
        }
    }
}
