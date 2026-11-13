package com.android.imsstack.core.agents;

import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class Usat$CallControlCommandResponse extends Usat$CommandResponse {
    private final int mCcType;
    private final String mDialedString;
    private final int mMediaType;

    Usat$CallControlCommandResponse(Usat$Command usat$Command, int i, int i2, String str, int i3) {
        super(usat$Command, i);
        this.mCcType = i2;
        this.mDialedString = str;
        this.mMediaType = i3;
    }

    public int getCcType() {
        return this.mCcType;
    }

    public String getDialedString() {
        return this.mDialedString;
    }

    public int getMediaType() {
        return this.mMediaType;
    }

    @Override // com.android.imsstack.core.agents.Usat$CommandResponse
    public String toString() {
        return "[ Usat.CallControl: " + super.toString() + ", ccType=" + this.mCcType + ", dialedString=" + ImsLog.hiddenString(this.mDialedString) + ", mediaType=" + this.mMediaType + " ]";
    }
}
