package vendor.sprd.hardware.radio.ims.V1_1;

import android.os.HidlSupport;
import android.os.HwBlob;
import android.os.HwParcel;
import java.util.ArrayList;
import java.util.Objects;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public final class RcsSipMessage {
    public int delegateid = 0;
    public String startLine = new String();
    public String headerSection = new String();
    public ArrayList<Byte> content = new ArrayList<>();
    public String viaBranch = new String();
    public String callId = new String();

    public final boolean equals(Object otherObject) {
        if (this == otherObject) {
            return true;
        }
        if (otherObject == null || otherObject.getClass() != RcsSipMessage.class) {
            return false;
        }
        RcsSipMessage other = (RcsSipMessage) otherObject;
        if (this.delegateid == other.delegateid && HidlSupport.deepEquals(this.startLine, other.startLine) && HidlSupport.deepEquals(this.headerSection, other.headerSection) && HidlSupport.deepEquals(this.content, other.content) && HidlSupport.deepEquals(this.viaBranch, other.viaBranch) && HidlSupport.deepEquals(this.callId, other.callId)) {
            return true;
        }
        return false;
    }

    public final int hashCode() {
        return Objects.hash(Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.delegateid))), Integer.valueOf(HidlSupport.deepHashCode(this.startLine)), Integer.valueOf(HidlSupport.deepHashCode(this.headerSection)), Integer.valueOf(HidlSupport.deepHashCode(this.content)), Integer.valueOf(HidlSupport.deepHashCode(this.viaBranch)), Integer.valueOf(HidlSupport.deepHashCode(this.callId)));
    }

    public final String toString() {
        return "{.delegateid = " + this.delegateid + ", .startLine = " + this.startLine + ", .headerSection = " + this.headerSection + ", .content = " + this.content + ", .viaBranch = " + this.viaBranch + ", .callId = " + this.callId + "}";
    }

    public final void readFromParcel(HwParcel parcel) {
        HwBlob blob = parcel.readBuffer(88L);
        readEmbeddedFromParcel(parcel, blob, 0L);
    }

    public static final ArrayList<RcsSipMessage> readVectorFromParcel(HwParcel parcel) {
        ArrayList<RcsSipMessage> _hidl_vec = new ArrayList<>();
        HwBlob _hidl_blob = parcel.readBuffer(16L);
        int _hidl_vec_size = _hidl_blob.getInt32(8L);
        HwBlob childBlob = parcel.readEmbeddedBuffer(_hidl_vec_size * 88, _hidl_blob.handle(), 0L, true);
        _hidl_vec.clear();
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            RcsSipMessage _hidl_vec_element = new RcsSipMessage();
            _hidl_vec_element.readEmbeddedFromParcel(parcel, childBlob, _hidl_index_0 * 88);
            _hidl_vec.add(_hidl_vec_element);
        }
        return _hidl_vec;
    }

    public final void readEmbeddedFromParcel(HwParcel parcel, HwBlob _hidl_blob, long _hidl_offset) {
        this.delegateid = _hidl_blob.getInt32(_hidl_offset + 0);
        this.startLine = _hidl_blob.getString(_hidl_offset + 8);
        parcel.readEmbeddedBuffer(this.startLine.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 8 + 0, false);
        this.headerSection = _hidl_blob.getString(_hidl_offset + 24);
        parcel.readEmbeddedBuffer(this.headerSection.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 24 + 0, false);
        int _hidl_vec_size = _hidl_blob.getInt32(_hidl_offset + 40 + 8);
        HwBlob childBlob = parcel.readEmbeddedBuffer(_hidl_vec_size * 1, _hidl_blob.handle(), _hidl_offset + 40 + 0, true);
        this.content.clear();
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            byte _hidl_vec_element = childBlob.getInt8(_hidl_index_0 * 1);
            this.content.add(Byte.valueOf(_hidl_vec_element));
        }
        this.viaBranch = _hidl_blob.getString(_hidl_offset + 56);
        parcel.readEmbeddedBuffer(this.viaBranch.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 56 + 0, false);
        this.callId = _hidl_blob.getString(_hidl_offset + 72);
        parcel.readEmbeddedBuffer(this.callId.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 72 + 0, false);
    }

    public final void writeToParcel(HwParcel parcel) {
        HwBlob _hidl_blob = new HwBlob(88);
        writeEmbeddedToBlob(_hidl_blob, 0L);
        parcel.writeBuffer(_hidl_blob);
    }

    public static final void writeVectorToParcel(HwParcel parcel, ArrayList<RcsSipMessage> _hidl_vec) {
        HwBlob _hidl_blob = new HwBlob(16);
        int _hidl_vec_size = _hidl_vec.size();
        _hidl_blob.putInt32(8L, _hidl_vec_size);
        _hidl_blob.putBool(12L, false);
        HwBlob childBlob = new HwBlob(_hidl_vec_size * 88);
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            _hidl_vec.get(_hidl_index_0).writeEmbeddedToBlob(childBlob, _hidl_index_0 * 88);
        }
        _hidl_blob.putBlob(0L, childBlob);
        parcel.writeBuffer(_hidl_blob);
    }

    public final void writeEmbeddedToBlob(HwBlob _hidl_blob, long _hidl_offset) {
        _hidl_blob.putInt32(_hidl_offset + 0, this.delegateid);
        _hidl_blob.putString(_hidl_offset + 8, this.startLine);
        _hidl_blob.putString(24 + _hidl_offset, this.headerSection);
        int _hidl_vec_size = this.content.size();
        _hidl_blob.putInt32(_hidl_offset + 40 + 8, _hidl_vec_size);
        _hidl_blob.putBool(_hidl_offset + 40 + 12, false);
        HwBlob childBlob = new HwBlob(_hidl_vec_size * 1);
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            childBlob.putInt8(_hidl_index_0 * 1, this.content.get(_hidl_index_0).byteValue());
        }
        _hidl_blob.putBlob(40 + _hidl_offset + 0, childBlob);
        _hidl_blob.putString(56 + _hidl_offset, this.viaBranch);
        _hidl_blob.putString(72 + _hidl_offset, this.callId);
    }
}
