package com.android.imsstack.imsservice.mmtel.sms;

import android.os.SystemProperties;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.ImsUtils;
import java.util.Arrays;

/* JADX INFO: loaded from: classes.dex */
public class SmsTPdu {
    private int mDataCodingScheme;
    private byte[] mDestinationAddress;
    private Direction mDirection;
    private String mDischargeTime;
    private int mFailureCause;
    private int mLoopPrevention;
    private int mMessageRef;
    private int mMoreMessageToSend;
    private byte[] mOriginatingAddress;
    private byte[] mPdu;
    private int mProtocolIdentifier;
    private int mRejectDuplicate;
    private int mReplyPath;
    private int mRpMti;
    private String mServiceCentreTimeStamp;
    private int mStatus;
    private int mStatusReportIndication;
    private int mStatusReportQualifier;
    private int mStatusReportRequest;
    private byte[] mUserData;
    private byte[] mUserDataHeader;
    private int mUserDataHeaderIndicator;
    private int mUserDataLength;
    private int mValidityPeriodFormat;
    private int mMessageTypeIndicator = -1;
    private int mParameterIndicator = -1;
    private int mUdhIei = -1;
    private int mUdhReference = -1;
    private int mUdhMaxNum = -1;
    private int mUdhSeqNum = -1;

    public enum Direction {
        MS_TO_SC,
        SC_TO_MS
    }

    public SmsTPdu(SmsRPdu smsRPdu, Direction direction) {
        this.mPdu = smsRPdu.getUserData();
        this.mDirection = direction;
        this.mRpMti = smsRPdu.getMessageType();
    }

    public void parse() {
        byte[] bArr = this.mPdu;
        if (bArr == null || bArr.length == 0) {
            loge("PDU is null or empty, cannot parse.");
            return;
        }
        PduParser pduParser = new PduParser(bArr, this);
        int octet = pduParser.getOctet();
        this.mMessageTypeIndicator = octet & 3;
        logd("TP-MTI: " + this.mMessageTypeIndicator);
        Direction direction = this.mDirection;
        if (direction == Direction.MS_TO_SC) {
            int i = this.mMessageTypeIndicator;
            if (i == 0) {
                parseSmsDeliverReport(pduParser, octet);
                return;
            } else {
                if (i == 1) {
                    parseSmsSubmit(pduParser, octet);
                    return;
                }
                loge("Unable to parse PDU, unsupported TP-MTI: " + this.mMessageTypeIndicator);
                return;
            }
        }
        if (direction == Direction.SC_TO_MS) {
            int i2 = this.mMessageTypeIndicator;
            if (i2 == 1) {
                parseSmsSubmitReport(pduParser, octet);
                return;
            } else if (i2 == 2) {
                parseSmsStatusReport(pduParser, octet);
                return;
            } else {
                parseSmsDeliver(pduParser, octet);
                return;
            }
        }
        loge("Unable to parse PDU, invalid direction: " + this.mDirection);
    }

    private void parseParameterIndicator(PduParser pduParser) {
        if (pduParser.hasMoreData()) {
            int octet = pduParser.getOctet();
            this.mParameterIndicator = octet;
            while ((octet & 128) != 0 && pduParser.hasMoreData()) {
                octet = pduParser.getOctet();
            }
        }
    }

    private void parseOptionalParameters(PduParser pduParser) {
        if (pduParser.hasMoreData()) {
            int i = this.mParameterIndicator;
            if ((i & 120) != 0) {
                return;
            }
            if ((i & 1) != 0) {
                if (!pduParser.hasMoreData()) {
                    return;
                } else {
                    this.mProtocolIdentifier = pduParser.getOctet();
                }
            }
            if ((this.mParameterIndicator & 2) != 0) {
                if (!pduParser.hasMoreData()) {
                    return;
                } else {
                    this.mDataCodingScheme = pduParser.getOctet();
                }
            }
            if ((this.mParameterIndicator & 4) == 0 || !pduParser.hasMoreData()) {
                return;
            }
            this.mUserDataLength = pduParser.getOctet();
            if (this.mUserDataHeaderIndicator == 1) {
                this.mUserDataHeader = pduParser.parseUserDataHeader();
            }
            this.mUserData = pduParser.parseUserData();
        }
    }

