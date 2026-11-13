package com.android.imsstack.imsservice.mmtel.sms;

import android.telephony.PhoneNumberUtils;
import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.ImsUtils;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;

/* JADX INFO: loaded from: classes.dex */
public final class SmsRPdu {
    private static final boolean DBG = ImsLog.isDebuggable();
    private String mDestAddr;
    private boolean mIsRetry;
    private int mMessageRef;
    private byte mMessageTypeInd;
    private String mOrigAddr;
    private int mRpCause;
    private int mRpMessageType;
    private byte[] mRpUserData;
    private byte[] mRpdu;
    private SmsTPdu mTpdu;

    public SmsRPdu(int i, int i2, String str, int i3, byte[] bArr) {
        this(i, i2, str, i3, bArr, false);
    }

    public SmsRPdu(int i, int i2, String str, int i3, byte[] bArr, boolean z) {
        this.mMessageRef = i;
        this.mRpMessageType = i2;
        this.mDestAddr = str;
        this.mRpCause = i3;
        this.mRpUserData = bArr;
        this.mIsRetry = z;
        encodeRpduByteArray();
        parseTpdu(SmsTPdu.Direction.MS_TO_SC);
    }

    public SmsRPdu(byte[] bArr) {
        this.mRpdu = bArr;
        parsePdu();
        parseTpdu(SmsTPdu.Direction.SC_TO_MS);
    }

    public int getMessageType() {
        return this.mRpMessageType;
    }

    public String getOrigAddr() {
        return this.mOrigAddr;
    }

    public int getMessageRef() {
        return this.mMessageRef;
    }

    public byte[] getUserData() {
        return this.mRpUserData;
    }

    public int getRPCause() {
        return this.mRpCause & 255;
    }

    public byte[] getRpduByteArray() {
        return this.mRpdu;
    }

    public boolean isRetry() {
        return this.mIsRetry;
    }

    public SmsTPdu getTpdu() {
        return this.mTpdu;
    }

    private void encodeRpduByteArray() {
        switch (this.mRpMessageType) {
            case 201:
                this.mRpdu = getRpDataPdu();
                break;
            case 202:
                this.mRpdu = getRpAckPdu();
                break;
            case 203:
                this.mRpdu = getRpErrorPdu();
                break;
            case 204:
                this.mRpdu = getRpSmmaPdu();
                break;
            default:
                loge("Unsupported message type");
                break;
        }
    }

    private void parseTpdu(SmsTPdu.Direction direction) {
        if (this.mRpUserData == null) {
            log("RpUserData is null");
            return;
        }
        try {
            SmsTPdu smsTPdu = new SmsTPdu(this, direction);
            this.mTpdu = smsTPdu;
            smsTPdu.parse();
            if (DBG) {
                log("DecodedSmsPdu:");
                dumpToLog();
            }
        } catch (RuntimeException e) {
            loge("Error parsing pdu: " + e.getMessage());
        }
    }

    private byte[] getRpDataPdu() {
        log("getRpDataPdu");
        this.mMessageTypeInd = (byte) 0;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(248);
        byte[] bArrHexStringToBytes = ImsUtils.hexStringToBytes(this.mDestAddr);
        if (bArrHexStringToBytes == null || bArrHexStringToBytes.length == 0) {
            return null;
        }
        byteArrayOutputStream.write(0);
        byteArrayOutputStream.write((byte) this.mMessageRef);
        byteArrayOutputStream.write(0);
        byteArrayOutputStream.write(bArrHexStringToBytes, 0, bArrHexStringToBytes.length);
        byteArrayOutputStream.write((byte) this.mRpUserData.length);
        byte[] bArr = this.mRpUserData;
        byteArrayOutputStream.write(bArr, 0, bArr.length);
        return byteArrayOutputStream.toByteArray();
    }

    private byte[] getRpAckPdu() {
        log("getRpAckPdu");
        this.mMessageTypeInd = (byte) 2;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(248);
        byteArrayOutputStream.write(2);
        byteArrayOutputStream.write((byte) this.mMessageRef);
        if (this.mRpUserData != null) {
            byteArrayOutputStream.write(65);
            byteArrayOutputStream.write((byte) this.mRpUserData.length);
            byte[] bArr = this.mRpUserData;
            byteArrayOutputStream.write(bArr, 0, bArr.length);
        }
        return byteArrayOutputStream.toByteArray();
    }

