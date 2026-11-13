package com.android.imsstack.enabler.mtc;

import com.android.imsstack.enabler.mtc.conf.UsersInfo;
import com.android.imsstack.util.ImsLog;
import java.util.LinkedHashMap;

/* JADX INFO: loaded from: classes.dex */
public abstract class MtcCallUtils {
    private static final LinkedHashMap sUserStatusCodeToSIPStatusCode;

    private static int getHoldDirection(int i) {
        if (i == 3) {
            return 2;
        }
        if (i == 1) {
            return 0;
        }
        return i;
    }

    private static int getUnholdDirection(int i) {
        if (i == 2) {
            return 3;
        }
        if (i == 0) {
            return 1;
        }
        return i;
    }

    public static boolean hasVideo(int i) {
        return i == 2 || i == 4;
    }

    public static boolean isAudioEvsCategory(int i) {
        return i == 3 || i == 6 || i == 7 || i == 8 || i == 9;
    }

    public static boolean isAudioHDQuality(int i) {
        return i == 2 || i == 7;
    }

    public static boolean isAudioUHDQuality(int i) {
        return i == 3 || i == 8 || i == 9;
    }

    public static boolean isCallTerminatedByCSRetry(int i) {
        return i == 146;
    }

    public static boolean isCallTerminatedByJoiningConference(int i) {
        return i == 108;
    }

    public static boolean isGttEnabled(int i) {
        return i == 1 || i == 2 || i == 3;
    }

    private static boolean isHoldMedia(int i) {
        return i == 0 || i == 2;
    }

    private static boolean isHoldMediaByRemoteEnd(int i) {
        return i == 0 || i == 1;
    }

    public static boolean isInfoTypeForMediaSession(int i) {
        return i == 110 || i == 111 || i == 112;
    }

    private static boolean isUnholdMedia(int i) {
        return i == 3 || i == 1;
    }

    private static boolean isUnholdMediaByRemoteEnd(int i) {
        return i == 3 || i == 2;
    }

    public static void addUser(UsersInfo usersInfo, long j, String str) {
        if (usersInfo != null) {
            usersInfo.addUser(j, str, "", "", "", 0, 0, false);
        }
    }

    public static void addUser(UsersInfo usersInfo, long j, String str, String str2, String str3) {
        if (usersInfo != null) {
            usersInfo.addUser(j, str, str2, str3, "", 0, 0, false);
        }
    }

    public static void copyMediaInfo(MediaInfo mediaInfo, MediaInfo mediaInfo2) {
        mediaInfo2.audioQuality = mediaInfo.audioQuality;
        int i = mediaInfo.videoQuality;
        mediaInfo2.videoQuality = i;
        mediaInfo2.audioDir = mediaInfo.audioDir;
        mediaInfo2.videoDir = mediaInfo.videoDir;
        mediaInfo2.textDir = mediaInfo.textDir;
        mediaInfo2.gttMode = mediaInfo.gttMode;
        if (i == 0 || i == 99) {
            mediaInfo2.videoDir = -1;
        }
    }

    public static UsersInfo createUsersInfo(String[] strArr) {
        UsersInfo usersInfo = new UsersInfo();
        for (String str : strArr) {
            usersInfo.addUser(0L, str, "", "", "", 0, 0, false);
        }
        return usersInfo;
    }

    public static MediaInfo createHoldMedia(CallInfo callInfo, MediaInfo mediaInfo, boolean z, boolean z2) {
        MediaInfo mediaInfo2 = new MediaInfo(mediaInfo.audioQuality, mediaInfo.videoQuality, mediaInfo.audioDir, mediaInfo.videoDir, mediaInfo.textDir, mediaInfo.gttMode);
        mediaInfo2.audioDir = getHoldDirection(mediaInfo.audioDir);
        if (hasVideo(MtcCallInfo.getCallType(callInfo))) {
            if (z) {
                mediaInfo2.videoDir = 0;
            } else {
                mediaInfo2.videoDir = getHoldDirection(mediaInfo.videoDir);
            }
        }
        if (MtcCallInfo.isConference(callInfo)) {
            mediaInfo2.textDir = -1;
            mediaInfo2.gttMode = -1;
            return mediaInfo2;
        }
        if (isGttEnabled(mediaInfo2.gttMode)) {
            if (z2) {
                mediaInfo2.textDir = 0;
                return mediaInfo2;
            }
            mediaInfo2.textDir = 2;
        }
        return mediaInfo2;
    }

