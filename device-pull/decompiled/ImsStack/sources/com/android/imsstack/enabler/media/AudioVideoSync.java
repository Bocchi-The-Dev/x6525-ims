package com.android.imsstack.enabler.media;

import android.telephony.imsmedia.RtpReceptionStats;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class AudioVideoSync {
    private MarkedRtpStats mAudioStats = null;
    private int mAudioClockRate = 0;
    private MarkedRtpStats mVideoStats = null;
    private int mVideoClockRate = 0;
    private int mVideoDelay = 0;
    private boolean mAudioStatUpdated = false;
    private boolean mVideoStatUpdated = false;

    private double convertNtpToMillisec(long j) {
        return (((double) ((int) (j >> 32))) + (((double) ((int) ((j << 32) >> 32))) / 4.294967295E9d)) * 1000.0d;
    }

    class MarkedRtpStats {
        public RtpReceptionStats stats;
        public long time;

        private MarkedRtpStats(AudioVideoSync audioVideoSync) {
        }
    }

    public void setAudioClockRate(int i) {
        this.mAudioClockRate = i;
    }

    public void setVideoClockRate(int i) {
        this.mVideoClockRate = i;
    }

    public void setAudioStats(RtpReceptionStats rtpReceptionStats) {
        if (this.mAudioStats == null) {
            this.mAudioStats = new MarkedRtpStats();
        }
        this.mAudioStats.time = System.currentTimeMillis();
        RtpReceptionStats rtpReceptionStats2 = this.mAudioStats.stats;
        this.mAudioStatUpdated = rtpReceptionStats2 == null || rtpReceptionStats2.getRtpTimestamp() != rtpReceptionStats.getRtpTimestamp();
        this.mAudioStats.stats = rtpReceptionStats;
    }

    public void setVideoStats(RtpReceptionStats rtpReceptionStats) {
        if (this.mVideoStats == null) {
            this.mVideoStats = new MarkedRtpStats();
        }
        this.mVideoStats.time = System.currentTimeMillis();
        RtpReceptionStats rtpReceptionStats2 = this.mVideoStats.stats;
        this.mVideoStatUpdated = rtpReceptionStats2 == null || rtpReceptionStats2.getRtpTimestamp() != rtpReceptionStats.getRtpTimestamp();
        this.mVideoStats.stats = rtpReceptionStats;
    }

    public int getVideoDelay() {
        calculateVideoDelay();
        return this.mVideoDelay;
    }

    private void calculateVideoDelay() {
        MarkedRtpStats markedRtpStats = this.mAudioStats;
        if (markedRtpStats == null || this.mVideoStats == null || this.mAudioClockRate == 0 || this.mVideoClockRate == 0 || !this.mAudioStatUpdated || !this.mVideoStatUpdated) {
            this.mVideoDelay = 0;
            return;
        }
        int iConvertNtpToMillisec = (((int) convertNtpToMillisec(this.mAudioStats.stats.getRtcpSrNtpTimestamp())) - ((markedRtpStats.stats.getRtcpSrTimestamp() - this.mAudioStats.stats.getRtpTimestamp()) / this.mAudioClockRate)) - this.mAudioStats.stats.getJitterBufferMs();
        int iConvertNtpToMillisec2 = (((int) convertNtpToMillisec(this.mVideoStats.stats.getRtcpSrNtpTimestamp())) - ((this.mVideoStats.stats.getRtcpSrTimestamp() - this.mVideoStats.stats.getRtpTimestamp()) / this.mVideoClockRate)) - this.mVideoStats.stats.getJitterBufferMs();
        MarkedRtpStats markedRtpStats2 = this.mVideoStats;
        long j = markedRtpStats2.time - this.mAudioStats.time;
        int jitterBufferMs = markedRtpStats2.stats.getJitterBufferMs() - this.mAudioStats.stats.getJitterBufferMs();
        int i = iConvertNtpToMillisec2 - iConvertNtpToMillisec;
        int iTrimOff = this.mVideoDelay + (jitterBufferMs < 0 ? trimOff(-jitterBufferMs, 10, 10) : -trimOff(jitterBufferMs, 0, 10));
        this.mVideoDelay = iTrimOff;
        if (iTrimOff < 0) {
            this.mVideoDelay = 0;
        }
        if (this.mVideoDelay > 400) {
            this.mVideoDelay = 400;
        }
        ImsLog.d("report=" + j + ", ntp=" + i + ", jbm=" + jitterBufferMs);
    }

    private int trimOff(int i, int i2, int i3) {
        if (i3 <= 0) {
            return 0;
        }
        return ((i + i2) / i3) * i3;
    }
}