    private void parseSmsSubmitReport(PduParser pduParser, int i) {
        this.mUserDataHeaderIndicator = (i >> 6) & 1;
        if (pduParser.hasMoreData()) {
            if (this.mRpMti == 203) {
                this.mFailureCause = pduParser.getOctet();
            }
            parseParameterIndicator(pduParser);
            if (pduParser.hasMoreData(7)) {
                this.mServiceCentreTimeStamp = pduParser.getTimeStamp();
                parseOptionalParameters(pduParser);
            }
        }
    }

    private void parseSmsDeliverReport(PduParser pduParser, int i) {
        this.mUserDataHeaderIndicator = (i >> 6) & 1;
        if (pduParser.hasMoreData()) {
            if (this.mRpMti == 203) {
                this.mFailureCause = pduParser.getOctet();
            }
            parseParameterIndicator(pduParser);
            parseOptionalParameters(pduParser);
        }
    }

    private void parseSmsSubmit(PduParser pduParser, int i) {
        this.mRejectDuplicate = (i >> 2) & 1;
        this.mValidityPeriodFormat = (i >> 3) & 3;
        this.mStatusReportRequest = (i >> 5) & 1;
        this.mUserDataHeaderIndicator = (i >> 6) & 1;
        this.mReplyPath = (i >> 7) & 1;
        this.mMessageRef = pduParser.getOctet();
        this.mDestinationAddress = pduParser.getAddress();
        this.mProtocolIdentifier = pduParser.getOctet();
        this.mDataCodingScheme = pduParser.getOctet();
        pduParser.parseValidityPeriod(this.mValidityPeriodFormat);
        this.mUserDataLength = pduParser.getOctet();
        if (this.mUserDataHeaderIndicator == 1) {
            this.mUserDataHeader = pduParser.parseUserDataHeader();
        }
        this.mUserData = pduParser.parseUserData();
    }

    private void parseSmsDeliver(PduParser pduParser, int i) {
        this.mMoreMessageToSend = (i >> 2) & 1;
        this.mLoopPrevention = (i >> 3) & 1;
        this.mStatusReportIndication = (i >> 5) & 1;
        this.mUserDataHeaderIndicator = (i >> 6) & 1;
        this.mReplyPath = (i >> 7) & 1;
        this.mOriginatingAddress = pduParser.getAddress();
        this.mProtocolIdentifier = pduParser.getOctet();
        this.mDataCodingScheme = pduParser.getOctet();
        this.mServiceCentreTimeStamp = pduParser.getTimeStamp();
        this.mUserDataLength = pduParser.getOctet();
        if (this.mUserDataHeaderIndicator == 1) {
            this.mUserDataHeader = pduParser.parseUserDataHeader();
        }
        this.mUserData = pduParser.parseUserData();
    }

    private void parseSmsStatusReport(PduParser pduParser, int i) {
        this.mMoreMessageToSend = (i >> 2) & 1;
        this.mLoopPrevention = (i >> 3) & 1;
        this.mStatusReportQualifier = (i >> 5) & 1;
        this.mUserDataHeaderIndicator = (i >> 6) & 1;
        this.mMessageRef = pduParser.getOctet();
        this.mDestinationAddress = pduParser.getAddress();
        this.mServiceCentreTimeStamp = pduParser.getTimeStamp();
        this.mDischargeTime = pduParser.getTimeStamp();
        this.mStatus = pduParser.getOctet();
        parseParameterIndicator(pduParser);
        parseOptionalParameters(pduParser);
    }

    public int getProtocolIdentifier() {
        return this.mProtocolIdentifier;
    }

    public int getDataCodingScheme() {
        return this.mDataCodingScheme;
    }

    public String getDataCodingSchemeHex() {
        return String.format("0x%02X", Integer.valueOf(this.mDataCodingScheme));
    }

    public boolean isUsimDataDownload() {
        int i = this.mProtocolIdentifier;
        int i2 = this.mDataCodingScheme;
        if ((i2 & 128) == 0) {
            if ((i2 & 16) == 0 || (i2 & 3) != 2) {
                return false;
            }
        } else if ((i2 & 240) != 240 || (i2 & 3) != 2) {
            return false;
        }
        return i == 127 || i == 124;
    }

    class PduParser {
        int mCur = 0;
        SmsTPdu mOuter;
        byte[] mPdu;

        private int gsmBcdByteToInt(byte b) {
            int i = (b & 240) <= 144 ? (b >>> 4) & 15 : 0;
            int i2 = b & 15;
            return i2 <= 9 ? i + (i2 * 10) : i;
        }

