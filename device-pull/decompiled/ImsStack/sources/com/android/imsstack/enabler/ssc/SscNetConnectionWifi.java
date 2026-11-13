package com.android.imsstack.enabler.ssc;

import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.WifiInterface;
import com.android.imsstack.core.agents.dcmif.EApnType;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class SscNetConnectionWifi extends SscNetConnection {
    protected SscNetConnectionWifi(int i) {
        super(i);
        ImsLog.d("");
    }

    @Override // com.android.imsstack.enabler.ssc.SscNetConnection
    public void init(EApnType eApnType) {
        this.mApnType = eApnType;
    }

    @Override // com.android.imsstack.enabler.ssc.SscNetConnection, com.android.imsstack.enabler.ssc.ISscNetConnection
    public void cleanup() {
        ImsLog.d(this.mSlotId, "cleanup");
    }

    @Override // com.android.imsstack.enabler.ssc.SscNetConnection, com.android.imsstack.enabler.ssc.ISscNetConnection
    public boolean isConnected() {
        ImsLog.d("");
        WifiInterface wifiInterface = (WifiInterface) AgentFactory.getInstance().getAgent(WifiInterface.class);
        boolean z = wifiInterface != null && wifiInterface.isWifiConnected();
        ImsLog.d("wifi connected: " + z);
        return z;
    }

    @Override // com.android.imsstack.enabler.ssc.SscNetConnection, com.android.imsstack.enabler.ssc.ISscNetConnection
    public boolean connect(long j) {
        if (!isConnected()) {
            return false;
        }
        ImsLog.e(this.mSlotId, "Wifi is already connected");
        return true;
    }

    @Override // com.android.imsstack.enabler.ssc.SscNetConnection
    public void disconnect() {
        ImsLog.d("");
    }
}
