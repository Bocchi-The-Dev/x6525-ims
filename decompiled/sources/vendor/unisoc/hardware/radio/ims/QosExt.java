package vendor.unisoc.hardware.radio.ims;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public final class QosExt implements Parcelable {
    public static final Parcelable.Creator<QosExt> CREATOR = new Parcelable.Creator<QosExt>() { // from class: vendor.unisoc.hardware.radio.ims.QosExt.1
        @Override // android.os.Parcelable.Creator
        public QosExt createFromParcel(Parcel _aidl_source) {
            return new QosExt(_aidl_source);
        }

        @Override // android.os.Parcelable.Creator
        public QosExt[] newArray(int _aidl_size) {
            return new QosExt[_aidl_size];
        }
    };
    public static final int eps = 1;
    public static final int noinit = 0;
    public static final int nr = 2;
    private int _tag;
    private Object _value;

    public @interface Tag {
        public static final int eps = 1;
        public static final int noinit = 0;
        public static final int nr = 2;
    }

    public QosExt() {
        this._tag = 0;
        this._value = false;
    }

    private QosExt(Parcel _aidl_parcel) {
        readFromParcel(_aidl_parcel);
    }

    private QosExt(int _tag, Object _value) {
        this._tag = _tag;
        this._value = _value;
    }

    public int getTag() {
        return this._tag;
    }

    public static QosExt noinit(boolean _value) {
        return new QosExt(0, Boolean.valueOf(_value));
    }

    public boolean getNoinit() {
        _assertTag(0);
        return ((Boolean) this._value).booleanValue();
    }

    public void setNoinit(boolean _value) {
        _set(0, Boolean.valueOf(_value));
    }

    public static QosExt eps(EpsQosExt _value) {
        return new QosExt(1, _value);
    }

    public EpsQosExt getEps() {
        _assertTag(1);
        return (EpsQosExt) this._value;
    }

    public void setEps(EpsQosExt _value) {
        _set(1, _value);
    }

    public static QosExt nr(NrQosExt _value) {
        return new QosExt(2, _value);
    }

    public NrQosExt getNr() {
        _assertTag(2);
        return (NrQosExt) this._value;
    }

    public void setNr(NrQosExt _value) {
        _set(2, _value);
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
                _aidl_parcel.writeTypedObject(getEps(), _aidl_flag);
                break;
            case 2:
                _aidl_parcel.writeTypedObject(getNr(), _aidl_flag);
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
                EpsQosExt _aidl_value2 = (EpsQosExt) _aidl_parcel.readTypedObject(EpsQosExt.CREATOR);
                _set(_aidl_tag, _aidl_value2);
                return;
            case 2:
                NrQosExt _aidl_value3 = (NrQosExt) _aidl_parcel.readTypedObject(NrQosExt.CREATOR);
                _set(_aidl_tag, _aidl_value3);
                return;
            default:
                throw new IllegalArgumentException("union: unknown tag: " + _aidl_tag);
        }
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        switch (getTag()) {
            case 1:
                int _mask = 0 | describeContents(getEps());
                return _mask;
            case 2:
                int _mask2 = 0 | describeContents(getNr());
                return _mask2;
            default:
                return 0;
        }
    }

    private int describeContents(Object _v) {
        if (_v == null || !(_v instanceof Parcelable)) {
            return 0;
        }
        return ((Parcelable) _v).describeContents();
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
                return "eps";
            case 2:
                return "nr";
            default:
                throw new IllegalStateException("unknown field: " + _tag);
        }
    }

    private void _set(int _tag, Object _value) {
        this._tag = _tag;
        this._value = _value;
    }
}
