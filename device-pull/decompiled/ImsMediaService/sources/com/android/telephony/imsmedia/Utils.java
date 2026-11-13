package com.android.telephony.imsmedia;

import android.hardware.radio.ims.media.AmrParams;
import android.hardware.radio.ims.media.AnbrMode;
import android.hardware.radio.ims.media.CodecMode;
import android.hardware.radio.ims.media.CodecParams;
import android.hardware.radio.ims.media.CodecSpecificParams;
import android.hardware.radio.ims.media.DtmfParams;
import android.hardware.radio.ims.media.EvsParams;
import android.hardware.radio.ims.media.MediaQualityThreshold;
import android.hardware.radio.ims.media.RtcpConfig;
import android.hardware.radio.ims.media.RtpAddress;
import android.hardware.radio.ims.media.RtpHeaderExtension;
import android.hardware.radio.ims.media.RtpSessionParams;
import android.net.InetAddresses;
import android.os.Handler;
import android.os.ParcelFileDescriptor;
import android.telephony.CallQuality;
import android.telephony.imsmedia.AudioConfig;
import android.telephony.imsmedia.MediaQualityStatus;
import android.telephony.imsmedia.RtpConfig;
import android.telephony.imsmedia.RtpReceptionStats;
import java.net.InetSocketAddress;
import java.util.Arrays;

/* JADX INFO: loaded from: classes.dex */
public abstract class Utils {

    final class OpenSessionParams {
        private final ImsMediaController.OpenSessionCallback callback;
        private final ParcelFileDescriptor rtcpFd;
        private final RtpConfig rtpConfig;
        private final ParcelFileDescriptor rtpFd;

        OpenSessionParams(ParcelFileDescriptor parcelFileDescriptor, ParcelFileDescriptor parcelFileDescriptor2, RtpConfig rtpConfig, ImsMediaController.OpenSessionCallback openSessionCallback) {
            this.rtpFd = parcelFileDescriptor;
            this.rtcpFd = parcelFileDescriptor2;
            this.rtpConfig = rtpConfig;
            this.callback = openSessionCallback;
        }

        ParcelFileDescriptor getRtpFd() {
            return this.rtpFd;
        }

        ParcelFileDescriptor getRtcpFd() {
            return this.rtcpFd;
        }

        RtpConfig getRtpConfig() {
            return this.rtpConfig;
        }

        ImsMediaController.OpenSessionCallback getCallback() {
            return this.callback;
        }
    }

    static void sendMessage(Handler handler, int i) {
        handler.obtainMessage(i).sendToTarget();
    }

    static void sendMessage(Handler handler, int i, Object obj) {
        handler.obtainMessage(i, obj).sendToTarget();
    }

    static void sendMessage(Handler handler, int i, int i2, int i3) {
        handler.obtainMessage(i, i2, i3).sendToTarget();
    }

    static void sendMessage(Handler handler, int i, int i2, int i3, Object obj) {
        handler.obtainMessage(i, i2, i3, obj).sendToTarget();
    }

    private static RtpAddress buildRtpAddress(AudioConfig audioConfig) {
        RtpAddress rtpAddress = new RtpAddress();
        rtpAddress.ipAddress = audioConfig.getRemoteRtpAddress().getAddress().getHostAddress();
        rtpAddress.portNumber = audioConfig.getRemoteRtpAddress().getPort();
        return rtpAddress;
    }

    private static DtmfParams buildDtmfParams(AudioConfig audioConfig) {
        DtmfParams dtmfParams = new DtmfParams();
        dtmfParams.txPayloadTypeNumber = audioConfig.getTxDtmfPayloadTypeNumber();
        dtmfParams.rxPayloadTypeNumber = audioConfig.getRxDtmfPayloadTypeNumber();
        dtmfParams.samplingRateKHz = audioConfig.getDtmfSamplingRateKHz();
        return dtmfParams;
    }

    private static AmrParams buildAmrParams(AudioConfig audioConfig) {
        AmrParams amrParams = new AmrParams();
        amrParams.amrMode = audioConfig.getAmrParams().getAmrMode();
        amrParams.octetAligned = audioConfig.getAmrParams().getOctetAligned();
        amrParams.maxRedundancyMillis = audioConfig.getAmrParams().getMaxRedundancyMillis();
        return amrParams;
    }

