package com.android.imsstack.enabler.uce.interf;

import android.net.Uri;
import java.util.Collection;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public interface IUceApi {
    void publishCapabilities(String str, PublishResponse publishResponse);

    void sendOptionsCapabilityRequest(Uri uri, Set set, OptionsResponse optionsResponse);

    void setListener(UceEventListener uceEventListener);

    void subscribeCapabilities(Collection collection, SubscribeResponse subscribeResponse);
}
