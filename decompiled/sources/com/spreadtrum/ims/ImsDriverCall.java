package com.spreadtrum.ims;

import android.telephony.Rlog;
import android.util.Log;
import com.android.internal.telephony.ATParseEx;
import com.android.internal.telephony.DriverCall;
import com.android.internal.telephony.UUSInfo;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsDriverCall extends DriverCall {
    static final String LOG_TAG = ImsDriverCall.class.getSimpleName();
    static final int PRESENTATION_ACCEPT = 3;
    static final int PRESENTATION_INVALID = 0;
    static final int PRESENTATION_REJECT = 4;
    static final int PRESENTATION_REQUEST = 2;
    static final int PRESENTATION_VALID = 1;
    public static final int RTT_CALL_MEDIA_DIRECTION_INVALID = 2000;
    public static final int RTT_CALL_MEDIA_DIRECTION_RECVONLY = 2003;
    public static final int RTT_CALL_MEDIA_DIRECTION_SENDONLY = 2002;
    public static final int RTT_CALL_MEDIA_DIRECTION_SENDRECV = 2001;
    public static final int STATE_ACTIVE = 0;
    public static final int STATE_ALERTING = 3;
    public static final int STATE_DIALING = 2;
    public static final int STATE_DISCONNECTED = 6;
    public static final int STATE_HOLDING = 1;
    public static final int STATE_INCOMING = 4;
    public static final int STATE_WAITING = 5;
    public static final int VIDEO_CALL_MEDIA_DIRECTION_INVALID = 1000;
    public static final int VIDEO_CALL_MEDIA_DIRECTION_RECVONLY = 1003;
    public static final int VIDEO_CALL_MEDIA_DIRECTION_SENDONLY = 1002;
    public static final int VIDEO_CALL_MEDIA_DIRECTION_SENDRECV = 1001;
    public int TOA;
    public int als;
    public int cliValidityPresent;
    public int csMode;
    public int index;
    public boolean isMT;
    public boolean isMpty;
    public boolean isVoice;
    public boolean isVoicePrivacy;
    public String mediaDescription;
    public int mptyState;
    public String name;
    public int namePresentation;
    public int negStatus;
    public int negStatusPresent;
    public String number;
    public int numberPresentation;
    public int numberType;
    public int priority;
    public int prioritypresent;
    public State state;
    public UUSInfo uusInfo;

    public enum State {
        ACTIVE,
        HOLDING,
        DIALING,
        ALERTING,
        INCOMING,
        WAITING,
        DISCONNECTED
    }

    public ImsDriverCall() {
    }

    public boolean isPresentationInvalid() {
        return this.negStatus == 0;
    }

    public boolean isRequestUpgrade() {
        return this.negStatus == 2 && this.mediaDescription != null && (this.mediaDescription.contains("video") || this.mediaDescription.contains("text"));
    }

    public boolean isRequestDowngradeToVoice() {
        return this.negStatus == 2 && this.mediaDescription != null && this.mediaDescription.contains("audio");
    }

    public boolean isReuestAccept() {
        return this.negStatus == 3;
    }

    public boolean isReuestReject() {
        return this.negStatus == 4;
    }

    public boolean isVideoCall() {
        return !this.isVoice;
    }

    public boolean isRttCall() {
        if (this.mediaDescription != null && this.mediaDescription.contains("m=text")) {
            return true;
        }
        return false;
    }

    public boolean isRttVTCall() {
        if (this.mediaDescription != null && this.mediaDescription.contains("m=text_video")) {
            return true;
        }
        return false;
    }

    public int getVideoCallMediaDirection() {
        if (this.mediaDescription == null || !this.mediaDescription.contains("video")) {
            String videoCallMediaDirection = LOG_TAG;
            Log.d(videoCallMediaDirection, "mediaDescription = " + this.mediaDescription);
            return 1000;
        }
        String videoCallMediaDirection2 = null;
        Pattern p = Pattern.compile("a=.*?(only|sendrecv)");
        Matcher m = p.matcher(this.mediaDescription);
        if (m.find()) {
            videoCallMediaDirection2 = m.group();
        }
        Log.d(LOG_TAG, "videoCallMediaDirection = " + videoCallMediaDirection2);
        if (videoCallMediaDirection2 == null || videoCallMediaDirection2.contains("sendrecv")) {
            return 1001;
        }
        if (videoCallMediaDirection2.contains("sendonly")) {
            return 1002;
        }
        return videoCallMediaDirection2.contains("recvonly") ? 1003 : 1000;
    }

    public int getRTTCallMediaDirection() {
        if (this.mediaDescription == null || !this.mediaDescription.contains("text") || !this.mediaDescription.contains("text_video")) {
            String rttCallMediaDirection = LOG_TAG;
            Log.w(rttCallMediaDirection, "mediaDescription = " + this.mediaDescription);
            return 2000;
        }
        String rttCallMediaDirection2 = null;
        Pattern p = Pattern.compile("a=.*?(only|sendrecv)");
        Matcher m = p.matcher(this.mediaDescription);
        if (m.find()) {
            rttCallMediaDirection2 = m.group();
        }
        Log.d(LOG_TAG, "rttCallMediaDirection = " + rttCallMediaDirection2);
        if (rttCallMediaDirection2 == null || rttCallMediaDirection2.contains("sendrecv")) {
            return 2001;
        }
        if (rttCallMediaDirection2.contains("sendonly")) {
            return 2002;
        }
        return rttCallMediaDirection2.contains("recvonly") ? 2003 : 2000;
    }

    public ImsDriverCall(ImsDriverCall dc) {
        this.index = dc.index;
        this.isMT = dc.isMT;
        this.state = dc.state;
        this.isMpty = dc.isMpty;
        this.mptyState = dc.mptyState;
        this.number = dc.number;
        this.TOA = dc.TOA;
        this.isVoice = dc.isVoice;
        this.isVoicePrivacy = dc.isVoicePrivacy;
        this.als = dc.als;
        this.numberPresentation = dc.numberPresentation;
        this.name = dc.name;
        this.namePresentation = dc.namePresentation;
        this.uusInfo = dc.uusInfo;
        this.negStatusPresent = dc.negStatusPresent;
        this.negStatus = dc.negStatus;
        this.mediaDescription = dc.mediaDescription;
        this.csMode = dc.csMode;
        this.numberType = dc.numberType;
        this.prioritypresent = dc.prioritypresent;
        this.priority = dc.priority;
        this.cliValidityPresent = dc.cliValidityPresent;
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: com.android.internal.telephony.ATParseEx */
    public static State stateFromCLCCS(int state) throws ATParseEx {
        switch (state) {
            case 0:
                return State.ACTIVE;
            case 1:
                return State.HOLDING;
            case 2:
                return State.DIALING;
            case 3:
                return State.ALERTING;
            case 4:
                return State.INCOMING;
            case 5:
                return State.WAITING;
            case 6:
                return State.DISCONNECTED;
            default:
                throw new ATParseEx("illegal call state " + state);
        }
    }

    public static int stateToInt(State state) {
        if (state == State.ACTIVE) {
            return 0;
        }
        if (state == State.HOLDING) {
            return 1;
        }
        if (state == State.DIALING) {
            return 2;
        }
        if (state == State.ALERTING) {
            return 3;
        }
        if (state == State.INCOMING) {
            return 4;
        }
        if (state == State.WAITING) {
            return 5;
        }
        State state2 = State.DISCONNECTED;
        return 6;
    }

    public static String stateToConferenceString(State state) {
        if (state == State.ACTIVE) {
            return "connected";
        }
        if (state == State.HOLDING) {
            return "on-hold";
        }
        if (state == State.DIALING) {
            return "dialing-out";
        }
        if (state == State.ALERTING) {
            return "alerting";
        }
        if (state == State.INCOMING || state == State.WAITING) {
            return "dialing-in";
        }
        return state == State.DISCONNECTED ? "disconnected" : "connected";
    }

    public static State ConferenceStringToState(String state) {
        if ("connected".equals(state)) {
            return State.ACTIVE;
        }
        if ("on-hold".equals(state)) {
            return State.HOLDING;
        }
        if ("dialing-out".equals(state)) {
            return State.DIALING;
        }
        if ("alerting".equals(state)) {
            return State.ALERTING;
        }
        if ("dialing-in".equals(state)) {
            return State.INCOMING;
        }
        if ("disconnected".equals(state)) {
            return State.DISCONNECTED;
        }
        return State.ACTIVE;
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: com.android.internal.telephony.ATParseEx */
    public static int presentationFromCLIP(int cli) throws ATParseEx {
        switch (cli) {
            case 0:
                return 1;
            case 1:
                return 2;
            case 2:
                return 3;
            case 3:
                return 4;
            default:
                throw new ATParseEx("illegal presentation " + cli);
        }
    }

    public boolean update(ImsDriverCall dc) {
        boolean hasUpdate = false;
        if (this.index != dc.index) {
            this.index = dc.index;
            hasUpdate = true;
        }
        if (this.isMT != dc.isMT) {
            this.isMT = dc.isMT;
            hasUpdate = true;
        }
        if (this.state != dc.state) {
            this.state = dc.state;
            hasUpdate = true;
        }
        if (this.isMpty != dc.isMpty) {
            this.isMpty = dc.isMpty;
            hasUpdate = true;
        }
        if (this.mptyState != dc.mptyState) {
            this.mptyState = dc.mptyState;
            hasUpdate = true;
        }
        if (!equalsHandlesNulls(this.number, dc.number)) {
            this.number = dc.number;
            hasUpdate = true;
        }
        if (this.TOA != dc.TOA) {
            this.TOA = dc.TOA;
            hasUpdate = true;
        }
        if (this.isVoice != dc.isVoice) {
            this.isVoice = dc.isVoice;
            hasUpdate = true;
        }
        if (this.isVoicePrivacy != dc.isVoicePrivacy) {
            this.isVoicePrivacy = dc.isVoicePrivacy;
            hasUpdate = true;
        }
        if (this.als != dc.als) {
            this.als = dc.als;
            hasUpdate = true;
        }
        if (this.numberPresentation != dc.numberPresentation) {
            this.numberPresentation = dc.numberPresentation;
            hasUpdate = true;
        }
        if (!equalsHandlesNulls(this.name, dc.name)) {
            this.name = dc.name;
            hasUpdate = true;
        }
        if (this.namePresentation != dc.namePresentation) {
            this.namePresentation = dc.namePresentation;
            hasUpdate = true;
        }
        if (this.uusInfo != dc.uusInfo) {
            this.uusInfo = dc.uusInfo;
            hasUpdate = true;
        }
        if (this.negStatusPresent != dc.negStatusPresent) {
            this.negStatusPresent = dc.negStatusPresent;
            hasUpdate = true;
        }
        if (this.negStatus != dc.negStatus) {
            this.negStatus = dc.negStatus;
            hasUpdate = true;
        }
        if (!equalsHandlesNulls(this.mediaDescription, dc.mediaDescription)) {
            this.mediaDescription = dc.mediaDescription;
            hasUpdate = true;
        }
        if (this.csMode != dc.csMode) {
            this.csMode = dc.csMode;
            hasUpdate = true;
        }
        if (this.numberType != dc.numberType) {
            this.numberType = dc.numberType;
            hasUpdate = true;
        }
        if (this.prioritypresent != dc.prioritypresent) {
            this.prioritypresent = dc.prioritypresent;
            hasUpdate = true;
        }
        if (this.priority != dc.priority) {
            this.priority = dc.priority;
            hasUpdate = true;
        }
        if (this.cliValidityPresent != dc.cliValidityPresent) {
            this.cliValidityPresent = dc.cliValidityPresent;
            return true;
        }
        return hasUpdate;
    }

    public boolean equalsHandlesNulls(Object a, Object b) {
        if (a == null) {
            return b == null;
        }
        return a.equals(b);
    }

    public String toString() {
        return "id=" + this.index + ",isMT=" + this.isMT + ",negStatusPresent=" + this.negStatusPresent + ",negStatus=" + this.negStatus + ",mediaDescription=" + this.mediaDescription + ",csMode:" + this.csMode + "," + (this.isVoice ? "voc" : "nonvoc") + "," + this.state + "," + (this.isMpty ? "conf" : "norm") + ",numberType=" + this.mptyState + " ,numberType=" + this.numberType + ",toa=" + this.TOA + ",number=" + Rlog.pii(LOG_TAG, this.number) + "prioritypresent=" + this.prioritypresent + ",priority=" + this.priority + ",cliValidityPresent=" + this.cliValidityPresent + ",,cli=" + this.numberPresentation + "," + (this.isVoice ? "voice" : "video") + "," + this.als + "," + (this.isVoicePrivacy ? "evp" : "noevp") + ",name=" + this.name + "," + this.namePresentation;
    }
}
