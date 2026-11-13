package vendor.sprd.hardware.radio.ims.V1_1;

import android.os.HidlSupport;
import android.os.HwBlob;
import android.os.HwParcel;
import java.util.ArrayList;
import java.util.Objects;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public final class PublishAndSubscribeResponseInfo {
    public int code = 0;
    public int sipCode = 0;
    public String reason = new String();
    public int reasonHeaderCause = 0;
    public String reasonHeaderText = new String();

    public final boolean equals(Object otherObject) {
        if (this == otherObject) {
            return true;
        }
        if (otherObject == null || otherObject.getClass() != PublishAndSubscribeResponseInfo.class) {
            return false;
        }
        PublishAndSubscribeResponseInfo other = (PublishAndSubscribeResponseInfo) otherObject;
        if (this.code == other.code && this.sipCode == other.sipCode && HidlSupport.deepEquals(this.reason, other.reason) && this.reasonHeaderCause == other.reasonHeaderCause && HidlSupport.deepEquals(this.reasonHeaderText, other.reasonHeaderText)) {
            return true;
        }
        return false;
    }

    public final int hashCode() {
        return Objects.hash(Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.code))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.sipCode))), Integer.valueOf(HidlSupport.deepHashCode(this.reason)), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.reasonHeaderCause))), Integer.valueOf(HidlSupport.deepHashCode(this.reasonHeaderText)));
    }

    public final String toString() {
        return "{.code = " + this.code + ", .sipCode = " + this.sipCode + ", .reason = " + this.reason + ", .reasonHeaderCause = " + this.reasonHeaderCause + ", .reasonHeaderText = " + this.reasonHeaderText + "}";
    }

    public final void readFromParcel(HwParcel parcel) {
        HwBlob blob = parcel.readBuffer(48L);
        readEmbeddedFromParcel(parcel, blob, 0L);
    }

    public static final ArrayList<PublishAndSubscribeResponseInfo> readVectorFromParcel(HwParcel parcel) {
        ArrayList<PublishAndSubscribeResponseInfo> _hidl_vec = new ArrayList<>();
        HwBlob _hidl_blob = parcel.readBuffer(16L);
        int _hidl_vec_size = _hidl_blob.getInt32(8L);
        HwBlob childBlob = parcel.readEmbeddedBuffer(_hidl_vec_size * 48, _hidl_blob.handle(), 0L, true);
        _hidl_vec.clear();
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            PublishAndSubscribeResponseInfo _hidl_vec_element = new PublishAndSubscribeResponseInfo();
            _hidl_vec_element.readEmbeddedFromParcel(parcel, childBlob, _hidl_index_0 * 48);
            _hidl_vec.add(_hidl_vec_element);
        }
        return _hidl_vec;
    }

    public final void readEmbeddedFromParcel(HwParcel parcel, HwBlob _hidl_blob, long _hidl_offset) {
        this.code = _hidl_blob.getInt32(_hidl_offset + 0);
        this.sipCode = _hidl_blob.getInt32(_hidl_offset + 4);
        this.reason = _hidl_blob.getString(_hidl_offset + 8);
        parcel.readEmbeddedBuffer(this.reason.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 8 + 0, false);
        this.reasonHeaderCause = _hidl_blob.getInt32(_hidl_offset + 24);
        this.reasonHeaderText = _hidl_blob.getString(_hidl_offset + 32);
        parcel.readEmbeddedBuffer(this.reasonHeaderText.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 32 + 0, false);
    }

    public final void writeToParcel(HwParcel parcel) {
        HwBlob _hidl_blob = new HwBlob(48);
        writeEmbeddedToBlob(_hidl_blob, 0L);
        parcel.writeBuffer(_hidl_blob);
    }

    public static final void writeVectorToParcel(HwParcel parcel, ArrayList<PublishAndSubscribeResponseInfo> _hidl_vec) {
        HwBlob _hidl_blob = new HwBlob(16);
        int _hidl_vec_size = _hidl_vec.size();
        _hidl_blob.putInt32(8L, _hidl_vec_size);
        _hidl_blob.putBool(12L, false);
        HwBlob childBlob = new HwBlob(_hidl_vec_size * 48);
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            _hidl_vec.get(_hidl_index_0).writeEmbeddedToBlob(childBlob, _hidl_index_0 * 48);
        }
        _hidl_blob.putBlob(0L, childBlob);
        parcel.writeBuffer(_hidl_blob);
    }

    public final void writeEmbeddedToBlob(HwBlob _hidl_blob, long _hidl_offset) {
        _hidl_blob.putInt32(0 + _hidl_offset, this.code);
        _hidl_blob.putInt32(4 + _hidl_offset, this.sipCode);
        _hidl_blob.putString(8 + _hidl_offset, this.reason);
        _hidl_blob.putInt32(24 + _hidl_offset, this.reasonHeaderCause);
        _hidl_blob.putString(32 + _hidl_offset, this.reasonHeaderText);
    }
}
