package com.android.telephony.imsmedia;

import android.os.Handler;
import android.os.Parcel;
import android.telephony.imsmedia.RtpReceptionStats;
import android.telephony.imsmedia.VideoConfig;
import com.android.telephony.imsmedia.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class VideoListener implements JNIImsMediaListener {
    private ImsMediaController.OpenSessionCallback mCallback;
    private final Handler mHandler;
    private long mNativeObject;

    VideoListener(Handler handler) {
        Log.d("VideoListener", "VideoListener() -" + this);
        this.mHandler = handler;
    }

    public void setMediaCallback(ImsMediaController.OpenSessionCallback openSessionCallback) {
        this.mCallback = openSessionCallback;
    }

    public void setNativeObject(long j) {
        this.mNativeObject = j;
    }

    @Override // com.android.telephony.imsmedia.JNIImsMediaListener
    public void onMessage(Parcel parcel) {
        int i = parcel.readInt();
        Log.dc("VideoListener", "onMessage() -" + this + ", event=" + i);
        switch (i) {
            case 201:
                int i2 = parcel.readInt();
                this.mCallback.onOpenSessionSuccess(i2, new VideoLocalSession(i2, this.mNativeObject));
                break;
            case 202:
                this.mCallback.onOpenSessionFailure(parcel.readInt(), parcel.readInt());
                break;
            case 203:
                Utils.sendMessage(this.mHandler, i, parcel.readInt(), -1, (VideoConfig) VideoConfig.CREATOR.createFromParcel(parcel));
                break;
            case 204:
                Utils.sendMessage(this.mHandler, i, (VideoConfig) VideoConfig.CREATOR.createFromParcel(parcel));
                break;
            case 205:
                Utils.sendMessage(this.mHandler, i, parcel.readInt(), parcel.readInt());
                break;
            case 207:
            case 208:
                Utils.sendMessage(this.mHandler, i, parcel.readInt(), -1);
                break;
            case 209:
                Utils.sendMessage(this.mHandler, i, Long.valueOf(parcel.readLong()));
                break;
            case 210:
                this.mCallback.onSessionClosed(parcel.readInt());
                break;
            case 211:
                Utils.sendMessage(this.mHandler, i, RtpReceptionStats.CREATOR.createFromParcel(parcel));
                break;
        }
    }
}
