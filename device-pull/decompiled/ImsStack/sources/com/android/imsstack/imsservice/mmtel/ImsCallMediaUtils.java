package com.android.imsstack.imsservice.mmtel;

import android.telecom.VideoProfile;
import android.telephony.ims.ImsCallProfile;
import android.telephony.ims.ImsStreamMediaProfile;
import android.util.Range;
import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.enabler.mtc.AudioCodecAttributes;
import com.android.imsstack.enabler.mtc.MediaInfo;
import com.android.imsstack.enabler.mtc.MtcCallUtils;
import com.android.imsstack.imsservice.mmtel.base.ICallContext;
import com.android.imsstack.imsservice.mmtel.videocall.base.VideoCallUtils;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public abstract class ImsCallMediaUtils {
    private static final LinkedHashMap sAudioQualityForMediaProfileAndMediaInfo;

    public static int getDirectionFromGTTMode(int i) {
        return (i == 1 || i == 2 || i == 3) ? 3 : -1;
    }

    public static int getDirectionFromMediaInfoForMediaProfile(int i) {
        if (i == 0) {
            return 0;
        }
        int i2 = 1;
        if (i != 1) {
            i2 = 2;
            if (i != 2) {
                i2 = 3;
                if (i != 3) {
                    return -1;
                }
            }
        }
        return i2;
    }

    public static int getDirectionFromMediaProfileForMediaInfo(int i) {
        if (i == 0) {
            return 0;
        }
        int i2 = 1;
        if (i != 1) {
            i2 = 2;
            if (i != 2) {
                i2 = 3;
                if (i != 3) {
                    return -1;
                }
            }
        }
        return i2;
    }

    public static int getGttModeFromRttMode(int i) {
        return i != 1 ? 0 : 1;
    }

    public static int getRttModeFromGTTMode(int i) {
        return (i == 1 || i == 2 || i == 3) ? 1 : 0;
    }

    public static int getTtyModeFromMediaInfoToTelecom(int i) {
        int i2 = 1;
        if (i != 1) {
            i2 = 2;
            if (i != 2) {
                i2 = 3;
                if (i != 3) {
                    return 0;
                }
            }
        }
        return i2;
    }

    public static int getTtyModeFromTelecomToMediaInfo(int i) {
        if (i == 0) {
            return 0;
        }
        int i2 = 1;
        if (i != 1) {
            i2 = 2;
            if (i != 2) {
                i2 = 3;
                if (i != 3) {
                    return -1;
                }
            }
        }
        return i2;
    }

    public static int getVideoDirectionFromCallType(int i) {
        if (i == 3 || i == 4) {
            return 3;
        }
        if (i == 6) {
            return 1;
        }
        if (i == 5) {
            return 2;
        }
        return i == 7 ? 0 : -1;
    }

    public static boolean isAudioHDQuality(int i) {
        return i == 2 || i == 18;
    }

    public static boolean isAudioUHDQuality(int i) {
        return i == 19 || i == 20;
    }

    public static VideoProfile cloneVideoProfile(VideoProfile videoProfile) {
        if (videoProfile == null) {
            return null;
        }
        return new VideoProfile(videoProfile.getVideoState(), videoProfile.getQuality());
    }

    public static MediaInfo createMediaInfoForCallAccept(ImsCallProfile imsCallProfile, int i, int i2, int i3) {
        switch (i) {
            case 1:
            case 2:
                return createMediaInfoForVoiceCallOnCallAccept(imsCallProfile, i2);
            case 3:
            case 4:
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
            case 6:
            case 7:
                return createMediaInfoForVideoCallOnCallAccept(imsCallProfile, i, i2, i3);
            default:
                return new MediaInfo(0, 0, -1, -1, -1, -1);
        }
    }

    public static MediaInfo createMediaInfoFromMediaProfile(ImsStreamMediaProfile imsStreamMediaProfile) {
        return new MediaInfo(getAudioQualityFromMediaProfileForMediaInfo(imsStreamMediaProfile.getAudioQuality()), getVideoQualityFromMediaProfileForMediaInfo(imsStreamMediaProfile.getVideoQuality()), getDirectionFromMediaProfileForMediaInfo(imsStreamMediaProfile.getAudioDirection()), getDirectionFromMediaProfileForMediaInfo(imsStreamMediaProfile.getVideoDirection()), imsStreamMediaProfile.isRttCall() ? 3 : -1, getGttModeFromRttMode(imsStreamMediaProfile.getRttMode()));
    }

    public static ImsStreamMediaProfile createMediaProfileFromMediaInfo(MediaInfo mediaInfo) {
        int audioQualityFromMediaInfoForMediaProfile = getAudioQualityFromMediaInfoForMediaProfile(mediaInfo.audioQuality);
        int directionFromMediaInfoForMediaProfile = getDirectionFromMediaInfoForMediaProfile(mediaInfo.audioDir);
        int videoQualityFromMediaInfoForMediaProfile = getVideoQualityFromMediaInfoForMediaProfile(mediaInfo.videoQuality);
        int directionFromMediaInfoForMediaProfile2 = getDirectionFromMediaInfoForMediaProfile(mediaInfo.videoDir);
        int rttModeFromGTTMode = getRttModeFromGTTMode(mediaInfo.gttMode);
        if (videoQualityFromMediaInfoForMediaProfile == 0) {
            directionFromMediaInfoForMediaProfile2 = -1;
        }
        ImsStreamMediaProfile imsStreamMediaProfile = new ImsStreamMediaProfile(audioQualityFromMediaInfoForMediaProfile, directionFromMediaInfoForMediaProfile, videoQualityFromMediaInfoForMediaProfile, directionFromMediaInfoForMediaProfile2, rttModeFromGTTMode);
        updateMediaProfileFromMediaInfoForAudioCodecAttributes(imsStreamMediaProfile, mediaInfo);
        return imsStreamMediaProfile;
    }

    /* JADX WARN: Code duplicated, block: B:14:0x0018  */
    public static VideoProfile createVideoProfileFromMediaInfo(MediaInfo mediaInfo) {
        int i;
        if (MtcCallUtils.hasVideoQuality(mediaInfo)) {
            int i2 = mediaInfo.videoDir;
            if (i2 != 0) {
                i = 2;
                if (i2 != 1) {
                    if (i2 != 2) {
                        i = 3;
                        if (i2 != 3) {
                            i = 0;
                        }
                    } else {
                        i = 1;
                    }
                }
            } else {
                i = 4;
            }
        } else {
            i = 0;
        }
        return new VideoProfile(i);
    }

    public static int getDirectionFromVideoProfileForMediaInfo(int i) {
        if (VideoProfile.isPaused(i)) {
            return 0;
        }
        if (VideoProfile.isBidirectional(i)) {
            return 3;
        }
        if (VideoProfile.isTransmissionEnabled(i)) {
            return 2;
        }
        return VideoProfile.isReceptionEnabled(i) ? 1 : -1;
    }

    public static int getAudioQualityFromMediaInfoForMediaProfile(int i) {
        if (i == 3) {
            return 19;
        }
        Set<Map.Entry> setEntrySet = sAudioQualityForMediaProfileAndMediaInfo.entrySet();
        if (setEntrySet == null) {
            return 0;
        }
        for (Map.Entry entry : setEntrySet) {
            if (i == ((Integer) entry.getValue()).intValue()) {
                return ((Integer) entry.getKey()).intValue();
            }
        }
        return 0;
    }

    public static int getAudioQualityFromMediaProfileForMediaInfo(int i) {
        Integer num = (Integer) sAudioQualityForMediaProfileAndMediaInfo.get(Integer.valueOf(i));
        if (num != null) {
            return num.intValue();
        }
        return 0;
    }

    public static int getVideoQualityFromMediaInfoForMediaProfile(int i) {
        return VideoCallUtils.getVideoQualityFromMediaInfoForMediaProfile(i);
    }

    public static int getVideoQualityFromMediaProfileForMediaInfo(int i) {
        return VideoCallUtils.getVideoQualityFromMediaProfileForMediaInfo(i);
    }

    public static int getVideoCallType(ImsStreamMediaProfile imsStreamMediaProfile) {
        if (imsStreamMediaProfile == null) {
            return 4;
        }
        if (imsStreamMediaProfile.getVideoDirection() == 1) {
            return 6;
        }
        return imsStreamMediaProfile.getVideoDirection() == 2 ? 5 : 4;
    }

    public static boolean isDefaultMediaProfile(ImsStreamMediaProfile imsStreamMediaProfile) {
        if (imsStreamMediaProfile == null) {
            return true;
        }
        return (imsStreamMediaProfile.getAudioQuality() == 2 || imsStreamMediaProfile.getAudioQuality() == 0) && imsStreamMediaProfile.getAudioDirection() == 3 && imsStreamMediaProfile.getVideoQuality() == 0 && imsStreamMediaProfile.getVideoDirection() == -1;
    }

    public static boolean isDtmfEvent(char c) {
        return "0123456789*#ABCD".contains(String.valueOf(c));
    }

    public static boolean isVideoProfileChanged(ImsStreamMediaProfile imsStreamMediaProfile, MediaInfo mediaInfo) {
        if (imsStreamMediaProfile == null || mediaInfo == null) {
            return false;
        }
        return (getVideoQualityFromMediaInfoForMediaProfile(mediaInfo.videoQuality) == imsStreamMediaProfile.getVideoQuality() && getDirectionFromMediaInfoForMediaProfile(mediaInfo.videoDir) == imsStreamMediaProfile.getVideoDirection()) ? false : true;
    }

    public static void setGttInfo(MediaInfo mediaInfo, int i, int i2) {
        if (mediaInfo != null) {
            mediaInfo.textDir = i;
            mediaInfo.gttMode = i2;
        }
    }

    public static void setRttInfo(MediaInfo mediaInfo, int i, boolean z) {
        if (mediaInfo != null) {
            mediaInfo.textDir = i;
            mediaInfo.gttMode = z ? 1 : -1;
        }
    }

    public static void setMediaProfile(ImsStreamMediaProfile imsStreamMediaProfile, int i, int i2, int i3, int i4) {
        if (imsStreamMediaProfile != null) {
            imsStreamMediaProfile.copyFrom(new ImsStreamMediaProfile(i, i2, i3, i4, 0));
        }
    }

    public static void setMediaProfile(ImsStreamMediaProfile imsStreamMediaProfile, int i, int i2, int i3, int i4, int i5) {
        if (imsStreamMediaProfile != null) {
            imsStreamMediaProfile.copyFrom(new ImsStreamMediaProfile(i, i2, i3, i4, i5));
        }
    }

    public static ImsStreamMediaProfile getMediaProfileFromMediaInfo(MediaInfo mediaInfo) {
        int i;
        int i2;
        int i3;
        int i4;
        int rttModeFromGTTMode;
        if (mediaInfo != null) {
            int audioQualityFromMediaInfoForMediaProfile = getAudioQualityFromMediaInfoForMediaProfile(mediaInfo.audioQuality);
            int directionFromMediaInfoForMediaProfile = getDirectionFromMediaInfoForMediaProfile(mediaInfo.audioDir);
            int videoQualityFromMediaInfoForMediaProfile = getVideoQualityFromMediaInfoForMediaProfile(mediaInfo.videoQuality);
            int directionFromMediaInfoForMediaProfile2 = getDirectionFromMediaInfoForMediaProfile(mediaInfo.videoDir);
            rttModeFromGTTMode = getRttModeFromGTTMode(mediaInfo.gttMode);
            if (videoQualityFromMediaInfoForMediaProfile == 0) {
                i2 = -1;
                i = directionFromMediaInfoForMediaProfile;
                i4 = videoQualityFromMediaInfoForMediaProfile;
                i3 = audioQualityFromMediaInfoForMediaProfile;
            } else {
                i4 = videoQualityFromMediaInfoForMediaProfile;
                i2 = directionFromMediaInfoForMediaProfile2;
                i3 = audioQualityFromMediaInfoForMediaProfile;
                i = directionFromMediaInfoForMediaProfile;
            }
        } else {
            i = -1;
            i2 = -1;
            i3 = 0;
            i4 = 0;
            rttModeFromGTTMode = 0;
        }
        return new ImsStreamMediaProfile(i3, i, i4, i2, rttModeFromGTTMode);
    }

    public static String toString(VideoProfile videoProfile) {
        if (videoProfile == null) {
            return "[ VideoProfile: null ]";
        }
        StringBuilder sb = new StringBuilder("[ VideoProfile: state=");
        int videoState = videoProfile.getVideoState();
        if (videoState == 0) {
            sb.append("AudioOnly");
        } else {
            if (VideoProfile.isBidirectional(videoState)) {
                sb.append("Bidirectional");
            } else if (VideoProfile.isTransmissionEnabled(videoState)) {
                sb.append("TxEnabled");
            } else if (VideoProfile.isReceptionEnabled(videoState)) {
                sb.append("RxEnabled");
            }
            if (VideoProfile.isPaused(videoState)) {
                if (VideoProfile.isVideo(videoState)) {
                    sb.append("|");
                }
                sb.append("Paused");
            }
        }
        sb.append("(");
        sb.append(videoState);
        sb.append("), quality=");
        sb.append(videoProfile.getQuality());
        sb.append(" ]");
        return sb.toString();
    }

    public static void updateCallProfileFromMediaInfo(ICallContext iCallContext, ImsCallProfile imsCallProfile, MediaInfo mediaInfo) {
        int audioQualityFromMediaInfoForMediaProfile = getAudioQualityFromMediaInfoForMediaProfile(mediaInfo.audioQuality);
        int videoQualityFromMediaInfoForMediaProfile = getVideoQualityFromMediaInfoForMediaProfile(mediaInfo.videoQuality);
        int rttModeFromGTTMode = getRttModeFromGTTMode(mediaInfo.gttMode);
        imsCallProfile.getMediaProfile().copyFrom(new ImsStreamMediaProfile(audioQualityFromMediaInfoForMediaProfile, getDirectionFromMediaInfoForMediaProfile(mediaInfo.audioDir), videoQualityFromMediaInfoForMediaProfile, getDirectionFromMediaInfoForMediaProfile(mediaInfo.videoDir), rttModeFromGTTMode));
        updateMediaProfileFromMediaInfoForAudioCodecAttributes(imsCallProfile.getMediaProfile(), mediaInfo);
        updateCallProfileFromMediaInfoForRtt(imsCallProfile, mediaInfo);
    }

    public static void updateMediaProfileFromMediaInfoForAudioCodecAttributes(ImsStreamMediaProfile imsStreamMediaProfile, MediaInfo mediaInfo) {
        AudioCodecAttributes audioCodecAttributes = mediaInfo.getAudioCodecAttributes();
        if (audioCodecAttributes == null) {
            return;
        }
        imsStreamMediaProfile.setAudioCodecAttributes(new android.telephony.ims.AudioCodecAttributes(audioCodecAttributes.mBitrateKbps, new Range(Float.valueOf(audioCodecAttributes.mBitrateStartKbps), Float.valueOf(audioCodecAttributes.mBitrateEndKbps)), audioCodecAttributes.mBandwidthKhz, new Range(Float.valueOf(audioCodecAttributes.mBandwidthStartKhz), Float.valueOf(audioCodecAttributes.mBandwidthEndKhz))));
    }

    public static void updateCallProfileFromMediaInfoForRtt(ImsCallProfile imsCallProfile, MediaInfo mediaInfo) {
        imsCallProfile.getMediaProfile().setRttMode(getRttModeFromGTTMode(mediaInfo.gttMode));
        imsCallProfile.setCallExtraInt("media_text_direction", mediaInfo.textDir);
    }

    public static void updateCallProfileForAudioCodecAttributes(ImsCallProfile imsCallProfile, ImsCallProfile imsCallProfile2) {
        android.telephony.ims.AudioCodecAttributes audioCodecAttributes = imsCallProfile2.getMediaProfile().getAudioCodecAttributes();
        if (audioCodecAttributes == null) {
            return;
        }
        Range bitrateRangeKbps = audioCodecAttributes.getBitrateRangeKbps();
        Range bandwidthRangeKhz = audioCodecAttributes.getBandwidthRangeKhz();
        imsCallProfile.getMediaProfile().setAudioCodecAttributes(new android.telephony.ims.AudioCodecAttributes(audioCodecAttributes.getBitrateKbps(), new Range((Float) bitrateRangeKbps.getLower(), (Float) bitrateRangeKbps.getUpper()), audioCodecAttributes.getBandwidthKhz(), new Range((Float) bandwidthRangeKhz.getLower(), (Float) bandwidthRangeKhz.getUpper())));
    }

    private static MediaInfo createMediaInfoForVideoCallOnCallAccept(ImsCallProfile imsCallProfile, int i, int i2, int i3) {
        int i4;
        int negotiatedAudioQuality = getNegotiatedAudioQuality(imsCallProfile, i2);
        int negotiatedVideoQuality = VideoCallUtils.getNegotiatedVideoQuality(imsCallProfile, i3);
        int mediaDirectionFromProfile = getMediaDirectionFromProfile(imsCallProfile, true);
        int mediaDirectionFromProfile2 = getMediaDirectionFromProfile(imsCallProfile, false);
        int videoDirectionFromCallType = getVideoDirectionFromCallType(i);
        if (videoDirectionFromCallType == -1 || i == 3) {
            i4 = mediaDirectionFromProfile2;
        } else {
            int directionFromMediaProfileForMediaInfo = getDirectionFromMediaProfileForMediaInfo(videoDirectionFromCallType);
            i4 = (directionFromMediaProfileForMediaInfo == 3 && imsCallProfile.getMediaProfile().mVideoDirection == -1) ? 0 : directionFromMediaProfileForMediaInfo;
        }
        return new MediaInfo(negotiatedAudioQuality, negotiatedVideoQuality, mediaDirectionFromProfile, i4, -1, -1);
    }

    private static MediaInfo createMediaInfoForVoiceCallOnCallAccept(ImsCallProfile imsCallProfile, int i) {
        return new MediaInfo(getNegotiatedAudioQuality(imsCallProfile, i), 0, getMediaDirectionFromProfile(imsCallProfile, true), -1, imsCallProfile.getCallExtraInt("media_text_direction", -1), getGttModeFromRttMode(imsCallProfile.getMediaProfile().getRttMode()));
    }

    private static int getMediaDirectionFromProfile(ImsCallProfile imsCallProfile, boolean z) {
        int videoDirection;
        if (z) {
            videoDirection = imsCallProfile.getMediaProfile().getAudioDirection();
        } else {
            videoDirection = imsCallProfile.getMediaProfile().getVideoDirection();
        }
        if (videoDirection == 0) {
            return 0;
        }
        int i = 1;
        if (videoDirection != 1) {
            i = 2;
            if (videoDirection != 2) {
                i = 3;
                if (videoDirection != 3) {
                    return -1;
                }
            }
        }
        return i;
    }

    private static int getNegotiatedAudioQuality(ImsCallProfile imsCallProfile, int i) {
        int audioQuality = imsCallProfile.getMediaProfile().getAudioQuality();
        if (audioQuality == 11) {
            return 4;
        }
        if (audioQuality == 13) {
            return 5;
        }
        int i2 = 1;
        if (audioQuality != 1 && i != 1) {
            i2 = 2;
            if (audioQuality != 2 && i != 2) {
                int audioQualityFromMediaProfileForMediaInfo = getAudioQualityFromMediaProfileForMediaInfo(audioQuality);
                if (audioQualityFromMediaProfileForMediaInfo != 0) {
                    return audioQualityFromMediaProfileForMediaInfo;
                }
                if (i == 19) {
                    return 8;
                }
            }
        }
        return i2;
    }

    static {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        sAudioQualityForMediaProfileAndMediaInfo = linkedHashMap;
        linkedHashMap.put(1, 1);
        linkedHashMap.put(2, 2);
        linkedHashMap.put(11, 4);
        linkedHashMap.put(13, 5);
        linkedHashMap.put(17, 6);
        linkedHashMap.put(18, 7);
        linkedHashMap.put(19, 8);
        linkedHashMap.put(20, 9);
    }
}
