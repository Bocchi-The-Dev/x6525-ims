package com.android.imsstack.enabler.uce.impl;

import android.telephony.ims.RcsContactUceCapability;
import android.telephony.ims.stub.CapabilityExchangeEventListener;
import android.util.Log;
import com.android.imsstack.enabler.uce.interf.RemoteOptionsCallback;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class RcsCapOptionsRequestCallback implements CapabilityExchangeEventListener.OptionsRequestCallback {
    private static final String LOG_TAG = RcsCapOptionsRequestCallback.class.getSimpleName();
    private final Executor mMessageExecutor;
    private RemoteOptionsCallback mRemoteOptionsCallback = null;

    public RcsCapOptionsRequestCallback(Executor executor) {
        this.mMessageExecutor = executor;
    }

    public void setCallback(RemoteOptionsCallback remoteOptionsCallback) {
        this.mRemoteOptionsCallback = remoteOptionsCallback;
    }

    public void onRespondToCapabilityRequest(final RcsContactUceCapability rcsContactUceCapability, final boolean z) {
        if (this.mRemoteOptionsCallback == null) {
            Log.d(LOG_TAG, "mRemoteOptionsCallback is null");
        } else {
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.uce.impl.RcsCapOptionsRequestCallback$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onRespondToCapabilityRequest$0(rcsContactUceCapability, z);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onRespondToCapabilityRequest$0(RcsContactUceCapability rcsContactUceCapability, boolean z) {
        this.mRemoteOptionsCallback.onRespondToCapabilityRequest(rcsContactUceCapability.getFeatureTags(), z);
        Log.d(LOG_TAG, "featureTag sent to UceOptionsResponseCallback");
    }

    public void onRespondToCapabilityRequestWithError(final int i, final String str) {
        if (this.mRemoteOptionsCallback == null) {
            Log.d(LOG_TAG, "mRemoteOptionsCallback is null");
        } else {
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.uce.impl.RcsCapOptionsRequestCallback$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onRespondToCapabilityRequestWithError$1(i, str);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onRespondToCapabilityRequestWithError$1(int i, String str) {
        this.mRemoteOptionsCallback.onRespondToCapabilityRequestWithError(i, str);
        Log.d(LOG_TAG, "reason code is sent to UceOptionsResponseCallback code:" + i);
    }

    private void postAndRunTask(Runnable runnable) {
        Executor executor = this.mMessageExecutor;
        if (executor != null) {
            executor.execute(runnable);
        } else {
            Log.d(LOG_TAG, "MessageExecutor object is null");
        }
    }
}
