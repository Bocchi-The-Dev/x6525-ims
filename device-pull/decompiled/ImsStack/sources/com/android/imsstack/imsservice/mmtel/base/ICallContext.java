package com.android.imsstack.imsservice.mmtel.base;

import com.android.imsstack.enabler.IBaseContext;

/* JADX INFO: loaded from: classes.dex */
public interface ICallContext extends IBaseContext {
    ImsApp getApp();

    ICallLocationPolicy getCallLocationPolicy();

    int getMediaCapabilities(int i, int i2);

    Object getMtcCall(long j);

    ISrvccStateTracker getSrvccStateTracker();

    TtyModeTracker getTtyModeTracker();
}
