package com.android.telephony.imsmedia;

import android.os.Parcel;
import android.telephony.imsmedia.MediaQualityThreshold;
import android.telephony.imsmedia.VideoConfig;
import android.view.Surface;
import com.android.telephony.imsmedia.util.Log;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class VideoLocalSession {
    private long mNativeObject;
    private int mSessionId;

    VideoLocalSession(int i, long j) {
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

    public void modifySession(VideoConfig videoConfig) {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(103);
        if (videoConfig != null) {
            videoConfig.writeToParcel(parcelObtain, 0);
        }
        sendRequest(this.mSessionId, parcelObtain);
    }

    public void setPreviewSurface(Surface surface) {
        long j = this.mNativeObject;
        if (j != 0) {
            JNIImsMediaService.setPreviewSurface(j, this.mSessionId, surface);
        }
    }

    public void setDisplaySurface(Surface surface) {
        long j = this.mNativeObject;
        if (j != 0) {
            JNIImsMediaService.setDisplaySurface(j, this.mSessionId, surface);
        }
    }

    public void setMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold) {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(107);
        if (mediaQualityThreshold != null) {
            mediaQualityThreshold.writeToParcel(parcelObtain, 0);
        }
        sendRequest(this.mSessionId, parcelObtain);
    }

    public void sendHeaderExtension(List list) {
        Log.dc("VideoLocalSession", "sendHeaderExtension");
    }

    public void requestVideoDataUsage() {
        Log.d("VideoLocalSession", "requestVideoDataUsage");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(108);
        sendRequest(this.mSessionId, parcelObtain);
    }

    public void requestRtpReceptionStats(int i) {
        Log.d("VideoLocalSession", "requestRtpReceptionStats: interval=" + i);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(109);
        parcelObtain.writeInt(i);
        sendRequest(this.mSessionId, parcelObtain);
    }

    public void adjustDelay(int i) {
        Log.d("VideoLocalSession", "adjustDelay: delay=" + i);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(110);
        parcelObtain.writeInt(i);
        sendRequest(this.mSessionId, parcelObtain);
    }
}
