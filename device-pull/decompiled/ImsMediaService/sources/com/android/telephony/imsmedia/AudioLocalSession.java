package com.android.telephony.imsmedia;

import android.os.Parcel;
import android.telephony.ims.RtpHeaderExtension;
import android.telephony.imsmedia.AudioConfig;
import android.telephony.imsmedia.MediaQualityThreshold;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class AudioLocalSession {
    private long mNativeObject;
    private int mSessionId;

    AudioLocalSession(int i, long j) {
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

    public void modifySession(AudioConfig audioConfig) {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(103);
        if (audioConfig != null) {
            audioConfig.writeToParcel(parcelObtain, 0);
        }
        sendRequest(this.mSessionId, parcelObtain);
    }

    public void addConfig(AudioConfig audioConfig) {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(104);
        if (audioConfig != null) {
            audioConfig.writeToParcel(parcelObtain, 0);
        }
        sendRequest(this.mSessionId, parcelObtain);
    }

    public void deleteConfig(AudioConfig audioConfig) {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(105);
        if (audioConfig != null) {
            audioConfig.writeToParcel(parcelObtain, 0);
        }
        sendRequest(this.mSessionId, parcelObtain);
    }

    public void confirmConfig(AudioConfig audioConfig) {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(106);
        if (audioConfig != null) {
            audioConfig.writeToParcel(parcelObtain, 0);
        }
        sendRequest(this.mSessionId, parcelObtain);
    }

    public void sendDtmf(char c, int i) {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(107);
        parcelObtain.writeByte((byte) c);
        parcelObtain.writeInt(i);
        sendRequest(this.mSessionId, parcelObtain);
    }

    public void sendHeaderExtension(List list) {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(108);
        parcelObtain.writeInt(list.size());
        Iterator it = list.iterator();
        while (it.hasNext()) {
            ((RtpHeaderExtension) it.next()).writeToParcel(parcelObtain, 0);
        }
        sendRequest(this.mSessionId, parcelObtain);
    }

    public void setMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold) {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(109);
        if (mediaQualityThreshold != null) {
            mediaQualityThreshold.writeToParcel(parcelObtain, 0);
        }
        sendRequest(this.mSessionId, parcelObtain);
    }

    public void requestRtpReceptionStats(int i) {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(112);
        parcelObtain.writeInt(i);
        sendRequest(this.mSessionId, parcelObtain);
    }

    public void adjustDelay(int i) {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(113);
        parcelObtain.writeInt(i);
        sendRequest(this.mSessionId, parcelObtain);
    }
}
