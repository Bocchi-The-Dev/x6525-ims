package vendor.sprd.hardware.radio.ims.V1_0;

import android.os.HidlSupport;
import android.os.HwBlob;
import android.os.HwParcel;
import java.util.ArrayList;
import java.util.Objects;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public final class CallForwardInfoUri {
    public int status = 0;
    public int reason = 0;
    public int numberType = 0;
    public int ton = 0;
    public String number = new String();
    public int serviceClass = 0;
    public String ruleset = new String();
    public int timeSeconds = 0;

    public final boolean equals(Object otherObject) {
        if (this == otherObject) {
            return true;
        }
        if (otherObject == null || otherObject.getClass() != CallForwardInfoUri.class) {
            return false;
        }
        CallForwardInfoUri other = (CallForwardInfoUri) otherObject;
        if (this.status == other.status && this.reason == other.reason && this.numberType == other.numberType && this.ton == other.ton && HidlSupport.deepEquals(this.number, other.number) && this.serviceClass == other.serviceClass && HidlSupport.deepEquals(this.ruleset, other.ruleset) && this.timeSeconds == other.timeSeconds) {
            return true;
        }
        return false;
    }

    public final int hashCode() {
        return Objects.hash(Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.status))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.reason))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.numberType))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.ton))), Integer.valueOf(HidlSupport.deepHashCode(this.number)), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.serviceClass))), Integer.valueOf(HidlSupport.deepHashCode(this.ruleset)), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.timeSeconds))));
    }

    public final String toString() {
        return "{.status = " + this.status + ", .reason = " + this.reason + ", .numberType = " + this.numberType + ", .ton = " + this.ton + ", .number = " + this.number + ", .serviceClass = " + this.serviceClass + ", .ruleset = " + this.ruleset + ", .timeSeconds = " + this.timeSeconds + "}";
    }

    public final void readFromParcel(HwParcel parcel) {
        HwBlob blob = parcel.readBuffer(64L);
        readEmbeddedFromParcel(parcel, blob, 0L);
    }

    public static final ArrayList<CallForwardInfoUri> readVectorFromParcel(HwParcel parcel) {
        ArrayList<CallForwardInfoUri> _hidl_vec = new ArrayList<>();
        HwBlob _hidl_blob = parcel.readBuffer(16L);
        int _hidl_vec_size = _hidl_blob.getInt32(8L);
        HwBlob childBlob = parcel.readEmbeddedBuffer(_hidl_vec_size * 64, _hidl_blob.handle(), 0L, true);
        _hidl_vec.clear();
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            CallForwardInfoUri _hidl_vec_element = new CallForwardInfoUri();
            _hidl_vec_element.readEmbeddedFromParcel(parcel, childBlob, _hidl_index_0 * 64);
            _hidl_vec.add(_hidl_vec_element);
        }
        return _hidl_vec;
    }

    public final void readEmbeddedFromParcel(HwParcel parcel, HwBlob _hidl_blob, long _hidl_offset) {
        this.status = _hidl_blob.getInt32(_hidl_offset + 0);
        this.reason = _hidl_blob.getInt32(_hidl_offset + 4);
        this.numberType = _hidl_blob.getInt32(_hidl_offset + 8);
        this.ton = _hidl_blob.getInt32(_hidl_offset + 12);
        this.number = _hidl_blob.getString(_hidl_offset + 16);
        parcel.readEmbeddedBuffer(this.number.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 16 + 0, false);
        this.serviceClass = _hidl_blob.getInt32(_hidl_offset + 32);
        this.ruleset = _hidl_blob.getString(_hidl_offset + 40);
        parcel.readEmbeddedBuffer(this.ruleset.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 40 + 0, false);
        this.timeSeconds = _hidl_blob.getInt32(_hidl_offset + 56);
    }

    public final void writeToParcel(HwParcel parcel) {
        HwBlob _hidl_blob = new HwBlob(64);
        writeEmbeddedToBlob(_hidl_blob, 0L);
        parcel.writeBuffer(_hidl_blob);
    }

    public static final void writeVectorToParcel(HwParcel parcel, ArrayList<CallForwardInfoUri> _hidl_vec) {
        HwBlob _hidl_blob = new HwBlob(16);
        int _hidl_vec_size = _hidl_vec.size();
        _hidl_blob.putInt32(8L, _hidl_vec_size);
        _hidl_blob.putBool(12L, false);
        HwBlob childBlob = new HwBlob(_hidl_vec_size * 64);
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            _hidl_vec.get(_hidl_index_0).writeEmbeddedToBlob(childBlob, _hidl_index_0 * 64);
        }
        _hidl_blob.putBlob(0L, childBlob);
        parcel.writeBuffer(_hidl_blob);
    }

    public final void writeEmbeddedToBlob(HwBlob _hidl_blob, long _hidl_offset) {
        _hidl_blob.putInt32(0 + _hidl_offset, this.status);
        _hidl_blob.putInt32(4 + _hidl_offset, this.reason);
        _hidl_blob.putInt32(8 + _hidl_offset, this.numberType);
        _hidl_blob.putInt32(12 + _hidl_offset, this.ton);
        _hidl_blob.putString(16 + _hidl_offset, this.number);
        _hidl_blob.putInt32(32 + _hidl_offset, this.serviceClass);
        _hidl_blob.putString(40 + _hidl_offset, this.ruleset);
        _hidl_blob.putInt32(56 + _hidl_offset, this.timeSeconds);
    }
}
