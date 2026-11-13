package com.android.imsstack.enabler.uce.impl;

import android.telephony.ims.ImsException;
import android.telephony.ims.stub.RcsCapabilityExchangeImplBase;
import android.util.Log;
import com.android.imsstack.enabler.uce.interf.SubscribeResponse;
import java.util.List;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class RcsCapSubscribeResponseCallback implements SubscribeResponse {
    private static final String LOG_TAG = "RcsCapSubscribeResponseCallback";
    private final Executor mMessageExecutor;
    private RcsCapabilityExchangeImplBase.SubscribeResponseCallback mSubscribeResponseCallBack;

    public RcsCapSubscribeResponseCallback(Executor executor) {
        this.mMessageExecutor = executor;
    }

    public void setCallback(RcsCapabilityExchangeImplBase.SubscribeResponseCallback subscribeResponseCallback) {
        this.mSubscribeResponseCallBack = subscribeResponseCallback;
    }

    @Override // com.android.imsstack.enabler.uce.interf.SubscribeResponse
    public void onNotifyCapabilitiesUpdate(final List list) {
        if (this.mSubscribeResponseCallBack == null) {
            Log.d(LOG_TAG, "SubscribeResponseCallBack  object is null");
        } else {
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.uce.impl.RcsCapSubscribeResponseCallback$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onNotifyCapabilitiesUpdate$0(list);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onNotifyCapabilitiesUpdate$0(List list) {
        try {
            this.mSubscribeResponseCallBack.onNotifyCapabilitiesUpdate(list);
            Log.d(LOG_TAG, "onNotifyCapabilitiesUpdate pidfXmls is sent to framework");
        } catch (ImsException e) {
            Log.e(LOG_TAG, "onNotifyCapabilitiesUpdate exception = " + e.toString());
        }
    }

    @Override // com.android.imsstack.enabler.uce.interf.SubscribeResponse
    public void onCommandError(final int i) {
        if (this.mSubscribeResponseCallBack == null) {
            Log.d(LOG_TAG, "SubscribeResponseCallBack  object is null");
        } else {
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.uce.impl.RcsCapSubscribeResponseCallback$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onCommandError$1(i);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCommandError$1(int i) {
        try {
            this.mSubscribeResponseCallBack.onCommandError(i);
            Log.d(LOG_TAG, "onCommandError SubscribeResponse sent to framework");
        } catch (ImsException e) {
            Log.e(LOG_TAG, "onCommandError exception = " + e.toString());
        }
    }

    @Override // com.android.imsstack.enabler.uce.interf.SubscribeResponse
    public void onNetworkResponse(final int i, final String str) {
        if (this.mSubscribeResponseCallBack == null) {
            Log.d(LOG_TAG, "SubscribeResponseCallBack  object is null");
        } else {
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.uce.impl.RcsCapSubscribeResponseCallback$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onNetworkResponse$2(i, str);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onNetworkResponse$2(int i, String str) {
        try {
            this.mSubscribeResponseCallBack.onNetworkResponse(i, str);
            Log.d(LOG_TAG, "onNetworkResponse SubscribeResponse sent to framework");
        } catch (ImsException e) {
            Log.e(LOG_TAG, "onNetworkResponse exception = " + e.toString());
        }
    }

    @Override // com.android.imsstack.enabler.uce.interf.SubscribeResponse
    public void onNetworkResponse(final int i, final String str, final int i2, final String str2) {
        if (this.mSubscribeResponseCallBack == null) {
            Log.d(LOG_TAG, "SubscribeResponseCallBack  object is null");
        } else {
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.uce.impl.RcsCapSubscribeResponseCallback$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onNetworkResponse$3(i, str, i2, str2);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onNetworkResponse$3(int i, String str, int i2, String str2) {
        try {
            this.mSubscribeResponseCallBack.onNetworkResponse(i, str, i2, str2);
            Log.d(LOG_TAG, "onNetworkResponse SubscribeResponse sent to framework");
        } catch (ImsException e) {
            Log.e(LOG_TAG, "onNetworkResponse exception = " + e.toString());
        }
    }

    @Override // com.android.imsstack.enabler.uce.interf.SubscribeResponse
    public void onTerminated(final String str, final long j) {
        if (this.mSubscribeResponseCallBack == null) {
            Log.d(LOG_TAG, "SubscribeResponseCallBack  object is null");
        } else {
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.uce.impl.RcsCapSubscribeResponseCallback$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onTerminated$4(str, j);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onTerminated$4(String str, long j) {
        try {
            this.mSubscribeResponseCallBack.onTerminated(str, j);
            Log.d(LOG_TAG, "onTerminated SubscribeResponse sent to framework");
        } catch (ImsException e) {
            Log.e(LOG_TAG, "onTerminated exception = " + e.toString());
        }
    }

    @Override // com.android.imsstack.enabler.uce.interf.SubscribeResponse
    public void onResourceTerminated(final List list) {
        if (this.mSubscribeResponseCallBack == null) {
            Log.d(LOG_TAG, "SubscribeResponseCallBack  object is null");
        } else {
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.uce.impl.RcsCapSubscribeResponseCallback$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onResourceTerminated$5(list);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onResourceTerminated$5(List list) {
        try {
            this.mSubscribeResponseCallBack.onResourceTerminated(list);
            Log.d(LOG_TAG, "onResourceTerminated SubscribeResponse sent to framework");
        } catch (ImsException e) {
            Log.e(LOG_TAG, "onResourceTerminated exception = " + e.toString());
        }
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
