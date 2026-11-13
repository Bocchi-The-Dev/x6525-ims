package android.hardware.radio.ims.media;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes.dex */
public final class CodecMode implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: android.hardware.radio.ims.media.CodecMode.1
        @Override // android.os.Parcelable.Creator
        public CodecMode createFromParcel(Parcel parcel) {
            return new CodecMode(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public CodecMode[] newArray(int i) {
            return new CodecMode[i];
        }
    };
    private int _tag;
    private Object _value;

    public final int getStability() {
        return 1;
    }

    public CodecMode() {
        this._tag = 0;
        this._value = Boolean.FALSE;
    }

    private CodecMode(Parcel parcel) {
        readFromParcel(parcel);
    }

    public int getTag() {
        return this._tag;
    }

    public boolean getNoinit() {
        _assertTag(0);
        return ((Boolean) this._value).booleanValue();
    }

    public int getAmr() {
        _assertTag(1);
        return ((Integer) this._value).intValue();
    }

    public void setAmr(int i) {
        _set(1, Integer.valueOf(i));
    }

    public int getEvs() {
        _assertTag(2);
        return ((Integer) this._value).intValue();
    }

    public void setEvs(int i) {
        _set(2, Integer.valueOf(i));
    }

    @Override // android.os.Parcelable
    public final void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(this._tag);
        int i2 = this._tag;
        if (i2 == 0) {
            parcel.writeBoolean(getNoinit());
        } else if (i2 == 1) {
            parcel.writeInt(getAmr());
        } else {
            if (i2 != 2) {
                return;
            }
            parcel.writeInt(getEvs());
        }
    }

    public void readFromParcel(Parcel parcel) {
        int i = parcel.readInt();
        if (i == 0) {
            _set(i, Boolean.valueOf(parcel.readBoolean()));
            return;
        }
        if (i == 1) {
            _set(i, Integer.valueOf(parcel.readInt()));
        } else if (i == 2) {
            _set(i, Integer.valueOf(parcel.readInt()));
        } else {
            throw new IllegalArgumentException("union: unknown tag: " + i);
        }
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        getTag();
        return 0;
    }

    public String toString() {
        int i = this._tag;
        if (i == 0) {
            return "CodecMode.noinit(" + getNoinit() + ")";
        }
        if (i == 1) {
            return "CodecMode.amr(" + AmrMode$$.toString(getAmr()) + ")";
        }
        if (i == 2) {
            return "CodecMode.evs(" + EvsMode$$.toString(getEvs()) + ")";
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
            return "noinit";
        }
        if (i == 1) {
            return "amr";
        }
        if (i == 2) {
            return "evs";
        }
        throw new IllegalStateException("unknown field: " + i);
    }

    private void _set(int i, Object obj) {
        this._tag = i;
        this._value = obj;
    }
}
