package com.android.imsstack.imsservice.mmtel.sms;

/* JADX INFO: loaded from: classes.dex */
public class BitwiseInputStream {
    private byte[] mBuf;
    private int mEnd;
    private int mPos = 0;

    public class AccessException extends Exception {
        private static final long serialVersionUID = 1;

        public AccessException(String str) {
            super("BitwiseInputStream: " + str);
        }
    }

    public BitwiseInputStream(byte[] bArr) {
        this.mBuf = (byte[]) bArr.clone();
        this.mEnd = bArr.length * 8;
    }

    public int read(int i) throws AccessException {
        int i2 = this.mPos;
        int i3 = i2 / 8;
        int i4 = (16 - (i2 % 8)) - i;
        if (i < 0 || i > 8 || i2 + i > this.mEnd) {
            throw new AccessException("illegal read (pos " + this.mPos + ", end " + this.mEnd + ", bits " + i + ")");
        }
        byte[] bArr = this.mBuf;
        int i5 = (bArr[i3] & 255) << 8;
        if (i4 < 8) {
            i5 |= bArr[i3 + 1] & 255;
        }
        int i6 = (i5 >>> i4) & ((-1) >>> (32 - i));
        this.mPos = i2 + i;
        return i6;
    }

    public byte[] readByteArray(int i) {
        int i2 = (i / 8) + (i % 8 > 0 ? 1 : 0);
        byte[] bArr = new byte[i2];
        for (int i3 = 0; i3 < i2; i3++) {
            int iMin = Math.min(8, i - (i3 * 8));
            bArr[i3] = (byte) (read(iMin) << (8 - iMin));
        }
        return bArr;
    }
}
