package com.android.imsstack.system;

import android.os.Parcel;
import android.os.Parcelable;
import com.android.imsstack.util.Log;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class IpSecSaParameter implements Parcelable {
    public static final Parcelable.Creator CREATOR = new Parcelable.Creator() { // from class: com.android.imsstack.system.IpSecSaParameter.1
        @Override // android.os.Parcelable.Creator
        public IpSecSaParameter createFromParcel(Parcel parcel) {
            return new IpSecSaParameter(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public IpSecSaParameter[] newArray(int i) {
            return new IpSecSaParameter[i];
        }
    };
    private final byte[] mCk;
    private final int mEncryptionAlgorithm;
    private final int mId;
    private final byte[] mIk;
    private final int mIntegrityAlgorithm;
    private final List mPolicys;
    private final int mSecurityProtocol;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    IpSecSaParameter(Parcel parcel) {
        this.mId = parcel.readInt();
        this.mSecurityProtocol = parcel.readInt();
        this.mIntegrityAlgorithm = parcel.readInt();
        byte[] bArr = new byte[parcel.readInt()];
        this.mIk = bArr;
        parcel.readByteArray(bArr);
        this.mEncryptionAlgorithm = parcel.readInt();
        byte[] bArr2 = new byte[parcel.readInt()];
        this.mCk = bArr2;
        parcel.readByteArray(bArr2);
        this.mPolicys = new ArrayList();
        int i = parcel.readInt();
        for (int i2 = 0; i2 < i; i2++) {
            this.mPolicys.add(new IpSecSaPolicy(parcel));
        }
    }

    public int getId() {
        return this.mId;
    }

    public int getIntegrityAlgorithm() {
        return this.mIntegrityAlgorithm;
    }

    public int getEncryptionAlgorithm() {
        return this.mEncryptionAlgorithm;
    }

    public byte[] getIk() {
        return this.mIk;
    }

    public byte[] getCk() {
        return this.mCk;
    }

    public IpSecSaPolicy getPolicy(int i) {
        for (IpSecSaPolicy ipSecSaPolicy : this.mPolicys) {
            if (i == ipSecSaPolicy.getSpi()) {
                return ipSecSaPolicy;
            }
        }
        return null;
    }

    public List getPolicys() {
        return this.mPolicys;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder("[ id=");
        sb.append(this.mId);
        sb.append(", securityProtocol=");
        sb.append(this.mSecurityProtocol);
        sb.append(", integrityAlgorithm=");
        sb.append(integrityAlgorithmToString(this.mIntegrityAlgorithm));
        sb.append(", ik=");
        sb.append(Log.pii(toHexString(this.mIk)));
        sb.append(", encryptionAlgorithm=");
        sb.append(encryptionAlgorithmToString(this.mEncryptionAlgorithm));
        sb.append(", ck=");
        sb.append(Log.pii(toHexString(this.mCk)));
        sb.append(", policys=" + this.mPolicys.size());
        if (this.mPolicys.size() > 0) {
            sb.append(", Policys=[ ");
            sb.append(((IpSecSaPolicy) this.mPolicys.get(0)).toString());
            for (int i = 1; i < this.mPolicys.size(); i++) {
                IpSecSaPolicy ipSecSaPolicy = (IpSecSaPolicy) this.mPolicys.get(i);
                sb.append(", ");
                sb.append(ipSecSaPolicy.toString());
            }
            sb.append(" ]");
        }
        sb.append(" ]");
        return sb.toString();
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(this.mId);
        parcel.writeInt(this.mSecurityProtocol);
        parcel.writeInt(this.mIntegrityAlgorithm);
        parcel.writeInt(this.mIk.length);
        parcel.writeByteArray(this.mIk);
        parcel.writeInt(this.mEncryptionAlgorithm);
        parcel.writeInt(this.mCk.length);
        parcel.writeByteArray(this.mCk);
        parcel.writeInt(this.mPolicys.size());
        for (int i2 = 0; i2 < this.mPolicys.size(); i2++) {
            ((IpSecSaPolicy) this.mPolicys.get(i2)).writeToParcel(parcel, i);
        }
    }

    public static String encryptionAlgorithmToString(int i) {
        if (i == 0) {
            return "des-ede3-cbc";
        }
        if (i == 1) {
            return "aes-cbc";
        }
        if (i == 2) {
            return "null";
        }
        if (i == 3) {
            return "aes-gcm";
        }
        return "unknown";
    }

    public static String integrityAlgorithmToString(int i) {
        if (i == 0) {
            return "hmac-md5-96";
        }
        if (i == 1) {
            return "hmac-sha-1-96";
        }
        if (i == 2) {
            return "aes-gmac";
        }
        if (i == 3) {
            return "null";
        }
        return "unknown";
    }

    private static String toHexString(byte[] bArr) {
        StringBuilder sb = new StringBuilder("0x");
        for (byte b : bArr) {
            sb.append(String.format("%02x", Integer.valueOf(b & 255)));
        }
        return sb.toString();
    }
}
