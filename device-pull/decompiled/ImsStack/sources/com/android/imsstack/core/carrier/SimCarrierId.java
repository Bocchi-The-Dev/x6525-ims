package com.android.imsstack.core.carrier;

import com.android.imsstack.util.Log;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public final class SimCarrierId {
    private final int mCarrierId;
    private final String mGid1;
    private final String mIccId;
    private final String mImsi;
    private final String mMcc;
    private final String mMnc;
    private final int mSimState;
    private final int mSpecificCarrierId;
    private final String mSpn;

    private SimCarrierId(int i, int i2, String str, String str2, String str3, String str4, String str5, String str6, int i3) {
        this.mCarrierId = i;
        this.mSpecificCarrierId = i2;
        this.mMcc = str;
        this.mMnc = str2;
        this.mImsi = str3;
        this.mGid1 = str4;
        this.mSpn = str5;
        this.mIccId = str6;
        this.mSimState = i3;
    }

    public int getCarrierId() {
        return this.mCarrierId;
    }

    public int getSpecificCarrierId() {
        return this.mSpecificCarrierId;
    }

    public String getIccId() {
        return this.mIccId;
    }

    public String getMcc() {
        return this.mMcc;
    }

    public String getMnc() {
        return this.mMnc;
    }

    public String getImsi() {
        return this.mImsi;
    }

    public String getGid1() {
        return this.mGid1;
    }

    public String getSpn() {
        return this.mSpn;
    }

    public boolean isSimLocked() {
        return this.mSimState == 1;
    }

    public boolean isSimAbsent() {
        return this.mSimState == 0;
    }

    public boolean isSimLoaded() {
        return this.mSimState == 2;
    }

    public int hashCode() {
        return Objects.hash(Integer.valueOf(this.mCarrierId), Integer.valueOf(this.mSpecificCarrierId), this.mMcc, this.mMnc, this.mImsi, this.mGid1, this.mSpn, this.mIccId);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj != null && SimCarrierId.class == obj.getClass()) {
            SimCarrierId simCarrierId = (SimCarrierId) obj;
            int i = this.mCarrierId;
            if (i == -1 && simCarrierId.mCarrierId == -1 && this.mSpecificCarrierId == -1 && simCarrierId.mSpecificCarrierId == -1) {
                return Objects.equals(this.mMcc, simCarrierId.mMcc) && Objects.equals(this.mMnc, simCarrierId.mMnc) && Objects.equals(this.mImsi, simCarrierId.mImsi) && Objects.equals(this.mGid1, simCarrierId.mGid1) && Objects.equals(this.mSpn, simCarrierId.mSpn) && Objects.equals(this.mIccId, simCarrierId.mIccId);
            }
            if (i == simCarrierId.mCarrierId && this.mSpecificCarrierId == simCarrierId.mSpecificCarrierId) {
                return true;
            }
        }
        return false;
    }

    public String toString() {
        return "[ SimCarrierId: carrierId=" + this.mCarrierId + ", specificCarrierId=" + this.mSpecificCarrierId + ", mcc=" + this.mMcc + ", mnc=" + this.mMnc + ", imsi=" + Log.pii(this.mImsi) + ", gid1=" + this.mGid1 + ", spn=" + this.mSpn + ", iccId=" + Log.pii(this.mIccId) + ", simState=" + this.mSimState + " ]";
    }

    public final class Builder {
        private int mCarrierId = -1;
        private int mSpecificCarrierId = -1;
        private String mMcc = "";
        private String mMnc = "";
        private String mImsi = "";
        private String mGid1 = "";
        private String mSpn = "";
        private String mIccId = "";
        private int mSimState = 0;

        public Builder setCarrierId(int i) {
            this.mCarrierId = i;
            return this;
        }

        public Builder setSpecificCarrierId(int i) {
            this.mSpecificCarrierId = i;
            return this;
        }

        public Builder setMcc(String str) {
            this.mMcc = str;
            return this;
        }

        public Builder setMnc(String str) {
            this.mMnc = str;
            return this;
        }

        public Builder setImsi(String str) {
            this.mImsi = str;
            return this;
        }

        public Builder setGid1(String str) {
            this.mGid1 = str;
            return this;
        }

        public Builder setSpn(String str) {
            this.mSpn = str;
            return this;
        }

        public Builder setIccId(String str) {
            this.mIccId = str;
            return this;
        }

        public Builder setSimState(int i) {
            this.mSimState = i;
            return this;
        }

        public SimCarrierId build() {
            return new SimCarrierId(this.mCarrierId, this.mSpecificCarrierId, this.mMcc, this.mMnc, this.mImsi, this.mGid1, this.mSpn, this.mIccId, this.mSimState);
        }
    }
}
