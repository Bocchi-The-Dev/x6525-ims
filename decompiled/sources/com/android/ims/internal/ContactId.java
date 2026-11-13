package com.android.ims.internal;

import android.os.Parcel;
import android.os.Parcelable;
import java.io.Serializable;

/* JADX INFO: loaded from: /tmp/imsx/classes2.dex */
public class ContactId implements Parcelable, Serializable {
    public static final Parcelable.Creator<ContactId> CREATOR = new Parcelable.Creator<ContactId>() { // from class: com.android.ims.internal.ContactId.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ContactId createFromParcel(Parcel source) {
            return new ContactId(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ContactId[] newArray(int size) {
            return new ContactId[size];
        }
    };
    private static final long serialVersionUID = 1;
    private String mContactId;

    public ContactId(String contact) {
        this.mContactId = contact;
    }

    public ContactId(Parcel source) {
        this.mContactId = source.readString();
    }

    public String toString() {
        return this.mContactId;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.mContactId);
    }

    public int hashCode() {
        int i = 1 * 31;
        String str = this.mContactId;
        int result = i + (str == null ? 0 : str.hashCode());
        return result;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        ContactId other = (ContactId) obj;
        String str = this.mContactId;
        if (str == null) {
            if (other.mContactId == null) {
                return true;
            }
            return false;
        }
        return str.equals(other.mContactId);
    }
}
