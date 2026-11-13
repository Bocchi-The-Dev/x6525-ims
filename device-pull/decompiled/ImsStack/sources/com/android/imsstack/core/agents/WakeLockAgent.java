package com.android.imsstack.core.agents;

import android.content.Context;
import android.os.PowerManager;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class WakeLockAgent implements WakeLockInterface {
    private PowerManager.WakeLock mWakeLock;

    @Override // com.android.imsstack.core.agents.IAgent
    public void cleanup() {
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void init(Context context) {
    }

    @Override // com.android.imsstack.core.agents.WakeLockInterface
    public void acquire(int i) {
        acquire(i, "acquire");
    }

    @Override // com.android.imsstack.core.agents.WakeLockInterface
    public void acquireForNative(final int i) {
        AppContext.runTask(new Runnable() { // from class: com.android.imsstack.core.agents.WakeLockAgent$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$acquireForNative$0(i);
            }
        }, 0L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$acquireForNative$0(int i) {
        acquire(i, "acquireForNative");
    }

    protected synchronized PowerManager.WakeLock getWakeLock() {
        try {
            if (this.mWakeLock == null) {
                PowerManager.WakeLock wakeLockNewWakeLock = ((PowerManager) AppContext.getInstance().getSystemService(PowerManager.class)).newWakeLock(1, "ImsStack");
                this.mWakeLock = wakeLockNewWakeLock;
                wakeLockNewWakeLock.setReferenceCounted(true);
            }
        } catch (Throwable th) {
            throw th;
        }
        return this.mWakeLock;
    }

    private void acquire(int i, String str) {
        if (i == 0) {
            i = 5000;
        }
        PowerManager.WakeLock wakeLock = getWakeLock();
        ImsLog.i(this, "WakeLock#" + str + ": " + i);
        wakeLock.acquire((long) i);
    }
}
