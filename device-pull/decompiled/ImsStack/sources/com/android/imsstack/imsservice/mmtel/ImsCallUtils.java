package com.android.imsstack.imsservice.mmtel;

import android.os.Bundle;
import android.telephony.emergency.EmergencyNumber;
import android.telephony.ims.ImsCallProfile;
import android.telephony.ims.ImsReasonInfo;
import android.telephony.ims.ImsStreamMediaProfile;
import android.text.TextUtils;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.core.agents.TelephonyInterface;
import com.android.imsstack.core.config.CarrierConfig;
import com.android.imsstack.enabler.mtc.CallInfo;
import com.android.imsstack.enabler.mtc.CallReasonInfo;
import com.android.imsstack.enabler.mtc.IServiceStateTracker;
import com.android.imsstack.enabler.mtc.IncomingMtcCall;
import com.android.imsstack.enabler.mtc.MediaInfo;
import com.android.imsstack.enabler.mtc.MtcCallInfo;
import com.android.imsstack.enabler.mtc.MtcCallUtils;
import com.android.imsstack.enabler.mtc.SuppInfo;
import com.android.imsstack.enabler.mtc.SuppServiceUtils;
import com.android.imsstack.imsservice.mmtel.base.ICallContext;
import com.android.imsstack.util.ImsLog;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.function.IntPredicate;

/* JADX INFO: loaded from: classes.dex */
public abstract class ImsCallUtils {
    private static final LinkedHashMap sMtcReasonToImsReason;
    private static final LinkedHashMap sUserStatusToString;

    public static char convertIntToDtmfDigit(int i) {
        if (i < 10) {
            return (char) (i + 48);
        }
        if (i == 10) {
            return '*';
        }
        if (i == 11) {
            return '#';
        }
        return (char) i;
    }

    public static int getDisconnectedCauseFromUserStatus(int i) {
        if (i < 21 || i > 30) {
            return 0;
        }
        return i;
    }

    private static int getOIRTypeFromTIPType(int i) {
        if (i != 1) {
            return i != 2 ? 0 : 1;
        }
        return 2;
    }

    private static int getOIVerStatusFromCallingNumVerificationType(int i) {
        if (i == 0) {
            return 0;
        }
        int i2 = 1;
        if (i != 1) {
            i2 = 2;
            if (i != 2) {
                return -1;
            }
        }
        return i2;
    }

    public static int getProfileCallTypeFromCallInfo(boolean z, int i) {
        return (i == 1 || (i != 2 && (i == 3 || i != 4))) ? 2 : 4;
    }

    public static int getRejectCallReasonInfoCodeFromImsReasonInfo(int i) {
        if (i == 112) {
            return 505;
        }
        if (i == 511) {
            return 511;
        }
        switch (i) {
            case 141:
                return 141;
            case 142:
                return 142;
            case 143:
                return 504;
            default:
                switch (i) {
                    case 502:
                        return 502;
                    case 503:
                        return 503;
                    case 504:
                        return 504;
                    case 505:
                        return 505;
                    default:
                        return 0;
                }
        }
    }

    private static int getSuppInfoTypeForOIR(int i) {
        if (i == 0) {
            return 1;
        }
        if (i != 1) {
            return i != 2 ? -1 : 3;
        }
        return 2;
    }

    public static int getTerminateCallReasonInfoCodeFromImsReasonInfo(int i) {
        int i2 = 111;
        if (i != 111) {
            i2 = 112;
            if (i != 112) {
                if (i == 143 || i == 501 || i == 504) {
                    return 501;
                }
                if (i != 505) {
                    return 0;
                }
            }
        }
        return i2;
    }

    public static boolean isVideoCall(int i) {
        return i == 3 || i == 4 || i == 5 || i == 6 || i == 7;
    }

    public static boolean isVoiceCall(int i) {
        return i == 1 || i == 2;
    }

    public static ImsCallProfile cloneCallProfile(ImsCallProfile imsCallProfile) {
        ImsCallProfile imsCallProfile2 = new ImsCallProfile(imsCallProfile.getServiceType(), imsCallProfile.getCallType());
        imsCallProfile2.setCallRestrictCause(imsCallProfile.getRestrictCause());
        imsCallProfile2.setCallerNumberVerificationStatus(imsCallProfile.getCallerNumberVerificationStatus());
        imsCallProfile2.setEmergencyServiceCategories(imsCallProfile.getEmergencyServiceCategories());
        imsCallProfile2.setEmergencyUrns(imsCallProfile.getEmergencyUrns());
        imsCallProfile2.setEmergencyCallRouting(imsCallProfile.getEmergencyCallRouting());
        imsCallProfile2.setEmergencyCallTesting(imsCallProfile.isEmergencyCallTesting());
        imsCallProfile2.setHasKnownUserIntentEmergency(imsCallProfile.hasKnownUserIntentEmergency());
        imsCallProfile2.updateCallExtras(imsCallProfile);
        imsCallProfile2.getMediaProfile().copyFrom(imsCallProfile.getMediaProfile());
        return imsCallProfile2;
    }

