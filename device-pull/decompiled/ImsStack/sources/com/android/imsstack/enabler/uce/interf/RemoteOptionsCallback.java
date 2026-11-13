package com.android.imsstack.enabler.uce.interf;

import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public interface RemoteOptionsCallback {
    void onRespondToCapabilityRequest(Set set, boolean z);

    void onRespondToCapabilityRequestWithError(int i, String str);
}