    private static EvsParams buildEvsParams(AudioConfig audioConfig) {
        EvsParams evsParams = new EvsParams();
        evsParams.bandwidth = audioConfig.getEvsParams().getEvsBandwidth();
        evsParams.evsMode = audioConfig.getEvsParams().getEvsMode();
        evsParams.channelAwareMode = audioConfig.getEvsParams().getChannelAwareMode();
        evsParams.useHeaderFullOnly = audioConfig.getEvsParams().getUseHeaderFullOnly();
        evsParams.codecModeRequest = audioConfig.getEvsParams().getCodecModeRequest();
        return evsParams;
    }

    private static CodecParams buildCodecParams(AudioConfig audioConfig) {
        CodecParams codecParams = new CodecParams();
        codecParams.codecType = audioConfig.getCodecType();
        codecParams.rxPayloadTypeNumber = audioConfig.getRxPayloadTypeNumber();
        codecParams.txPayloadTypeNumber = audioConfig.getTxPayloadTypeNumber();
        codecParams.samplingRateKHz = audioConfig.getSamplingRateKHz();
        codecParams.dtxEnabled = audioConfig.getDtxEnabled();
        if (audioConfig.getCodecType() == 1 || audioConfig.getCodecType() == 2) {
            CodecSpecificParams codecSpecificParams = new CodecSpecificParams();
            codecParams.codecSpecificParams = codecSpecificParams;
            codecSpecificParams.setAmr(buildAmrParams(audioConfig));
            return codecParams;
        }
        if (audioConfig.getCodecType() == 4) {
            CodecSpecificParams codecSpecificParams2 = new CodecSpecificParams();
            codecParams.codecSpecificParams = codecSpecificParams2;
            codecSpecificParams2.setEvs(buildEvsParams(audioConfig));
        }
        return codecParams;
    }

    private static AnbrMode buildAnbrMode(AudioConfig audioConfig) {
        AnbrMode anbrMode = new AnbrMode();
        if (audioConfig.getAnbrMode() == null) {
            return null;
        }
        if (audioConfig.getCodecType() == 1 || audioConfig.getCodecType() == 2) {
            anbrMode.anbrUplinkMode = new CodecMode();
            anbrMode.anbrDownlinkMode = new CodecMode();
            anbrMode.anbrUplinkMode.setAmr(audioConfig.getAnbrMode().getAnbrUplinkCodecMode());
            anbrMode.anbrDownlinkMode.setAmr(audioConfig.getAnbrMode().getAnbrDownlinkCodecMode());
            return anbrMode;
        }
        if (audioConfig.getCodecType() == 4) {
            anbrMode.anbrUplinkMode = new CodecMode();
            anbrMode.anbrDownlinkMode = new CodecMode();
            anbrMode.anbrUplinkMode.setEvs(audioConfig.getAnbrMode().getAnbrUplinkCodecMode());
            anbrMode.anbrDownlinkMode.setEvs(audioConfig.getAnbrMode().getAnbrDownlinkCodecMode());
        }
        return anbrMode;
    }

    private static RtpSessionParams buildSessionParams(AudioConfig audioConfig) {
        RtpSessionParams rtpSessionParams = new RtpSessionParams();
        rtpSessionParams.pTimeMillis = audioConfig.getPtimeMillis();
        rtpSessionParams.maxPtimeMillis = audioConfig.getMaxPtimeMillis();
        rtpSessionParams.dscp = audioConfig.getDscp();
        rtpSessionParams.dtmfParams = buildDtmfParams(audioConfig);
        rtpSessionParams.codecParams = buildCodecParams(audioConfig);
        return rtpSessionParams;
    }

    private static RtcpConfig buildRtcpConfig(AudioConfig audioConfig) {
        RtcpConfig rtcpConfig = new RtcpConfig();
        rtcpConfig.canonicalName = audioConfig.getRtcpConfig().getCanonicalName();
        rtcpConfig.transmitPort = audioConfig.getRtcpConfig().getTransmitPort();
        rtcpConfig.transmitIntervalSec = audioConfig.getRtcpConfig().getIntervalSec();
        rtcpConfig.rtcpXrBlocks = audioConfig.getRtcpConfig().getRtcpXrBlockTypes();
        return rtcpConfig;
    }

