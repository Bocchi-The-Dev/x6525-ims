package vendor.sprd.hardware.radio.ims.V1_0;

import android.os.HidlSupport;
import android.os.HwBlob;
import android.os.HwParcel;
import java.util.ArrayList;
import java.util.Objects;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public final class CallVoLTE {
    public int index = 0;
    public byte isMT = 0;
    public int negStatusPresent = 0;
    public int negStatus = 0;
    public String mediaDescription = new String();
    public int csMode = 0;
    public int state = 0;
    public int mpty = 0;
    public int numberType = 0;
    public int toa = 0;
    public String number = new String();
    public int prioritypresent = 0;
    public int priority = 0;
    public int cliValidityPresent = 0;
    public int numberPresentation = 0;
    public int als = 0;
    public byte isVoicePrivacy = 0;
    public String name = new String();
    public int namePresentation = 0;
    public byte isLoopBack = 0;
    public UusInfo uusInfo = new UusInfo();

    public final boolean equals(Object otherObject) {
        if (this == otherObject) {
            return true;
        }
        if (otherObject == null || otherObject.getClass() != CallVoLTE.class) {
            return false;
        }
        CallVoLTE other = (CallVoLTE) otherObject;
        if (this.index == other.index && this.isMT == other.isMT && this.negStatusPresent == other.negStatusPresent && this.negStatus == other.negStatus && HidlSupport.deepEquals(this.mediaDescription, other.mediaDescription) && this.csMode == other.csMode && this.state == other.state && this.mpty == other.mpty && this.numberType == other.numberType && this.toa == other.toa && HidlSupport.deepEquals(this.number, other.number) && this.prioritypresent == other.prioritypresent && this.priority == other.priority && this.cliValidityPresent == other.cliValidityPresent && this.numberPresentation == other.numberPresentation && this.als == other.als && this.isVoicePrivacy == other.isVoicePrivacy && HidlSupport.deepEquals(this.name, other.name) && this.namePresentation == other.namePresentation && this.isLoopBack == other.isLoopBack && HidlSupport.deepEquals(this.uusInfo, other.uusInfo)) {
            return true;
        }
        return false;
    }

    public final int hashCode() {
        return Objects.hash(Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.index))), Integer.valueOf(HidlSupport.deepHashCode(Byte.valueOf(this.isMT))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.negStatusPresent))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.negStatus))), Integer.valueOf(HidlSupport.deepHashCode(this.mediaDescription)), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.csMode))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.state))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.mpty))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.numberType))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.toa))), Integer.valueOf(HidlSupport.deepHashCode(this.number)), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.prioritypresent))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.priority))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.cliValidityPresent))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.numberPresentation))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.als))), Integer.valueOf(HidlSupport.deepHashCode(Byte.valueOf(this.isVoicePrivacy))), Integer.valueOf(HidlSupport.deepHashCode(this.name)), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.namePresentation))), Integer.valueOf(HidlSupport.deepHashCode(Byte.valueOf(this.isLoopBack))), Integer.valueOf(HidlSupport.deepHashCode(this.uusInfo)));
    }

    public final String toString() {
        return "{.index = " + this.index + ", .isMT = " + ((int) this.isMT) + ", .negStatusPresent = " + this.negStatusPresent + ", .negStatus = " + this.negStatus + ", .mediaDescription = " + this.mediaDescription + ", .csMode = " + this.csMode + ", .state = " + CallState.toString(this.state) + ", .mpty = " + this.mpty + ", .numberType = " + this.numberType + ", .toa = " + this.toa + ", .number = " + this.number + ", .prioritypresent = " + this.prioritypresent + ", .priority = " + this.priority + ", .cliValidityPresent = " + this.cliValidityPresent + ", .numberPresentation = " + this.numberPresentation + ", .als = " + this.als + ", .isVoicePrivacy = " + ((int) this.isVoicePrivacy) + ", .name = " + this.name + ", .namePresentation = " + this.namePresentation + ", .isLoopBack = " + ((int) this.isLoopBack) + ", .uusInfo = " + this.uusInfo + "}";
    }

    public final void readFromParcel(HwParcel parcel) {
        HwBlob blob = parcel.readBuffer(144L);
        readEmbeddedFromParcel(parcel, blob, 0L);
    }

    public static final ArrayList<CallVoLTE> readVectorFromParcel(HwParcel parcel) {
        ArrayList<CallVoLTE> _hidl_vec = new ArrayList<>();
        HwBlob _hidl_blob = parcel.readBuffer(16L);
        int _hidl_vec_size = _hidl_blob.getInt32(8L);
        HwBlob childBlob = parcel.readEmbeddedBuffer(_hidl_vec_size * 144, _hidl_blob.handle(), 0L, true);
        _hidl_vec.clear();
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            CallVoLTE _hidl_vec_element = new CallVoLTE();
            _hidl_vec_element.readEmbeddedFromParcel(parcel, childBlob, _hidl_index_0 * 144);
            _hidl_vec.add(_hidl_vec_element);
        }
        return _hidl_vec;
    }

    public final void readEmbeddedFromParcel(HwParcel parcel, HwBlob _hidl_blob, long _hidl_offset) {
        this.index = _hidl_blob.getInt32(_hidl_offset + 0);
        this.isMT = _hidl_blob.getInt8(_hidl_offset + 4);
        this.negStatusPresent = _hidl_blob.getInt32(_hidl_offset + 8);
        this.negStatus = _hidl_blob.getInt32(_hidl_offset + 12);
        this.mediaDescription = _hidl_blob.getString(_hidl_offset + 16);
        parcel.readEmbeddedBuffer(this.mediaDescription.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 16 + 0, false);
        this.csMode = _hidl_blob.getInt32(_hidl_offset + 32);
        this.state = _hidl_blob.getInt32(_hidl_offset + 36);
        this.mpty = _hidl_blob.getInt32(_hidl_offset + 40);
        this.numberType = _hidl_blob.getInt32(_hidl_offset + 44);
        this.toa = _hidl_blob.getInt32(_hidl_offset + 48);
        this.number = _hidl_blob.getString(_hidl_offset + 56);
        parcel.readEmbeddedBuffer(this.number.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 56 + 0, false);
        this.prioritypresent = _hidl_blob.getInt32(_hidl_offset + 72);
        this.priority = _hidl_blob.getInt32(_hidl_offset + 76);
        this.cliValidityPresent = _hidl_blob.getInt32(_hidl_offset + 80);
        this.numberPresentation = _hidl_blob.getInt32(_hidl_offset + 84);
        this.als = _hidl_blob.getInt32(_hidl_offset + 88);
        this.isVoicePrivacy = _hidl_blob.getInt8(_hidl_offset + 92);
        this.name = _hidl_blob.getString(_hidl_offset + 96);
        parcel.readEmbeddedBuffer(this.name.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 96 + 0, false);
        this.namePresentation = _hidl_blob.getInt32(_hidl_offset + 112);
        this.isLoopBack = _hidl_blob.getInt8(_hidl_offset + 116);
        this.uusInfo.readEmbeddedFromParcel(parcel, _hidl_blob, _hidl_offset + 120);
    }

    public final void writeToParcel(HwParcel parcel) {
        HwBlob _hidl_blob = new HwBlob(144);
        writeEmbeddedToBlob(_hidl_blob, 0L);
        parcel.writeBuffer(_hidl_blob);
    }

    public static final void writeVectorToParcel(HwParcel parcel, ArrayList<CallVoLTE> _hidl_vec) {
        HwBlob _hidl_blob = new HwBlob(16);
        int _hidl_vec_size = _hidl_vec.size();
        _hidl_blob.putInt32(8L, _hidl_vec_size);
        _hidl_blob.putBool(12L, false);
        HwBlob childBlob = new HwBlob(_hidl_vec_size * 144);
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            _hidl_vec.get(_hidl_index_0).writeEmbeddedToBlob(childBlob, _hidl_index_0 * 144);
        }
        _hidl_blob.putBlob(0L, childBlob);
        parcel.writeBuffer(_hidl_blob);
    }

    public final void writeEmbeddedToBlob(HwBlob _hidl_blob, long _hidl_offset) {
        _hidl_blob.putInt32(0 + _hidl_offset, this.index);
        _hidl_blob.putInt8(4 + _hidl_offset, this.isMT);
        _hidl_blob.putInt32(8 + _hidl_offset, this.negStatusPresent);
        _hidl_blob.putInt32(12 + _hidl_offset, this.negStatus);
        _hidl_blob.putString(16 + _hidl_offset, this.mediaDescription);
        _hidl_blob.putInt32(32 + _hidl_offset, this.csMode);
        _hidl_blob.putInt32(36 + _hidl_offset, this.state);
        _hidl_blob.putInt32(40 + _hidl_offset, this.mpty);
        _hidl_blob.putInt32(44 + _hidl_offset, this.numberType);
        _hidl_blob.putInt32(48 + _hidl_offset, this.toa);
        _hidl_blob.putString(56 + _hidl_offset, this.number);
        _hidl_blob.putInt32(72 + _hidl_offset, this.prioritypresent);
        _hidl_blob.putInt32(76 + _hidl_offset, this.priority);
        _hidl_blob.putInt32(80 + _hidl_offset, this.cliValidityPresent);
        _hidl_blob.putInt32(84 + _hidl_offset, this.numberPresentation);
        _hidl_blob.putInt32(88 + _hidl_offset, this.als);
        _hidl_blob.putInt8(92 + _hidl_offset, this.isVoicePrivacy);
        _hidl_blob.putString(96 + _hidl_offset, this.name);
        _hidl_blob.putInt32(112 + _hidl_offset, this.namePresentation);
        _hidl_blob.putInt8(116 + _hidl_offset, this.isLoopBack);
        this.uusInfo.writeEmbeddedToBlob(_hidl_blob, 120 + _hidl_offset);
    }
}
