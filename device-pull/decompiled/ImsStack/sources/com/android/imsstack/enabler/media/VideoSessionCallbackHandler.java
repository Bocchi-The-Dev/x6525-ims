package com.android.imsstack.enabler.media;

import android.os.Parcel;
import android.telephony.imsmedia.RtpReceptionStats;
import android.telephony.imsmedia.VideoConfig;
import com.android.imsstack.enabler.mtc.IMtcMediaInterface;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class VideoSessionCallbackHandler {
    private final IMtcMediaInterface mMtcMediaInterface;

    public VideoSessionCallbackHandler(IMtcMediaInterface iMtcMediaInterface) {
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
        parcelObtain.writeInt(1);
        parcelObtain.writeInt(i);
        if (i == 0) {
            getMtcMediaInterface().videoSessionOpened();
        }
        getMtcMediaInterface().sendRequest(parcelObtain);
    }

    public void modifySessionResponse(VideoConfig videoConfig, int i) {
        ImsLog.d("modifySessionResponse");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1502);
        parcelObtain.writeInt(1);
        videoConfig.writeToParcel(parcelObtain, 1);
        parcelObtain.writeInt(i);
        getMtcMediaInterface().sendRequest(parcelObtain);
    }

    public void firstMediaPacketReceived(VideoConfig videoConfig) {
        ImsLog.d("firstMediaPacketReceived");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1511);
        parcelObtain.writeInt(1);
        videoConfig.writeToParcel(parcelObtain, 1);
        getMtcMediaInterface().sendRequest(parcelObtain);
    }

    public void onNotifyMediaInactivity(int i) {
        ImsLog.d("onNotifyMediaInactivity");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1513);
        parcelObtain.writeInt(1);
        parcelObtain.writeInt(i);
        getMtcMediaInterface().sendRequest(parcelObtain);
    }

    public void onNotifyBitrate(int i) {
        ImsLog.d("onNotifyBitrate");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1561);
        parcelObtain.writeInt(1);
        parcelObtain.writeInt(i);
        getMtcMediaInterface().sendRequest(parcelObtain);
    }

    public void onNotifyQosInfo(String str, int i, boolean z) {
        ImsLog.d("onNotifyQosInfo remoteAddress= " + str + " remotePort= " + i + " result= " + z);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1518);
        parcelObtain.writeInt(1);
        parcelObtain.writeString(str);
        parcelObtain.writeInt(i);
        parcelObtain.writeBoolean(z);
        getMtcMediaInterface().sendRequest(parcelObtain);
    }

    public void onNotifyRtpReceptionStats(RtpReceptionStats rtpReceptionStats) {
        ImsLog.d("onNotifyRtpReceptionStats: stats= " + rtpReceptionStats);
        getMtcMediaInterface().onNotifyRtpReceptionStats(1, rtpReceptionStats);
    }
}
