package vendor.unisoc.hardware.radio.ims;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public final class QosFilterIpsecSpiExt implements Parcelable {
    public static final Parcelable.Creator<QosFilterIpsecSpiExt> CREATOR = new Parcelable.Creator<QosFilterIpsecSpiExt>() { // from class: vendor.unisoc.hardware.radio.ims.QosFilterIpsecSpiExt.1
        @Override // android.os.Parcelable.Creator
        public QosFilterIpsecSpiExt createFromParcel(Parcel _aidl_source) {
            return new QosFilterIpsecSpiExt(_aidl_source);
        }

        @Override // android.os.Parcelable.Creator
        public QosFilterIpsecSpiExt[] newArray(int _aidl_size) {
            return new QosFilterIpsecSpiExt[_aidl_size];
        }
    };
    public static final int noinit = 0;
    public static final int value = 1;
    private int _tag;
    private Object _value;

    public @interface Tag {
        public static final int noinit = 0;
        public static final int value = 1;
    }

    public QosFilterIpsecSpiExt() {
        this._tag = 0;
        this._value = false;
    }

    private QosFilterIpsecSpiExt(Parcel _aidl_parcel) {
        readFromParcel(_aidl_parcel);
    }

    private QosFilterIpsecSpiExt(int _tag, Object _value) {
        this._tag = _tag;
        this._value = _value;
    }

    public int getTag() {
        return this._tag;
    }

    public static QosFilterIpsecSpiExt noinit(boolean _value) {
        return new QosFilterIpsecSpiExt(0, Boolean.valueOf(_value));
    }

    public boolean getNoinit() {
        _assertTag(0);
        return ((Boolean) this._value).booleanValue();
    }

    public void setNoinit(boolean _value) {
        _set(0, Boolean.valueOf(_value));
    }

    public static QosFilterIpsecSpiExt value(int _value) {
        return new QosFilterIpsecSpiExt(1, Integer.valueOf(_value));
    }

    public int getValue() {
        _assertTag(1);
        return ((Integer) this._value).intValue();
    }

    public void setValue(int _value) {
        _set(1, Integer.valueOf(_value));
    }

    public final int getStability() {
        return 1;
    }

    @Override // android.os.Parcelable
    public final void writeToParcel(Parcel _aidl_parcel, int _aidl_flag) {
        _aidl_parcel.writeInt(this._tag);
        switch (this._tag) {
            case 0:
                _aidl_parcel.writeBoolean(getNoinit());
                break;
            case 1:
                _aidl_parcel.writeInt(getValue());
                break;
        }
    }

    public void readFromParcel(Parcel _aidl_parcel) {
        int _aidl_tag = _aidl_parcel.readInt();
        switch (_aidl_tag) {
            case 0:
                boolean _aidl_value = _aidl_parcel.readBoolean();
                _set(_aidl_tag, Boolean.valueOf(_aidl_value));
                return;
            case 1:
                int _aidl_value2 = _aidl_parcel.readInt();
                _set(_aidl_tag, Integer.valueOf(_aidl_value2));
                return;
            default:
                throw new IllegalArgumentException("union: unknown tag: " + _aidl_tag);
        }
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        getTag();
        return 0;
    }

    private void _assertTag(int tag) {
        if (getTag() != tag) {
            throw new IllegalStateException("bad access: " + _tagString(tag) + ", " + _tagString(getTag()) + " is available.");
        }
    }

    private String _tagString(int _tag) {
        switch (_tag) {
            case 0:
                return "noinit";
            case 1:
                return "value";
            default:
                throw new IllegalStateException("unknown field: " + _tag);
        }
    }

    private void _set(int _tag, Object _value) {
        this._tag = _tag;
        this._value = _value;
    }
}