    public static android.hardware.radio.ims.media.RtpConfig convertToRtpConfig(AudioConfig audioConfig) {
        if (audioConfig == null) {
            return null;
        }
        android.hardware.radio.ims.media.RtpConfig rtpConfig = new android.hardware.radio.ims.media.RtpConfig();
        rtpConfig.direction = audioConfig.getMediaDirection();
        rtpConfig.accessNetwork = audioConfig.getAccessNetwork();
        rtpConfig.remoteAddress = buildRtpAddress(audioConfig);
        rtpConfig.sessionParams = buildSessionParams(audioConfig);
        rtpConfig.rtcpConfig = buildRtcpConfig(audioConfig);
        rtpConfig.anbrModeParams = buildAnbrMode(audioConfig);
        return rtpConfig;
    }

    private static android.telephony.imsmedia.RtcpConfig buildRtcpConfig(android.hardware.radio.ims.media.RtpConfig rtpConfig) {
        if (rtpConfig.rtcpConfig == null) {
            return null;
        }
        return new android.telephony.imsmedia.RtcpConfig.Builder().setCanonicalName(rtpConfig.rtcpConfig.canonicalName).setTransmitPort(rtpConfig.rtcpConfig.transmitPort).setIntervalSec(rtpConfig.rtcpConfig.transmitIntervalSec).setRtcpXrBlockTypes(rtpConfig.rtcpConfig.rtcpXrBlocks).build();
    }

    private static android.telephony.imsmedia.EvsParams buildEvsParams(android.hardware.radio.ims.media.RtpConfig rtpConfig) {
        RtpSessionParams rtpSessionParams;
        CodecParams codecParams;
        CodecSpecificParams codecSpecificParams;
        if (rtpConfig == null || (rtpSessionParams = rtpConfig.sessionParams) == null || (codecParams = rtpSessionParams.codecParams) == null || (codecSpecificParams = codecParams.codecSpecificParams) == null || codecSpecificParams.getTag() != 1) {
            return null;
        }
        EvsParams evs = rtpConfig.sessionParams.codecParams.codecSpecificParams.getEvs();
        return new android.telephony.imsmedia.EvsParams.Builder().setEvsbandwidth(evs.bandwidth).setEvsMode(evs.evsMode).setChannelAwareMode(evs.channelAwareMode).setHeaderFullOnly(evs.useHeaderFullOnly).setCodecModeRequest(evs.codecModeRequest).build();
    }

    private static android.telephony.imsmedia.AmrParams buildAmrParams(android.hardware.radio.ims.media.RtpConfig rtpConfig) {
        RtpSessionParams rtpSessionParams;
        CodecParams codecParams;
        CodecSpecificParams codecSpecificParams;
        if (rtpConfig == null || (rtpSessionParams = rtpConfig.sessionParams) == null || (codecParams = rtpSessionParams.codecParams) == null || (codecSpecificParams = codecParams.codecSpecificParams) == null || codecSpecificParams.getTag() != 0) {
            return null;
        }
        AmrParams amr = rtpConfig.sessionParams.codecParams.codecSpecificParams.getAmr();
        return new android.telephony.imsmedia.AmrParams.Builder().setAmrMode(amr.amrMode).setOctetAligned(amr.octetAligned).setMaxRedundancyMillis(amr.maxRedundancyMillis).build();
    }

    private static android.telephony.imsmedia.AnbrMode buildAnbrMode(android.hardware.radio.ims.media.RtpConfig rtpConfig) {
        RtpSessionParams rtpSessionParams;
        CodecParams codecParams;
        if (rtpConfig == null || (rtpSessionParams = rtpConfig.sessionParams) == null || (codecParams = rtpSessionParams.codecParams) == null) {
            return null;
        }
        int i = codecParams.codecType;
        if (i == 4) {
            return new android.telephony.imsmedia.AnbrMode.Builder().setAnbrUplinkCodecMode(rtpConfig.anbrModeParams.anbrUplinkMode.getEvs()).setAnbrDownlinkCodecMode(rtpConfig.anbrModeParams.anbrDownlinkMode.getEvs()).build();
        }
        if (i == 1 || i == 2) {
            return new android.telephony.imsmedia.AnbrMode.Builder().setAnbrUplinkCodecMode(rtpConfig.anbrModeParams.anbrUplinkMode.getAmr()).setAnbrDownlinkCodecMode(rtpConfig.anbrModeParams.anbrDownlinkMode.getAmr()).build();
        }
        return new android.telephony.imsmedia.AnbrMode.Builder().setAnbrUplinkCodecMode(0).setAnbrDownlinkCodecMode(0).build();
    }

