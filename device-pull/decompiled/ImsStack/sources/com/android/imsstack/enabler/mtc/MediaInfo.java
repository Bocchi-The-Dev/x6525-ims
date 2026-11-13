package com.android.imsstack.enabler.mtc;

import android.os.Parcel;
import android.os.Parcelable;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class MediaInfo implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: com.android.imsstack.enabler.mtc.MediaInfo.1
        @Override // android.os.Parcelable.Creator
        public MediaInfo createFromParcel(Parcel parcel) {
            return new MediaInfo(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public MediaInfo[] newArray(int i) {
            return new MediaInfo[i];
        }
    };
    public int audioDir;
    public int audioQuality;
    public int gttMode;
    private AudioCodecAttributes mAudioCodecAttributes;
    public int textDir;
    public int videoDir;
    public int videoQuality;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public MediaInfo() {
        this.audioQuality = 0;
        this.videoQuality = 0;
        this.audioDir = 0;
        this.videoDir = -1;
        this.textDir = -1;
        this.gttMode = -1;
    }

    public MediaInfo(Parcel parcel) {
        this.audioQuality = parcel.readInt();
        this.videoQuality = parcel.readInt();
        this.audioDir = parcel.readInt();
        this.videoDir = parcel.readInt();
        this.textDir = parcel.readInt();
        this.gttMode = parcel.readInt();
        this.mAudioCodecAttributes = new AudioCodecAttributes(parcel);
    }

    public MediaInfo(int i, int i2, int i3, int i4, int i5, int i6) {
        this.audioQuality = i;
        this.videoQuality = i2;
        this.audioDir = i3;
        this.videoDir = i4;
        this.textDir = i5;
        this.gttMode = i6;
    }

    public AudioCodecAttributes getAudioCodecAttributes() {
        return this.mAudioCodecAttributes;
    }

    public void logLn(String str) {
        ImsLog.i(str + " - audioQuality : " + this.audioQuality + " videoQuality : " + this.videoQuality + " audioDir : " + this.audioDir + " videoDir : " + this.videoDir + " textDir : " + this.textDir + " gttMode : " + this.gttMode);
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        logLn("write");
        parcel.writeInt(this.audioQuality);
        parcel.writeInt(this.videoQuality);
        parcel.writeInt(this.audioDir);
        parcel.writeInt(this.videoDir);
        parcel.writeInt(this.textDir);
        parcel.writeInt(this.gttMode);
    }
}
