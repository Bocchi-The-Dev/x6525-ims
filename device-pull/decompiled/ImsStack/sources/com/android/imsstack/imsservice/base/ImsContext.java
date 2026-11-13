package com.android.imsstack.imsservice.base;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.SimInterface;
import com.android.imsstack.enabler.IContext;
import com.android.imsstack.util.MessageExecutor;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class ImsContext implements IContext {
    private final Context mContext;
    private final MessageExecutor mExecutor;
    private final int mSlotId;

    public ImsContext(Context context, MessageExecutor messageExecutor, int i) {
        this.mContext = context;
        this.mExecutor = messageExecutor;
        this.mSlotId = i;
    }

    @Override // com.android.imsstack.enabler.IContext
    public Context getContext() {
        return this.mContext;
    }

    @Override // com.android.imsstack.enabler.IContext
    public Executor getExecutor() {
        return this.mExecutor;
    }

    @Override // com.android.imsstack.enabler.IContext
    public Handler getDefaultHandler() {
        return AppContext.getInstance().getMainHandler();
    }

    @Override // com.android.imsstack.enabler.IContext
    public int getPhoneId() {
        return getSlotId();
    }

    @Override // com.android.imsstack.enabler.IContext
    public int getSlotId() {
        return this.mSlotId;
    }

    @Override // com.android.imsstack.enabler.IContext
    public int getSubId() {
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        return simInterface != null ? simInterface.getSubId() : MSimUtils.getSubId(getPhoneId());
    }

    public Looper getLooper() {
        return this.mExecutor.getLooper();
    }
}
