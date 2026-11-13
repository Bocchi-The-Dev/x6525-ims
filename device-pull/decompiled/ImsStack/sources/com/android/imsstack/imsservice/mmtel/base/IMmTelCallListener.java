package com.android.imsstack.imsservice.mmtel.base;

import android.telephony.ims.stub.ImsCallSessionImplBase;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public interface IMmTelCallListener {
    void onImsExternalCallStateChanged(List list);

    void onIncomingCallReceived(ImsCallSessionImplBase imsCallSessionImplBase);
}
