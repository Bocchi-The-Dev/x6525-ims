package vendor.sprd.hardware.radio.ims.V1_1;

import android.os.HidlSupport;
import android.os.HwBlob;
import android.os.HwParcel;
import java.util.ArrayList;
import java.util.Objects;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public final class DelegateRegistrationStateInfo {
    public String featureTag = new String();
    public int state = 0;
    public int reason = 0;

    public final boolean equals(Object otherObject) {
        if (this == otherObject) {
            return true;
        }
        if (otherObject == null || otherObject.getClass() != DelegateRegistrationStateInfo.class) {
            return false;
        }
        DelegateRegistrationStateInfo other = (DelegateRegistrationStateInfo) otherObject;
        if (HidlSupport.deepEquals(this.featureTag, other.featureTag) && this.state == other.state && this.reason == other.reason) {
            return true;
        }
        return false;
    }

    public final int hashCode() {
        return Objects.hash(Integer.valueOf(HidlSupport.deepHashCode(this.featureTag)), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.state))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.reason))));
    }

    public final String toString() {
        return "{.featureTag = " + this.featureTag + ", .state = " + this.state + ", .reason = " + this.reason + "}";
    }

    public final void readFromParcel(HwParcel parcel) {
        HwBlob blob = parcel.readBuffer(24L);
        readEmbeddedFromParcel(parcel, blob, 0L);
    }

    public static final ArrayList<DelegateRegistrationStateInfo> readVectorFromParcel(HwParcel parcel) {
        ArrayList<DelegateRegistrationStateInfo> _hidl_vec = new ArrayList<>();
        HwBlob _hidl_blob = parcel.readBuffer(16L);
        int _hidl_vec_size = _hidl_blob.getInt32(8L);
        HwBlob childBlob = parcel.readEmbeddedBuffer(_hidl_vec_size * 24, _hidl_blob.handle(), 0L, true);
        _hidl_vec.clear();
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            DelegateRegistrationStateInfo _hidl_vec_element = new DelegateRegistrationStateInfo();
            _hidl_vec_element.readEmbeddedFromParcel(parcel, childBlob, _hidl_index_0 * 24);
            _hidl_vec.add(_hidl_vec_element);
        }
        return _hidl_vec;
    }

    public final void readEmbeddedFromParcel(HwParcel parcel, HwBlob _hidl_blob, long _hidl_offset) {
        this.featureTag = _hidl_blob.getString(_hidl_offset + 0);
        parcel.readEmbeddedBuffer(this.featureTag.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 0 + 0, false);
        this.state = _hidl_blob.getInt32(16 + _hidl_offset);
        this.reason = _hidl_blob.getInt32(20 + _hidl_offset);
    }

    public final void writeToParcel(HwParcel parcel) {
        HwBlob _hidl_blob = new HwBlob(24);
        writeEmbeddedToBlob(_hidl_blob, 0L);
        parcel.writeBuffer(_hidl_blob);
    }

    public static final void writeVectorToParcel(HwParcel parcel, ArrayList<DelegateRegistrationStateInfo> _hidl_vec) {
        HwBlob _hidl_blob = new HwBlob(16);
        int _hidl_vec_size = _hidl_vec.size();
        _hidl_blob.putInt32(8L, _hidl_vec_size);
        _hidl_blob.putBool(12L, false);
        HwBlob childBlob = new HwBlob(_hidl_vec_size * 24);
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            _hidl_vec.get(_hidl_index_0).writeEmbeddedToBlob(childBlob, _hidl_index_0 * 24);
        }
        _hidl_blob.putBlob(0L, childBlob);
        parcel.writeBuffer(_hidl_blob);
    }

    public final void writeEmbeddedToBlob(HwBlob _hidl_blob, long _hidl_offset) {
        _hidl_blob.putString(0 + _hidl_offset, this.featureTag);
        _hidl_blob.putInt32(16 + _hidl_offset, this.state);
        _hidl_blob.putInt32(20 + _hidl_offset, this.reason);
    }
}
