package com.android.ims.internal;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: /tmp/imsx/classes2.dex */
public class PhoneNumber implements Parcelable {
    public static final Parcelable.Creator<PhoneNumber> CREATOR = new Parcelable.Creator<PhoneNumber>() { // from class: com.android.ims.internal.PhoneNumber.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PhoneNumber createFromParcel(Parcel source) {
            return new PhoneNumber(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PhoneNumber[] newArray(int size) {
            return new PhoneNumber[size];
        }
    };
    private final String mNumber;

    public PhoneNumber(String number) {
        this.mNumber = number;
    }

    public PhoneNumber(Parcel source) {
        this.mNumber = source.readString();
    }

    public String getNumber() {
        return this.mNumber;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.mNumber);
    }
}
