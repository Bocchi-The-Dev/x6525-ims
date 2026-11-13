package com.android.imsstack.enabler.uce.impl;

import android.net.Uri;
import android.telephony.ims.ImsException;
import android.telephony.ims.stub.CapabilityExchangeEventListener;
import com.android.imsstack.enabler.uce.interf.RemoteOptionsCallback;
import com.android.imsstack.enabler.uce.interf.UceEventListener;
import com.android.imsstack.util.Log;
import java.util.Set;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class RcsCapEventListenerCallback implements UceEventListener {
    private final CapabilityExchangeEventListener mEventListener;
    private final Executor mMessageExecutor;
    private final RcsCapOptionsRequestCallback mRcsOptionsRequestCallback;
    private final Executor mRequestExecutor;

    public RcsCapEventListenerCallback(CapabilityExchangeEventListener capabilityExchangeEventListener, Executor executor, Executor executor2) {
        this.mEventListener = capabilityExchangeEventListener;
        this.mMessageExecutor = executor;
        this.mRequestExecutor = executor2;
        this.mRcsOptionsRequestCallback = new RcsCapOptionsRequestCallback(executor2);
    }

    public RcsCapEventListenerCallback(CapabilityExchangeEventListener capabilityExchangeEventListener, Executor executor, Executor executor2, RcsCapOptionsRequestCallback rcsCapOptionsRequestCallback) {
        this.mEventListener = capabilityExchangeEventListener;
        this.mMessageExecutor = executor;
        this.mRequestExecutor = executor2;
        this.mRcsOptionsRequestCallback = rcsCapOptionsRequestCallback;
    }

    @Override // com.android.imsstack.enabler.uce.interf.UceEventListener
    public void onRequestPublishCapabilities(final int i) {
        if (this.mEventListener == null) {
            Log.d(this, "EventListener is null");
        } else {
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.uce.impl.RcsCapEventListenerCallback$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onRequestPublishCapabilities$0(i);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onRequestPublishCapabilities$0(int i) {
        try {
            this.mEventListener.onRequestPublishCapabilities(i);
            Log.d(this, "onRequestPublishCapabilities is sent to framework");
        } catch (ImsException e) {
            Log.e(this, "onRequestPublishCapabilities Exception = " + e.getMessage());
        }
    }

    @Override // com.android.imsstack.enabler.uce.interf.UceEventListener
    public void onPublishUpdated(final int i, final String str, final int i2, final String str2) {
        Log.i(this, "onPublishUpdated ");
        if (this.mEventListener == null) {
            Log.d(this, "EventListener is null ");
        } else {
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.uce.impl.RcsCapEventListenerCallback$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onPublishUpdated$1(i, str, i2, str2);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onPublishUpdated$1(int i, String str, int i2, String str2) {
        try {
            this.mEventListener.onPublishUpdated(i, str, i2, str2);
            Log.d(this, "onPublishUpdated sent to framework");
        } catch (ImsException e) {
            Log.e(this, "onPublishUpdated Exception = " + e.getMessage());
        }
    }

    @Override // com.android.imsstack.enabler.uce.interf.UceEventListener
    public void onUnPublish() {
        if (this.mEventListener == null) {
            Log.d(this, "EventListener is null ");
        } else {
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.uce.impl.RcsCapEventListenerCallback$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onUnPublish$2();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onUnPublish$2() {
        try {
            this.mEventListener.onUnpublish();
            Log.d(this, "onUnPublish  sent to framework");
        } catch (ImsException e) {
            Log.e(this, "onUnPublish Exception = " + e.getMessage());
        }
    }

    @Override // com.android.imsstack.enabler.uce.interf.UceEventListener
    public void onRemoteCapabilityRequest(final Uri uri, final Set set, RemoteOptionsCallback remoteOptionsCallback) {
        if (this.mEventListener == null) {
            Log.d(this, "EventListener is null");
        } else {
            this.mRcsOptionsRequestCallback.setCallback(remoteOptionsCallback);
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.uce.impl.RcsCapEventListenerCallback$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onRemoteCapabilityRequest$3(uri, set);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onRemoteCapabilityRequest$3(Uri uri, Set set) {
        try {
            this.mEventListener.onRemoteCapabilityRequest(uri, set, this.mRcsOptionsRequestCallback);
            Log.d(this, "onRemoteCapabilityRequest is sent to framework");
        } catch (ImsException e) {
            Log.e(this, "onRemoteCapabilityRequest Exception = " + e.getMessage());
        }
    }

    private void postAndRunTask(Runnable runnable) {
        Executor executor = this.mMessageExecutor;
        if (executor != null) {
            executor.execute(runnable);
        } else {
            Log.d(this, "MessageExecutor object is null");
        }
    }
}