        PduParser(byte[] bArr, SmsTPdu smsTPdu) {
            this.mPdu = bArr;
            this.mOuter = smsTPdu;
        }

        boolean hasMoreData() {
            return this.mCur < this.mPdu.length;
        }

        boolean hasMoreData(int i) {
            return this.mCur + i <= this.mPdu.length;
        }

        int getOctet() {
            if (hasMoreData()) {
                byte[] bArr = this.mPdu;
                int i = this.mCur;
                this.mCur = i + 1;
                return bArr[i] & 255;
            }
            SmsTPdu.loge("Failed to get next octet, reached end of array");
            return -1;
        }

        byte[] getAddress() {
            if (!hasMoreData(2)) {
                SmsTPdu.loge("Failed to parse the address, not enough data for length/type");
                this.mCur = this.mPdu.length;
                return null;
            }
            int i = (((this.mPdu[this.mCur] & 255) + 1) / 2) + 2;
            if (hasMoreData(i)) {
                byte[] bArr = this.mPdu;
                int i2 = this.mCur;
                byte[] bArrCopyOfRange = Arrays.copyOfRange(bArr, i2, i2 + i);
                this.mCur += i;
                return bArrCopyOfRange;
            }
            SmsTPdu.loge("Failed to parse the address, not enough data for BCD part");
            this.mCur = this.mPdu.length;
            return null;
        }

        String getTimeStamp() {
            if (hasMoreData(7)) {
                byte[] bArr = this.mPdu;
                int i = this.mCur;
                byte[] bArrCopyOfRange = Arrays.copyOfRange(bArr, i, i + 7);
                this.mCur += 7;
                int iGsmBcdByteToInt = gsmBcdByteToInt(bArrCopyOfRange[0]);
                int iGsmBcdByteToInt2 = gsmBcdByteToInt(bArrCopyOfRange[1]);
                int iGsmBcdByteToInt3 = gsmBcdByteToInt(bArrCopyOfRange[2]);
                int iGsmBcdByteToInt4 = gsmBcdByteToInt(bArrCopyOfRange[3]);
                int iGsmBcdByteToInt5 = gsmBcdByteToInt(bArrCopyOfRange[4]);
                int iGsmBcdByteToInt6 = gsmBcdByteToInt(bArrCopyOfRange[5]);
                byte b = bArrCopyOfRange[6];
                int iGsmBcdByteToInt7 = gsmBcdByteToInt((byte) (b & (-9)));
                if ((b & 8) != 0) {
                    iGsmBcdByteToInt7 = -iGsmBcdByteToInt7;
                }
                return String.format("%02d/%02d/%02d %02d:%02d:%02d%+d", Integer.valueOf(iGsmBcdByteToInt), Integer.valueOf(iGsmBcdByteToInt2), Integer.valueOf(iGsmBcdByteToInt3), Integer.valueOf(iGsmBcdByteToInt4), Integer.valueOf(iGsmBcdByteToInt5), Integer.valueOf(iGsmBcdByteToInt6), Integer.valueOf(iGsmBcdByteToInt7));
            }
            SmsTPdu.loge("Failed to parse the timestamp, not enough data");
            this.mCur = this.mPdu.length;
            return null;
        }

        void parseValidityPeriod(int i) {
            int i2;
            if (i != 0) {
                i2 = i != 2 ? 7 : 1;
            } else {
                i2 = 0;
            }
            if (hasMoreData(i2)) {
                this.mCur += i2;
            } else if (i2 > 0) {
                SmsTPdu.loge("Failed to parse Validity Period, not enough data. ");
                this.mCur = this.mPdu.length;
            }
        }

        byte[] parseUserDataHeader() {
            if (!hasMoreData()) {
                SmsTPdu.loge("Failed to parse User Data Header length, reached end of the array");
                return null;
            }
            int i = this.mPdu[this.mCur] & 255;
            int i2 = i + 1;
            if (hasMoreData(i2)) {
                byte[] bArr = this.mPdu;
                int i3 = this.mCur;
                byte[] bArrCopyOfRange = Arrays.copyOfRange(bArr, i3, i3 + i2);
                decodeUdhData(bArrCopyOfRange, 1, i);
                this.mCur += i2;
                return bArrCopyOfRange;
            }
            SmsTPdu.loge("Failed to parse User Data Header data, not enough data");
            this.mCur = this.mPdu.length;
            return null;
        }

