package com.android.imsstack.imsservice.mmtel;

import android.telephony.ims.stub.ImsCallSessionImplBase;
import com.android.imsstack.enabler.mtc.MtcCall;
import com.android.imsstack.imsservice.mmtel.base.ICallContext;
import com.android.imsstack.imsservice.mmtel.internal.ConferenceExtensionProxy;
import com.android.imsstack.imsservice.mmtel.internal.ConferenceProxy;
import com.android.imsstack.imsservice.mmtel.internal.MergeProxy;
import com.android.imsstack.util.ImsLog;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public final class ImsConferenceHelper implements ConferenceProxy.DisposalCallback {
    private static ImsConferenceHelper sConferenceHelper = new ImsConferenceHelper();
    private final ArrayList mConferenceProxys = new ArrayList();
    private ImsCallSessionImplBase mTransientConferenceSession = null;
    private ImsCallSessionImplBase mBackgroundSession = null;

    private ImsConferenceHelper() {
    }

    public static ImsConferenceHelper getInstance() {
        return sConferenceHelper;
    }

    @Override // com.android.imsstack.imsservice.mmtel.internal.ConferenceProxy.DisposalCallback
    public void onConferenceProxyDisposed(ConferenceProxy conferenceProxy) {
        int size = this.mConferenceProxys.size();
        this.mConferenceProxys.remove(conferenceProxy);
        log("onConferenceProxyDisposed :: size - " + size + " >> " + this.mConferenceProxys.size());
        if (this.mConferenceProxys.isEmpty()) {
            setBackgroundSession(null);
        }
        conferenceProxy.dispose();
    }

    public ImsCallSessionImplBase getBackgroundSession() {
        return this.mBackgroundSession;
    }

    public ImsCallSessionImplBase getTransientConferenceSession() {
        return this.mTransientConferenceSession;
    }

    public void setBackgroundSession(ImsCallSessionImplBase imsCallSessionImplBase) {
        this.mBackgroundSession = imsCallSessionImplBase;
    }

    public void setTransientConferenceSession(ImsCallSessionImplBase imsCallSessionImplBase) {
        this.mTransientConferenceSession = imsCallSessionImplBase;
    }

    public boolean extendToConference(ICallContext iCallContext, String[] strArr) {
        ImsCallManager callManager = ((ImsCallApp) iCallContext.getApp()).getCallManager();
        ImsCallSessionImpl activeSession = callManager.getActiveSession();
        if (activeSession == null) {
            loge("ImsConferenceHelper :: fgCall=" + activeSession);
            return false;
        }
        MtcCall mtcCall = activeSession.getMtcCall();
        if (mtcCall == null) {
            loge("ImsConferenceHelper :: fgCall=" + mtcCall);
            return false;
        }
        ConferenceExtensionProxy conferenceExtensionProxy = new ConferenceExtensionProxy(iCallContext, mtcCall, strArr);
        conferenceExtensionProxy.setDisposalCallback(this);
        activeSession.setConferenceProxy(conferenceExtensionProxy);
        if (!conferenceExtensionProxy.start(callManager.getMtcApp(), false)) {
            activeSession.setConferenceProxy(null);
            loge("ImsConferenceHelper :: extendToConference failed");
            return false;
        }
        this.mConferenceProxys.add(conferenceExtensionProxy);
        return true;
    }

    public boolean merge(ICallContext iCallContext) {
        ImsCallManager callManager = ((ImsCallApp) iCallContext.getApp()).getCallManager();
        ImsCallSessionImpl activeSession = callManager.getActiveSession();
        ImsCallSessionImpl holdSession = callManager.getHoldSession();
        if (activeSession == null || holdSession == null) {
            loge("ImsConferenceHelper :: fgCall=" + activeSession + ", bgCall=" + holdSession);
            return false;
        }
        MtcCall mtcCall = activeSession.getMtcCall();
        MtcCall mtcCall2 = holdSession.getMtcCall();
        if (mtcCall == null || mtcCall2 == null) {
            loge("ImsConferenceHelper :: fgCall=" + mtcCall + ", bgCall=" + mtcCall2);
            return false;
        }
        MergeProxy mergeProxy = new MergeProxy(iCallContext, mtcCall, mtcCall2);
        mergeProxy.setDisposalCallback(this);
        activeSession.setConferenceProxy(mergeProxy);
        holdSession.setConferenceProxy(mergeProxy);
        if (!mergeProxy.start(callManager.getMtcApp(), true)) {
            activeSession.setConferenceProxy(null);
            holdSession.setConferenceProxy(null);
            loge("ImsConferenceHelper :: merge failed");
            return false;
        }
        setBackgroundSession(holdSession);
        this.mConferenceProxys.add(mergeProxy);
        return true;
    }

    private static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    private static void loge(String str) {
        ImsLog.e("[ISIL] " + str);
    }
}
