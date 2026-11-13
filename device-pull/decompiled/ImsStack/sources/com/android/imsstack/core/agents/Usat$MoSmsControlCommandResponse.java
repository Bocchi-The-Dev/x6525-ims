package com.android.imsstack.core.agents;

import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class Usat$MoSmsControlCommandResponse extends Usat$CommandResponse {
    private final String mRpDestinationAddress;
    private final String mTpDestinationAddress;

    Usat$MoSmsControlCommandResponse(Usat$Command usat$Command, int i, String str, String str2) {
        super(usat$Command, i);
        this.mRpDestinationAddress = str;
        this.mTpDestinationAddress = str2;
    }

    public String getRpDestinationAddress() {
        return this.mRpDestinationAddress;
    }

    public String getTpDestinationAddress() {
        return this.mTpDestinationAddress;
    }

    @Override // com.android.imsstack.core.agents.Usat$CommandResponse
    public String toString() {
        return "[ Usat.MoSmsControl: " + super.toString() + ", rpDstAddress=" + ImsLog.hiddenString(this.mRpDestinationAddress) + ", tpDstAddress=" + ImsLog.hiddenString(this.mTpDestinationAddress) + " ]";
    }
}
