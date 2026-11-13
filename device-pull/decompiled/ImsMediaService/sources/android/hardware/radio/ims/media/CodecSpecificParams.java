package android.hardware.radio.ims.media;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public final class CodecSpecificParams implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.hardware.radio.ims.media.CodecSpecificParams.1
        @Override // android.os.Parcelable.Creator
        public CodecSpecificParams createFromParcel(Parcel parcel) {
            return new CodecSpecificParams(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public CodecSpecificParams[] newArray(int i) {
            return new CodecSpecificParams[i];
        }
    };
    private int _tag;
    private Object _value;

    public final int getStability() {
        return 1;
    }

    public CodecSpecificParams() {
        this._tag = 0;
        this._value = null;
    }

    private CodecSpecificParams(Parcel parcel) {
        readFromParcel(parcel);
    }

    public int getTag() {
        return this._tag;
    }

    public AmrParams getAmr() {
        _assertTag(0);
        return (AmrParams) this._value;
    }

    public void setAmr(AmrParams amrParams) {
        _set(0, amrParams);
    }

    public EvsParams getEvs() {
        _assertTag(1);
        return (EvsParams) this._value;
    }

    public void setEvs(EvsParams evsParams) {
        _set(1, evsParams);
    }

    @Override // android.os.Parcelable
    public final void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(this._tag);
        int i2 = this._tag;
        if (i2 == 0) {
            parcel.writeTypedObject(getAmr(), i);
        } else {
            if (i2 != 1) {
                return;
            }
            parcel.writeTypedObject(getEvs(), i);
        }
    }

    public void readFromParcel(Parcel parcel) {
        int i = parcel.readInt();
        if (i == 0) {
            _set(i, (AmrParams) parcel.readTypedObject(AmrParams.CREATOR));
        } else if (i == 1) {
            _set(i, (EvsParams) parcel.readTypedObject(EvsParams.CREATOR));
        } else {
            throw new IllegalArgumentException("union: unknown tag: " + i);
        }
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        int tag = getTag();
        if (tag == 0) {
            return describeContents(getAmr());
        }
        if (tag != 1) {
            return 0;
        }
        return describeContents(getEvs());
    }

    private int describeContents(Object obj) {
        if (obj != null && (obj instanceof Parcelable)) {
            return ((Parcelable) obj).describeContents();
        }
        return 0;
    }

    public String toString() {
        int i = this._tag;
        if (i == 0) {
            return "CodecSpecificParams.amr(" + Objects.toString(getAmr()) + ")";
        }
        if (i == 1) {
            return "CodecSpecificParams.evs(" + Objects.toString(getEvs()) + ")";
        }
        throw new IllegalStateException("unknown field: " + this._tag);
    }

    private void _assertTag(int i) {
        if (getTag() == i) {
            return;
        }
        throw new IllegalStateException("bad access: " + _tagString(i) + ", " + _tagString(getTag()) + " is available.");
    }

    private String _tagString(int i) {
        if (i == 0) {
            return "amr";
        }
        if (i == 1) {
            return "evs";
        }
        throw new IllegalStateException("unknown field: " + i);
    }

    private void _set(int i, Object obj) {
        this._tag = i;
        this._value = obj;
    }
}
