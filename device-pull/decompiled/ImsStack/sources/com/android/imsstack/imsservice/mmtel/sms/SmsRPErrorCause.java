package com.android.imsstack.imsservice.mmtel.sms;

/* JADX INFO: loaded from: classes.dex */
public enum SmsRPErrorCause {
    SMS_NO_ERROR(0, 1, 0),
    SMS_UNALLOCATED_NUMBER(1, 2, 1),
    SMS_OPERATOR_BARRING(8, 2, 10),
    SMS_CALL_BARRING(10, 2, 10),
    SMS_RESERVED(11, 2, 11),
    SMS_TRANSFER_REJECTED(21, 4, 10),
    SMS_DESTINATION_OUT_OF_ORDER(27, 4, 4),
    SMS_UNIDENTIFIED_SUBSCRIBER(28, 4, 4),
    SMS_FACILITY_REJECTED(29, 4, 10),
    SMS_UNKNOWN_SUBSCRIBER(30, 4, 4),
    SMS_NW_OUT_OF_ORDER(38, 2, 17),
    SMS_TEMP_FAILURE(41, 3, 1),
    SMS_CONGESTION(42, 4, 17),
    SMS_RESOURCES_UNAVAILABLE(47, 4, 22),
    SMS_FACILITY_NOT_SUBSCRIBED(50, 4, 4),
    SMS_FACILITY_NOT_IMPLEMENTED(69, 4, 17),
    SMS_INVALID_MESSAGE_REF(81, 2, 11),
    SMS_INCORRECT_MESSAGE(95, 2, 11),
    SMS_INVALID_MANDATORY_INFORMATION(96, 2, 11),
    SMS_MESSAGE_TYPE_NOT_IMPLEMENTED(97, 4, 24),
    SMS_MESSAGE_INCOMPATIBLE_WITH_STATE(98, 2, 12),
    SMS_IE_NOT_EXISTENT(99, 2, 11),
    SMS_PROTOCOL_ERROR(111, 2, 17),
    SMS_INTERWORKING_ERROR(127, 2, 17);

    final int mRPCauseCode;
    final int mReason;
    final int mSendStatus;

    SmsRPErrorCause(int i, int i2, int i3) {
        this.mRPCauseCode = i;
        this.mSendStatus = i2;
        this.mReason = i3;
    }

    public int getRPCauseCode() {
        return this.mRPCauseCode;
    }

    private int getSendStatus() {
        return this.mSendStatus;
    }

    private int getReason() {
        return this.mReason;
    }

    public static int getSendSmsStatusByRPCauseCode(int i) {
        for (SmsRPErrorCause smsRPErrorCause : values()) {
            if (smsRPErrorCause.getRPCauseCode() == i) {
                return smsRPErrorCause.getSendStatus();
            }
        }
        return SMS_TEMP_FAILURE.getSendStatus();
    }

    public static int getSendSmsStatusReasonByRPCauseCode(int i) {
        for (SmsRPErrorCause smsRPErrorCause : values()) {
            if (smsRPErrorCause.getRPCauseCode() == i) {
                return smsRPErrorCause.getReason();
            }
        }
        return SMS_TEMP_FAILURE.getReason();
    }
}
