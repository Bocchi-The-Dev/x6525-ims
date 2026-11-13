package com.android.imsstack.enabler.mtc;

import android.os.PersistableBundle;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import java.util.Arrays;
import java.util.function.IntPredicate;

/* JADX INFO: loaded from: classes.dex */
public abstract class CallFeature {
    public static boolean isVideoHevcSupported(int i) {
        return false;
    }

    public static boolean isAudioEvsSupported(int i) {
        int[] intArray;
        PersistableBundle bundle = getConfigInterface(i).getCarrierConfig().getBundle("imsvoice.audio_codec_capability_payload_types_bundle");
        return (bundle == null || (intArray = bundle.getIntArray("imsvoice.evs_payload_type_int_array")) == null || intArray.length <= 0) ? false : true;
    }

    public static boolean isCallHoldUsingInactive(int i) {
        return getConfigInterface(i).getCarrierConfig().getBoolean("imsvoice.audio_hold_with_direction_inactive_bool");
    }

    public static boolean isIncomingResumeEventSupported(int i) {
        return getConfigInterface(i).getCarrierConfig().getBoolean("imsvoice.incoming_resume_event_support_bool");
    }

    public static boolean isSrvccSupported(int i) {
        int[] intArray = getConfigInterface(i).getCarrierConfig().getIntArray("imsvoice.srvcc_type_int_array");
        if (intArray != null) {
            return Arrays.stream(intArray).anyMatch(new IntPredicate() { // from class: com.android.imsstack.enabler.mtc.CallFeature$$ExternalSyntheticLambda0
                @Override // java.util.function.IntPredicate
                public final boolean test(int i2) {
                    return CallFeature.$r8$lambda$Zp4jhh4SgiJPbInT0OtBnMxF8FU(i2);
                }
            });
        }
        return false;
    }

    public static /* synthetic */ boolean $r8$lambda$Zp4jhh4SgiJPbInT0OtBnMxF8FU(int i) {
        return i == 0;
    }

    public static boolean isTtySupported(int i) {
        return getConfigInterface(i).getCarrierConfig().getBoolean("carrier_volte_tty_supported_bool", false);
    }

    public static boolean isVideoDirectionInactiveOnVideoCallHold(int i) {
        return getConfigInterface(i).getCarrierConfig().getBoolean("imsvt.video_hold_with_direction_inactive_bool");
    }

    public static boolean isTextDirectionInactiveOnRttCallHold(int i) {
        return getConfigInterface(i).getCarrierConfig().getBoolean("imsrtt.text_hold_with_direction_inactive_bool");
    }

    public static boolean isDynamicVideoQualitySupported(int i) {
        return getConfigInterface(i).getCarrierConfig().getBoolean("imsvt.dynamic_video_quality_supported_bool");
    }

    public static boolean isOneWayVideoCallByLocalEndSupported(int i) {
        return getConfigInterface(i).getCarrierConfig().getBoolean("imsvt.one_way_video_call_by_local_end_supported_bool");
    }

    public static boolean isOneWayVideoCallByRemoteEndSupported(int i) {
        return getConfigInterface(i).getCarrierConfig().getBoolean("imsvt.one_way_video_call_by_remote_end_supported_bool");
    }

    public static boolean isNotifyConfStateWhenAnonymousUser(int i) {
        return getConfigInterface(i).getCarrierConfig().getBoolean("imsvoice.notify_conf_state_when_anonymous_user_bool");
    }

    public static boolean isCallMergeableOnConferenceOnHold(int i) {
        return getConfigInterface(i).getCarrierConfig().getBoolean("imsvoice.call_mergeable_on_conference_on_hold_bool");
    }

    public static boolean isWiFiEmcOverEmergencyPdn(int i) {
        return getConfigInterface(i).getCarrierConfig().getBoolean("imswfc.emergency_call_over_emergency_pdn_bool");
    }

    public static boolean isSipSignalingRequiredOnMultitasking(int i) {
        return getConfigInterface(i).getCarrierConfig().getBoolean("imsvt.require_sip_signaling_on_multitasking_bool");
    }

    private static ConfigInterface getConfigInterface(int i) {
        return (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, i);
    }
}