    public static ImsCallProfile createCallProfile(int i, int i2, int i3, int i4, int i5, int i6) {
        ImsCallProfile imsCallProfile = new ImsCallProfile(i, i2);
        ImsCallMediaUtils.setMediaProfile(imsCallProfile.getMediaProfile(), i3, i4, i5, i6);
        return imsCallProfile;
    }

    public static ImsCallProfile createCallProfile(int i, int i2, int i3, int i4, int i5, int i6, int i7) {
        ImsCallProfile imsCallProfile = new ImsCallProfile(i, i2);
        ImsCallMediaUtils.setMediaProfile(imsCallProfile.getMediaProfile(), i3, i4, i5, i6, i7);
        return imsCallProfile;
    }

    public static ImsCallProfile createCallProfileFromCallInfo(ICallContext iCallContext, CallInfo callInfo, MediaInfo mediaInfo) {
        int profileCallTypeFromCallInfo = getProfileCallTypeFromCallInfo(callInfo);
        int serviceType = MtcCallInfo.getServiceType(callInfo);
        int i = 1;
        if (serviceType != 1) {
            i = 2;
            if (serviceType != 2) {
                i = 0;
            }
        }
        ImsStreamMediaProfile mediaProfileFromMediaInfo = ImsCallMediaUtils.getMediaProfileFromMediaInfo(mediaInfo);
        if (profileCallTypeFromCallInfo == 4) {
            profileCallTypeFromCallInfo = ImsCallMediaUtils.getVideoCallType(mediaProfileFromMediaInfo);
        }
        ImsCallMediaUtils.updateMediaProfileFromMediaInfoForAudioCodecAttributes(mediaProfileFromMediaInfo, mediaInfo);
        ImsCallProfile imsCallProfile = new ImsCallProfile(i, profileCallTypeFromCallInfo, new Bundle(), mediaProfileFromMediaInfo);
        imsCallProfile.setCallExtraBoolean("android.telephony.ims.extra.CONFERENCE", MtcCallInfo.isConference(callInfo));
        imsCallProfile.setCallExtraBoolean("call_mode_changeable", MtcCallInfo.isVideoCapable(callInfo));
        imsCallProfile.setCallExtraBoolean("android.telephony.ims.extra.IS_CROSS_SIM_CALL", MtcCallInfo.isCrossSim(callInfo));
        imsCallProfile.setCallExtraInt("android.telephony.ims.extra.CALL_NETWORK_TYPE", MtcCallInfo.getRatType(callInfo));
        boolean zIsAudioHDQuality = MtcCallUtils.isAudioHDQuality(mediaInfo.audioQuality);
        boolean zIsAudioUHDQuality = MtcCallUtils.isAudioUHDQuality(mediaInfo.audioQuality);
        if (zIsAudioHDQuality || zIsAudioUHDQuality) {
            imsCallProfile.setCallRestrictCause(0);
        } else {
            imsCallProfile.setCallRestrictCause(3);
        }
        imsCallProfile.setCallExtraBoolean("rtt_avail", callInfo.rttCapable);
        return getSanitizedCallProfileForVideoDirection(imsCallProfile);
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0021 A[PHI: r3
      0x0021: PHI (r3v4 int) = (r3v0 int), (r3v1 int), (r3v2 int), (r3v3 int) binds: [B:6:0x001f, B:11:0x0028, B:14:0x002c, B:17:0x0030] A[DONT_GENERATE, DONT_INLINE]] */
    public static ImsCallProfile createCallProfileFromIncomingCallInfo(ICallContext iCallContext, IncomingMtcCall incomingMtcCall) {
        if (incomingMtcCall == null) {
            return new ImsCallProfile();
        }
        ImsCallProfile imsCallProfileCreateCallProfileFromCallInfo = createCallProfileFromCallInfo(iCallContext, incomingMtcCall.callInfo, incomingMtcCall.mediaInfo);
        int i = 0;
        imsCallProfileCreateCallProfileFromCallInfo.setCallExtraBoolean("vms", false);
        imsCallProfileCreateCallProfileFromCallInfo.setCallExtraBoolean("conference_avail", false);
        int i2 = incomingMtcCall.OIPType;
        int i3 = 1;
        if (i2 == 2) {
            i = i3;
        } else if (i2 == 1) {
            i = 2;
        } else {
            i3 = 3;
            if (i2 == 3) {
                i = i3;
            } else {
                i3 = 4;
                if (i2 == 4) {
                    i = i3;
                } else {
                    i3 = 5;
                    if (i2 == 5) {
                        i = i3;
                    }
                }
            }
        }
        imsCallProfileCreateCallProfileFromCallInfo.setCallExtraInt("oir", i);
        imsCallProfileCreateCallProfileFromCallInfo.setCallExtraInt("cnap", i);
        imsCallProfileCreateCallProfileFromCallInfo.setCallExtra("oi", incomingMtcCall.callerPartyNum);
        if (!TextUtils.isEmpty(incomingMtcCall.calleePartyNum)) {
            imsCallProfileCreateCallProfileFromCallInfo.setCallExtra("ChildNum", incomingMtcCall.calleePartyNum);
        }
        imsCallProfileCreateCallProfileFromCallInfo.setCallExtra("android.telephony.ims.extra.CALL_DISCONNECT_CAUSE", Integer.toString(getCodeFromCallReasonInfo(incomingMtcCall.rejectedReason)));
        updateCallProfileForEmergency(imsCallProfileCreateCallProfileFromCallInfo, incomingMtcCall.callInfo);
        updateCallProfileFromCallInfo(iCallContext, imsCallProfileCreateCallProfileFromCallInfo, incomingMtcCall.callInfo);
        updateCallProfileFromSuppInfo(iCallContext, imsCallProfileCreateCallProfileFromCallInfo, incomingMtcCall.suppInfo);
        return imsCallProfileCreateCallProfileFromCallInfo;
    }

    public static Bundle createConferenceParticipant(String str, String str2, String str3, String str4, int i, int i2) {
        Bundle bundle = new Bundle();
        bundle.putString("status", str4);
        bundle.putString("user", str);
        bundle.putString("endpoint", str2);
        bundle.putString("display-text", str3);
        bundle.putInt("sipstatuscode", i);
        bundle.putInt("disconnected_cause", i2);
        return bundle;
    }

    public static ImsCallProfile getSanitizedCallProfileForVideoDirection(ImsCallProfile imsCallProfile) {
        if (imsCallProfile == null) {
            return null;
        }
        ImsStreamMediaProfile mediaProfile = imsCallProfile.getMediaProfile();
        if (mediaProfile == null || mediaProfile.getVideoDirection() != 0) {
            return imsCallProfile;
        }
        ImsCallProfile imsCallProfileCloneCallProfile = cloneCallProfile(imsCallProfile);
        imsCallProfileCloneCallProfile.getMediaProfile().copyFrom(new ImsStreamMediaProfile(mediaProfile.getAudioQuality(), mediaProfile.getAudioDirection(), mediaProfile.getVideoQuality(), -1, mediaProfile.getRttMode()));
        return imsCallProfileCloneCallProfile;
    }

    public static ImsReasonInfo createImsReasonInfo(CallReasonInfo callReasonInfo) {
        return new ImsReasonInfo(getCodeFromCallReasonInfo(callReasonInfo.mCode), getExtraCodeFromCallReasonInfo(callReasonInfo.mCode, callReasonInfo.mExtraCode), callReasonInfo.mExtraMessage);
    }

    public static ImsReasonInfo createImsReasonInfo(int i) {
        return createImsReasonInfo(i, "");
    }

    public static ImsReasonInfo createImsReasonInfo(int i, String str) {
        return createImsReasonInfo(i, 0, str);
    }

    public static ImsReasonInfo createImsReasonInfo(int i, int i2, String str) {
        return new ImsReasonInfo(i, i2, str);
    }

    public static SuppInfo createSuppInfoFromCallProfile(ICallContext iCallContext, ImsCallProfile imsCallProfile, String str, String str2) {
        SuppInfo suppInfo = new SuppInfo();
        int suppInfoTypeForOIR = getSuppInfoTypeForOIR(imsCallProfile.getCallExtraInt("oir", -1));
        if (suppInfoTypeForOIR != -1) {
            suppInfo.addServiceInt(0, suppInfoTypeForOIR);
        }
        Bundle bundle = imsCallProfile.getCallExtras().getBundle("android.telephony.ims.extra.OEM_EXTRAS");
        int callExtraInt = getCallExtraInt(imsCallProfile, bundle, "cnap", -1);
        if (callExtraInt != -1 && callExtraInt != 1) {
            String callExtra = getCallExtra(imsCallProfile, bundle, "cna", "");
            if (!TextUtils.isEmpty(callExtra)) {
                suppInfo.addServiceStr(1, callExtra);
            }
        }
        boolean callExtraBoolean = imsCallProfile.getCallExtraBoolean("CallPull", false);
        String sosUrnFromECallServiceCategory = null;
        sosUrnFromECallServiceCategory = null;
        if (callExtraBoolean) {
            suppInfo.addService(10, callExtraBoolean, imsCallProfile.getProprietaryCallExtras().getInt("android.telephony.ImsExternalCallTracker.extra.EXTERNAL_CALL_ID", -1), null);
        }
        if (isEmergencyCall(imsCallProfile)) {
            if (imsCallProfile.isEmergencyCallTesting()) {
                ImsLog.d("Omit TYPE_TARGET_URI");
            } else {
                List emergencyUrns = imsCallProfile.getEmergencyUrns();
                if (emergencyUrns.isEmpty()) {
                    int emergencyRoutingFromCallProfile = getEmergencyRoutingFromCallProfile(imsCallProfile);
                    if (str != null && !str.isEmpty()) {
                        emergencyRoutingFromCallProfile = maybeUpdateEmergencyRouting(iCallContext, emergencyRoutingFromCallProfile, str, str2);
                    }
                    if (emergencyRoutingFromCallProfile != 2) {
                        ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, iCallContext.getSlotId());
                        CarrierConfig carrierConfig = configInterface != null ? configInterface.getCarrierConfig() : null;
                        sosUrnFromECallServiceCategory = getSosUrnFromECallServiceCategory(resolveEmergencyServiceCategory(iCallContext, str, str2, imsCallProfile), carrierConfig != null ? carrierConfig.getIntArray("imsemergency.policy_for_emergency_urn_int_array") : null, iCallContext);
                    }
                } else {
                    sosUrnFromECallServiceCategory = (String) emergencyUrns.get(0);
                }
            }
            if (sosUrnFromECallServiceCategory != null) {
                suppInfo.addServiceStr(6, sosUrnFromECallServiceCategory);
            }
        }
        ImsSuppInfoUtils.addSuppInfoForIms(iCallContext, imsCallProfile, suppInfo);
        ImsSuppInfoUtils.addSuppInfoForCallComposer(imsCallProfile, suppInfo);
        return suppInfo;
    }

