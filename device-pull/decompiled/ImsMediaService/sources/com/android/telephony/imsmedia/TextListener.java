package com.android.telephony.imsmedia;

import android.os.Handler;
import android.os.Parcel;
import android.telephony.imsmedia.TextConfig;
import com.android.telephony.imsmedia.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class TextListener implements JNIImsMediaListener {
    private ImsMediaController.OpenSessionCallback mCallback;
    private final Handler mHandler;
    private long mNativeObject;

    TextListener(Handler handler) {
        Log.d("TextListener", "TextListener() -" + this);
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
        Log.dc("TextListener", "onMessage() -" + this + ", event=" + i);
        switch (i) {
            case 201:
                int i2 = parcel.readInt();
                this.mCallback.onOpenSessionSuccess(i2, new TextLocalSession(i2, this.mNativeObject));
                break;
            case 202:
                this.mCallback.onOpenSessionFailure(parcel.readInt(), parcel.readInt());
                break;
            case 203:
                Utils.sendMessage(this.mHandler, i, parcel.readInt(), -1, (TextConfig) TextConfig.CREATOR.createFromParcel(parcel));
                break;
            case 204:
                Utils.sendMessage(this.mHandler, i, parcel.readInt(), -1);
                break;
            case 205:
                Utils.sendMessage(this.mHandler, i, parcel.readString());
                break;
            case 206:
                this.mCallback.onSessionClosed(parcel.readInt());
                break;
        }
    }
}
