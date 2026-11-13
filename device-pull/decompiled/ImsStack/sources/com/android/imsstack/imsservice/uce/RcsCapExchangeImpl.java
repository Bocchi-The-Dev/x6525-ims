package com.android.imsstack.imsservice.uce;

import android.content.Context;
import android.net.Uri;
import android.telephony.ims.stub.CapabilityExchangeEventListener;
import android.telephony.ims.stub.RcsCapabilityExchangeImplBase;
import com.android.imsstack.enabler.uce.impl.RcsCapEventListenerCallback;
import com.android.imsstack.enabler.uce.impl.RcsCapOptionsResponseCallback;
import com.android.imsstack.enabler.uce.impl.RcsCapPublishResponseCallback;
import com.android.imsstack.enabler.uce.impl.RcsCapSubscribeResponseCallback;
import com.android.imsstack.enabler.uce.interf.IUceApi;
import com.android.imsstack.enabler.uce.interf.UceManager;
import com.android.imsstack.util.ImsLog;
import java.util.Collection;
import java.util.Set;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class RcsCapExchangeImpl extends RcsCapabilityExchangeImplBase {
    private final Executor mCapExchangeExecutor;
    private final CapabilityExchangeEventListener mCapabilityExchangeEventListener;
    private final Context mContext;
    private final RcsCapOptionsResponseCallback mRcsCapOptionsResponseCallback;
    private final RcsCapPublishResponseCallback mRcsCapPublishResponseCallback;
    private final RcsCapSubscribeResponseCallback mRcsCapSubscribeResponseCallback;
    private final int mSlotId;
    private final IUceApi mUceApi;

    public RcsCapExchangeImpl(CapabilityExchangeEventListener capabilityExchangeEventListener, int i, Context context, Executor executor, Executor executor2) {
        this.mCapabilityExchangeEventListener = capabilityExchangeEventListener;
        this.mSlotId = i;
        this.mContext = context;
        this.mCapExchangeExecutor = executor;
        IUceApi iUceApiCreate = UceManager.create(context, i);
        this.mUceApi = iUceApiCreate;
        RcsCapEventListenerCallback rcsCapEventListenerCallback = new RcsCapEventListenerCallback(capabilityExchangeEventListener, executor2, executor);
        if (iUceApiCreate != null) {
            iUceApiCreate.setListener(rcsCapEventListenerCallback);
        }
        this.mRcsCapPublishResponseCallback = new RcsCapPublishResponseCallback(executor2);
        this.mRcsCapSubscribeResponseCallback = new RcsCapSubscribeResponseCallback(executor2);
        this.mRcsCapOptionsResponseCallback = new RcsCapOptionsResponseCallback(executor2);
    }

    public RcsCapExchangeImpl(CapabilityExchangeEventListener capabilityExchangeEventListener, int i, Context context, IUceApi iUceApi, RcsCapSubscribeResponseCallback rcsCapSubscribeResponseCallback, RcsCapOptionsResponseCallback rcsCapOptionsResponseCallback, RcsCapPublishResponseCallback rcsCapPublishResponseCallback, Executor executor, Executor executor2) {
        this.mCapabilityExchangeEventListener = capabilityExchangeEventListener;
        this.mSlotId = i;
        this.mContext = context;
        this.mUceApi = iUceApi;
        this.mCapExchangeExecutor = executor;
        RcsCapEventListenerCallback rcsCapEventListenerCallback = new RcsCapEventListenerCallback(capabilityExchangeEventListener, executor2, executor);
        if (iUceApi != null) {
            iUceApi.setListener(rcsCapEventListenerCallback);
        }
        this.mRcsCapPublishResponseCallback = rcsCapPublishResponseCallback;
        this.mRcsCapSubscribeResponseCallback = rcsCapSubscribeResponseCallback;
        this.mRcsCapOptionsResponseCallback = rcsCapOptionsResponseCallback;
    }

    public void subscribeForCapabilities(final Collection collection, final RcsCapabilityExchangeImplBase.SubscribeResponseCallback subscribeResponseCallback) {
        if (this.mUceApi != null) {
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.imsservice.uce.RcsCapExchangeImpl$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$subscribeForCapabilities$0(subscribeResponseCallback, collection);
                }
            });
            return;
        }
        ImsLog.i("mUceApi is null for slot " + this.mSlotId);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$subscribeForCapabilities$0(RcsCapabilityExchangeImplBase.SubscribeResponseCallback subscribeResponseCallback, Collection collection) {
        this.mRcsCapSubscribeResponseCallback.setCallback(subscribeResponseCallback);
        this.mUceApi.subscribeCapabilities(collection, this.mRcsCapSubscribeResponseCallback);
        ImsLog.d("subscribeForCapabilities request");
    }

    public void publishCapabilities(final String str, final RcsCapabilityExchangeImplBase.PublishResponseCallback publishResponseCallback) {
        if (this.mUceApi != null) {
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.imsservice.uce.RcsCapExchangeImpl$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$publishCapabilities$1(publishResponseCallback, str);
                }
            });
            return;
        }
        ImsLog.i("mUceApi is null for slot " + this.mSlotId);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$publishCapabilities$1(RcsCapabilityExchangeImplBase.PublishResponseCallback publishResponseCallback, String str) {
        this.mRcsCapPublishResponseCallback.setCallback(publishResponseCallback);
        this.mUceApi.publishCapabilities(str, this.mRcsCapPublishResponseCallback);
        ImsLog.d("publishCapabilities request with pidfxml");
    }

    public void sendOptionsCapabilityRequest(final Uri uri, final Set set, final RcsCapabilityExchangeImplBase.OptionsResponseCallback optionsResponseCallback) {
        if (this.mUceApi != null) {
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.imsservice.uce.RcsCapExchangeImpl$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$sendOptionsCapabilityRequest$2(optionsResponseCallback, uri, set);
                }
            });
            return;
        }
        ImsLog.i("mUceApi is null for slot " + this.mSlotId);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$sendOptionsCapabilityRequest$2(RcsCapabilityExchangeImplBase.OptionsResponseCallback optionsResponseCallback, Uri uri, Set set) {
        this.mRcsCapOptionsResponseCallback.setCallback(optionsResponseCallback);
        this.mUceApi.sendOptionsCapabilityRequest(uri, set, this.mRcsCapOptionsResponseCallback);
        ImsLog.d("sendOptionsCapabilityRequest request");
    }

    private void postAndRunTask(Runnable runnable) {
        Executor executor = this.mCapExchangeExecutor;
        if (executor != null) {
            executor.execute(runnable);
        } else {
            ImsLog.d("MessageExecutor object is null");
        }
    }
}
