package com.android.imsstack.imsservice.mmtel.sms;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.telephony.PhoneNumberUtils;
import android.telephony.SmsMessage;
import android.text.TextUtils;
import com.android.imsstack.core.agents.Usat$CommandResponse;
import com.android.imsstack.core.agents.Usat$Listener;
import com.android.imsstack.core.agents.Usat$MoSmsControlCommand;
import com.android.imsstack.core.agents.Usat$MoSmsControlCommandResponse;
import com.android.imsstack.core.agents.UsatInterface;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.imsservice.mmtel.ImsCallContext;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.ImsUtils;
import java.io.ByteArrayOutputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/* JADX INFO: loaded from: classes.dex */
public class SmsTransferLayer {
    private static final boolean DBG = ImsLog.isDebuggable();
    private final ImsCallContext mCallContext;
    private MessageHandler mSmsHandler;
    private SmsRelayLayer mSmsRL;
    private final Object mLock = new Object();
    protected SmsRLListenerProxy mSmsRLListener = new SmsRLListenerProxy();
    private Listener mListener = null;
    public Map mTokenMessageMap = new ConcurrentHashMap();
    public final ConcurrentLinkedQueue mSendSmsQueue = new ConcurrentLinkedQueue();
    private HandlerThread mSmsHandlerThread = new HandlerThread("ImsSmsHandlerThread");
    private UsatBasedSms mUsatBasedSms = null;
    public Map mUsatCmdMessageMap = new ConcurrentHashMap();
    private boolean mIsSmmaRetry = false;

    public interface Listener {
        void notifyMemoryAvailableResult(int i, int i2, int i3);

        int notifySmsReceived(int i, int i2, int i3, byte[] bArr);

        void notifySmsResult(int i, int i2, int i3, int i4, int i5);
    }

    class TpduParam {
        String mDestinationAddress;
        boolean mIsRetry;
        int mRpMessageType;
        String mSmsc;
        int mToken;
        byte[] mTpdu;

        TpduParam(int i, byte[] bArr, String str, String str2, int i2, boolean z) {
            this.mToken = i;
            this.mTpdu = bArr;
            this.mSmsc = str;
            this.mDestinationAddress = str2;
            this.mRpMessageType = i2;
            this.mIsRetry = z;
        }
    }

    public SmsTransferLayer(ImsCallContext imsCallContext) {
        this.mSmsRL = null;
        this.mSmsHandler = null;
        this.mCallContext = imsCallContext;
        this.mSmsHandlerThread.start();
        this.mSmsHandler = new MessageHandler(this.mSmsHandlerThread.getLooper());
        SmsRelayLayer smsRelayLayer = new SmsRelayLayer(imsCallContext);
        this.mSmsRL = smsRelayLayer;
        smsRelayLayer.setListener(this.mSmsRLListener);
    }

    public SmsTransferLayer(ImsCallContext imsCallContext, SmsRelayLayer smsRelayLayer) {
        this.mSmsRL = null;
        this.mSmsHandler = null;
        this.mCallContext = imsCallContext;
        this.mSmsHandlerThread.start();
        this.mSmsHandler = new MessageHandler(this.mSmsHandlerThread.getLooper());
        this.mSmsRL = smsRelayLayer;
        if (smsRelayLayer != null) {
            smsRelayLayer.setListener(this.mSmsRLListener);
        }
    }

    public void clear() {
        this.mSmsRL = null;
        this.mSmsHandler = null;
        UsatBasedSms usatBasedSms = this.mUsatBasedSms;
        if (usatBasedSms != null) {
            usatBasedSms.dispose();
            this.mUsatBasedSms = null;
        }
    }

    public void setListener(Listener listener) {
        this.mListener = listener;
    }

