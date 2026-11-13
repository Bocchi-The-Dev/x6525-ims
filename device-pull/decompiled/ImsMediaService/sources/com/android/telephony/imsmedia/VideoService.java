package com.android.telephony.imsmedia;

import android.os.Parcel;
import android.os.ParcelFileDescriptor;
import com.android.telephony.imsmedia.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class VideoService {
    private VideoListener mListener = null;
    private long mNativeObject;

    VideoService() {
        this.mNativeObject = 0L;
        this.mNativeObject = JNIImsMediaService.getInterface(1);
    }

    public long getNativeObject() {
        return this.mNativeObject;
    }

    public void setListener(VideoListener videoListener) {
        this.mListener = videoListener;
    }

    public void sendRequest(int i, Parcel parcel) {
        if (this.mNativeObject != 0) {
            byte[] bArrMarshall = parcel.marshall();
            parcel.recycle();
            JNIImsMediaService.sendMessage(this.mNativeObject, i, bArrMarshall);
        }
    }

    public int openSession(int i, Utils.OpenSessionParams openSessionParams) {
        if (this.mNativeObject != 0 && openSessionParams != null) {
            ParcelFileDescriptor rtpFd = openSessionParams.getRtpFd();
            ParcelFileDescriptor rtcpFd = openSessionParams.getRtcpFd();
            if (rtpFd == null || rtcpFd == null) {
                Log.e("VideoService", "Rtp/Rtcp socket fds are null");
            } else {
                JNIImsMediaService.setListener(i, this.mListener);
                int iDetachFd = rtpFd.detachFd();
                int iDetachFd2 = rtcpFd.detachFd();
                Parcel parcelObtain = Parcel.obtain();
                parcelObtain.writeInt(101);
                parcelObtain.writeInt(iDetachFd);
                parcelObtain.writeInt(iDetachFd2);
                if (openSessionParams.getRtpConfig() != null) {
                    openSessionParams.getRtpConfig().writeToParcel(parcelObtain, 1);
                }
                sendRequest(i, parcelObtain);
                return 0;
            }
        }
        return 1;
    }

    public void closeSession(int i) {
        Log.dc("VideoService", "closeSession");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(102);
        sendRequest(i, parcelObtain);
    }
}
