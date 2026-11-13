package com.android.telephony.imsmedia;

import android.os.Parcel;
import android.telephony.imsmedia.MediaQualityThreshold;
import android.telephony.imsmedia.TextConfig;

/* JADX INFO: loaded from: classes.dex */
public class TextLocalSession {
    private long mNativeObject;
    private int mSessionId;

    TextLocalSession(int i, long j) {
        this.mSessionId = i;
        this.mNativeObject = j;
    }

    public void sendRequest(int i, Parcel parcel) {
        if (this.mNativeObject == 0 || parcel == null) {
            return;
        }
        JNIImsMediaService.sendMessage(this.mNativeObject, i, parcel.marshall());
        parcel.recycle();
    }

    public void modifySession(TextConfig textConfig) {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(103);
        if (textConfig != null) {
            textConfig.writeToParcel(parcelObtain, 0);
        }
        sendRequest(this.mSessionId, parcelObtain);
    }

    public void setMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold) {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(104);
        if (mediaQualityThreshold != null) {
            mediaQualityThreshold.writeToParcel(parcelObtain, 0);
        }
        sendRequest(this.mSessionId, parcelObtain);
    }

    public void sendRtt(String str) {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(105);
        parcelObtain.writeString(str);
        sendRequest(this.mSessionId, parcelObtain);
    }
}