    public static MediaInfo createUnholdMedia(CallInfo callInfo, MediaInfo mediaInfo, boolean z) {
        MediaInfo mediaInfo2 = new MediaInfo(mediaInfo.audioQuality, mediaInfo.videoQuality, mediaInfo.audioDir, mediaInfo.videoDir, mediaInfo.textDir, mediaInfo.gttMode);
        mediaInfo2.audioDir = getUnholdDirection(mediaInfo.audioDir);
        if (hasVideo(MtcCallInfo.getCallType(callInfo))) {
            if (z) {
                mediaInfo2.videoDir = 3;
            } else {
                mediaInfo2.videoDir = getUnholdDirection(mediaInfo.videoDir);
            }
        }
        if (MtcCallInfo.isConference(callInfo)) {
            mediaInfo2.textDir = -1;
            mediaInfo2.gttMode = -1;
            return mediaInfo2;
        }
        if (isGttEnabled(mediaInfo2.gttMode)) {
            mediaInfo2.textDir = 3;
        }
        return mediaInfo2;
    }

    public static int getSIPStatusCodeFromUserStatusCode(int i) {
        Integer num = (Integer) sUserStatusCodeToSIPStatusCode.get(Integer.valueOf(i));
        return num != null ? num.intValue() : i;
    }

    public static boolean hasVideoQuality(MediaInfo mediaInfo) {
        int i = mediaInfo.videoQuality;
        return (i == 0 || i == 99) ? false : true;
    }

    public static boolean is1WayVideo(MediaInfo mediaInfo) {
        return mediaInfo.audioDir == 3 && mediaInfo.videoDir == 2;
    }

    public static boolean is1WayVideoByRemoteEnd(MediaInfo mediaInfo) {
        return mediaInfo.audioDir == 3 && mediaInfo.videoDir == 1;
    }

    public static boolean isCallTerminatedByCallForward(CallReasonInfo callReasonInfo) {
        return callReasonInfo.mCode == 501 && callReasonInfo.mExtraCode == 0;
    }

    public static boolean isCallWaitingEnabled(SuppInfo suppInfo) {
        SuppServiceUtils.SuppService service = suppInfo != null ? suppInfo.getService(4) : null;
        return service != null && service.boolValue;
    }

    public static boolean isHoldMediaOnVoiceCall(MediaInfo mediaInfo) {
        return isHoldMedia(mediaInfo.audioDir);
    }

    public static boolean isHoldMediaOnVoiceCallByRemoteEnd(MediaInfo mediaInfo) {
        return isHoldMediaByRemoteEnd(mediaInfo.audioDir);
    }

    public static boolean isHoldMediaOnVideoCall(MediaInfo mediaInfo, boolean z) {
        return isHoldMedia(mediaInfo.audioDir) && isHoldVideo(mediaInfo.videoDir, z);
    }

    public static boolean isHoldMediaOnVideoCallByRemoteEnd(MediaInfo mediaInfo, boolean z) {
        return isHoldMediaByRemoteEnd(mediaInfo.audioDir) && isHoldVideoByRemoteEnd(mediaInfo.videoDir, z);
    }

    public static boolean isUnholdMediaOnVideoCall(MediaInfo mediaInfo, boolean z) {
        return isUnholdMedia(mediaInfo.audioDir) && isUnholdVideo(mediaInfo.videoDir, z);
    }

    public static boolean isUnholdMediaOnVideoCallByRemoteEnd(MediaInfo mediaInfo) {
        return isUnholdMediaByRemoteEnd(mediaInfo.audioDir) && isUnholdMediaByRemoteEnd(mediaInfo.videoDir);
    }

    public static boolean isLocalHoldToneEnforced(SuppInfo suppInfo) {
        for (SuppServiceUtils.SuppService suppService : suppInfo.getServices()) {
            if (suppService.type == 5) {
                return suppService.boolValue;
            }
        }
        return false;
    }

    public static boolean isOutgoingCallsBarred(CallReasonInfo callReasonInfo) {
        return callReasonInfo.mCode == 361 && callReasonInfo.mExtraCode == 53;
    }

    public static boolean isSuppInfoBoolean(int i) {
        return SuppServiceUtils.isValueBoolean(i);
    }

    public static boolean isSuppInfoInt(int i) {
        return SuppServiceUtils.isValueInt(i);
    }

    public static boolean isSuppInfoString(int i) {
        return SuppServiceUtils.isValueString(i);
    }

    public static String toString(CallReasonInfo callReasonInfo) {
        return "[ CallReasonInfo: code=" + callReasonInfo.mCode + ", extraCode=" + callReasonInfo.mExtraCode + ", phrase=" + callReasonInfo.mExtraMessage + " ]";
    }