    private byte[] getRpErrorPdu() {
        log("getRpErrorPdu");
        this.mMessageTypeInd = (byte) 4;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(248);
        byteArrayOutputStream.write(4);
        byteArrayOutputStream.write((byte) this.mMessageRef);
        byteArrayOutputStream.write(1);
        byteArrayOutputStream.write((byte) this.mRpCause);
        if (this.mRpUserData != null) {
            byteArrayOutputStream.write(65);
            byteArrayOutputStream.write((byte) this.mRpUserData.length);
            byte[] bArr = this.mRpUserData;
            byteArrayOutputStream.write(bArr, 0, bArr.length);
        }
        return byteArrayOutputStream.toByteArray();
    }

    private byte[] getRpSmmaPdu() {
        log("getRpSmmaPdu");
        this.mMessageTypeInd = (byte) 6;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(248);
        byteArrayOutputStream.write(6);
        byteArrayOutputStream.write((byte) this.mMessageRef);
        return byteArrayOutputStream.toByteArray();
    }

    private void parsePdu() {
        PduParser pduParser = new PduParser(this.mRpdu);
        this.mMessageTypeInd = (byte) (pduParser.getByte() & 7);
        logi("SMS Mti: " + ((int) this.mMessageTypeInd));
        byte b = this.mMessageTypeInd;
        if (b == 1) {
            this.mRpMessageType = 201;
            parseRpData(pduParser);
        } else if (b == 3) {
            this.mRpMessageType = 202;
            parseRpAck(pduParser);
        } else {
            if (b == 5) {
                this.mRpMessageType = 203;
                parseRpError(pduParser);
                return;
            }
            throw new RuntimeException("Unsupported message type");
        }
    }

    private void parseRpData(PduParser pduParser) {
        try {
            this.mMessageRef = pduParser.getByte();
            boolean z = DBG;
            if (z) {
                log("mr =" + this.mMessageRef);
            }
            this.mOrigAddr = pduParser.getAddress();
            if (z) {
                log("parseRpData :: originating Address =" + ImsLog.hiddenString(this.mOrigAddr));
            }
            this.mDestAddr = pduParser.getAddress();
            byte[] userDataForRpData = pduParser.getUserDataForRpData();
            this.mRpUserData = userDataForRpData;
            if (userDataForRpData == null) {
                loge("parseRpData :: User Data returned null");
            }
        } catch (RuntimeException e) {
            this.mOrigAddr = null;
            this.mRpUserData = null;
            loge("parseRpData :: RP Data parsing failed: " + e.toString());
        }
    }

    private void parseRpError(PduParser pduParser) {
        try {
            this.mMessageRef = pduParser.getByte();
            if (DBG) {
                log("parseRpError :: mr =" + this.mMessageRef);
            }
            int i = pduParser.getByte();
            this.mRpCause = pduParser.getByte();
            if (this.mRpdu.length <= (pduParser.getIndex() + i) - 1) {
                return;
            }
            for (int i2 = 1; i2 < i; i2++) {
                pduParser.getByte();
            }
            this.mRpUserData = pduParser.getUserDataForRpAckOrRpError();
        } catch (RuntimeException e) {
            this.mRpUserData = null;
            loge("parseRpError failed: " + e.toString());
        }
    }

    private void parseRpAck(PduParser pduParser) {
        try {
            this.mMessageRef = pduParser.getByte();
            if (DBG) {
                log("parseRpAck :: mr =" + this.mMessageRef);
            }
            if (this.mRpdu.length <= 2) {
                return;
            }
            this.mRpUserData = pduParser.getUserDataForRpAckOrRpError();
        } catch (RuntimeException e) {
            this.mRpUserData = null;
            loge("parseRpAck failed: " + e.toString());
        }
    }

    class PduParser {
        int mCur = 0;
        byte[] mPdu;

        PduParser(byte[] bArr) {
            this.mPdu = bArr;
        }

        String getAddress() {
            int i = getByte();
            String str = null;
            if (i == 0) {
                SmsRPdu.logi("getAddress :: no sc address");
            } else {
                try {
                    String strCalledPartyBCDToString = PhoneNumberUtils.calledPartyBCDToString(this.mPdu, this.mCur, i, 2);
                    if (SmsRPdu.DBG) {
                        SmsRPdu.log("getAddress :: sc address = " + ImsLog.hiddenString(strCalledPartyBCDToString));
                    }
                    str = strCalledPartyBCDToString;
                } catch (RuntimeException e) {
                    SmsRPdu.loge("getAddress :: invalid SC address: " + e.toString());
                }
            }
            this.mCur += i;
            return str;
        }

