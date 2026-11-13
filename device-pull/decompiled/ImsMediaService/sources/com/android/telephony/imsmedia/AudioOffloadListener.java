package com.android.telephony.imsmedia;

import android.hardware.radio.ims.media.CallQuality;
import android.hardware.radio.ims.media.IImsMediaSessionListener;
import android.hardware.radio.ims.media.MediaQualityStatus;
import android.hardware.radio.ims.media.RtpConfig;
import android.hardware.radio.ims.media.RtpHeaderExtension;
import android.hardware.radio.ims.media.RtpReceptionStats;
import android.os.Handler;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/* JADX INFO: loaded from: classes.dex */
final class AudioOffloadListener extends IImsMediaSessionListener.Stub {
    private Handler handler;

    @Override // android.hardware.radio.ims.media.IImsMediaSessionListener
    public int getInterfaceVersion() {
        return 2;
    }

    @Override // android.hardware.radio.ims.media.IImsMediaSessionListener
    public String getInterfaceHash() {
        return "32f1efa112630eb17660b761f3350407239ee725";
    }

    @Override // android.hardware.radio.ims.media.IImsMediaSessionListener
    public void onModifySessionResponse(RtpConfig rtpConfig, int i) {
        Utils.sendMessage(this.handler, 203, i, -1, Utils.convertToAudioConfig(rtpConfig));
    }

    @Override // android.hardware.radio.ims.media.IImsMediaSessionListener
    public void onFirstMediaPacketReceived(RtpConfig rtpConfig) {
        Utils.sendMessage(this.handler, 206, Utils.convertToAudioConfig(rtpConfig));
    }

    @Override // android.hardware.radio.ims.media.IImsMediaSessionListener
    public void onHeaderExtensionReceived(List list) {
        Utils.sendMessage(this.handler, 207, list.stream().map(new Function() { // from class: com.android.telephony.imsmedia.AudioOffloadListener$$ExternalSyntheticLambda0
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return Utils.convertRtpHeaderExtension((RtpHeaderExtension) obj);
            }
        }).collect(Collectors.toList()));
    }

    @Override // android.hardware.radio.ims.media.IImsMediaSessionListener
    public void notifyMediaQualityStatus(MediaQualityStatus mediaQualityStatus) {
        Utils.sendMessage(this.handler, 208, Utils.convertMediaQualityStatus(mediaQualityStatus));
    }

    @Override // android.hardware.radio.ims.media.IImsMediaSessionListener
    public void triggerAnbrQuery(RtpConfig rtpConfig) {
        Utils.sendMessage(this.handler, 209, Utils.convertToAudioConfig(rtpConfig));
    }

    @Override // android.hardware.radio.ims.media.IImsMediaSessionListener
    public void onDtmfReceived(char c, int i) {
        Utils.sendMessage(this.handler, 210, c, i);
    }

    @Override // android.hardware.radio.ims.media.IImsMediaSessionListener
    public void onCallQualityChanged(CallQuality callQuality) {
        Utils.sendMessage(this.handler, 211, Utils.convertCallQuality(callQuality));
    }

    @Override // android.hardware.radio.ims.media.IImsMediaSessionListener
    public void notifyRtpReceptionStats(RtpReceptionStats rtpReceptionStats) {
        Utils.sendMessage(this.handler, 213, Utils.convertRtpReceptionStats(rtpReceptionStats));
    }

    AudioOffloadListener(Handler handler) {
        this.handler = handler;
    }
}
