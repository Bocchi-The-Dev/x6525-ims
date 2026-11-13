package com.newcalllib.datachannel.V1_0;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public enum ImsDCStatus implements Parcelable {
    DC_STATE_CONNECTING,
    DC_STATE_OPEN,
    DC_STATE_CLOSING,
    DC_STATE_CLOSED;

    public static final Parcelable.Creator<ImsDCStatus> CREATOR = new Parcelable.Creator<ImsDCStatus>() { // from class: com.newcalllib.datachannel.V1_0.ImsDCStatus.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ImsDCStatus createFromParcel(Parcel in) {
            return ImsDCStatus.fromInteger(in.readInt());
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ImsDCStatus[] newArray(int size) {
            return new ImsDCStatus[size];
        }
    };

    public static ImsDCStatus fromInteger(int value) {
        return values()[value];
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(toInteger());
    }

    public int toInteger() {
        return ordinal();
    }
}
