package com.android.imsstack.util;

/* JADX INFO: loaded from: classes.dex */
public final class ImsArgs {
    private static ImsArgs sPool;
    private static Object sPoolLock = new Object();
    private static int sPoolSize;
    public Object mArg1;
    public Object mArg2;
    public Object mArg3;
    private boolean mInPool;
    public int mIntArg1;
    public int mIntArg2;
    public int mIntArg3;
    public long mLongArg;
    private ImsArgs mNext;

    private ImsArgs() {
    }

    public static ImsArgs obtain() {
        synchronized (sPoolLock) {
            try {
                int i = sPoolSize;
                if (i > 0) {
                    ImsArgs imsArgs = sPool;
                    sPool = imsArgs.mNext;
                    imsArgs.mNext = null;
                    imsArgs.mInPool = false;
                    sPoolSize = i - 1;
                    return imsArgs;
                }
                return new ImsArgs();
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public static ImsArgs obtain(Object obj, Object obj2, Object obj3) {
        ImsArgs imsArgsObtain = obtain();
        imsArgsObtain.mArg1 = obj;
        imsArgsObtain.mArg2 = obj2;
        imsArgsObtain.mArg3 = obj3;
        return imsArgsObtain;
    }

    public void recycle() {
        if (this.mInPool) {
            return;
        }
        synchronized (sPoolLock) {
            try {
                clear();
                int i = sPoolSize;
                if (i < 5) {
                    this.mNext = sPool;
                    this.mInPool = true;
                    sPool = this;
                    sPoolSize = i + 1;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public void clear() {
        this.mArg1 = null;
        this.mArg2 = null;
        this.mArg3 = null;
        this.mIntArg1 = 0;
        this.mIntArg2 = 0;
        this.mIntArg3 = 0;
        this.mLongArg = 0L;
    }
}
