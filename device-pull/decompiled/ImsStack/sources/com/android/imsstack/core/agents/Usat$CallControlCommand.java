package com.android.imsstack.core.agents;

import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class Usat$CallControlCommand extends Usat$Command {
    private final int mCcType;
    private final String mDialedString;
    private final int mMediaType;
    private final int mNetworkType;

    Usat$CallControlCommand(int i, Usat$Listener usat$Listener, int i2, String str, int i3, int i4) {
        super(i, 29, usat$Listener);
        this.mCcType = i2;
        this.mDialedString = str;
        this.mNetworkType = i3;
        this.mMediaType = i4;
    }

    public int getCcType() {
        return this.mCcType;
    }

    public String getDialedString() {
        return this.mDialedString;
    }

    public int getNetworkType() {
        return this.mNetworkType;
    }

    public int getMediaType() {
        return this.mMediaType;
    }

    @Override // com.android.imsstack.core.agents.Usat$Command
    public String toString() {
        return "[ Usat.CallControl: " + super.toString() + ", ccType=" + this.mCcType + ", dialedString=" + ImsLog.hiddenString(this.mDialedString) + ", networkType=" + this.mNetworkType + ", mediaType=" + this.mMediaType + " ]";
    }
}