    public static int getEmergencyRoutingFromCallProfile(ImsCallProfile imsCallProfile) {
        return imsCallProfile.getEmergencyCallRouting();
    }

    public static String getCallExtraFromOemExtras(ImsCallProfile imsCallProfile, String str, String str2) {
        return getCallExtra(imsCallProfile, imsCallProfile.getCallExtras().getBundle("android.telephony.ims.extra.OEM_EXTRAS"), str, str2);
    }

    public static int getCallTypeFromProfile(int i, boolean z) {
        if (isVoiceCall(i)) {
            return !z ? 1 : 3;
        }
        if (isVideoCall(i)) {
            return !z ? 2 : 4;
        }
        return 1;
    }

    public static String getSosUrnFromECallServiceCategory(int i, int[] iArr, ICallContext iCallContext) {
        if (shouldUseGenericUrn(i, iArr, iCallContext)) {
            return "urn:service:sos";
        }
        if ((i == 0 && containsPolicy(iArr, 2)) || (i & 1) != 0) {
            return "urn:service:sos.police";
        }
        if ((i & 2) != 0) {
            return "urn:service:sos.ambulance";
        }
        if ((i & 4) != 0) {
            return "urn:service:sos.fire";
        }
        if ((i & 8) != 0) {
            return "urn:service:sos.marine";
        }
        if ((i & 16) != 0) {
            return "urn:service:sos.mountain";
        }
        if ((i & 32) != 0) {
            return "urn:service:sos.ecall.manual";
        }
        return (i & 64) != 0 ? "urn:service:sos.ecall.automatic" : "urn:service:sos";
    }

