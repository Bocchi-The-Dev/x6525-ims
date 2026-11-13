package com.android.imsstack.enabler.mtc;

import android.view.Surface;

/* JADX INFO: loaded from: classes.dex */
public interface IMtcMediaVideoCallProvider {
    Surface getDisplaySurface();

    Surface getPreviewSurface();

    void onNotifyVideoDataUsage(long j);

    void peerDimensionChanged(int i, int i2);
}
