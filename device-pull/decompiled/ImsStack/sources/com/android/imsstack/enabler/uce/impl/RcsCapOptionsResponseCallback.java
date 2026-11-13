package com.android.imsstack.enabler.uce.impl;

import android.telephony.ims.stub.RcsCapabilityExchangeImplBase;
import com.android.imsstack.enabler.uce.interf.OptionsResponse;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class RcsCapOptionsResponseCallback implements OptionsResponse {
    private final Executor mMessageExecutor;
    private RcsCapabilityExchangeImplBase.OptionsResponseCallback mOptionsResponseCallBack;

    public RcsCapOptionsResponseCallback(Executor executor) {
        this.mMessageExecutor = executor;
    }

    public void setCallback(RcsCapabilityExchangeImplBase.OptionsResponseCallback optionsResponseCallback) {
        this.mOptionsResponseCallBack = optionsResponseCallback;
    }
}