    public static void setSosUrnFromCallReasonInfo(CallReasonInfo callReasonInfo, ImsCallProfile imsCallProfile) {
        int i = 0;
        String str = "urn:service:sos";
        switch (callReasonInfo.mExtraCode) {
            case 1:
                str = "urn:service:sos.police";
                i = 1;
                break;
            case 2:
                str = "urn:service:sos.ambulance";
                i = 2;
                break;
            case 3:
                str = "urn:service:sos.fire";
                i = 4;
                break;
            case 4:
                str = "urn:service:sos.marine";
                i = 8;
                break;
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                str = "urn:service:sos.mountain";
                i = 16;
                break;
            case 6:
                str = "urn:service:sos.ecall.manual";
                i = 32;
                break;
            case 7:
                str = "urn:service:sos.ecall.automatic";
                i = 64;
                break;
            case 8:
            case 9:
                if (callReasonInfo.mExtraMessage.length() > 0) {
                    str = callReasonInfo.mExtraMessage;
                }
                break;
        }
        LinkedList linkedList = new LinkedList();
        linkedList.add(str);
        imsCallProfile.setEmergencyUrns(linkedList);
        imsCallProfile.setEmergencyServiceCategories(i);
    }

    public static int maybeUpdateEmergencyRouting(ICallContext iCallContext, int i, String str, String str2) {
        if (i == 0) {
            IServiceStateTracker serviceStateTracker = iCallContext.getServiceStateTracker();
            if (!isFromNetworkOrSim(iCallContext, str) && isDynamicRoutingNumber(iCallContext, str, str2) && serviceStateTracker.isServiceRegistered(1)) {
                ImsLog.d("update to EMERGENCY_CALL_ROUTING_NORMAL");
                return 2;
            }
        }
        return i;
    }

    public static String getStringFromUserStatus(int i) {
        String str = (String) sUserStatusToString.get(Integer.valueOf(i));
        return str != null ? str : "";
    }

    public static int getExtraCodeFromCallReasonInfo(int i, int i2) {
        if (MtcCallUtils.isCallTerminatedByCSRetry(i) && i2 == 2) {
            return 2;
        }
        if (i2 > 0) {
            return i2;
        }
        return 0;
    }

    public static int getCodeFromCallReasonInfo(int i) {
        Integer num = (Integer) sMtcReasonToImsReason.get(Integer.valueOf(i));
        if (num != null) {
            return num.intValue();
        }
        return 0;
    }

