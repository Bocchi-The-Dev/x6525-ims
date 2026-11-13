package vendor.sprd.hardware.radio.ims.V1_1;

import android.os.HidlSupport;
import android.os.HwBlob;
import android.os.HwParcel;
import java.util.ArrayList;
import java.util.Objects;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public final class OptionsResponseInfo {
    public int code = 0;
    public int sipCode = 0;
    public String reason = new String();
    public ArrayList<String> theirCaps = new ArrayList<>();

    public final boolean equals(Object otherObject) {
        if (this == otherObject) {
            return true;
        }
        if (otherObject == null || otherObject.getClass() != OptionsResponseInfo.class) {
            return false;
        }
        OptionsResponseInfo other = (OptionsResponseInfo) otherObject;
        if (this.code == other.code && this.sipCode == other.sipCode && HidlSupport.deepEquals(this.reason, other.reason) && HidlSupport.deepEquals(this.theirCaps, other.theirCaps)) {
            return true;
        }
        return false;
    }

    public final int hashCode() {
        return Objects.hash(Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.code))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.sipCode))), Integer.valueOf(HidlSupport.deepHashCode(this.reason)), Integer.valueOf(HidlSupport.deepHashCode(this.theirCaps)));
    }

    public final String toString() {
        return "{.code = " + this.code + ", .sipCode = " + this.sipCode + ", .reason = " + this.reason + ", .theirCaps = " + this.theirCaps + "}";
    }

    public final void readFromParcel(HwParcel parcel) {
        HwBlob blob = parcel.readBuffer(40L);
        readEmbeddedFromParcel(parcel, blob, 0L);
    }

    public static final ArrayList<OptionsResponseInfo> readVectorFromParcel(HwParcel parcel) {
        ArrayList<OptionsResponseInfo> _hidl_vec = new ArrayList<>();
        HwBlob _hidl_blob = parcel.readBuffer(16L);
        int _hidl_vec_size = _hidl_blob.getInt32(8L);
        HwBlob childBlob = parcel.readEmbeddedBuffer(_hidl_vec_size * 40, _hidl_blob.handle(), 0L, true);
        _hidl_vec.clear();
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            OptionsResponseInfo _hidl_vec_element = new OptionsResponseInfo();
            _hidl_vec_element.readEmbeddedFromParcel(parcel, childBlob, _hidl_index_0 * 40);
            _hidl_vec.add(_hidl_vec_element);
        }
        return _hidl_vec;
    }

    public final void readEmbeddedFromParcel(HwParcel parcel, HwBlob _hidl_blob, long _hidl_offset) {
        this.code = _hidl_blob.getInt32(_hidl_offset + 0);
        this.sipCode = _hidl_blob.getInt32(_hidl_offset + 4);
        this.reason = _hidl_blob.getString(_hidl_offset + 8);
        parcel.readEmbeddedBuffer(this.reason.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 8 + 0, false);
        int _hidl_vec_size = _hidl_blob.getInt32(_hidl_offset + 24 + 8);
        HwBlob childBlob = parcel.readEmbeddedBuffer(_hidl_vec_size * 16, _hidl_blob.handle(), _hidl_offset + 24 + 0, true);
        this.theirCaps.clear();
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            new String();
            String _hidl_vec_element = childBlob.getString(_hidl_index_0 * 16);
            parcel.readEmbeddedBuffer(_hidl_vec_element.getBytes().length + 1, childBlob.handle(), (_hidl_index_0 * 16) + 0, false);
            this.theirCaps.add(_hidl_vec_element);
        }
    }

    public final void writeToParcel(HwParcel parcel) {
        HwBlob _hidl_blob = new HwBlob(40);
        writeEmbeddedToBlob(_hidl_blob, 0L);
        parcel.writeBuffer(_hidl_blob);
    }

    public static final void writeVectorToParcel(HwParcel parcel, ArrayList<OptionsResponseInfo> _hidl_vec) {
        HwBlob _hidl_blob = new HwBlob(16);
        int _hidl_vec_size = _hidl_vec.size();
        _hidl_blob.putInt32(8L, _hidl_vec_size);
        _hidl_blob.putBool(12L, false);
        HwBlob childBlob = new HwBlob(_hidl_vec_size * 40);
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            _hidl_vec.get(_hidl_index_0).writeEmbeddedToBlob(childBlob, _hidl_index_0 * 40);
        }
        _hidl_blob.putBlob(0L, childBlob);
        parcel.writeBuffer(_hidl_blob);
    }

    public final void writeEmbeddedToBlob(HwBlob _hidl_blob, long _hidl_offset) {
        _hidl_blob.putInt32(_hidl_offset + 0, this.code);
        _hidl_blob.putInt32(4 + _hidl_offset, this.sipCode);
        _hidl_blob.putString(_hidl_offset + 8, this.reason);
        int _hidl_vec_size = this.theirCaps.size();
        _hidl_blob.putInt32(_hidl_offset + 24 + 8, _hidl_vec_size);
        _hidl_blob.putBool(_hidl_offset + 24 + 12, false);
        HwBlob childBlob = new HwBlob(_hidl_vec_size * 16);
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            childBlob.putString(_hidl_index_0 * 16, this.theirCaps.get(_hidl_index_0));
        }
        _hidl_blob.putBlob(24 + _hidl_offset + 0, childBlob);
    }
}
