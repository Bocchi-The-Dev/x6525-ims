package com.android.imsstack.enabler.mtc;

/* JADX INFO: loaded from: classes.dex */
public abstract class MtcMediaInfo {
    public static int getAudioQuality(MediaInfo mediaInfo) {
        return mediaInfo.audioQuality;
    }

    public static int getAudioDirection(MediaInfo mediaInfo) {
        return mediaInfo.audioDir;
    }

    public static int getVideoQuality(MediaInfo mediaInfo) {
        return mediaInfo.videoQuality;
    }

    public static int getVideoDirection(MediaInfo mediaInfo) {
        return mediaInfo.videoDir;
    }

    public static int getTextDirection(MediaInfo mediaInfo) {
        return mediaInfo.textDir;
    }

    public static int getGttMode(MediaInfo mediaInfo) {
        return mediaInfo.gttMode;
    }
}