        private void decodeUdhData(byte[] bArr, int i, int i2) {
            int i3;
            if (bArr == null || i2 == 0 || (i3 = i2 + i) > bArr.length) {
                return;
            }
            while (i < i3) {
                int i4 = i + 1;
                if (i4 >= i3) {
                    SmsTPdu.loge("UDH Decode Error: Not enough bytes for IEI and IEIL");
                    return;
                }
                int i5 = bArr[i] & 255;
                int i6 = i + 2;
                int i7 = bArr[i4] & 255;
                int i8 = i6 + i7;
                if (i8 > i3) {
                    SmsTPdu.loge("UDH Decode Error: Not enough bytes for IE data");
                    return;
                }
                if (i5 == 0 && i7 == 3) {
                    this.mOuter.mUdhReference = bArr[i6] & 255;
                    this.mOuter.mUdhMaxNum = bArr[i + 3] & 255;
                    this.mOuter.mUdhSeqNum = bArr[i + 4] & 255;
                    this.mOuter.mUdhIei = i5;
                } else if (i5 == 8 && i7 == 4) {
                    this.mOuter.mUdhReference = ((bArr[i6] & 255) << 8) | (bArr[i + 3] & 255);
                    this.mOuter.mUdhMaxNum = bArr[i + 4] & 255;
                    this.mOuter.mUdhSeqNum = bArr[i + 5] & 255;
                    this.mOuter.mUdhIei = i5;
                }
                i = i8;
            }
        }

        byte[] parseUserData() {
            if (!hasMoreData()) {
                return null;
            }
            byte[] bArr = this.mPdu;
            byte[] bArrCopyOfRange = Arrays.copyOfRange(bArr, this.mCur, bArr.length);
            this.mCur = this.mPdu.length;
            return bArrCopyOfRange;
        }
    }

    private String byteArrayToString(byte[] bArr) {
        if (bArr == null) {
            return "Not Present";
        }
        return ImsLog.hiddenString(ImsUtils.bytesToHexString(bArr));
    }

