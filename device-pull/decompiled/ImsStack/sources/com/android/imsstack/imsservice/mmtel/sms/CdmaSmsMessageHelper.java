package com.android.imsstack.imsservice.mmtel.sms;

import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.util.ImsLog;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class CdmaSmsMessageHelper {
    public byte[] mBearerData;
    public int mBearerReply;
    public byte mCauseCode;
    public byte mErrorClass;
    public int mMessageType;
    public byte mReplySeqNo;
    public int mServiceCategory;
    public SmsAddress mSmsAddr;
    public int mTeleService = 0;

    public class SmsAddress {
        public int digitMode;
        public int numberMode;
        public int numberOfDigits;
        public int numberPlan;
        public byte[] origBytes;
        public int ton;
    }

    public class SmsSubaddress {
        public byte odd;
        public byte[] origBytes;
        public int type;
    }

    private byte convertDtmfToAscii(byte b) {
        switch (b) {
            case 0:
                return (byte) 68;
            case 1:
                return (byte) 49;
            case 2:
                return (byte) 50;
            case 3:
                return (byte) 51;
            case 4:
                return (byte) 52;
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                return (byte) 53;
            case 6:
                return (byte) 54;
            case 7:
                return (byte) 55;
            case 8:
                return (byte) 56;
            case 9:
                return (byte) 57;
            case 10:
                return (byte) 48;
            case 11:
                return (byte) 42;
            case 12:
                return (byte) 35;
            case 13:
                return (byte) 65;
            case 14:
                return (byte) 66;
            case 15:
                return (byte) 67;
            default:
                return (byte) 32;
        }
    }

    public void parseCdmaPdu(byte[] bArr) {
        int i;
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(bArr);
        DataInputStream dataInputStream = new DataInputStream(byteArrayInputStream);
        SmsSubaddress smsSubaddress = new SmsSubaddress();
        this.mSmsAddr = new SmsAddress();
        try {
            this.mMessageType = dataInputStream.readByte();
            while (dataInputStream.available() > 0) {
                byte b = dataInputStream.readByte();
                int unsignedByte = dataInputStream.readUnsignedByte();
                byte[] bArr2 = new byte[unsignedByte];
                if (b == 0) {
                    this.mTeleService = dataInputStream.readUnsignedShort();
                    log("teleservice = " + this.mTeleService);
                } else if (b != 1) {
                    int i2 = 0;
                    if (b == 2) {
                        dataInputStream.read(bArr2, 0, unsignedByte);
                        BitwiseInputStream bitwiseInputStream = new BitwiseInputStream(bArr2);
                        this.mSmsAddr.digitMode = bitwiseInputStream.read(1);
                        this.mSmsAddr.numberMode = bitwiseInputStream.read(1);
                        if (this.mSmsAddr.digitMode == 1) {
                            i = bitwiseInputStream.read(3);
                            SmsAddress smsAddress = this.mSmsAddr;
                            smsAddress.ton = i;
                            if (smsAddress.numberMode == 0) {
                                smsAddress.numberPlan = bitwiseInputStream.read(4);
                            }
                        } else {
                            i = 0;
                        }
                        this.mSmsAddr.numberOfDigits = bitwiseInputStream.read(8);
                        SmsAddress smsAddress2 = this.mSmsAddr;
                        byte[] bArr3 = new byte[smsAddress2.numberOfDigits];
                        int i3 = smsAddress2.digitMode;
                        if (i3 == 0) {
                            while (i2 < this.mSmsAddr.numberOfDigits) {
                                bArr3[i2] = convertDtmfToAscii((byte) (bitwiseInputStream.read(4) & 15));
                                i2++;
                            }
                        } else if (i3 == 1) {
                            int i4 = smsAddress2.numberMode;
                            if (i4 == 0) {
                                while (i2 < this.mSmsAddr.numberOfDigits) {
                                    bArr3[i2] = (byte) (bitwiseInputStream.read(8) & 255);
                                    i2++;
                                }
                            } else if (i4 != 1) {
                                loge("Addr is of incorrect type");
                            } else if (i == 2) {
                                loge("TODO: Addr is email id");
                            } else {
                                loge("TODO: Addr is data network address");
                            }
                        } else {
                            loge("Incorrect Digit mode");
                        }
                        this.mSmsAddr.origBytes = bArr3;
                    } else if (b == 3) {
                        dataInputStream.read(bArr2, 0, unsignedByte);
                        BitwiseInputStream bitwiseInputStream2 = new BitwiseInputStream(bArr2);
                        smsSubaddress.type = bitwiseInputStream2.read(3);
                        smsSubaddress.odd = bitwiseInputStream2.readByteArray(1)[0];
                        int i5 = bitwiseInputStream2.read(8);
                        byte[] bArr4 = new byte[i5];
                        while (i2 < i5) {
                            bArr4[i2] = convertDtmfToAscii((byte) (bitwiseInputStream2.read(4) & 255));
                            i2++;
                        }
                        smsSubaddress.origBytes = bArr4;
                    } else if (b == 6) {
                        dataInputStream.read(bArr2, 0, unsignedByte);
                        this.mBearerReply = new BitwiseInputStream(bArr2).read(6);
                    } else if (b == 7) {
                        dataInputStream.read(bArr2, 0, unsignedByte);
                        BitwiseInputStream bitwiseInputStream3 = new BitwiseInputStream(bArr2);
                        this.mReplySeqNo = bitwiseInputStream3.readByteArray(6)[0];
                        byte b2 = bitwiseInputStream3.readByteArray(2)[0];
                        this.mErrorClass = b2;
                        if (b2 != 0) {
                            this.mCauseCode = bitwiseInputStream3.readByteArray(8)[0];
                        }
                    } else if (b == 8) {
                        dataInputStream.read(bArr2, 0, unsignedByte);
                        this.mBearerData = bArr2;
                    } else {
                        throw new Exception("unsupported parameterId (" + ((int) b) + ")");
                    }
                } else {
                    this.mServiceCategory = dataInputStream.readUnsignedShort();
                }
            }
            byteArrayInputStream.close();
            dataInputStream.close();
        } catch (Exception e) {
            loge("parsePduFromEfRecord: conversion from pdu to SmsMessage failed" + e);
        }
    }

    public byte[] formatPdu() {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(100);
        DataOutputStream dataOutputStream = new DataOutputStream(new BufferedOutputStream(byteArrayOutputStream));
        try {
            dataOutputStream.writeInt(this.mMessageType);
            dataOutputStream.writeInt(this.mTeleService);
            dataOutputStream.writeInt(this.mServiceCategory);
            dataOutputStream.writeByte(this.mSmsAddr.digitMode);
            dataOutputStream.writeByte(this.mSmsAddr.numberMode);
            dataOutputStream.writeByte(this.mSmsAddr.ton);
            dataOutputStream.writeByte(this.mSmsAddr.numberPlan);
            dataOutputStream.writeByte(this.mSmsAddr.numberOfDigits);
            byte[] bArr = this.mSmsAddr.origBytes;
            dataOutputStream.write(bArr, 0, bArr.length);
            dataOutputStream.writeInt(this.mBearerReply);
            dataOutputStream.writeByte(this.mReplySeqNo);
            dataOutputStream.writeByte(this.mErrorClass);
            dataOutputStream.writeByte(this.mCauseCode);
            dataOutputStream.writeInt(this.mBearerData.length);
            byte[] bArr2 = this.mBearerData;
            dataOutputStream.write(bArr2, 0, bArr2.length);
            dataOutputStream.close();
            return byteArrayOutputStream.toByteArray();
        } catch (IOException e) {
            loge("createPdu: conversion from object to byte array failed: " + e);
            return null;
        }
    }

    private static void log(String str) {
        ImsLog.d("[CdmaSmsMessageHelper] " + str);
    }

    private static void loge(String str) {
        ImsLog.e("[CdmaSmsMessageHelper] " + str);
    }
}
