package com.android.imsstack.imsservice.mmtel.util;

/* JADX INFO: loaded from: classes.dex */
public final class VideoDimension {
    private final int mHeight;
    private final int mWidth;

    public VideoDimension(int i, int i2) {
        this.mWidth = i;
        this.mHeight = i2;
    }

    public int getWidth() {
        return this.mWidth;
    }

    public int getHeight() {
        return this.mHeight;
    }

    public String toString() {
        return "[ VideoDimension: width=" + this.mWidth + ", height=" + this.mHeight + " ]";
    }
}