    private static InetSocketAddress buildRtpAddress(android.hardware.radio.ims.media.RtpConfig rtpConfig) {
        if (rtpConfig.remoteAddress == null) {
            return null;
        }
        return new InetSocketAddress(InetAddresses.parseNumericAddress(rtpConfig.remoteAddress.ipAddress), rtpConfig.remoteAddress.portNumber);
    }

    public static AudioConfig convertToAudioConfig(android.hardware.radio.ims.media.RtpConfig rtpConfig) {
        if (rtpConfig == null) {
            return null;
        }
        AudioConfig audioConfigBuild = ((AudioConfig.Builder) ((AudioConfig.Builder) ((AudioConfig.Builder) ((AudioConfig.Builder) ((AudioConfig.Builder) new AudioConfig.Builder().setMediaDirection(rtpConfig.direction)).setAccessNetwork(rtpConfig.accessNetwork)).setRemoteRtpAddress(buildRtpAddress(rtpConfig))).setRtcpConfig(buildRtcpConfig(rtpConfig))).setEvsParams(buildEvsParams(rtpConfig)).setAmrParams(buildAmrParams(rtpConfig)).setAnbrMode(buildAnbrMode(rtpConfig))).build();
        RtpSessionParams rtpSessionParams = rtpConfig.sessionParams;
        if (rtpSessionParams != null) {
            audioConfigBuild.setDscp(rtpSessionParams.dscp);
            audioConfigBuild.setPtimeMillis(rtpConfig.sessionParams.pTimeMillis);
            audioConfigBuild.setMaxPtimeMillis(rtpConfig.sessionParams.maxPtimeMillis);
            DtmfParams dtmfParams = rtpConfig.sessionParams.dtmfParams;
            if (dtmfParams != null) {
                audioConfigBuild.setTxDtmfPayloadTypeNumber(dtmfParams.txPayloadTypeNumber);
                audioConfigBuild.setRxDtmfPayloadTypeNumber(dtmfParams.rxPayloadTypeNumber);
                audioConfigBuild.setDtmfSamplingRateKHz(dtmfParams.samplingRateKHz);
            }
            CodecParams codecParams = rtpConfig.sessionParams.codecParams;
            if (codecParams != null) {
                audioConfigBuild.setCodecType(codecParams.codecType);
                audioConfigBuild.setRxPayloadTypeNumber(codecParams.rxPayloadTypeNumber);
                audioConfigBuild.setTxPayloadTypeNumber(codecParams.txPayloadTypeNumber);
                audioConfigBuild.setSamplingRateKHz(codecParams.samplingRateKHz);
                audioConfigBuild.setDtxEnabled(codecParams.dtxEnabled);
            }
        }
        return audioConfigBuild;
    }

    public static MediaQualityThreshold convertMediaQualityThreshold(android.telephony.imsmedia.MediaQualityThreshold mediaQualityThreshold) {
        if (mediaQualityThreshold == null) {
            return null;
        }
        MediaQualityThreshold mediaQualityThreshold2 = new MediaQualityThreshold();
        mediaQualityThreshold2.rtpInactivityTimerMillis = Arrays.copyOf(mediaQualityThreshold.getRtpInactivityTimerMillis(), mediaQualityThreshold.getRtpInactivityTimerMillis().length);
        mediaQualityThreshold2.rtcpInactivityTimerMillis = mediaQualityThreshold.getRtcpInactivityTimerMillis();
        mediaQualityThreshold2.rtpHysteresisTimeInMillis = mediaQualityThreshold.getRtpHysteresisTimeInMillis();
        mediaQualityThreshold2.rtpPacketLossDurationMillis = mediaQualityThreshold.getRtpPacketLossDurationMillis();
        mediaQualityThreshold2.rtpPacketLossRate = Arrays.copyOf(mediaQualityThreshold.getRtpPacketLossRate(), mediaQualityThreshold.getRtpPacketLossRate().length);
        mediaQualityThreshold2.rtpJitterMillis = Arrays.copyOf(mediaQualityThreshold.getRtpJitterMillis(), mediaQualityThreshold.getRtpJitterMillis().length);
        mediaQualityThreshold2.notifyCurrentStatus = mediaQualityThreshold.getNotifyCurrentStatus();
        return mediaQualityThreshold2;
    }