    public static int getProfileCallTypeFromCallInfo(CallInfo callInfo) {
        return getProfileCallTypeFromCallInfo(MtcCallInfo.isVideoCapable(callInfo), MtcCallInfo.getCallType(callInfo));
    }

    public static boolean isCallTypeChanged(int i, int i2) {
        if (isVoiceCall(i) && isVideoCall(i2)) {
            return true;
        }
        return isVideoCall(i) && isVoiceCall(i2);
    }

    public static boolean isCallTypeChanged(ImsCallProfile imsCallProfile, CallInfo callInfo) {
        if (imsCallProfile == null || callInfo == null) {
            return false;
        }
        return isCallTypeChanged(imsCallProfile.getCallType(), getProfileCallTypeFromCallInfo(callInfo));
    }

    public static boolean isCsSilentRedialRequired(ImsReasonInfo imsReasonInfo) {
        return imsReasonInfo.getCode() == 146 && imsReasonInfo.getExtraCode() == 2;
    }

    public static boolean isEmergencyCall(ImsCallProfile imsCallProfile) {
        return imsCallProfile.getServiceType() == 2 || imsCallProfile.getCallExtraBoolean("e_call", false);
    }

    public static boolean isAlternateEmergencyCall(CallReasonInfo callReasonInfo) {
        return callReasonInfo.mCode == 1514;
    }

    public static boolean isVideoProfileChanged(ImsCallProfile imsCallProfile, CallInfo callInfo, MediaInfo mediaInfo) {
        if (imsCallProfile == null || callInfo == null || !isVideoCall(imsCallProfile.getCallType()) || !isVideoCall(getProfileCallTypeFromCallInfo(callInfo))) {
            return false;
        }
        return ImsCallMediaUtils.isVideoProfileChanged(imsCallProfile.getMediaProfile(), mediaInfo);
    }

    public static void setCallExtraIfPresent(ImsCallProfile imsCallProfile, String str, int i, ImsCallProfile imsCallProfile2) {
        if (imsCallProfile == null || imsCallProfile2 == null || !imsCallProfile.getCallExtras().containsKey(str)) {
            return;
        }
        if (i == 0) {
            imsCallProfile2.setCallExtraInt(str, imsCallProfile.getCallExtraInt(str));
        } else if (i == 2) {
            imsCallProfile2.setCallExtraBoolean(str, imsCallProfile.getCallExtraBoolean(str));
        } else {
            imsCallProfile2.setCallExtra(str, imsCallProfile.getCallExtra(str));
        }
    }

    public static void updateCallProfileForEmergency(ImsCallProfile imsCallProfile, CallInfo callInfo) {
        imsCallProfile.setCallExtraBoolean("e_call", MtcCallInfo.getServiceType(callInfo) == 2);
    }

    public static void updateCallProfileFromCallInfo(ICallContext iCallContext, ImsCallProfile imsCallProfile, CallInfo callInfo) {
        imsCallProfile.setCallExtraBoolean("android.telephony.ims.extra.CONFERENCE", MtcCallInfo.isConference(callInfo));
        imsCallProfile.setCallExtraBoolean("call_mode_changeable", MtcCallInfo.isVideoCapable(callInfo));
        imsCallProfile.setCallExtra("ussd", MtcCallInfo.isUssi(callInfo) ? "true" : "false");
        imsCallProfile.setCallExtraBoolean("rtt_avail", MtcCallInfo.isRttCapable(callInfo));
        imsCallProfile.setCallExtraBoolean("android.telephony.ims.extra.IS_CROSS_SIM_CALL", MtcCallInfo.isCrossSim(callInfo));
        imsCallProfile.setCallExtraInt("android.telephony.ims.extra.CALL_NETWORK_TYPE", MtcCallInfo.getRatType(callInfo));
        int profileCallTypeFromCallInfo = getProfileCallTypeFromCallInfo(callInfo);
        if (imsCallProfile.getCallType() != profileCallTypeFromCallInfo) {
            imsCallProfile.updateCallType(new ImsCallProfile(imsCallProfile.getServiceType(), profileCallTypeFromCallInfo));
        }
    }

    public static void updateCallProfileOnSessionStarted(ImsCallProfile imsCallProfile, SuppInfo suppInfo) {
        int i;
        String strSubstring;
        String strSubstring2;
        SuppServiceUtils.SuppService service = suppInfo.getService(8);
        if (service == null || (i = service.intValue) == 0) {
            return;
        }
        imsCallProfile.setCallExtraInt("oir", getOIRTypeFromTIPType(i));
        imsCallProfile.setCallExtraInt("cnap", getOIRTypeFromTIPType(service.intValue));
        String str = service.strValue;
        if (str.isEmpty()) {
            strSubstring = "";
            strSubstring2 = "";
        } else {
            int iIndexOf = str.indexOf(",");
            strSubstring = str.substring(0, iIndexOf);
            strSubstring2 = str.substring(iIndexOf + 1, str.length());
        }
        imsCallProfile.setCallExtra("oi", strSubstring);
        imsCallProfile.setCallExtra("cna", strSubstring2);
    }