    private byte[] getTpduHeader() {
        byte[] bArr;
        byte[] bArr2 = this.mPdu;
        return (bArr2 == null || (bArr = this.mUserData) == null || bArr2.length <= bArr.length) ? bArr2 : Arrays.copyOfRange(bArr2, 0, bArr2.length - bArr.length);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void loge(String str) {
        ImsLog.e("[GII-SmsTPdu] " + str);
    }

    private static void logd(String str) {
        if (SystemProperties.getBoolean("dbg.ims.enable_pii_logging", false)) {
            ImsLog.d("[GII-SmsTPdu] " + str);
        }
    }

    private static void logi(String str) {
        ImsLog.i("[GII-SmsTPdu] " + str);
    }

    public void dumpToLog() {
        logi("  Direction: " + this.mDirection);
        logd("  TP-MTI: " + getMessageTypeIndicator() + " (" + getMtiString() + ")");
        StringBuilder sb = new StringBuilder("  TP-RP (Reply Path): ");
        sb.append(this.mReplyPath);
        logd(sb.toString());
        logd("  TP-UDHI (UDH Indicator): " + this.mUserDataHeaderIndicator);
        Direction direction = this.mDirection;
        Direction direction2 = Direction.MS_TO_SC;
        int i = this.mMessageTypeIndicator;
        if (direction == direction2) {
            if (i == 1) {
                logd("  TP-SRR (Status Report Request): " + this.mStatusReportRequest);
                logd("  TP-VPF (Validity Period Format): " + this.mValidityPeriodFormat);
                logd("  TP-RD (Reject Duplicate): " + this.mRejectDuplicate);
                logd("  TP-MR (Message Reference): " + this.mMessageRef);
                logd("  TP-DA (Destination Address): " + byteArrayToString(this.mDestinationAddress));
                logd("  TP-PID (Protocol ID): ".concat(String.format("0x%02X", Integer.valueOf(this.mProtocolIdentifier))));
                logd("  TP-DCS (Data Coding Scheme): " + getDataCodingSchemeHex());
                logd("  TP-UDL (User Data Length): " + this.mUserDataLength);
            } else if (i == 0) {
                logi("  TP-FCS (Failure Cause): ".concat(String.format("0x%02X", Integer.valueOf(this.mFailureCause))));
                appendOptionalParamsToLog();
            }
        } else if (i == 0 || i == 3) {
            logd("  TP-SRI (Status Report Indication): " + this.mStatusReportIndication);
            logd("  TP-MMS (More Messages to Send): " + this.mMoreMessageToSend);
            logd("  TP-OA (Originating Address): " + byteArrayToString(this.mOriginatingAddress));
            logd("  TP-PID (Protocol ID): ".concat(String.format("0x%02X", Integer.valueOf(this.mProtocolIdentifier))));
            logd("  TP-DCS (Data Coding Scheme): " + getDataCodingSchemeHex());
            logd("  TP-SCTS (Service Centre Time Stamp): " + this.mServiceCentreTimeStamp);
            logd("  TP-UDL (User Data Length): " + this.mUserDataLength);
        } else if (i == 2) {
            logd("  TP-SRQ (Status Report Qualifier): " + this.mStatusReportQualifier);
            logd("  TP-LP (Loop Prevention): " + this.mLoopPrevention);
            logd("  TP-MMS (More Messages to Send): " + this.mMoreMessageToSend);
            logd("  TP-MR (Message Reference): " + this.mMessageRef);
            logd("  TP-RA (Recipient Address): " + byteArrayToString(this.mDestinationAddress));
            logd("  TP-SCTS (Service Centre Time Stamp): " + this.mServiceCentreTimeStamp);
            logd("  TP-DT (Discharge Time): " + this.mDischargeTime);
            logd("  TP-ST (Status): ".concat(String.format("0x%02X", Integer.valueOf(this.mStatus))));
            appendOptionalParamsToLog();
        } else if (i == 1) {
            logi("  TP-FCS (Failure Cause): ".concat(String.format("0x%02X", Integer.valueOf(this.mFailureCause))));
            logd("  TP-SCTS (Service Centre Time Stamp): " + this.mServiceCentreTimeStamp);
            appendOptionalParamsToLog();
        }
        if (this.mUserDataHeaderIndicator == 1 && this.mUserDataHeader != null) {
            logd("  TP-UDH (User Data Header): " + byteArrayToString(this.mUserDataHeader));
            int i2 = this.mUdhIei;
            if (i2 != -1 && (i2 == 0 || i2 == 8)) {
                logd("    Concat IEI: ".concat(String.format("0x%02X", Integer.valueOf(i2))));
                logi("    Concat Ref: " + this.mUdhReference);
                logi("    Concat Max: " + this.mUdhMaxNum);
                logi("    Concat Seq: " + this.mUdhSeqNum);
            }
        } else {
            logd("  TP-UDH (User Data Header): Not Present");
        }
        logi("  T-PDU Header: " + byteArrayToString(getTpduHeader()));
        logd(" T-PDU User Data: " + byteArrayToString(this.mUserData));
    }

    private void appendOptionalParamsToLog() {
        int i = this.mParameterIndicator;
        if (i != -1) {
            logd("  TP-PI (Parameter Indicator): ".concat(String.format("0x%02X", Integer.valueOf(i))));
            if ((this.mParameterIndicator & 1) != 0) {
                logd("    TP-PID: ".concat(String.format("0x%02X", Integer.valueOf(this.mProtocolIdentifier))));
            }
            if ((this.mParameterIndicator & 2) != 0) {
                logd("    TP-DCS: " + getDataCodingSchemeHex());
            }
            if ((this.mParameterIndicator & 4) != 0) {
                logd("    TP-UDL: " + this.mUserDataLength);
                return;
            }
            return;
        }
        logd("  TP-PI (Parameter Indicator): Not Present");
    }

    private boolean isReportPdu() {
        Direction direction = this.mDirection;
        Direction direction2 = Direction.MS_TO_SC;
        int i = this.mMessageTypeIndicator;
        if (direction == direction2) {
            return i == 0;
        }
        return i == 1 || i == 2;
    }

    private String getMessageTypeIndicator() {
        return String.format("%2s", Integer.toBinaryString(this.mMessageTypeIndicator)).replace(' ', '0');
    }

    private String getMtiString() {
        boolean zIsReportPdu = isReportPdu();
        int i = this.mMessageTypeIndicator;
        if (i == 0) {
            return zIsReportPdu ? "DELIVER-REPORT" : "DELIVER";
        }
        if (i == 1) {
            return zIsReportPdu ? "SUBMIT-REPORT" : "SUBMIT";
        }
        if (i == 2) {
            return "STATUS-REPORT";
        }
        return "COMMAND or RESERVED";
    }
}
