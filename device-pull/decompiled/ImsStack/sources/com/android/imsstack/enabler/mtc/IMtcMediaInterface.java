package com.android.imsstack.enabler.mtc;

import android.os.Parcel;
import android.telephony.CallQuality;
import android.telephony.ims.MediaThreshold;
import android.telephony.imsmedia.MediaQualityStatus;
import android.telephony.imsmedia.RtpReceptionStats;
import com.android.imsstack.enabler.media.IMediaListener;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public interface IMtcMediaInterface {
    void audioSessionClosed();

    void audioSessionOpened();

    void callQualityChanged(CallQuality callQuality);

    MediaThreshold getMediaThreshold(int i);

    void mediaQualityStatusChanged(int i, int i2, MediaQualityStatus mediaQualityStatus);

    void onNotifyIncomingDtmfReceived(int i, int i2);

    void onNotifyRtpReceptionStats(int i, RtpReceptionStats rtpReceptionStats);

    void rtpHeaderExtensionsReceived(Set set);

    void rttMessageReceived(String str);

    void sendRequest(Parcel parcel);

    void setMediaListener(IMediaListener iMediaListener);

    void triggerAnbrQuery(int i, int i2, int i3);

    void videoSessionOpened();
}
