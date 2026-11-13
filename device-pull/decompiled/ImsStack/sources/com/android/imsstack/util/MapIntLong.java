package com.android.imsstack.util;

import android.util.SparseArray;

/* JADX INFO: loaded from: classes.dex */
public final class MapIntLong {
    private final SparseArray mIntLong = new SparseArray();
    private int mNextKey = 1;

    public void add(int i, long j) {
        synchronized (this.mIntLong) {
            this.mIntLong.put(i, Long.valueOf(j));
        }
    }

    public int getNewKey() {
        int i;
        synchronized (this.mIntLong) {
            do {
                try {
                    i = this.mNextKey;
                    int i2 = i + 1;
                    this.mNextKey = i2;
                    if (i2 == Integer.MAX_VALUE) {
                        this.mNextKey = 1;
                    }
                } catch (Throwable th) {
                    throw th;
                }
            } while (this.mIntLong.contains(i));
        }
        return i;
    }

    public int getKey(long j) {
        synchronized (this.mIntLong) {
            for (int i = 0; i < this.mIntLong.size(); i++) {
                try {
                    if (j == ((Long) this.mIntLong.valueAt(i)).longValue()) {
                        return this.mIntLong.keyAt(i);
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
            ImsLog.d("getKey :: no value; v=" + j);
            return -1;
        }
    }

    public void remove(int i) {
        synchronized (this.mIntLong) {
            this.mIntLong.remove(i);
        }
    }
}