    public static String toString(MediaInfo mediaInfo) {
        return "[ MediaInfo: AQ=" + MtcMediaInfo.getAudioQuality(mediaInfo) + ", AD=" + MtcMediaInfo.getAudioDirection(mediaInfo) + ", VQ=" + MtcMediaInfo.getVideoQuality(mediaInfo) + ", VD=" + MtcMediaInfo.getVideoDirection(mediaInfo) + ", TD=" + MtcMediaInfo.getTextDirection(mediaInfo) + ", GTT=" + MtcMediaInfo.getGttMode(mediaInfo) + " ]";
    }

    public static String toString(SuppInfo suppInfo) {
        int servicesSize = suppInfo.getServicesSize();
        if (servicesSize == 0) {
            return "[ SuppInfo: size=0 ]";
        }
        StringBuilder sb = new StringBuilder("[ SuppInfo(T,V): size=");
        sb.append(servicesSize);
        sb.append(", ");
        if (servicesSize > 0) {
            SuppServiceUtils.SuppService suppService = (SuppServiceUtils.SuppService) suppInfo.getServices().get(0);
            sb.append("{ ");
            sb.append(suppService.type);
            sb.append(",");
            if (isSuppInfoBoolean(suppService.type)) {
                sb.append(suppService.boolValue);
            } else if (isSuppInfoInt(suppService.type)) {
                sb.append(suppService.intValue);
            } else {
                sb.append(ImsLog.hiddenString(suppService.strValue));
            }
            sb.append(" }");
        }
        for (int i = 1; i < servicesSize; i++) {
            SuppServiceUtils.SuppService suppService2 = (SuppServiceUtils.SuppService) suppInfo.getServices().get(i);
            sb.append(", { ");
            sb.append(suppService2.type);
            sb.append(",");
            if (isSuppInfoBoolean(suppService2.type)) {
                sb.append(suppService2.boolValue);
            } else if (isSuppInfoInt(suppService2.type)) {
                sb.append(suppService2.intValue);
            } else {
                sb.append(ImsLog.hiddenString(suppService2.strValue));
            }
            sb.append(" }");
        }
        sb.append(" ]");
        return sb.toString();
    }

    public static String toString(UsersInfo usersInfo) {
        int size = usersInfo.Users.size();
        if (size == 0) {
            return "[ UsersInfo: size=0 ]";
        }
        StringBuilder sb = new StringBuilder("[ UsersInfo(cid,target,user,endpoint,displayN,status,sipCode): size=");
        sb.append(size);
        sb.append(", ");
        if (size > 0) {
            UsersInfo.User user = (UsersInfo.User) usersInfo.Users.get(0);
            sb.append("{ ");
            sb.append(user.callID);
            sb.append(",");
            sb.append(ImsLog.hiddenString(user.target));
            sb.append(",");
            sb.append(ImsLog.hiddenString(user.userEntity));
            sb.append(",");
            sb.append(ImsLog.hiddenString(user.epEntity));
            sb.append(",");
            sb.append(ImsLog.hiddenString(user.displayName));
            sb.append(",");
            sb.append(user.status);
            sb.append(",");
            sb.append(user.statusCode);
            sb.append(" }");
        }
        for (int i = 1; i < size; i++) {
            UsersInfo.User user2 = (UsersInfo.User) usersInfo.Users.get(i);
            sb.append(", { ");
            sb.append(user2.callID);
            sb.append(",");
            sb.append(ImsLog.hiddenString(user2.target));
            sb.append(",");
            sb.append(ImsLog.hiddenString(user2.userEntity));
            sb.append(",");
            sb.append(ImsLog.hiddenString(user2.epEntity));
            sb.append(",");
            sb.append(ImsLog.hiddenString(user2.displayName));
            sb.append(",");
            sb.append(user2.status);
            sb.append(",");
            sb.append(user2.statusCode);
            sb.append(" }");
        }
        sb.append(" ]");
        return sb.toString();
    }

    private static boolean isHoldVideo(int i, boolean z) {
        if (z) {
            return i == 0;
        }
        return isHoldMedia(i);
    }

    private static boolean isHoldVideoByRemoteEnd(int i, boolean z) {
        if (z) {
            return i == 0;
        }
        return isHoldMediaByRemoteEnd(i);
    }

    private static boolean isUnholdVideo(int i, boolean z) {
        if (z) {
            return isUnholdMedia(i) || i == 0;
        }
        return isUnholdMedia(i);
    }

    static {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        sUserStatusCodeToSIPStatusCode = linkedHashMap;
        linkedHashMap.put(21, 603);
        linkedHashMap.put(22, 486);
        linkedHashMap.put(23, 503);
        linkedHashMap.put(24, 415);
        linkedHashMap.put(25, 606);
        linkedHashMap.put(26, 408);
        linkedHashMap.put(27, 499);
        linkedHashMap.put(28, 480);
        linkedHashMap.put(29, 403);
        linkedHashMap.put(30, 500);
    }
}
