package com.android.imsstack.enabler.media;

import android.os.Parcel;
import android.telephony.CallQuality;
import android.telephony.ims.MediaThreshold;
import android.telephony.imsmedia.AudioConfig;
import android.telephony.imsmedia.MediaQualityStatus;
import android.telephony.imsmedia.RtpReceptionStats;
import com.android.imsstack.enabler.mtc.IMtcMediaInterface;
import com.android.imsstack.util.ImsLog;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/* JADX INFO: loaded from: classes.dex */
public class AudioSessionCallbackHandler {
    private final IMtcMediaInterface mMtcMediaInterface;

    public AudioSessionCallbackHandler(IMtcMediaInterface iMtcMediaInterface) {
        this.mMtcMediaInterface = iMtcMediaInterface;
        ImsLog.d("Constructor - Exit");
    }

    private IMtcMediaInterface getMtcMediaInterface() {
        return this.mMtcMediaInterface;
    }

    public void openSessionResponse(int i) {
        ImsLog.d("openSessionResponse Result=" + i);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1501);
        parcelObtain.writeInt(0);
        parcelObtain.writeInt(i);
        if (i == 0) {
            getMtcMediaInterface().audioSessionOpened();
        }
        getMtcMediaInterface().sendRequest(parcelObtain);
    }

    public void modifySessionResponse(AudioConfig audioConfig, int i) {
        ImsLog.d("modifySessionResponse");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1502);
        parcelObtain.writeInt(0);
        audioConfig.writeToParcel(parcelObtain, 1);
        parcelObtain.writeInt(i);
        getMtcMediaInterface().sendRequest(parcelObtain);
    }

    public void addConfigResponse(AudioConfig audioConfig, int i) {
        ImsLog.d("addConfigResponse");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1503);
        parcelObtain.writeInt(0);
        audioConfig.writeToParcel(parcelObtain, 1);
        parcelObtain.writeInt(i);
        getMtcMediaInterface().sendRequest(parcelObtain);
    }

    public void confirmConfigResponse(AudioConfig audioConfig, int i) {
        ImsLog.d("confirmConfigResponse");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1504);
        parcelObtain.writeInt(0);
        audioConfig.writeToParcel(parcelObtain, 1);
        parcelObtain.writeInt(i);
        getMtcMediaInterface().sendRequest(parcelObtain);
    }

    public void firstMediaPacketReceived(AudioConfig audioConfig) {
        ImsLog.d("firstMediaPacketReceived");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1511);
        parcelObtain.writeInt(0);
        audioConfig.writeToParcel(parcelObtain, 1);
        getMtcMediaInterface().sendRequest(parcelObtain);
    }

    public void headerExtensionReceived(List list) {
        ImsLog.d("headerExtensionReceived");
        getMtcMediaInterface().rtpHeaderExtensionsReceived((Set) list.stream().collect(Collectors.toSet()));
    }

    public void onNotifyIncomingDtmfReceived(int i, int i2) {
        ImsLog.v("onNotifyIncomingDtmfReceived: dtmfDigit= " + i + " duration= " + i2);
        getMtcMediaInterface().onNotifyIncomingDtmfReceived(i, i2);
    }

    public void onNotifyMediaQualityStatus(int i, MediaQualityStatus mediaQualityStatus) {
        ImsLog.d("onNotifyMediaQualityStatus");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1513);
        parcelObtain.writeInt(0);
        parcelObtain.writeInt(mediaQualityStatus.getRtpInactivityTimeMillis());
        parcelObtain.writeInt(mediaQualityStatus.getRtcpInactivityTimeMillis());
        getMtcMediaInterface().sendRequest(parcelObtain);
        getMtcMediaInterface().mediaQualityStatusChanged(0, i, mediaQualityStatus);
    }

    public MediaThreshold getMediaThreshold(int i) {
        ImsLog.d("getMediaThreshold for sessionType[" + i + "]");
        return getMtcMediaInterface().getMediaThreshold(i);
    }

    public void callQualityChanged(CallQuality callQuality) {
        ImsLog.d("callQualityChanged");
        getMtcMediaInterface().callQualityChanged(callQuality);
    }

    public void closeSessionResponse() {
        ImsLog.d("closeSessionResponse");
        getMtcMediaInterface().audioSessionClosed();
    }

    public void nofityMediaDetach() {
        ImsLog.d("nofityMediaDetach");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1517);
        getMtcMediaInterface().sendRequest(parcelObtain);
    }

    public void onNotifyQosInfo(String str, int i, boolean z) {
        ImsLog.d("onNotifyQosInfo remoteAddress= " + str + " remotePort= " + i + " result= " + z);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1518);
        parcelObtain.writeInt(0);
        parcelObtain.writeString(str);
        parcelObtain.writeInt(i);
        parcelObtain.writeBoolean(z);
        getMtcMediaInterface().sendRequest(parcelObtain);
    }

    public void triggerAnbrQuery(int i, int i2, int i3) {
        ImsLog.d("triggerAnbrQuery");
        getMtcMediaInterface().triggerAnbrQuery(i, i2, i3);
    }

    public void notifyAnbrReceived(int i, int i2, int i3) {
        ImsLog.d("notifyAnbrReceived - NOTIFY_ANBR_RECEIVED");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1521);
        parcelObtain.writeInt(0);
        parcelObtain.writeInt(i);
        parcelObtain.writeInt(i2);
        parcelObtain.writeInt(i3);
        getMtcMediaInterface().sendRequest(parcelObtain);
    }

    public void onNotifyRtpReceptionStats(RtpReceptionStats rtpReceptionStats) {
        ImsLog.d("onNotifyRtpReceptionStats: stats= " + rtpReceptionStats);
        getMtcMediaInterface().onNotifyRtpReceptionStats(0, rtpReceptionStats);
    }
}
