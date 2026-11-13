package com.android.imsstack.util;

import android.os.PowerManager;
import android.text.TextUtils;
import android.util.ArraySet;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class ImsWakeLock {
    private final Set mHolders = new ArraySet();
    private final PowerManager mPowerManager;
    private final String mTag;
    private PowerManager.WakeLock mWakeLock;

    public ImsWakeLock(PowerManager powerManager, String str) {
        this.mPowerManager = powerManager;
        this.mTag = TextUtils.isEmpty(str) ? ImsWakeLock.class.getSimpleName() : str;
    }

    public synchronized void clear() {
        ImsLog.i(this.mTag + " - clear :: refCount=" + this.mHolders.size());
        this.mHolders.clear();
        release(null);
    }

    public synchronized void acquire(Object obj) {
        try {
            this.mHolders.add(obj);
            if (this.mWakeLock == null) {
                this.mWakeLock = this.mPowerManager.newWakeLock(1, this.mTag);
            }
            if (!isHeld()) {
                this.mWakeLock.acquire();
            }
            if (ImsLog.isDebuggable()) {
                ImsLog.d(this.mTag + " - acquire :: refCount=" + this.mHolders.size());
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    public synchronized void release(Object obj) {
        try {
            this.mHolders.remove(obj);
            if (this.mHolders.isEmpty() && isHeld()) {
                this.mWakeLock.release();
            }
            if (ImsLog.isDebuggable()) {
                ImsLog.d(this.mTag + " - release :: refCount=" + this.mHolders.size());
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    protected boolean isHeld() {
        PowerManager.WakeLock wakeLock = this.mWakeLock;
        return wakeLock != null && wakeLock.isHeld();
    }
}
