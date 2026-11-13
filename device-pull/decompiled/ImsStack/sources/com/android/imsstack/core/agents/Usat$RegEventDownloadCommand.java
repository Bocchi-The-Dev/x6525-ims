package com.android.imsstack.core.agents;

import com.android.imsstack.util.ImsLog;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class Usat$RegEventDownloadCommand extends Usat$Command {
    private final Set mImpus;
    private final int mStatusCode;

    Usat$RegEventDownloadCommand(int i, Usat$Listener usat$Listener, int i2, Set set) {
        super(i, 200, usat$Listener);
        this.mStatusCode = i2;
        this.mImpus = set;
    }

    public int getStatusCode() {
        return this.mStatusCode;
    }

    public Set getImpus() {
        return this.mImpus;
    }

    @Override // com.android.imsstack.core.agents.Usat$Command
    public String toString() {
        return "[ Usat.RegEventDownloadCommand: " + super.toString() + ", StatusCode=" + this.mStatusCode + ", Impus=" + ImsLog.hiddenString(this.mImpus.toString()) + " ]";
    }
}