    public static void updateCallProfileFromSuppInfo(ICallContext iCallContext, ImsCallProfile imsCallProfile, SuppInfo suppInfo) {
        String callExtraNameForString;
        for (SuppServiceUtils.SuppService suppService : suppInfo.getServices()) {
            boolean zIsSuppInfoBoolean = MtcCallUtils.isSuppInfoBoolean(suppService.type);
            int i = suppService.type;
            if (zIsSuppInfoBoolean) {
                String callExtraNameForBoolean = getCallExtraNameForBoolean(iCallContext, i);
                if (callExtraNameForBoolean != null) {
                    imsCallProfile.setCallExtraBoolean(callExtraNameForBoolean, suppService.boolValue);
                }
            } else {
                boolean zIsSuppInfoInt = MtcCallUtils.isSuppInfoInt(i);
                int i2 = suppService.type;
                if (zIsSuppInfoInt) {
                    String callExtraNameForInt = getCallExtraNameForInt(iCallContext, i2);
                    int i3 = suppService.type;
                    int i4 = suppService.intValue;
                    if (i3 == 7) {
                        int oIVerStatusFromCallingNumVerificationType = getOIVerStatusFromCallingNumVerificationType(i4);
                        if (oIVerStatusFromCallingNumVerificationType != -1) {
                            imsCallProfile.setCallerNumberVerificationStatus(oIVerStatusFromCallingNumVerificationType);
                        }
                    } else {
                        imsCallProfile.setCallExtraInt(callExtraNameForInt, i4);
                    }
                } else if (MtcCallUtils.isSuppInfoString(i2) && (callExtraNameForString = getCallExtraNameForString(iCallContext, suppService.type)) != null) {
                    imsCallProfile.setCallExtra(callExtraNameForString, suppService.strValue);
                }
            }
        }
        ImsSuppInfoUtils.addCallExtraForCallComposer(suppInfo, imsCallProfile);
    }

    public static void updateCallProfileFromSuppInfoExtension(ICallContext iCallContext, ImsCallProfile imsCallProfile, SuppInfo suppInfo) {
        ImsSuppInfoUtils.addCallExtraForApp(iCallContext, suppInfo, imsCallProfile);
    }

    public static void updateCallProfileOnSessionProgressing(ICallContext iCallContext, ImsCallProfile imsCallProfile, CallInfo callInfo, SuppInfo suppInfo) {
        imsCallProfile.updateCallType(new ImsCallProfile(imsCallProfile.getServiceType(), getProfileCallTypeFromCallInfo(callInfo)));
    }

    private static String getCallExtra(ImsCallProfile imsCallProfile, Bundle bundle, String str, String str2) {
        if (bundle != null) {
            return bundle.getString(str, str2);
        }
        return imsCallProfile.getCallExtra(str, str2);
    }

    private static int getCallExtraInt(ImsCallProfile imsCallProfile, Bundle bundle, String str, int i) {
        if (bundle != null) {
            return bundle.getInt(str, i);
        }
        return imsCallProfile.getCallExtraInt(str, i);
    }

    private static String getCallExtraNameForBoolean(ICallContext iCallContext, int i) {
        return ImsSuppInfoUtils.getCallExtraNameForBoolean(iCallContext, i);
    }

    private static String getCallExtraNameForInt(ICallContext iCallContext, int i) {
        if (i == 2) {
            return "cdiv_cause";
        }
        return ImsSuppInfoUtils.getCallExtraNameForInt(iCallContext, i);
    }

    private static String getCallExtraNameForString(ICallContext iCallContext, int i) {
        if (i == 1) {
            return "cna";
        }
        if (i == 3) {
            return "cdiv_history";
        }
        return ImsSuppInfoUtils.getCallExtraNameForString(iCallContext, i);
    }

