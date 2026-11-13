package com.android.imsstack.enabler.uce.impl;

import android.net.Uri;
import com.android.imsstack.enabler.uce.interf.IUceApi;
import com.android.imsstack.enabler.uce.interf.OptionsResponse;
import com.android.imsstack.enabler.uce.interf.PublishResponse;
import com.android.imsstack.enabler.uce.interf.SubscribeResponse;
import com.android.imsstack.enabler.uce.interf.UceEventListener;
import com.android.imsstack.util.ImsLog;
import java.util.Collection;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class UceImpl implements IUceApi {
    private UceAgent mUceAgent;

    public UceImpl(int i) {
        this.mUceAgent = null;
        ImsLog.d(i, "Create UceImpl");
        UceAgent uceAgent = new UceAgent("UceAgentThread" + i, i);
        this.mUceAgent = uceAgent;
        if (uceAgent.isAlive()) {
            return;
        }
        ImsLog.d(i, "UceAgent Thread isn't alive");
        this.mUceAgent.start();
    }

    @Override // com.android.imsstack.enabler.uce.interf.IUceApi
    public void setListener(UceEventListener uceEventListener) {
        this.mUceAgent.setListener(uceEventListener);
    }

    @Override // com.android.imsstack.enabler.uce.interf.IUceApi
    public void publishCapabilities(String str, PublishResponse publishResponse) {
        this.mUceAgent.publishCapabilities(str, publishResponse);
    }

    @Override // com.android.imsstack.enabler.uce.interf.IUceApi
    public void subscribeCapabilities(Collection collection, SubscribeResponse subscribeResponse) {
        this.mUceAgent.subscribeCapabilities(collection, subscribeResponse);
    }

    @Override // com.android.imsstack.enabler.uce.interf.IUceApi
    public void sendOptionsCapabilityRequest(Uri uri, Set set, OptionsResponse optionsResponse) {
        this.mUceAgent.sendOptionsCapabilityRequest(uri, set, optionsResponse);
    }
}
