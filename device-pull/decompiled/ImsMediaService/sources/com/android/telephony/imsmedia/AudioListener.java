package com.android.telephony.imsmedia;

import android.os.Handler;
import android.os.Parcel;
import android.telephony.CallQuality;
import android.telephony.ims.RtpHeaderExtension;
import android.telephony.imsmedia.AudioConfig;
import android.telephony.imsmedia.MediaQualityStatus;
import android.telephony.imsmedia.RtpReceptionStats;
import com.android.telephony.imsmedia.util.Log;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class AudioListener implements JNIImsMediaListener {
    private ImsMediaController.OpenSessionCallback mCallback;
    private final Handler mHandler;
    private long mNativeObject;

    AudioListener(Handler handler) {
        Log.d("AudioListener", "AudioListener() -" + this);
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
        Log.dc("AudioListener", "onMessage() -" + this + ", event=" + i);
        switch (i) {
            case 201:
                int i2 = parcel.readInt();
                this.mCallback.onOpenSessionSuccess(i2, new AudioLocalSession(i2, this.mNativeObject));
                break;
            case 202:
                this.mCallback.onOpenSessionFailure(parcel.readInt(), parcel.readInt());
                break;
            case 203:
            case 204:
            case 205:
                Utils.sendMessage(this.mHandler, i, parcel.readInt(), -1, (AudioConfig) AudioConfig.CREATOR.createFromParcel(parcel));
                break;
            case 206:
                Utils.sendMessage(this.mHandler, i, (AudioConfig) AudioConfig.CREATOR.createFromParcel(parcel));
                break;
            case 207:
                ArrayList arrayList = new ArrayList();
                int i3 = parcel.readInt();
                for (int i4 = 0; i4 < i3; i4++) {
                    arrayList.add((RtpHeaderExtension) RtpHeaderExtension.CREATOR.createFromParcel(parcel));
                }
                Utils.sendMessage(this.mHandler, i, arrayList);
                break;
            case 208:
                Utils.sendMessage(this.mHandler, i, MediaQualityStatus.CREATOR.createFromParcel(parcel));
                break;
            case 209:
                Utils.sendMessage(this.mHandler, i, (AudioConfig) AudioConfig.CREATOR.createFromParcel(parcel));
                break;
            case 210:
                Utils.sendMessage(this.mHandler, i, (char) parcel.readByte(), parcel.readInt());
                break;
            case 211:
                Utils.sendMessage(this.mHandler, i, CallQuality.CREATOR.createFromParcel(parcel));
                break;
            case 212:
                this.mCallback.onSessionClosed(parcel.readInt());
                break;
            case 213:
                Utils.sendMessage(this.mHandler, i, RtpReceptionStats.CREATOR.createFromParcel(parcel));
                break;
        }
    }
}