    public static MediaQualityStatus convertMediaQualityStatus(android.hardware.radio.ims.media.MediaQualityStatus mediaQualityStatus) {
        if (mediaQualityStatus == null) {
            return null;
        }
        return new MediaQualityStatus.Builder().setRtpInactivityTimeMillis(mediaQualityStatus.rtpInactivityTimeMillis).setRtcpInactivityTimeMillis(mediaQualityStatus.rtcpInactivityTimeMillis).setRtpPacketLossRate(mediaQualityStatus.rtpPacketLossRate).setRtpJitterMillis(mediaQualityStatus.rtpJitterMillis).build();
    }

    public static RtpHeaderExtension convertRtpHeaderExtension(android.telephony.ims.RtpHeaderExtension rtpHeaderExtension) {
        if (rtpHeaderExtension == null) {
            return null;
        }
        RtpHeaderExtension rtpHeaderExtension2 = new RtpHeaderExtension();
        rtpHeaderExtension2.localId = rtpHeaderExtension.getLocalIdentifier();
        rtpHeaderExtension2.data = rtpHeaderExtension.getExtensionData();
        return rtpHeaderExtension2;
    }

    public static android.telephony.ims.RtpHeaderExtension convertRtpHeaderExtension(RtpHeaderExtension rtpHeaderExtension) {
        if (rtpHeaderExtension == null) {
            return null;
        }
        return new android.telephony.ims.RtpHeaderExtension(rtpHeaderExtension.localId, rtpHeaderExtension.data);
    }

    public static CallQuality convertCallQuality(android.hardware.radio.ims.media.CallQuality callQuality) {
        if (callQuality == null) {
            return null;
        }
        return new CallQuality.Builder().setDownlinkCallQualityLevel(callQuality.downlinkCallQualityLevel).setUplinkCallQualityLevel(callQuality.uplinkCallQualityLevel).setCallDurationMillis(callQuality.callDuration).setNumRtpPacketsTransmitted(callQuality.numRtpPacketsTransmitted).setNumRtpPacketsReceived(callQuality.numRtpPacketsReceived).setNumRtpPacketsTransmittedLost(callQuality.numRtpPacketsTransmittedLost).setNumRtpPacketsNotReceived(callQuality.numRtpPacketsNotReceived).setAverageRelativeJitter(callQuality.averageRelativeJitter).setMaxRelativeJitter(callQuality.maxRelativeJitter).setAverageRoundTripTimeMillis(callQuality.averageRoundTripTime).setCodecType(callQuality.codecType).setRtpInactivityDetected(callQuality.rtpInactivityDetected).setIncomingSilenceDetectedAtCallSetup(callQuality.rxSilenceDetected).setOutgoingSilenceDetectedAtCallSetup(callQuality.txSilenceDetected).setNumVoiceFrames(callQuality.numVoiceFrames).setNumNoDataFrames(callQuality.numNoDataFrames).setNumDroppedRtpPackets(callQuality.numDroppedRtpPackets).setMinPlayoutDelayMillis(callQuality.minPlayoutDelayMillis).setMaxPlayoutDelayMillis(callQuality.maxPlayoutDelayMillis).setNumRtpSidPacketsReceived(callQuality.numRtpSidPacketsReceived).setNumRtpDuplicatePackets(callQuality.numRtpDuplicatePackets).build();
    }

    public static RtpReceptionStats convertRtpReceptionStats(android.hardware.radio.ims.media.RtpReceptionStats rtpReceptionStats) {
        if (rtpReceptionStats == null) {
            return null;
        }
        return new RtpReceptionStats.Builder().setRtpTimestamp(rtpReceptionStats.rtpTimestamp).setRtcpSrTimestamp(rtpReceptionStats.rtcpSrTimestamp).setRtcpSrNtpTimestamp(rtpReceptionStats.rtcpSrNtpTimestamp).setJitterBufferMs(rtpReceptionStats.jitterBufferMs).setRoundTripTimeMs(rtpReceptionStats.roundTripTimeMs).build();
    }
}