    public int sendMoTPdu(int i, int i2, int i3, String str, byte[] bArr, boolean z) {
        logi("sendMoTPdu");
        boolean z2 = DBG;
        if (z2) {
            log("token = " + i + "tpMessageRef = " + i3 + "smsc = " + ImsLog.hiddenString(str));
        }
        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(bArr.length + 1);
            byteArrayOutputStream.write(0);
            byteArrayOutputStream.write(bArr, 0, bArr.length);
            String recipientAddress = SmsMessage.createFromPdu(byteArrayOutputStream.toByteArray(), "3gpp").getRecipientAddress();
            if (z2) {
                log("TpAddress = " + ImsLog.hiddenString(recipientAddress));
            }
            TpduParam tpduParam = new TpduParam(i, bArr, str, recipientAddress, 201, z);
            UsatInterface usatInterface = this.mCallContext.getUsatInterface();
            this.mUsatBasedSms = new UsatBasedSms();
            if (usatInterface != null && usatInterface.isServiceAvailable(30)) {
                logi("usat service available");
                IDcNetWatcher dcNetWatcher = this.mCallContext.getDcNetWatcher();
                byte[] bArrHexStringToBytes = ImsUtils.hexStringToBytes(str);
                String strCalledPartyBCDToString = PhoneNumberUtils.calledPartyBCDToString(bArrHexStringToBytes, 1, bArrHexStringToBytes[0], 2);
                if (z2) {
                    log("RpAddress = " + ImsLog.hiddenString(strCalledPartyBCDToString));
                }
                int networkType = dcNetWatcher != null ? dcNetWatcher.getNetworkType() : 0;
                UsatBasedSms usatBasedSms = this.mUsatBasedSms;
                usatBasedSms.mMoSmsCCmd = usatInterface.createMoSmsControlCommand(strCalledPartyBCDToString, recipientAddress, networkType, usatBasedSms);
                this.mUsatCmdMessageMap.put(this.mUsatBasedSms.mMoSmsCCmd, tpduParam);
                usatInterface.sendCommand(this.mUsatBasedSms.mMoSmsCCmd);
                return 0;
            }
            return enqueueAndSendMessageToRL(tpduParam);
        } catch (RuntimeException e) {
            loge("sendMoTpdu Failed: " + e.getMessage());
            return 6;
        }
    }

    public int sendMemoryAvailabilityNotification(int i, String str) {
        if (DBG) {
            log("sendMemoryAvailabilityNotification : token = " + i + " smsc = " + str);
        }
        try {
            return enqueueAndSendMessageToRL(new TpduParam(i, null, str, str, 204, this.mIsSmmaRetry));
        } catch (RuntimeException e) {
            loge("sendMemoryAvailabilityNotification :: Failed: " + e.getMessage());
            return 6;
        }
    }

    public int sendReportTPdu(int i, int i2, int i3, byte[] bArr) {
        logi("sendReportTPdu: Token = " + i + " messageRef = " + i2 + " result = " + i3);
        int i4 = i3 == 1 ? 202 : 203;
        if (bArr == null) {
            try {
                SmsRelayLayer smsRelayLayer = this.mSmsRL;
                SmsTPdu incomingTpdu = smsRelayLayer != null ? smsRelayLayer.getIncomingTpdu(i) : null;
                if (incomingTpdu == null) {
                    loge("sendReportTPdu: No incoming TPDU found for token " + i);
                }
                bArr = generateDeliverReportPdu(i3, incomingTpdu);
            } catch (RuntimeException e) {
                loge("sendReportTPdu Failed: " + e.getMessage());
                return 6;
            }
        }
        byte[] bArr2 = bArr;
        if (DBG) {
            log("SMS-DELIVER-REPORT = " + ImsLog.hiddenString(ImsUtils.bytesToHexString(bArr2)));
        }
        return this.mSmsRL.sendRPMessage(i, i4, null, null, bArr2, i3);
    }

    public byte[] generateDeliverReportPdu(int i, SmsTPdu smsTPdu) {
        int i2;
        try {
            log("generateDeliverReportPdu: Result" + i);
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(234);
            byteArrayOutputStream.write(0);
            if (i != 1) {
                i2 = 255;
                if (i != 2) {
                    if (i == 3) {
                        i2 = 211;
                    } else if (i == 4) {
                        i2 = 176;
                    }
                }
            } else {
                i2 = 0;
            }
            if (i2 != 0) {
                byteArrayOutputStream.write((byte) i2);
            }
            if (smsTPdu != null && smsTPdu.isUsimDataDownload()) {
                byteArrayOutputStream.write(7);
                byteArrayOutputStream.write((byte) smsTPdu.getProtocolIdentifier());
                byteArrayOutputStream.write((byte) smsTPdu.getDataCodingScheme());
                byteArrayOutputStream.write(0);
            } else {
                byteArrayOutputStream.write(0);
            }
            return byteArrayOutputStream.toByteArray();
        } catch (RuntimeException e) {
            loge("generateDeliverReportPdu failed: " + e.toString());
            return null;
        }
    }

    class UsatBasedSms implements Usat$Listener {
        public Usat$MoSmsControlCommand mMoSmsCCmd = null;

        UsatBasedSms() {
        }

        @Override // com.android.imsstack.core.agents.Usat$Listener
        public void onCommandResponse(Usat$CommandResponse usat$CommandResponse) {
            Usat$MoSmsControlCommandResponse usat$MoSmsControlCommandResponse = (Usat$MoSmsControlCommandResponse) usat$CommandResponse;
            Usat$MoSmsControlCommand usat$MoSmsControlCommand = (Usat$MoSmsControlCommand) usat$MoSmsControlCommandResponse.getCommand();
            synchronized (SmsTransferLayer.this.mLock) {
                try {
                    if (!usat$MoSmsControlCommand.equals(this.mMoSmsCCmd)) {
                        SmsTransferLayer.loge("onCommandResponse :: Command mismatched - " + usat$MoSmsControlCommand);
                        return;
                    }
                    if (SmsTransferLayer.DBG) {
                        SmsTransferLayer.log("onCommandResponse :: cmd =" + usat$MoSmsControlCommand + ", result=" + usat$MoSmsControlCommandResponse.getResult() + ", tpDestAddr=" + ImsLog.hiddenString(usat$MoSmsControlCommandResponse.getTpDestinationAddress()) + ", rpDestAddr=" + ImsLog.hiddenString(usat$MoSmsControlCommandResponse.getRpDestinationAddress()));
                    }
                    TpduParam tpduParam = (TpduParam) SmsTransferLayer.this.mUsatCmdMessageMap.get(usat$MoSmsControlCommand);
                    if (usat$MoSmsControlCommandResponse.getResult() == 1) {
                        SmsTransferLayer.logi("onCommandResponse :: SMS not allowed");
                        SmsTransferLayer.this.mListener.notifySmsResult(tpduParam.mToken, tpduParam.mTpdu[1] & 255, 2, 20, -1);
                        return;
                    }
                    usat$MoSmsControlCommand.getRpDestinationAddress();
                    String tpDestinationAddress = usat$MoSmsControlCommand.getTpDestinationAddress();
                    byte[] byteArray = tpduParam.mTpdu;
                    String strBytesToHexString = tpduParam.mSmsc;
                    if (usat$MoSmsControlCommandResponse.getResult() == 2) {
                        String rpDestinationAddress = usat$MoSmsControlCommandResponse.getRpDestinationAddress();
                        String tpDestinationAddress2 = usat$MoSmsControlCommandResponse.getTpDestinationAddress();
                        if (!TextUtils.isEmpty(rpDestinationAddress)) {
                            strBytesToHexString = ImsUtils.bytesToHexString(PhoneNumberUtils.networkPortionToCalledPartyBCDWithLength(rpDestinationAddress));
                        }
                        if (TextUtils.isEmpty(tpDestinationAddress2)) {
                            tpDestinationAddress = usat$MoSmsControlCommand.getTpDestinationAddress();
                        } else {
                            byte[] bArrNetworkPortionToCalledPartyBCD = PhoneNumberUtils.networkPortionToCalledPartyBCD(tpDestinationAddress2);
                            int iCalculateTpDestAddrLengthByte = SmsTransferLayer.this.calculateTpDestAddrLengthByte(bArrNetworkPortionToCalledPartyBCD);
                            int iCalculateIndexAfterTpDestAddr = SmsTransferLayer.this.calculateIndexAfterTpDestAddr(tpduParam.mTpdu);
                            int length = tpduParam.mTpdu.length - iCalculateIndexAfterTpDestAddr;
                            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(bArrNetworkPortionToCalledPartyBCD.length + 3 + length);
                            byteArrayOutputStream.write(tpduParam.mTpdu, 0, 2);
                            byteArrayOutputStream.write(iCalculateTpDestAddrLengthByte);
                            byteArrayOutputStream.write(bArrNetworkPortionToCalledPartyBCD, 0, bArrNetworkPortionToCalledPartyBCD.length);
                            byteArrayOutputStream.write(tpduParam.mTpdu, iCalculateIndexAfterTpDestAddr, length);
                            byteArray = byteArrayOutputStream.toByteArray();
                            tpDestinationAddress = tpDestinationAddress2;
                        }
                    }
                    tpduParam.mTpdu = byteArray;
                    tpduParam.mDestinationAddress = tpDestinationAddress;
                    tpduParam.mSmsc = strBytesToHexString;
                    SmsTransferLayer.this.enqueueAndSendMessageToRL(tpduParam);
                    synchronized (SmsTransferLayer.this.mLock) {
                        this.mMoSmsCCmd = null;
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }

        public void dispose() {
            synchronized (SmsTransferLayer.this.mLock) {
                try {
                    if (this.mMoSmsCCmd != null) {
                        UsatInterface usatInterface = SmsTransferLayer.this.mCallContext.getUsatInterface();
                        if (usatInterface != null) {
                            usatInterface.cancelCommand(this.mMoSmsCCmd);
                        }
                        this.mMoSmsCCmd = null;
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
    }

    public int calculateTpDestAddrLengthByte(byte[] bArr) {
        int length = (bArr.length - 1) * 2;
        return (bArr[bArr.length + (-1)] & 240) == 240 ? length - 1 : length;
    }

    public int calculateIndexAfterTpDestAddr(byte[] bArr) {
        return ((bArr[2] + 1) / 2) + 4;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int enqueueAndSendMessageToRL(TpduParam tpduParam) {
        synchronized (this.mLock) {
            try {
                if (this.mTokenMessageMap.size() > 255) {
                    log("enqueueAndSendMessageToRL: Too many messages in queue");
                    return 9;
                }
                if (this.mSendSmsQueue.isEmpty()) {
                    if (DBG) {
                        log("enqueueAndSendMessageToRL: queue is empty  adding token " + tpduParam.mToken + " encoded Smsc = " + ImsLog.hiddenString(tpduParam.mSmsc) + " tpDestinationAddress = " + ImsLog.hiddenString(tpduParam.mDestinationAddress));
                    }
                    this.mSendSmsQueue.add(Integer.valueOf(tpduParam.mToken));
                    this.mTokenMessageMap.put(Integer.valueOf(tpduParam.mToken), tpduParam);
                    return this.mSmsRL.sendRPMessage(tpduParam.mToken, tpduParam.mRpMessageType, tpduParam.mSmsc, tpduParam.mDestinationAddress, tpduParam.mTpdu, 0, tpduParam.mIsRetry);
                }
                if (this.mTokenMessageMap.containsKey(Integer.valueOf(tpduParam.mToken))) {
                    loge("enqueueAndSendMessageToRL duplicate token - discarding the request");
                    return 11;
                }
                logi("enqueueAndSendMessageToRL: queue is not empty, adding token " + tpduParam.mToken);
                this.mTokenMessageMap.put(Integer.valueOf(tpduParam.mToken), tpduParam);
                this.mSendSmsQueue.add(Integer.valueOf(tpduParam.mToken));
                return 0;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    class MessageHandler extends Handler {
        MessageHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) throws Throwable {
            SmsTransferLayer.logi("MessageHandler - what=" + message.what);
            if (SmsTransferLayer.this.mListener == null) {
                SmsTransferLayer.loge("handleMessage :: mListener is null");
                return;
            }
            if (message.what == 1) {
                TpduParam tpduParam = (TpduParam) message.obj;
                if (SmsTransferLayer.DBG) {
                    SmsTransferLayer.log("handleMessage :: sending Message in queue to RL: " + tpduParam.mToken + " encoded Smsc = " + ImsLog.hiddenString(tpduParam.mSmsc) + " tpDestinationAddress = " + ImsLog.hiddenString(tpduParam.mDestinationAddress));
                }
                SmsTransferLayer.this.mSmsRL.sendRPMessage(tpduParam.mToken, tpduParam.mRpMessageType, tpduParam.mSmsc, tpduParam.mDestinationAddress, tpduParam.mTpdu, 0, tpduParam.mIsRetry);
                return;
            }
            SmsTransferLayer.loge("handleMessage :: Invalid message to handler");
        }
    }

    protected byte[] generateCdmaPdu(byte[] bArr) {
        logi("generateCdmaPdu:");
        if (bArr == null) {
            loge("pdu is null");
            return new byte[0];
        }
        CdmaSmsMessageHelper cdmaSmsMessageHelper = new CdmaSmsMessageHelper();
        cdmaSmsMessageHelper.parseCdmaPdu(bArr);
        return cdmaSmsMessageHelper.formatPdu();
    }

    class SmsRLListenerProxy implements SmsRelayLayer.Listener {
        SmsRLListenerProxy() {
        }

        @Override // com.android.imsstack.imsservice.mmtel.sms.SmsRelayLayer.Listener
        public int notifyRLDataIndication(int i, int i2, int i3, byte[] bArr) {
            int iNotifySmsReceived;
            int iNotifySmsReceived2;
            SmsTransferLayer.logi("notifyRLDataIndication");
            if (SmsTransferLayer.DBG) {
                SmsTransferLayer.log("token = " + i + " smsFormat = " + i2 + " rpMessageType = " + i3);
            }
            try {
                Listener listener = SmsTransferLayer.this.mListener;
                if (listener == null) {
                    SmsTransferLayer.loge("Listener is null");
                    return 3;
                }
                int i4 = 103;
                if (i2 == 2) {
                    byte[] bArrGenerateCdmaPdu = SmsTransferLayer.this.generateCdmaPdu(bArr);
                    if (bArrGenerateCdmaPdu != null && bArrGenerateCdmaPdu.length != 0) {
                        synchronized (SmsTransferLayer.this.mLock) {
                            SmsTransferLayer.logi("calling notifySmsReceived");
                            iNotifySmsReceived2 = listener.notifySmsReceived(i, i2, 103, bArrGenerateCdmaPdu);
                        }
                        return iNotifySmsReceived2;
                    }
                    SmsTransferLayer.loge("generateCdmaPdu returned error");
                    return 12;
                }
                if ((3 & bArr[bArr[0] + 1]) == 2) {
                    SmsTransferLayer.logi("Received SMS_STATUS_REPORT");
                    i4 = 105;
                }
                synchronized (SmsTransferLayer.this.mLock) {
                    iNotifySmsReceived = listener.notifySmsReceived(i, i2, i4, bArr);
                }
                return iNotifySmsReceived;
                SmsTransferLayer.loge("notifyRLDataIndication Failed: " + e.getMessage());
                return 6;
            } catch (RuntimeException e) {
                SmsTransferLayer.loge("notifyRLDataIndication Failed: " + e.getMessage());
                return 6;
            }
        }

        @Override // com.android.imsstack.imsservice.mmtel.sms.SmsRelayLayer.Listener
        public void notifyRLReportIndication(int i, int i2, int i3, int i4, int i5) {
            int i6;
            try {
                SmsTransferLayer.logi("notifyRLReportIndication :: token = " + i + " messageRef = " + i2 + " result = " + i3 + " reason = " + i4 + " cause = " + i5);
                Listener listener = SmsTransferLayer.this.mListener;
                if (listener == null) {
                    SmsTransferLayer.loge("listener is null");
                    return;
                }
                synchronized (SmsTransferLayer.this.mLock) {
                    try {
                        if (SmsTransferLayer.this.mTokenMessageMap.containsKey(Integer.valueOf(i))) {
                            SmsTransferLayer.this.mSendSmsQueue.remove(Integer.valueOf(i));
                            if (((TpduParam) SmsTransferLayer.this.mTokenMessageMap.get(Integer.valueOf(i))).mRpMessageType == 204) {
                                listener.notifyMemoryAvailableResult(i, i3, i5);
                                if (i3 == 3 && !SmsTransferLayer.this.mIsSmmaRetry) {
                                    SmsTransferLayer.this.mIsSmmaRetry = true;
                                } else {
                                    SmsTransferLayer.this.mIsSmmaRetry = false;
                                }
                                i6 = i;
                            } else {
                                i6 = i;
                                listener.notifySmsResult(i6, i2, i3, i4, i5);
                            }
                            SmsTransferLayer.this.mTokenMessageMap.remove(Integer.valueOf(i6));
                        } else {
                            listener.notifySmsResult(i, i2, i3, i4, i5);
                        }
                        if (!SmsTransferLayer.this.mSendSmsQueue.isEmpty()) {
                            Integer num = (Integer) SmsTransferLayer.this.mSendSmsQueue.peek();
                            num.intValue();
                            if (!SmsTransferLayer.this.mTokenMessageMap.containsKey(num)) {
                                SmsTransferLayer.loge("Next token not in Map");
                                return;
                            }
                            TpduParam tpduParam = (TpduParam) SmsTransferLayer.this.mTokenMessageMap.get(num);
                            Message messageObtain = Message.obtain();
                            messageObtain.what = 1;
                            messageObtain.obj = tpduParam;
                            SmsTransferLayer.this.mSmsHandler.sendMessage(messageObtain);
                        }
                    } catch (Throwable th) {
                        throw th;
                    }
                }
            } catch (RuntimeException e) {
                SmsTransferLayer.loge("notifyRLReportIndication Failed: " + e.getMessage());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void log(String str) {
        ImsLog.d("[GII-SmsTL] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void loge(String str) {
        ImsLog.e("[GII-SmsTL] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logi(String str) {
        ImsLog.i("[GII-SmsTL] " + str);
    }
}