    private static boolean isFromNetworkOrSim(ICallContext iCallContext, String str) {
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, iCallContext.getSlotId());
        if (telephonyInterface == null) {
            return false;
        }
        for (EmergencyNumber emergencyNumber : telephonyInterface.getEmergencyNumberList()) {
            if (emergencyNumber.getNumber().equals(str) && (emergencyNumber.isFromSources(1) || emergencyNumber.isFromSources(2))) {
                ImsLog.d("SIM or NETWORK emergency number");
                return true;
            }
        }
        return false;
    }

    private static boolean isDynamicRoutingNumber(ICallContext iCallContext, String str, String str2) {
        TelephonyInterface telephonyInterface;
        String[] stringArray = ((ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, iCallContext.getSlotId())).getCarrierConfig().getStringArray("imsemergency.dynamic_routing_number_per_plmn_string_array");
        if (stringArray == null || (telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, iCallContext.getSlotId())) == null) {
            return false;
        }
        String networkMnc = telephonyInterface.getNetworkMnc();
        ImsLog.d("isDynamicRoutingNumber :: countryIso=" + str2 + ", mnc=" + networkMnc);
        int length = stringArray.length;
        for (int i = 0; i < length; i++) {
            String[] strArrSplit = stringArray[i].split(",");
            if (strArrSplit != null && strArrSplit.length >= 3 && str2.equals(strArrSplit[0]) && (strArrSplit[1].isEmpty() || networkMnc == null || networkMnc.equals(strArrSplit[1]))) {
                for (int i2 = 2; i2 < strArrSplit.length; i2++) {
                    if (str.equals(strArrSplit[i2])) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /* JADX INFO: renamed from: $r8$lambda$s4el8LMI4PJTHQz-AfcCykXK6nU, reason: not valid java name */
    public static /* synthetic */ boolean m688$r8$lambda$s4el8LMI4PJTHQzAfcCykXK6nU(int i, int i2) {
        return i2 == i;
    }

    private static boolean containsPolicy(int[] iArr, final int i) {
        if (iArr == null) {
            return false;
        }
        return Arrays.stream(iArr).anyMatch(new IntPredicate() { // from class: com.android.imsstack.imsservice.mmtel.ImsCallUtils$$ExternalSyntheticLambda0
            @Override // java.util.function.IntPredicate
            public final boolean test(int i2) {
                return ImsCallUtils.m688$r8$lambda$s4el8LMI4PJTHQzAfcCykXK6nU(i, i2);
            }
        });
    }

    private static int resolveEmergencyServiceCategory(ICallContext iCallContext, String str, String str2, ImsCallProfile imsCallProfile) {
        if (isFromNetworkOrSim(iCallContext, str)) {
            return imsCallProfile.getEmergencyServiceCategories();
        }
        String[] stringArray = ((ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, iCallContext.getSlotId())).getCarrierConfig().getStringArray("imsemergency.emergency_service_category_per_plmn_string_array");
        if (stringArray == null) {
            return imsCallProfile.getEmergencyServiceCategories();
        }
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, iCallContext.getSlotId());
        if (telephonyInterface == null) {
            return imsCallProfile.getEmergencyServiceCategories();
        }
        String networkMnc = telephonyInterface.getNetworkMnc();
        ImsLog.d("resolveEmergencyServiceCategory :: countryIso=" + str2 + ", mnc=" + networkMnc);
        int length = stringArray.length;
        for (int i = 0; i < length; i++) {
            String str3 = stringArray[i];
            String[] strArrSplit = str3.split(",");
            if (strArrSplit.length >= 4 && strArrSplit[0].equals(str2) && strArrSplit[2].equals(str) && (strArrSplit[1].equals("") || strArrSplit[1].equals(networkMnc))) {
                try {
                    return Integer.parseInt(strArrSplit[3]);
                } catch (NumberFormatException e) {
                    ImsLog.e("resolveEmergencyServiceCategory: Failed to parse category: " + str3 + " - " + e);
                }
            }
        }
        return imsCallProfile.getEmergencyServiceCategories();
    }

    public static /* synthetic */ boolean $r8$lambda$LAVFHqGePeumWiuwgtVVXsgGEvI(int i, int i2) {
        return i2 == i;
    }

    protected static boolean containsCategory(int[] iArr, final int i) {
        if (iArr == null) {
            return false;
        }
        return Arrays.stream(iArr).anyMatch(new IntPredicate() { // from class: com.android.imsstack.imsservice.mmtel.ImsCallUtils$$ExternalSyntheticLambda1
            @Override // java.util.function.IntPredicate
            public final boolean test(int i2) {
                return ImsCallUtils.$r8$lambda$LAVFHqGePeumWiuwgtVVXsgGEvI(i, i2);
            }
        });
    }

    protected static boolean shouldUseGenericUrn(int i, int[] iArr, ICallContext iCallContext) {
        ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, iCallContext.getSlotId());
        CarrierConfig carrierConfig = configInterface != null ? configInterface.getCarrierConfig() : null;
        int[] intArray = carrierConfig != null ? carrierConfig.getIntArray("imsemergency.category_for_generic_urn_int_array") : null;
        if (containsPolicy(iArr, 1)) {
            return true;
        }
        if (Integer.bitCount(i) <= 1 || !containsPolicy(iArr, 3)) {
            return containsCategory(intArray, i) && containsPolicy(iArr, 4);
        }
        return true;
    }

    static {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        sMtcReasonToImsReason = linkedHashMap;
        linkedHashMap.put(0, 0);
        linkedHashMap.put(101, 101);
        linkedHashMap.put(102, 102);
        linkedHashMap.put(103, 103);
        linkedHashMap.put(108, 108);
        linkedHashMap.put(111, 111);
        linkedHashMap.put(112, 112);
        linkedHashMap.put(121, 121);
        linkedHashMap.put(122, 122);
        linkedHashMap.put(124, 124);
        linkedHashMap.put(131, 131);
        linkedHashMap.put(132, 132);
        linkedHashMap.put(141, 141);
        linkedHashMap.put(142, 142);
        linkedHashMap.put(143, 143);
        linkedHashMap.put(144, 144);
        linkedHashMap.put(145, 145);
        linkedHashMap.put(146, 146);
        linkedHashMap.put(147, 147);
        linkedHashMap.put(148, 148);
        linkedHashMap.put(149, 149);
        linkedHashMap.put(201, 201);
        linkedHashMap.put(202, 202);
        linkedHashMap.put(203, 203);
        linkedHashMap.put(240, 240);
        linkedHashMap.put(321, 321);
        linkedHashMap.put(331, 331);
        linkedHashMap.put(332, 332);
        linkedHashMap.put(333, 333);
        linkedHashMap.put(334, 334);
        linkedHashMap.put(335, 335);
        linkedHashMap.put(336, 336);
        linkedHashMap.put(337, 337);
        linkedHashMap.put(338, 338);
        linkedHashMap.put(339, 339);
        linkedHashMap.put(340, 340);
        linkedHashMap.put(341, 341);
        linkedHashMap.put(342, 342);
        linkedHashMap.put(343, 343);
        linkedHashMap.put(351, 351);
        linkedHashMap.put(352, 352);
        linkedHashMap.put(353, 353);
        linkedHashMap.put(354, 354);
        linkedHashMap.put(361, 361);
        linkedHashMap.put(362, 362);
        linkedHashMap.put(363, 363);
        linkedHashMap.put(364, 364);
        linkedHashMap.put(366, 366);
        linkedHashMap.put(367, 367);
        linkedHashMap.put(368, 368);
        linkedHashMap.put(369, 369);
        linkedHashMap.put(370, 370);
        linkedHashMap.put(371, 371);
        linkedHashMap.put(372, 372);
        linkedHashMap.put(373, 373);
        linkedHashMap.put(374, 374);
        linkedHashMap.put(376, 376);
        linkedHashMap.put(377, 377);
        linkedHashMap.put(378, 378);
        linkedHashMap.put(401, 401);
        linkedHashMap.put(402, 402);
        linkedHashMap.put(403, 403);
        linkedHashMap.put(404, 404);
        linkedHashMap.put(501, 501);
        linkedHashMap.put(502, 502);
        linkedHashMap.put(503, 503);
        linkedHashMap.put(504, 504);
        linkedHashMap.put(505, 505);
        linkedHashMap.put(506, 506);
        linkedHashMap.put(510, 510);
        linkedHashMap.put(511, 511);
        linkedHashMap.put(512, 512);
        linkedHashMap.put(1517, 1517);
        linkedHashMap.put(902, 902);
        linkedHashMap.put(1014, 1014);
        linkedHashMap.put(1015, 1015);
        linkedHashMap.put(1016, 1016);
        linkedHashMap.put(1017, 1017);
        linkedHashMap.put(1201, 1201);
        linkedHashMap.put(1202, 1202);
        linkedHashMap.put(1203, 1203);
        linkedHashMap.put(1403, 1403);
        linkedHashMap.put(1404, 1404);
        linkedHashMap.put(1407, 1407);
        linkedHashMap.put(1500, 1500);
        linkedHashMap.put(1502, 1502);
        linkedHashMap.put(1503, 1503);
        linkedHashMap.put(1512, 1512);
        linkedHashMap.put(1513, 1513);
        linkedHashMap.put(1514, 1514);
        linkedHashMap.put(1600, 1600);
        linkedHashMap.put(1601, 1601);
        linkedHashMap.put(1602, 1602);
        linkedHashMap.put(1604, 1604);
        linkedHashMap.put(1605, 1605);
        linkedHashMap.put(1606, 1606);
        linkedHashMap.put(1607, 1607);
        linkedHashMap.put(1608, 1608);
        linkedHashMap.put(1609, 1609);
        linkedHashMap.put(1610, 1610);
        linkedHashMap.put(1611, 1611);
        linkedHashMap.put(1612, 1612);
        linkedHashMap.put(1613, 1613);
        linkedHashMap.put(1615, 1615);
        linkedHashMap.put(1616, 1616);
        linkedHashMap.put(1618, 1618);
        linkedHashMap.put(1621, 1621);
        linkedHashMap.put(1622, 1622);
        linkedHashMap.put(61443, 61443);
        LinkedHashMap linkedHashMap2 = new LinkedHashMap();
        sUserStatusToString = linkedHashMap2;
        linkedHashMap2.put(1, "pending");
        linkedHashMap2.put(2, "connected");
        linkedHashMap2.put(3, "disconnected");
        linkedHashMap2.put(4, "on-hold");
        linkedHashMap2.put(5, "muted-via-focus");
        linkedHashMap2.put(6, "pending");
        linkedHashMap2.put(7, "alerting");
        linkedHashMap2.put(8, "dialing-in");
        linkedHashMap2.put(9, "dialing-out");
        linkedHashMap2.put(10, "disconnecting");
        linkedHashMap2.put(20, "disconnected");
        linkedHashMap2.put(21, "disconnected");
        linkedHashMap2.put(22, "disconnected");
        linkedHashMap2.put(23, "disconnected");
        linkedHashMap2.put(24, "disconnected");
        linkedHashMap2.put(25, "disconnected");
        linkedHashMap2.put(26, "disconnected");
        linkedHashMap2.put(27, "disconnected");
        linkedHashMap2.put(28, "disconnected");
        linkedHashMap2.put(29, "disconnected");
        linkedHashMap2.put(30, "disconnected");
    }
}
