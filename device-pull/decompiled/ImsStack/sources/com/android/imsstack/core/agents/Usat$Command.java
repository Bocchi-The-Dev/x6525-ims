package com.android.imsstack.core.agents;

import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public abstract class Usat$Command {
    private boolean mAborted;
    private final int mCid;
    private final Usat$Listener mListener;
    private final int mServiceType;

    Usat$Command(int i, int i2, Usat$Listener usat$Listener) {
        this.mCid = i;
        this.mServiceType = i2;
        this.mListener = usat$Listener;
    }

    void markAsAborted() {
        this.mAborted = true;
    }

    int getCid() {
        return this.mCid;
    }

    Usat$Listener getListener() {
        return this.mListener;
    }

    boolean isAborted() {
        return this.mAborted;
    }

    public int getServiceType() {
        return this.mServiceType;
    }

    public int hashCode() {
        return Objects.hash(Integer.valueOf(this.mCid), Integer.valueOf(this.mServiceType));
    }

    public boolean equals(Object obj) {
        if (!(obj instanceof Usat$Command)) {
            return false;
        }
        if (this == obj) {
            return true;
        }
        Usat$Command usat$Command = (Usat$Command) obj;
        return this.mCid == usat$Command.mCid && this.mServiceType == usat$Command.mServiceType;
    }

    public String toString() {
        return "[ Usat.Command: cid=" + this.mCid + ", serviceType=" + this.mServiceType + ", aborted=" + this.mAborted + " ]";
    }
}
