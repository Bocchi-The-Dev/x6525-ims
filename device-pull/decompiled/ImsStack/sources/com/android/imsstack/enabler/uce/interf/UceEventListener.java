package com.android.imsstack.enabler.uce.interf;

import android.net.Uri;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public interface UceEventListener {
    void onPublishUpdated(int i, String str, int i2, String str2);

    void onRemoteCapabilityRequest(Uri uri, Set set, RemoteOptionsCallback remoteOptionsCallback);

    void onRequestPublishCapabilities(int i);

    void onUnPublish();
}
