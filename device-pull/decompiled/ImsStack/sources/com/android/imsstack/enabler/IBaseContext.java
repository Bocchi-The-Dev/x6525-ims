package com.android.imsstack.enabler;

import android.os.Handler;
import android.os.Looper;
import com.android.imsstack.core.agents.LocationInterface;
import com.android.imsstack.core.agents.NativeStateInterface;
import com.android.imsstack.core.agents.UsatInterface;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.enabler.mtc.IServiceStateTracker;
import com.android.imsstack.internal.ImsStackRegistry;

/* JADX INFO: loaded from: classes.dex */
public interface IBaseContext extends IContext {
    void addImsServiceListener(ImsStackRegistry.ImsServiceListener imsServiceListener);

    Handler getCallHandler();

    Looper getCallLooper();

    IDcNetWatcher getDcNetWatcher();

    LocationInterface getLocationInterface();

    NativeStateInterface getNativeStateInterface();

    IServiceStateTracker getServiceStateTracker();

    UsatInterface getUsatInterface();

    boolean isImsServiceStarted();

    void removeImsServiceListener(ImsStackRegistry.ImsServiceListener imsServiceListener);
}
