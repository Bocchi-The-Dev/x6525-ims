package com.android.imsstack.enabler.media;

import android.os.Parcel;
import android.telephony.imsmedia.TextConfig;
import com.android.imsstack.enabler.mtc.IMtcMediaInterface;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class TextSessionCallbackHandler {
    private final IMtcMediaInterface mMtcMediaInterface;

    public TextSessionCallbackHandler(IMtcMediaInterface iMtcMediaInterface) {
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
        parcelObtain.writeInt(2);
        parcelObtain.writeInt(i);
        getMtcMediaInterface().sendRequest(parcelObtain);
    }

    public void modifySessionResponse(TextConfig textConfig, int i) {
        ImsLog.d("modifySessionResponse");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1502);
        parcelObtain.writeInt(2);
        textConfig.writeToParcel(parcelObtain, 1);
        parcelObtain.writeInt(i);
        getMtcMediaInterface().sendRequest(parcelObtain);
    }

    public void onRttReceived(String str) {
        ImsLog.d("onRttReceived");
        if (str != null) {
            getMtcMediaInterface().rttMessageReceived(str);
        }
    }

    public void onNotifyMediaInactivity(int i) {
        ImsLog.d("onNotifyMediaInactivity");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1513);
        parcelObtain.writeInt(2);
        parcelObtain.writeInt(i);
        getMtcMediaInterface().sendRequest(parcelObtain);
    }

    public void onNotifyQosInfo(String str, int i, boolean z) {
        ImsLog.d("onNotifyQosInfo remoteAddress= " + str + " remotePort= " + i + " result= " + z);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1518);
        parcelObtain.writeInt(2);
        parcelObtain.writeString(str);
        parcelObtain.writeInt(i);
        parcelObtain.writeBoolean(z);
        getMtcMediaInterface().sendRequest(parcelObtain);
    }
}
