package vendor.sprd.hardware.radio.ims.V1_1;

import android.os.HidlSupport;
import android.os.HwBlob;
import android.os.HwParcel;
import java.util.ArrayList;
import java.util.Objects;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public final class GbaResult {
    public int token = 0;
    public int failureReason = 0;
    public String gbaKey = new String();
    public String btId = new String();

    public final boolean equals(Object otherObject) {
        if (this == otherObject) {
            return true;
        }
        if (otherObject == null || otherObject.getClass() != GbaResult.class) {
            return false;
        }
        GbaResult other = (GbaResult) otherObject;
        if (this.token == other.token && this.failureReason == other.failureReason && HidlSupport.deepEquals(this.gbaKey, other.gbaKey) && HidlSupport.deepEquals(this.btId, other.btId)) {
            return true;
        }
        return false;
    }

    public final int hashCode() {
        return Objects.hash(Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.token))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.failureReason))), Integer.valueOf(HidlSupport.deepHashCode(this.gbaKey)), Integer.valueOf(HidlSupport.deepHashCode(this.btId)));
    }

    public final String toString() {
        return "{.token = " + this.token + ", .failureReason = " + this.failureReason + ", .gbaKey = " + this.gbaKey + ", .btId = " + this.btId + "}";
    }

    public final void readFromParcel(HwParcel parcel) {
        HwBlob blob = parcel.readBuffer(40L);
        readEmbeddedFromParcel(parcel, blob, 0L);
    }

    public static final ArrayList<GbaResult> readVectorFromParcel(HwParcel parcel) {
        ArrayList<GbaResult> _hidl_vec = new ArrayList<>();
        HwBlob _hidl_blob = parcel.readBuffer(16L);
        int _hidl_vec_size = _hidl_blob.getInt32(8L);
        HwBlob childBlob = parcel.readEmbeddedBuffer(_hidl_vec_size * 40, _hidl_blob.handle(), 0L, true);
        _hidl_vec.clear();
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            GbaResult _hidl_vec_element = new GbaResult();
            _hidl_vec_element.readEmbeddedFromParcel(parcel, childBlob, _hidl_index_0 * 40);
            _hidl_vec.add(_hidl_vec_element);
        }
        return _hidl_vec;
    }

    public final void readEmbeddedFromParcel(HwParcel parcel, HwBlob _hidl_blob, long _hidl_offset) {
        this.token = _hidl_blob.getInt32(_hidl_offset + 0);
        this.failureReason = _hidl_blob.getInt32(_hidl_offset + 4);
        this.gbaKey = _hidl_blob.getString(_hidl_offset + 8);
        parcel.readEmbeddedBuffer(this.gbaKey.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 8 + 0, false);
        this.btId = _hidl_blob.getString(_hidl_offset + 24);
        parcel.readEmbeddedBuffer(this.btId.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 24 + 0, false);
    }

    public final void writeToParcel(HwParcel parcel) {
        HwBlob _hidl_blob = new HwBlob(40);
        writeEmbeddedToBlob(_hidl_blob, 0L);
        parcel.writeBuffer(_hidl_blob);
    }

    public static final void writeVectorToParcel(HwParcel parcel, ArrayList<GbaResult> _hidl_vec) {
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
        _hidl_blob.putInt32(0 + _hidl_offset, this.token);
        _hidl_blob.putInt32(4 + _hidl_offset, this.failureReason);
        _hidl_blob.putString(8 + _hidl_offset, this.gbaKey);
        _hidl_blob.putString(24 + _hidl_offset, this.btId);
    }
}
