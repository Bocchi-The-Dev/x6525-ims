package com.android.imsstack.enabler.ssc;

import android.os.Handler;
import com.android.imsstack.core.agents.dcmif.EApnType;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class SscNetConnectionGov implements ISscNetConnectionGov {
    private static final SscNetConnectionGov sSscNetConnectionGov = new SscNetConnectionGov();
    private final HashMap mSscNetConnection = new HashMap();

    public static ISscNetConnectionGov getInstance() {
        return sSscNetConnectionGov;
    }

    @Override // com.android.imsstack.enabler.ssc.ISscNetConnectionGov
    public void init(int i, EApnType eApnType) {
        SscNetConnection sscNetConnection;
        if (eApnType == EApnType.WIFI) {
            sscNetConnection = new SscNetConnectionWifi(i);
        } else {
            sscNetConnection = new SscNetConnection(i);
        }
        sscNetConnection.init(eApnType);
        setSscNetConnection(i, sscNetConnection);
    }

    @Override // com.android.imsstack.enabler.ssc.ISscNetConnectionGov
    public void cleanup(int i) {
        ISscNetConnection iSscNetConnection = (ISscNetConnection) this.mSscNetConnection.get(Integer.valueOf(i));
        if (iSscNetConnection != null) {
            iSscNetConnection.cleanup();
            this.mSscNetConnection.remove(Integer.valueOf(i));
        }
    }

    @Override // com.android.imsstack.enabler.ssc.ISscNetConnectionGov
    public boolean isConnected(int i) {
        ISscNetConnection iSscNetConnection = (ISscNetConnection) this.mSscNetConnection.get(Integer.valueOf(i));
        if (iSscNetConnection != null) {
            return iSscNetConnection.isConnected();
        }
        return false;
    }

    @Override // com.android.imsstack.enabler.ssc.ISscNetConnectionGov
    public boolean connect(int i, long j) {
        ISscNetConnection iSscNetConnection = (ISscNetConnection) this.mSscNetConnection.get(Integer.valueOf(i));
        if (iSscNetConnection == null) {
            return false;
        }
        return iSscNetConnection.connect(j);
    }

    @Override // com.android.imsstack.enabler.ssc.ISscNetConnectionGov
    public int getNetworkType(int i) {
        ISscNetConnection iSscNetConnection = (ISscNetConnection) this.mSscNetConnection.get(Integer.valueOf(i));
        if (iSscNetConnection != null) {
            return iSscNetConnection.getNetworkType();
        }
        return 0;
    }

    @Override // com.android.imsstack.enabler.ssc.ISscNetConnectionGov
    public void setCallbackHandler(int i, Handler handler) {
        ISscNetConnection iSscNetConnection = (ISscNetConnection) this.mSscNetConnection.get(Integer.valueOf(i));
        if (iSscNetConnection != null) {
            iSscNetConnection.setCallbackHandler(handler);
        }
    }

    @Override // com.android.imsstack.enabler.ssc.ISscNetConnectionGov
    public void refreshConnectionTimer(int i) {
        ISscNetConnection iSscNetConnection = (ISscNetConnection) this.mSscNetConnection.get(Integer.valueOf(i));
        if (iSscNetConnection != null) {
            iSscNetConnection.refreshConnectionTimer();
        }
    }

    protected ISscNetConnection getSscNetConnection(int i) {
        return (ISscNetConnection) this.mSscNetConnection.get(Integer.valueOf(i));
    }

    protected void setSscNetConnection(int i, SscNetConnection sscNetConnection) {
        cleanup(i);
        this.mSscNetConnection.put(Integer.valueOf(i), sscNetConnection);
    }
}