        int getByte() {
            byte[] bArr = this.mPdu;
            int i = this.mCur;
            this.mCur = i + 1;
            return bArr[i] & 255;
        }

        int getIndex() {
            return this.mCur;
        }

        byte[] getUserDataForRpData() {
            int i = getByte();
            if (i > 232) {
                SmsRPdu.loge("TPDU Length exceeds Max Length");
                return null;
            }
            byte[] bArr = this.mPdu;
            int i2 = this.mCur;
            byte[] bArrCopyOfRange = Arrays.copyOfRange(bArr, i2, i + i2);
            this.mCur += bArrCopyOfRange.length;
            return bArrCopyOfRange;
        }

        byte[] getUserDataForRpAckOrRpError() {
            if (getByte() != 65) {
                SmsRPdu.loge("getUserDataForRpAckOrRpError :: Invalid RP-UserData IEI");
                return null;
            }
            int i = getByte();
            if (i > 232) {
                SmsRPdu.loge("getUserDataForRpAckOrRpError :: TPDU Length exceeds Max Length");
                return null;
            }
            byte[] bArr = this.mPdu;
            int i2 = this.mCur;
            byte[] bArrCopyOfRange = Arrays.copyOfRange(bArr, i2, i + i2);
            this.mCur += bArrCopyOfRange.length;
            return bArrCopyOfRange;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void log(String str) {
        ImsLog.d("[GII-SmsPdu] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void loge(String str) {
        ImsLog.e("[GII-SmsPdu] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logi(String str) {
        ImsLog.i("[GII-SmsPdu] " + str);
    }

    private String byteArrayToString(byte[] bArr) {
        if (bArr == null) {
            return "Not Present";
        }
        return ImsLog.hiddenString(ImsUtils.bytesToHexString(bArr));
    }

    private byte[] getRpduHeader() {
        byte[] bArr;
        byte[] bArr2 = this.mRpdu;
        return (bArr2 == null || (bArr = this.mRpUserData) == null || bArr2.length <= bArr.length) ? bArr2 : Arrays.copyOfRange(bArr2, 0, bArr2.length - bArr.length);
    }

    private String getRpMessageTypeString() {
        log("RP-MTI: " + ((int) this.mMessageTypeInd));
        switch (this.mMessageTypeInd) {
            case 0:
                return "RP-DATA MS_TO_SC";
            case 1:
                return "RP-DATA SC_TO_MS";
            case 2:
                return "RP-ACK MS_TO_SC";
            case 3:
                return "RP-ACK SC_TO_MS";
            case 4:
                return "RP-ERROR MS_TO_SC";
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                return "RP-ERROR SC_TO MS";
            case 6:
                return "RP-SMMA MS_TO_SC";
            default:
                return "UNKNOWN (" + ((int) this.mMessageTypeInd) + ")";
        }
    }

    private String getMessageTypeIndicator() {
        return String.format("%3s", Integer.toBinaryString(this.mMessageTypeInd)).replace(' ', '0');
    }

    private void dumpToLog() {
        log("  RP Message Type: " + getRpMessageTypeString());
        log("  RP-MTI (Message Type Indicator): " + getMessageTypeIndicator());
        log("  RP-MR (Message Reference): " + this.mMessageRef);
        if (this.mOrigAddr != null) {
            log("  RP-OA (Origination Address): " + ImsLog.hiddenString(this.mOrigAddr));
        }
        if (this.mDestAddr != null) {
            log("  RP-DA (Destination Address): " + ImsLog.hiddenString(this.mDestAddr));
        }
        if (this.mRpMessageType == 203) {
            log("  RP-Cause: ".concat(String.format("0x%02X", Integer.valueOf(getRPCause()))));
        }
        log("  R-PDU Header: " + byteArrayToString(getRpduHeader()));
        SmsTPdu smsTPdu = this.mTpdu;
        if (smsTPdu != null) {
            smsTPdu.dumpToLog();
        } else {
            log("  T-PDU: Not Present");
        }
    }
}
