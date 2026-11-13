package com.android.imsstack.enabler.uce.impl;

import android.telephony.ims.ImsException;
import android.telephony.ims.stub.RcsCapabilityExchangeImplBase;
import android.util.Log;
import com.android.imsstack.enabler.uce.interf.PublishResponse;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class RcsCapPublishResponseCallback implements PublishResponse {
    private static final String LOG_TAG = "RcsCapPublishResponseCallback";
    private final Executor mMessageExecutor;
    private RcsCapabilityExchangeImplBase.PublishResponseCallback mPublishResponseCallBack;

    public RcsCapPublishResponseCallback(Executor executor) {
        this.mMessageExecutor = executor;
    }

    public void setCallback(RcsCapabilityExchangeImplBase.PublishResponseCallback publishResponseCallback) {
        this.mPublishResponseCallBack = publishResponseCallback;
    }

    @Override // com.android.imsstack.enabler.uce.interf.PublishResponse
    public void onNetworkResponse(final int i, final String str) {
        if (this.mPublishResponseCallBack == null) {
            Log.d(LOG_TAG, "PublishResponseCallBack object is null");
        } else {
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.uce.impl.RcsCapPublishResponseCallback$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onNetworkResponse$0(i, str);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onNetworkResponse$0(int i, String str) {
        try {
            this.mPublishResponseCallBack.onNetworkResponse(i, str);
            Log.d(LOG_TAG, "onNetworkResponse PublishResponse sent to framework");
        } catch (ImsException e) {
            Log.e(LOG_TAG, "onNetworkResponse Exception:" + e.toString());
        }
    }

    @Override // com.android.imsstack.enabler.uce.interf.PublishResponse
    public void onNetworkResponse(final int i, final String str, final int i2, final String str2) {
        if (this.mPublishResponseCallBack == null) {
            Log.d(LOG_TAG, "PublishResponseCallBack object is null");
        } else {
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.uce.impl.RcsCapPublishResponseCallback$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onNetworkResponse$1(i, str, i2, str2);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onNetworkResponse$1(int i, String str, int i2, String str2) {
        try {
            this.mPublishResponseCallBack.onNetworkResponse(i, str, i2, str2);
            Log.d(LOG_TAG, "onNetworkResponse PublishResponse sent to framework");
        } catch (ImsException e) {
            Log.e(LOG_TAG, "onNetworkResponse Exception:" + e.toString());
        }
    }

    @Override // com.android.imsstack.enabler.uce.interf.PublishResponse
    public void onCommandError(final int i) {
        if (this.mPublishResponseCallBack == null) {
            Log.d(LOG_TAG, "PublishResponseCallBack object is null");
        } else {
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.uce.impl.RcsCapPublishResponseCallback$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onCommandError$2(i);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCommandError$2(int i) {
        try {
            this.mPublishResponseCallBack.onCommandError(i);
            Log.d(LOG_TAG, "onCommandError PublishResponse sent to framework");
        } catch (ImsException e) {
            Log.e(LOG_TAG, "onCommandError Exception:" + e.toString());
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
