package com.android.imsstack.core.agents;

/* JADX INFO: loaded from: classes.dex */
public class Usat$CommandResponse {
    private final Usat$Command mCommand;
    private final int mResult;

    Usat$CommandResponse(Usat$Command usat$Command, int i) {
        this.mCommand = usat$Command;
        this.mResult = i;
    }

    public Usat$Command getCommand() {
        return this.mCommand;
    }

    public int getResult() {
        return this.mResult;
    }

    public String toString() {
        return "[ Usat.Response: result=" + this.mResult + " ]";
    }
}
