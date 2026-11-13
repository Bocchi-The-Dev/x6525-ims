package com.android.imsstack.imsservice.mmtel;

import android.os.DeadObjectException;
import android.telephony.CallQuality;
import android.telephony.ims.ImsCallProfile;
import android.telephony.ims.ImsCallSessionListener;
import android.telephony.ims.ImsConferenceState;
import android.telephony.ims.ImsReasonInfo;
import android.telephony.ims.ImsStreamMediaProfile;
import android.telephony.ims.ImsSuppServiceNotification;
import android.telephony.ims.stub.ImsCallSessionImplBase;
import com.android.imsstack.util.ImsLog;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class ImsCallSessionCallback {
    private ImsCallSessionListener mListener = null;

    public boolean hasListener() {
        return this.mListener != null;
    }

    public void setListener(ImsCallSessionListener imsCallSessionListener) {
        this.mListener = imsCallSessionListener;
    }

    public void invokeInitiating(ImsCallSessionImplBase imsCallSessionImplBase, ImsCallProfile imsCallProfile) {
        try {
            if (this.mListener == null) {
                return;
            }
            logi("invokeInitiating :: " + imsCallProfile);
            this.mListener.callSessionInitiating(imsCallProfile);
        } catch (Throwable th) {
            log(th, "invokeInitiating");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeProgressing(ImsCallSessionImplBase imsCallSessionImplBase, ImsStreamMediaProfile imsStreamMediaProfile) {
        try {
            if (this.mListener == null) {
                return;
            }
            logi("invokeProgressing :: " + imsStreamMediaProfile);
            this.mListener.callSessionProgressing(imsStreamMediaProfile);
        } catch (Throwable th) {
            log(th, "invokeProgressing");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeStarted(ImsCallSessionImplBase imsCallSessionImplBase, ImsCallProfile imsCallProfile) {
        try {
            if (this.mListener == null) {
                return;
            }
            logi("invokeStarted :: " + imsCallProfile.getMediaProfile());
            this.mListener.callSessionInitiated(imsCallProfile);
        } catch (Throwable th) {
            log(th, "invokeStarted");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeStartFailed(ImsCallSessionImplBase imsCallSessionImplBase, ImsReasonInfo imsReasonInfo) {
        try {
            if (this.mListener == null) {
                return;
            }
            logi("invokeStartFailed :: " + imsReasonInfo);
            this.mListener.callSessionInitiatingFailed(imsReasonInfo);
        } catch (Throwable th) {
            log(th, "invokeStartFailed");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeTerminated(ImsCallSessionImplBase imsCallSessionImplBase, ImsReasonInfo imsReasonInfo) {
        if (this.mListener == null) {
            return;
        }
        try {
            logi("invokeTerminated :: " + imsReasonInfo);
            this.mListener.callSessionTerminated(imsReasonInfo);
        } catch (Throwable th) {
            log(th, "invokeTerminated");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeHeld(ImsCallSessionImplBase imsCallSessionImplBase, ImsCallProfile imsCallProfile) {
        try {
            if (this.mListener == null) {
                return;
            }
            logi("invokeHeld :: " + imsCallProfile);
            this.mListener.callSessionHeld(imsCallProfile);
        } catch (Throwable th) {
            log(th, "invokeHeld");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeHoldFailed(ImsCallSessionImplBase imsCallSessionImplBase, ImsReasonInfo imsReasonInfo) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeHoldFailed :: " + imsReasonInfo);
            this.mListener.callSessionHoldFailed(imsReasonInfo);
        } catch (Throwable th) {
            log(th, "invokeHoldFailed");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeHoldReceived(ImsCallSessionImplBase imsCallSessionImplBase, ImsCallProfile imsCallProfile) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeHoldReceived :: " + imsCallProfile);
            this.mListener.callSessionHoldReceived(imsCallProfile);
        } catch (Throwable th) {
            log(th, "invokeHoldReceived");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeResumed(ImsCallSessionImplBase imsCallSessionImplBase, ImsCallProfile imsCallProfile) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeResumed :: " + imsCallProfile);
            this.mListener.callSessionResumed(imsCallProfile);
        } catch (Throwable th) {
            log(th, "invokeResumed");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeResumeFailed(ImsCallSessionImplBase imsCallSessionImplBase, ImsReasonInfo imsReasonInfo) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeResumeFailed :: " + imsReasonInfo);
            this.mListener.callSessionResumeFailed(imsReasonInfo);
        } catch (Throwable th) {
            log(th, "invokeResumeFailed");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeResumeReceived(ImsCallSessionImplBase imsCallSessionImplBase, ImsCallProfile imsCallProfile) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeResumeReceived :: " + imsCallProfile);
            this.mListener.callSessionResumeReceived(imsCallProfile);
        } catch (Throwable th) {
            log(th, "invokeResumeReceived");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeMergeStarted(ImsCallSessionImplBase imsCallSessionImplBase, ImsCallSessionImplBase imsCallSessionImplBase2, ImsCallProfile imsCallProfile) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeMergeStarted :: session=" + imsCallSessionImplBase + ", confSession=" + imsCallSessionImplBase2);
            this.mListener.callSessionMergeStarted(imsCallSessionImplBase2, imsCallProfile);
        } catch (Throwable th) {
            log(th, "invokeMergeStarted");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeMergeComplete(ImsCallSessionImplBase imsCallSessionImplBase, ImsCallSessionImplBase imsCallSessionImplBase2) {
        try {
            if (this.mListener == null) {
                return;
            }
            StringBuilder sb = new StringBuilder("invokeMergeComplete :: session=");
            sb.append(imsCallSessionImplBase2 != null ? imsCallSessionImplBase2 : imsCallSessionImplBase);
            log(sb.toString());
            this.mListener.callSessionMergeComplete(imsCallSessionImplBase2);
        } catch (Throwable th) {
            log(th, "invokeMergeComplete");
            closeSession(imsCallSessionImplBase, th);
            if (imsCallSessionImplBase2 != null) {
                closeSession(imsCallSessionImplBase2, th);
            }
        }
    }

    public void invokeMergeFailed(ImsCallSessionImplBase imsCallSessionImplBase, ImsReasonInfo imsReasonInfo) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeMergeFailed :: " + imsReasonInfo);
            this.mListener.callSessionMergeFailed(imsReasonInfo);
        } catch (Throwable th) {
            log(th, "invokeMergeFailed");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeUpdated(ImsCallSessionImplBase imsCallSessionImplBase, ImsCallProfile imsCallProfile) {
        try {
            if (this.mListener == null) {
                log("invokeUpdated :: no listener");
                return;
            }
            log("callSessionUpdated :: " + imsCallProfile);
            this.mListener.callSessionUpdated(imsCallProfile);
        } catch (Throwable th) {
            log(th, "invokeUpdated");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeUpdateFailed(ImsCallSessionImplBase imsCallSessionImplBase, ImsReasonInfo imsReasonInfo) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeUpdateFailed :: " + imsReasonInfo);
            this.mListener.callSessionUpdateFailed(imsReasonInfo);
        } catch (Throwable th) {
            log(th, "invokeUpdateFailed");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeUpdateReceived(ImsCallSessionImplBase imsCallSessionImplBase, ImsCallProfile imsCallProfile) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeUpdateReceived :: " + imsCallProfile);
            this.mListener.callSessionUpdateReceived(imsCallProfile);
        } catch (Throwable th) {
            log(th, "invokeUpdateReceived");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeConferenceExtended(ImsCallSessionImplBase imsCallSessionImplBase, ImsCallSessionImplBase imsCallSessionImplBase2, ImsCallProfile imsCallProfile) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeConferenceExtended :: " + imsCallSessionImplBase);
            this.mListener.callSessionConferenceExtended(imsCallSessionImplBase2, imsCallProfile);
        } catch (Throwable th) {
            log(th, "invokeConferenceExtended");
            closeSession(imsCallSessionImplBase, th);
            if (imsCallSessionImplBase2 != null) {
                closeSession(imsCallSessionImplBase2, th);
            }
        }
    }

    public void invokeConferenceExtendFailed(ImsCallSessionImplBase imsCallSessionImplBase, ImsReasonInfo imsReasonInfo) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeConferenceExtendFailed :: " + imsReasonInfo);
            this.mListener.callSessionConferenceExtendFailed(imsReasonInfo);
        } catch (Throwable th) {
            log(th, "invokeConferenceExtendFailed");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeConferenceExtendReceived(ImsCallSessionImplBase imsCallSessionImplBase, ImsCallSessionImplBase imsCallSessionImplBase2, ImsCallProfile imsCallProfile) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeConferenceExtendReceived :: " + imsCallSessionImplBase);
            this.mListener.callSessionConferenceExtendReceived(imsCallSessionImplBase2, imsCallProfile);
        } catch (Throwable th) {
            log(th, "invokeConferenceExtendReceived");
            closeSession(imsCallSessionImplBase, th);
            if (imsCallSessionImplBase2 != null) {
                closeSession(imsCallSessionImplBase2, th);
            }
        }
    }

    public void invokeInviteParticipantsRequestDelivered(ImsCallSessionImplBase imsCallSessionImplBase) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeInviteParticipantsRequestDelivered :: " + imsCallSessionImplBase);
            this.mListener.callSessionInviteParticipantsRequestDelivered();
        } catch (Throwable th) {
            log(th, "invokeInviteParticipantsRequestDelivered");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeInviteParticipantsRequestFailed(ImsCallSessionImplBase imsCallSessionImplBase, ImsReasonInfo imsReasonInfo) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeInviteParticipantsRequestFailed :: " + imsReasonInfo);
            this.mListener.callSessionInviteParticipantsRequestFailed(imsReasonInfo);
        } catch (Throwable th) {
            log(th, "invokeInviteParticipantsRequestFailed");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeRemoveParticipantsRequestDelivered(ImsCallSessionImplBase imsCallSessionImplBase) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeRemoveParticipantsRequestDelivered :: " + imsCallSessionImplBase);
            this.mListener.callSessionRemoveParticipantsRequestDelivered();
        } catch (Throwable th) {
            log(th, "invokeRemoveParticipantsRequestDelivered");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeRemoveParticipantsRequestFailed(ImsCallSessionImplBase imsCallSessionImplBase, ImsReasonInfo imsReasonInfo) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeRemoveParticipantsRequestFailed :: " + imsReasonInfo);
            this.mListener.callSessionRemoveParticipantsRequestFailed(imsReasonInfo);
        } catch (Throwable th) {
            log(th, "invokeRemoveParticipantsRequestFailed");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeConferenceStateUpdated(ImsCallSessionImplBase imsCallSessionImplBase, ImsConferenceState imsConferenceState) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeConferenceStateUpdated :: " + imsConferenceState);
            this.mListener.callSessionConferenceStateUpdated(imsConferenceState);
        } catch (Throwable th) {
            log(th, "invokeConferenceStateUpdated");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeUssdMessageReceived(ImsCallSessionImplBase imsCallSessionImplBase, int i, String str) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeUssdMessageReceived :: " + str);
            this.mListener.callSessionUssdMessageReceived(i, str);
        } catch (Throwable th) {
            log(th, "invokeUssdMessageReceived");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeMultipartyStateChanged(ImsCallSessionImplBase imsCallSessionImplBase, boolean z) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeMultipartyStateChanged :: " + z);
            this.mListener.callSessionMultipartyStateChanged(z);
        } catch (Throwable th) {
            log(th, "invokeMultipartyStateChanged");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeCallSessionTransferred(ImsCallSessionImplBase imsCallSessionImplBase) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeCallSessionTransferred :: " + imsCallSessionImplBase);
            this.mListener.callSessionTransferred();
        } catch (Throwable th) {
            log(th, "invokeCallSessionTransferred");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeCallSessionTransferFailed(ImsCallSessionImplBase imsCallSessionImplBase, ImsReasonInfo imsReasonInfo) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeCallSessionTransferFailed :: " + imsReasonInfo);
            this.mListener.callSessionTransferFailed(imsReasonInfo);
        } catch (Throwable th) {
            log(th, "invokeCallSessionTransferFailed");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeTtyModeReceived(ImsCallSessionImplBase imsCallSessionImplBase, int i) {
        try {
            ImsCallSessionListener imsCallSessionListener = this.mListener;
            if (imsCallSessionListener == null) {
                return;
            }
            imsCallSessionListener.callSessionTtyModeReceived(i);
        } catch (Throwable th) {
            log(th, "invokeTtyModeReceived");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeSuppServiceReceived(ImsCallSessionImplBase imsCallSessionImplBase, ImsSuppServiceNotification imsSuppServiceNotification) {
        try {
            ImsCallSessionListener imsCallSessionListener = this.mListener;
            if (imsCallSessionListener == null) {
                return;
            }
            imsCallSessionListener.callSessionSuppServiceReceived(imsSuppServiceNotification);
        } catch (Throwable th) {
            log(th, "invokeSuppServiceReceived");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeRttModifyRequestReceived(ImsCallSessionImplBase imsCallSessionImplBase, ImsCallProfile imsCallProfile) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeRttModifyRequestReceived :: " + imsCallProfile);
            this.mListener.callSessionRttModifyRequestReceived(imsCallProfile);
        } catch (Throwable th) {
            log(th, "invokeRttModifyRequestReceived");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeRttModifyResponseReceived(ImsCallSessionImplBase imsCallSessionImplBase, int i) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeRttModifyResponseReceived :: " + i);
            this.mListener.callSessionRttModifyResponseReceived(i);
        } catch (Throwable th) {
            log(th, "invokeRttModifyResponseReceived");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeRttMessageReceived(ImsCallSessionImplBase imsCallSessionImplBase, String str) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeRttMessageReceived");
            this.mListener.callSessionRttMessageReceived(str);
        } catch (Throwable th) {
            log(th, "invokeRttMessageReceived");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeRttAudioIndicatorChanged(ImsCallSessionImplBase imsCallSessionImplBase, ImsStreamMediaProfile imsStreamMediaProfile) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeRttAudioIndicatorChanged :: " + imsStreamMediaProfile);
            this.mListener.callSessionRttAudioIndicatorChanged(imsStreamMediaProfile);
        } catch (Throwable th) {
            log(th, "invokeRttAudioIndicatorChanged");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeDtmfReceived(ImsCallSessionImplBase imsCallSessionImplBase, char c) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeDtmfReceived :: " + c);
            this.mListener.callSessionDtmfReceived(c);
        } catch (Throwable th) {
            log(th, "invokeDtmfReceived");
            closeSession(imsCallSessionImplBase, th);
        }
    }

    public void invokeCallQualityChanged(CallQuality callQuality) {
        try {
            ImsCallSessionListener imsCallSessionListener = this.mListener;
            if (imsCallSessionListener == null) {
                return;
            }
            imsCallSessionListener.callQualityChanged(callQuality);
        } catch (Throwable th) {
            log(th, "invokeCallQualityChanged");
        }
    }

    public void invokeRtpHeaderExtensionsReceived(Set set) {
        try {
            if (this.mListener == null) {
                return;
            }
            log("invokeRtpHeaderExtensionsReceived :: " + set);
            this.mListener.callSessionRtpHeaderExtensionsReceived(set);
        } catch (Throwable th) {
            log(th, "invokeRtpHeaderExtensionsReceived");
        }
    }

    public void invokeSendAnbrQuery(int i, int i2, int i3) {
        try {
            ImsCallSessionListener imsCallSessionListener = this.mListener;
            if (imsCallSessionListener == null) {
                return;
            }
            imsCallSessionListener.callSessionSendAnbrQuery(i, i2, i3);
        } catch (Throwable th) {
            log(th, "invokeSendAnbrQuery");
        }
    }

    private void closeSession(ImsCallSessionImplBase imsCallSessionImplBase, Throwable th) {
        Throwable cause = th.getCause();
        if ((th instanceof DeadObjectException) || (cause != null && (cause instanceof DeadObjectException))) {
            try {
                imsCallSessionImplBase.close();
            } catch (Throwable th2) {
                log(th2, "closeSession Exception: " + th2.toString());
            }
        }
    }

    private void log(Throwable th, String str) {
        if (th instanceof DeadObjectException) {
            this.mListener = null;
        } else if (this.mListener != null) {
            ImsLog.e("[ISIL] " + str + th.getMessage(), th);
        }
    }

    private static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    private static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }
}
