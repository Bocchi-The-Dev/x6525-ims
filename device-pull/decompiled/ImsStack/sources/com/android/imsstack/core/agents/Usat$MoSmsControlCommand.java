package com.android.imsstack.core.agents;

import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class Usat$MoSmsControlCommand extends Usat$Command {
    private final int mNetworkType;
    private final String mRpDestinationAddress;
    private final String mTpDestinationAddress;

    Usat$MoSmsControlCommand(int i, Usat$Listener usat$Listener, String str, String str2, int i2) {
        super(i, 30, usat$Listener);
        this.mRpDestinationAddress = str;
        this.mTpDestinationAddress = str2;
        this.mNetworkType = i2;
    }

    public String getRpDestinationAddress() {
        return this.mRpDestinationAddress;
    }

    public String getTpDestinationAddress() {
        return this.mTpDestinationAddress;
    }

    public int getNetworkType() {
        return this.mNetworkType;
    }

    @Override // com.android.imsstack.core.agents.Usat$Command
    public String toString() {
        return "[ Usat.MoSmsControl: " + super.toString() + ", rpDstAddress=" + ImsLog.hiddenString(this.mRpDestinationAddress) + ", tpDstAddress=" + ImsLog.hiddenString(this.mTpDestinationAddress) + ", networkType=" + this.mNetworkType + " ]";
    }
}
