package com.android.imsstack.imsservice.mmtel;

import android.telephony.ims.stub.ImsMultiEndpointImplBase;
import com.android.imsstack.imsservice.mmtel.base.ICallContext;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class ImsMultiEndpointImpl extends ImsMultiEndpointImplBase {
    private List mImsExternalCallStates;

    public ImsMultiEndpointImpl(ICallContext iCallContext) {
    }

    public void dispose() {
        this.mImsExternalCallStates = null;
    }

    public void updateDialogState(List list) {
        this.mImsExternalCallStates = list;
        onImsExternalCallStateUpdate(list);
    }

    private List getImsExternalCallState() {
        return this.mImsExternalCallStates;
    }

    public void requestImsExternalCallStateInfo() {
        onImsExternalCallStateUpdate(getImsExternalCallState());
    }
}
