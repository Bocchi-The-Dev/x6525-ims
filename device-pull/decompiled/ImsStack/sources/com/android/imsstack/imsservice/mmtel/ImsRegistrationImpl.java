package com.android.imsstack.imsservice.mmtel;

import android.net.Uri;
import android.telephony.ims.ImsReasonInfo;
import android.telephony.ims.ImsRegistrationAttributes;
import android.telephony.ims.stub.ImsRegistrationImplBase;
import android.util.Pair;
import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.enabler.aos.IAosRegistration;
import com.android.imsstack.enabler.aos.IAosRegistrationListener;
import com.android.imsstack.util.ImsLog;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class ImsRegistrationImpl extends ImsRegistrationImplBase {
    ImsRegistrationTracker mRegTracker;

    public void setRegistrationTracker(ImsRegistrationTracker imsRegistrationTracker) {
        this.mRegTracker = imsRegistrationTracker;
    }

    public void notifyRegistered(int i, int i2, Set set) {
        logi("notifyRegistered: [" + IAosRegistrationListener.RegistrationType.toString(i) + "]" + set);
        ImsRegistrationAttributes.Builder featureTags = new ImsRegistrationAttributes.Builder(i2).setFeatureTags(set);
        if (i == 1) {
            featureTags.setFlagRegistrationTypeEmergency();
        } else if (i == 2) {
            featureTags.setFlagRegistrationTypeEmergency();
            featureTags.setFlagVirtualRegistrationForEmergencyCall();
        }
        onRegistered(featureTags.build());
    }

    public void notifyRegistering(int i, int i2, Set set) {
        logi("notifyRegistering: [" + IAosRegistrationListener.RegistrationType.toString(i) + "]" + set);
        ImsRegistrationAttributes.Builder featureTags = new ImsRegistrationAttributes.Builder(i2).setFeatureTags(set);
        if (i == 1) {
            featureTags.setFlagRegistrationTypeEmergency();
        } else if (i == 2) {
            featureTags.setFlagRegistrationTypeEmergency();
            featureTags.setFlagVirtualRegistrationForEmergencyCall();
        }
        onRegistering(featureTags.build());
    }

    public void notifyDeregistered(int i, int i2, IAosRegistrationListener.ReasonCode reasonCode, String str, int i3) {
        logi("notifyDeregistered: [" + IAosRegistrationListener.RegistrationType.toString(i) + "]");
        if (i == 0) {
            onDeregistered(getReasonInfo(reasonCode, str, i3), getSuggestedAction(reasonCode), i2);
            return;
        }
        ImsRegistrationAttributes.Builder flagRegistrationTypeEmergency = new ImsRegistrationAttributes.Builder(i2).setFlagRegistrationTypeEmergency();
        if (i == 2) {
            flagRegistrationTypeEmergency.setFlagVirtualRegistrationForEmergencyCall();
        }
        onDeregistered(getReasonInfo(reasonCode, str, i3), 0, flagRegistrationTypeEmergency.build());
    }

    public void notifyTechnologyChangeFailed(int i, int i2, IAosRegistrationListener.ReasonCode reasonCode, String str) {
        logi("notifyTechnologyChangeFailed: [" + IAosRegistrationListener.RegistrationType.toString(i) + "]");
        if (i == 0) {
            onTechnologyChangeFailed(i2, getReasonInfo(reasonCode, str, 0));
        } else if (i == 1) {
            onTechnologyChangeFailed(getReasonInfo(reasonCode, str, 0), new ImsRegistrationAttributes.Builder(i2).setFlagRegistrationTypeEmergency().build());
        }
    }

    public void notifyAssociatedUriChanged(Uri[] uriArr) {
        onSubscriberAssociatedUriChanged(uriArr);
    }

    protected ImsReasonInfo getReasonInfo(IAosRegistrationListener.ReasonCode reasonCode, String str, int i) {
        Pair imsReasonPair = IAosRegistrationListener.ReasonCodeMap.getImsReasonPair(reasonCode, i);
        int iIntValue = ((Integer) imsReasonPair.first).intValue();
        int iIntValue2 = ((Integer) imsReasonPair.second).intValue();
        if (str == null || str.trim().isEmpty()) {
            str = null;
        }
        return new ImsReasonInfo(iIntValue, iIntValue2, str);
    }

    /* JADX INFO: renamed from: com.android.imsstack.imsservice.mmtel.ImsRegistrationImpl$1, reason: invalid class name */
    abstract /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$ReasonCode;

        static {
            int[] iArr = new int[IAosRegistrationListener.ReasonCode.values().length];
            $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$ReasonCode = iArr;
            try {
                iArr[IAosRegistrationListener.ReasonCode.PLMN_BLOCK.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$ReasonCode[IAosRegistrationListener.ReasonCode.PLMN_BLOCK_WITH_TIMEOUT.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$ReasonCode[IAosRegistrationListener.ReasonCode.PLMN_BLOCK_WITH_TIMEOUT_BY_VOPS_NOT_SUPPORTED.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$ReasonCode[IAosRegistrationListener.ReasonCode.PLMN_BLOCK_WITH_TIMEOUT_BY_SSAC_BARRED.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$ReasonCode[IAosRegistrationListener.ReasonCode.RAT_BLOCK.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$ReasonCode[IAosRegistrationListener.ReasonCode.CLEAR_RAT_BLOCKS.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
        }
    }

    private int getSuggestedAction(IAosRegistrationListener.ReasonCode reasonCode) {
        logi("getSuggestedAction for reason:" + reasonCode.toString());
        switch (AnonymousClass1.$SwitchMap$com$android$imsstack$enabler$aos$IAosRegistrationListener$ReasonCode[reasonCode.ordinal()]) {
            case 1:
                return 1;
            case 2:
            case 3:
            case 4:
                return 2;
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                return 3;
            case 6:
                return 4;
            default:
                return 0;
        }
    }

    public void updateSipDelegateRegistration() {
        logi("updateSipDelegateRegistration");
        ImsRegistrationTracker imsRegistrationTracker = this.mRegTracker;
        if (imsRegistrationTracker != null) {
            imsRegistrationTracker.updateSipDelegateRegistration();
        }
    }

    public void triggerSipDelegateDeregistration() {
        logi("triggerSipDelegateDeregistration");
        ImsRegistrationTracker imsRegistrationTracker = this.mRegTracker;
        if (imsRegistrationTracker != null) {
            imsRegistrationTracker.triggerSipDelegateDeregistration();
        }
    }

    public void triggerFullNetworkRegistration(int i, String str) {
        logi("triggerFullNetworkRegistration for sip reason:" + str);
        ImsRegistrationTracker imsRegistrationTracker = this.mRegTracker;
        if (imsRegistrationTracker != null) {
            imsRegistrationTracker.triggerFullNetworkRegistration(i, str);
        }
    }

    public void triggerDeregistration(int i) {
        ImsRegistrationTracker imsRegistrationTracker = this.mRegTracker;
        if (imsRegistrationTracker != null) {
            imsRegistrationTracker.onDeregistrationTriggered(convertToAosReasonCause(i));
        }
    }

    private int convertToAosReasonCause(int i) {
        switch (i) {
            case 1:
                return IAosRegistration.Cause.RADIO_SIM_REMOVED.getValue();
            case 2:
                return IAosRegistration.Cause.RADIO_SIM_REFRESH.getValue();
            case 3:
                return IAosRegistration.Cause.RADIO_ALLOWED_NETWORK_TYPES_CHANGED.getValue();
            case 4:
                return IAosRegistration.Cause.NON_IMS_CAPABLE_NETWORK.getValue();
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                return IAosRegistration.Cause.RADIO_POWER_OFF.getValue();
            case 6:
                return IAosRegistration.Cause.HANDOVER_FAILED.getValue();
            case 7:
                return IAosRegistration.Cause.VOPS_NOT_SUPPORTED.getValue();
            default:
                return IAosRegistration.Cause.UNKNOWN.getValue();
        }
    }

    private static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }
}
