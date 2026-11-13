package com.android.imsstack.enabler.media;

import android.telephony.ims.MediaThreshold;
import android.telephony.imsmedia.MediaQualityThreshold;
import android.telephony.imsmedia.RtpConfig;
import com.android.imsstack.util.ImsLog;
import java.util.Arrays;
import java.util.function.LongToIntFunction;
import java.util.stream.IntStream;

/* JADX INFO: loaded from: classes.dex */
public class MediaConfig {
    private boolean mNotifyCurrentStatus;
    private int mRtcpInactivityTimer;
    RtpConfig mRtpConfig;
    private int[] mRtpInactivityCombinedTimer;
    private int[] mRtpInactivityFwkTimer;
    private int[] mRtpInactivityImsTimer;
    private int[] mRtpJitter;
    private int[] mRtpPacketLossRate;

    public MediaConfig() {
        resetMediaConfig();
    }

    void resetMediaConfig() {
        this.mRtpConfig = null;
        resetMediaQualityThresholds();
    }

    private void resetMediaQualityThresholds() {
        this.mRtpInactivityImsTimer = new int[0];
        this.mRtcpInactivityTimer = 0;
        this.mNotifyCurrentStatus = false;
        this.mRtpInactivityCombinedTimer = new int[0];
        resetMediaThreshold();
    }

    private void resetMediaThreshold() {
        this.mRtpInactivityFwkTimer = new int[0];
        this.mRtpPacketLossRate = new int[0];
        this.mRtpJitter = new int[0];
    }

    public void updateRtpConfig(RtpConfig rtpConfig) {
        RtpConfig rtpConfig2 = this.mRtpConfig;
        if (rtpConfig2 != null && rtpConfig2.getAccessNetwork() != rtpConfig.getAccessNetwork()) {
            this.mNotifyCurrentStatus = true;
        } else {
            this.mNotifyCurrentStatus = false;
        }
        ImsLog.d("updateRtpConfig - mNotifyCurrentStatus: " + this.mNotifyCurrentStatus);
        this.mRtpConfig = rtpConfig;
    }

    public RtpConfig getRtpConfig() {
        return this.mRtpConfig;
    }

    public MediaQualityThreshold getMediaQualityThreshold() {
        return new MediaQualityThreshold.Builder().setRtpInactivityTimerMillis(this.mRtpInactivityCombinedTimer).setRtcpInactivityTimerMillis(this.mRtcpInactivityTimer).setRtpHysteresisTimeInMillis(3000).setRtpPacketLossDurationMillis(3000).setRtpPacketLossRate(this.mRtpPacketLossRate).setRtpJitterMillis(this.mRtpJitter).setNotifyCurrentStatus(this.mNotifyCurrentStatus).build();
    }

    public void updateMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold, boolean z) {
        this.mRtcpInactivityTimer = mediaQualityThreshold.getRtcpInactivityTimerMillis();
        int[] rtpInactivityTimerMillis = mediaQualityThreshold.getRtpInactivityTimerMillis();
        this.mRtpInactivityImsTimer = rtpInactivityTimerMillis;
        if (z && this.mRtpInactivityFwkTimer.length != 0) {
            this.mRtpInactivityCombinedTimer = IntStream.concat(Arrays.stream(rtpInactivityTimerMillis), Arrays.stream(this.mRtpInactivityFwkTimer)).toArray();
        } else {
            this.mRtpInactivityCombinedTimer = Arrays.copyOf(rtpInactivityTimerMillis, rtpInactivityTimerMillis.length);
        }
    }

    public void updateMediaQualityThreshold(MediaThreshold mediaThreshold) {
        if (mediaThreshold != null) {
            this.mRtpPacketLossRate = Arrays.copyOf(mediaThreshold.getThresholdsRtpPacketLossRate(), mediaThreshold.getThresholdsRtpPacketLossRate().length);
            this.mRtpJitter = Arrays.copyOf(mediaThreshold.getThresholdsRtpJitterMillis(), mediaThreshold.getThresholdsRtpJitterMillis().length);
            try {
                int[] array = Arrays.stream(mediaThreshold.getThresholdsRtpInactivityTimeMillis()).mapToInt(new LongToIntFunction() { // from class: com.android.imsstack.enabler.media.MediaConfig$$ExternalSyntheticLambda0
                    @Override // java.util.function.LongToIntFunction
                    public final int applyAsInt(long j) {
                        return Math.toIntExact(j);
                    }
                }).toArray();
                this.mRtpInactivityFwkTimer = array;
                int[] iArr = this.mRtpInactivityImsTimer;
                if (iArr.length == 0) {
                    this.mRtpInactivityCombinedTimer = Arrays.copyOf(array, array.length);
                } else {
                    this.mRtpInactivityCombinedTimer = IntStream.concat(Arrays.stream(iArr), Arrays.stream(this.mRtpInactivityFwkTimer)).toArray();
                }
                return;
            } catch (ArithmeticException e) {
                ImsLog.e("ArithmeticException: " + e.getMessage());
                return;
            }
        }
        ImsLog.d("clear MediaThreshold");
        resetMediaThreshold();
        int[] iArr2 = this.mRtpInactivityImsTimer;
        if (iArr2.length != 0) {
            this.mRtpInactivityCombinedTimer = Arrays.copyOf(iArr2, iArr2.length);
        } else {
            this.mRtpInactivityCombinedTimer = new int[0];
        }
    }
}
