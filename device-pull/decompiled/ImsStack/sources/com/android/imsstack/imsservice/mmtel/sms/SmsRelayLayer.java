package com.android.imsstack.imsservice.mmtel.sms;

import android.net.Uri;
import android.telephony.PhoneNumberUtils;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.enabler.mts.MtsController;
import com.android.imsstack.imsservice.mmtel.ImsCallContext;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.ImsUtils;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/* JADX INFO: loaded from: classes.dex */
public class SmsRelayLayer {
    private static final boolean DBG = ImsLog.isDebuggable();
    private final ImsCallContext mCallContext;
    Map mDeliverCause;
    private Listener mListener;
    private final Object mLock;
    public Map mMTTokenMRMap;
    public Map mMoMRTokenMap;
    private MtsController mMtsController;
    private final MtsControllerListenerProxy mMtsControllerListener;
    private AtomicInteger mRPMR;
    SmsRLStateMachine mSmsRLStateMachine = null;
    private AtomicInteger mToken;
    public Map mTokenStateTrackerMap;

    public interface Listener {
        int notifyRLDataIndication(int i, int i2, int i3, byte[] bArr);

        void notifyRLReportIndication(int i, int i2, int i3, int i4, int i5);
    }

    public SmsRelayLayer(ImsCallContext imsCallContext) {
        this.mMtsController = null;
        MtsControllerListenerProxy mtsControllerListenerProxy = new MtsControllerListenerProxy();
        this.mMtsControllerListener = mtsControllerListenerProxy;
        this.mLock = new Object();
        this.mRPMR = new AtomicInteger();
        this.mToken = new AtomicInteger();
        this.mMoMRTokenMap = new ConcurrentHashMap();
        this.mMTTokenMRMap = new ConcurrentHashMap();
        this.mTokenStateTrackerMap = new ConcurrentHashMap();
        this.mDeliverCause = new ConcurrentHashMap();
        this.mListener = null;
        this.mCallContext = imsCallContext;
        MtsController mtsController = new MtsController(imsCallContext);
        this.mMtsController = mtsController;
        mtsController.setListener(mtsControllerListenerProxy);
        this.mMtsController.startNativeConnection();
        this.mDeliverCause.put(1, 0);
        this.mDeliverCause.put(2, 111);
        this.mDeliverCause.put(3, 22);
        this.mDeliverCause.put(4, 97);
        this.mDeliverCause.put(5, 81);
    }

    public SmsRelayLayer(ImsCallContext imsCallContext, MtsController mtsController) {
        this.mMtsController = null;
        MtsControllerListenerProxy mtsControllerListenerProxy = new MtsControllerListenerProxy();
        this.mMtsControllerListener = mtsControllerListenerProxy;
        this.mLock = new Object();
        this.mRPMR = new AtomicInteger();
        this.mToken = new AtomicInteger();
        this.mMoMRTokenMap = new ConcurrentHashMap();
        this.mMTTokenMRMap = new ConcurrentHashMap();
        this.mTokenStateTrackerMap = new ConcurrentHashMap();
        this.mDeliverCause = new ConcurrentHashMap();
        this.mListener = null;
        this.mCallContext = imsCallContext;
        this.mMtsController = mtsController;
        if (mtsController != null) {
            mtsController.setListener(mtsControllerListenerProxy);
        }
        this.mMtsController.startNativeConnection();
    }

    public void setListener(Listener listener) {
        this.mListener = listener;
    }

    public SmsTPdu getIncomingTpdu(int i) {
        SmsRLStateMachine smsRLStateMachine;
        if (!this.mTokenStateTrackerMap.containsKey(Integer.valueOf(i)) || (smsRLStateMachine = (SmsRLStateMachine) this.mTokenStateTrackerMap.get(Integer.valueOf(i))) == null || smsRLStateMachine.getRpduData() == null) {
            return null;
        }
        return smsRLStateMachine.getRpduData().getTpdu();
    }

    public int sendRPMessage(int i, int i2, String str, String str2, byte[] bArr, int i3) {
        return sendRPMessage(i, i2, str, str2, bArr, i3, false);
    }

    /* JADX WARN: Code duplicated, block: B:55:0x0147  */
    /* JADX WARN: Code duplicated, block: B:57:0x014f A[Catch: all -> 0x0140, TryCatch #0 {all -> 0x0140, blocks: (B:50:0x0128, B:74:0x023b, B:79:0x0245, B:57:0x014f, B:59:0x015b, B:61:0x019d, B:62:0x01a2, B:66:0x01a8, B:68:0x01b4, B:69:0x01f4, B:70:0x01f9, B:73:0x01fd, B:76:0x023d, B:77:0x0243), top: B:87:0x00ff }] */
    /* JADX WARN: Code duplicated, block: B:59:0x015b A[Catch: all -> 0x0140, TryCatch #0 {all -> 0x0140, blocks: (B:50:0x0128, B:74:0x023b, B:79:0x0245, B:57:0x014f, B:59:0x015b, B:61:0x019d, B:62:0x01a2, B:66:0x01a8, B:68:0x01b4, B:69:0x01f4, B:70:0x01f9, B:73:0x01fd, B:76:0x023d, B:77:0x0243), top: B:87:0x00ff }] */
    /* JADX WARN: Code duplicated, block: B:61:0x019d A[Catch: all -> 0x0140, TryCatch #0 {all -> 0x0140, blocks: (B:50:0x0128, B:74:0x023b, B:79:0x0245, B:57:0x014f, B:59:0x015b, B:61:0x019d, B:62:0x01a2, B:66:0x01a8, B:68:0x01b4, B:69:0x01f4, B:70:0x01f9, B:73:0x01fd, B:76:0x023d, B:77:0x0243), top: B:87:0x00ff }] */
    /* JADX WARN: Code duplicated, block: B:64:0x01a4  */
    /* JADX WARN: Code duplicated, block: B:66:0x01a8 A[Catch: all -> 0x0140, TryCatch #0 {all -> 0x0140, blocks: (B:50:0x0128, B:74:0x023b, B:79:0x0245, B:57:0x014f, B:59:0x015b, B:61:0x019d, B:62:0x01a2, B:66:0x01a8, B:68:0x01b4, B:69:0x01f4, B:70:0x01f9, B:73:0x01fd, B:76:0x023d, B:77:0x0243), top: B:87:0x00ff }] */
    /* JADX WARN: Code duplicated, block: B:68:0x01b4 A[Catch: all -> 0x0140, TryCatch #0 {all -> 0x0140, blocks: (B:50:0x0128, B:74:0x023b, B:79:0x0245, B:57:0x014f, B:59:0x015b, B:61:0x019d, B:62:0x01a2, B:66:0x01a8, B:68:0x01b4, B:69:0x01f4, B:70:0x01f9, B:73:0x01fd, B:76:0x023d, B:77:0x0243), top: B:87:0x00ff }] */
    /* JADX WARN: Code duplicated, block: B:69:0x01f4 A[Catch: all -> 0x0140, TryCatch #0 {all -> 0x0140, blocks: (B:50:0x0128, B:74:0x023b, B:79:0x0245, B:57:0x014f, B:59:0x015b, B:61:0x019d, B:62:0x01a2, B:66:0x01a8, B:68:0x01b4, B:69:0x01f4, B:70:0x01f9, B:73:0x01fd, B:76:0x023d, B:77:0x0243), top: B:87:0x00ff }] */
    /* JADX WARN: Code duplicated, block: B:72:0x01fb A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:73:0x01fd A[Catch: all -> 0x0140, TryCatch #0 {all -> 0x0140, blocks: (B:50:0x0128, B:74:0x023b, B:79:0x0245, B:57:0x014f, B:59:0x015b, B:61:0x019d, B:62:0x01a2, B:66:0x01a8, B:68:0x01b4, B:69:0x01f4, B:70:0x01f9, B:73:0x01fd, B:76:0x023d, B:77:0x0243), top: B:87:0x00ff }] */
    /* JADX WARN: Code duplicated, block: B:76:0x023d A[Catch: all -> 0x0140, TryCatch #0 {all -> 0x0140, blocks: (B:50:0x0128, B:74:0x023b, B:79:0x0245, B:57:0x014f, B:59:0x015b, B:61:0x019d, B:62:0x01a2, B:66:0x01a8, B:68:0x01b4, B:69:0x01f4, B:70:0x01f9, B:73:0x01fd, B:76:0x023d, B:77:0x0243), top: B:87:0x00ff }] */
    /* JADX WARN: Code duplicated, block: B:87:0x00ff A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:88:0x0101 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r8v2 */
    /* JADX WARN: Type inference failed for: r8v3 */
    /* JADX WARN: Type inference failed for: r8v4 */
    public int sendRPMessage(int i, int i2, String str, String str2, byte[] bArr, int i3, boolean z) throws Throwable {
        int i4;
        int i5;
        String str3;
        String str4;
        String str5;
        Object obj;
        Object obj2;
        int iOnRPDataFromTL;
        int i6;
        int iOnRPErrorFromTL;
        try {
            logi("sendRPMessage");
            boolean z2 = DBG;
            if (z2) {
                StringBuilder sb = new StringBuilder("token = ");
                i4 = i;
                sb.append(i4);
                sb.append(" RP Message Type = ");
                sb.append(i2);
                sb.append(" Smsc = ");
                sb.append(str);
                sb.append(" destinationAddress = ");
                sb.append(ImsLog.hiddenString(str2));
                sb.append(" statusResult = ");
                i5 = i3;
                sb.append(i5);
                log(sb.toString());
            } else {
                i4 = i;
                i5 = i3;
            }
            int iIntValue = this.mDeliverCause.containsKey(Integer.valueOf(i5)) ? ((Integer) this.mDeliverCause.get(Integer.valueOf(i5))).intValue() : 111;
            ?? r8 = 201;
            if (i2 == 201 || i2 == 204) {
                String pSIValue = getPSIValue();
                if (z2) {
                    log("PSI = " + ImsLog.hiddenString(pSIValue));
                }
                if (str != null && str.length() != 0) {
                    if (pSIValue == null || pSIValue.length() == 0) {
                        logi("PSI is null");
                        pSIValue = i2 == 204 ? str : decodeSmsc(str);
                        if (z2) {
                            log("targetAddress set to Smsc:" + ImsLog.hiddenString(pSIValue));
                        }
                    }
                    if (pSIValue == null || pSIValue.length() == 0) {
                        if (z2) {
                            log("sending SMSCaddress as Target Address: " + ImsLog.hiddenString(str2));
                        }
                        str3 = str2;
                    } else {
                        str3 = pSIValue;
                    }
                    if (str2 == null || str2.length() == 0) {
                        str4 = str3;
                        str5 = str4;
                    }
                    obj = this.mLock;
                    synchronized (obj) {
                        try {
                            if (i2 == 201) {
                                try {
                                    int rPMessageReference = getRPMessageReference();
                                    this.mMoMRTokenMap.put(Integer.valueOf(rPMessageReference), Integer.valueOf(i4));
                                    SmsRPdu smsRPdu = new SmsRPdu(rPMessageReference, i2, str, iIntValue, bArr, z);
                                    obj2 = obj;
                                    this.mSmsRLStateMachine = new SmsRLStateMachine(i4, 201, this.mMtsController, this.mCallContext, this.mListener, str4, str5);
                                    this.mTokenStateTrackerMap.put(Integer.valueOf(i), this.mSmsRLStateMachine);
                                    iOnRPDataFromTL = this.mSmsRLStateMachine.onRPDataFromTL(smsRPdu);
                                } catch (Throwable th) {
                                    th = th;
                                    r8 = obj;
                                    throw th;
                                }
                            } else {
                                i6 = iIntValue;
                                obj2 = obj;
                                if (i2 == 202) {
                                    if (this.mMTTokenMRMap.containsKey(Integer.valueOf(i))) {
                                        int iIntValue2 = ((Integer) this.mMTTokenMRMap.get(Integer.valueOf(i))).intValue();
                                        this.mMTTokenMRMap.remove(Integer.valueOf(i));
                                        this.mSmsRLStateMachine = (SmsRLStateMachine) this.mTokenStateTrackerMap.get(Integer.valueOf(i));
                                        iOnRPErrorFromTL = this.mSmsRLStateMachine.onRPAckFromTL(new SmsRPdu(iIntValue2, i2, str, i6, bArr));
                                        this.mTokenStateTrackerMap.remove(Integer.valueOf(i));
                                    } else {
                                        loge("No Corresponding Rp-Data for the RP-Ack");
                                        return 10;
                                    }
                                } else if (i2 == 203) {
                                    if (this.mMTTokenMRMap.containsKey(Integer.valueOf(i))) {
                                        int iIntValue3 = ((Integer) this.mMTTokenMRMap.get(Integer.valueOf(i))).intValue();
                                        this.mMTTokenMRMap.remove(Integer.valueOf(i));
                                        this.mSmsRLStateMachine = (SmsRLStateMachine) this.mTokenStateTrackerMap.get(Integer.valueOf(i));
                                        iOnRPErrorFromTL = this.mSmsRLStateMachine.onRPErrorFromTL(new SmsRPdu(iIntValue3, i2, str, i6, bArr));
                                        this.mTokenStateTrackerMap.remove(Integer.valueOf(i));
                                    } else {
                                        loge("No Corresponding Rp-Data for the RP-Error");
                                        return 10;
                                    }
                                } else if (i2 == 204) {
                                    int rPMessageReference2 = getRPMessageReference();
                                    this.mMoMRTokenMap.put(Integer.valueOf(rPMessageReference2), Integer.valueOf(i));
                                    SmsRPdu smsRPdu2 = new SmsRPdu(rPMessageReference2, i2, str, i6, bArr, z);
                                    this.mSmsRLStateMachine = new SmsRLStateMachine(i, 204, this.mMtsController, this.mCallContext, this.mListener, str4, str5);
                                    this.mTokenStateTrackerMap.put(Integer.valueOf(i), this.mSmsRLStateMachine);
                                    iOnRPDataFromTL = this.mSmsRLStateMachine.onRPDataFromTL(smsRPdu2);
                                } else {
                                    loge("Invalid message type");
                                    return 7;
                                }
                                iOnRPDataFromTL = iOnRPErrorFromTL;
                            }
                            return iOnRPDataFromTL;
                        } catch (Throwable th2) {
                            th = th2;
                        }
                    }
                }
                loge("Smsc is null");
                return 8;
            }
            str3 = null;
            str5 = str2;
            str4 = str3;
            obj = this.mLock;
            synchronized (obj) {
                if (i2 == 201) {
                    int rPMessageReference3 = getRPMessageReference();
                    this.mMoMRTokenMap.put(Integer.valueOf(rPMessageReference3), Integer.valueOf(i4));
                    SmsRPdu smsRPdu3 = new SmsRPdu(rPMessageReference3, i2, str, iIntValue, bArr, z);
                    obj2 = obj;
                    this.mSmsRLStateMachine = new SmsRLStateMachine(i4, 201, this.mMtsController, this.mCallContext, this.mListener, str4, str5);
                    this.mTokenStateTrackerMap.put(Integer.valueOf(i), this.mSmsRLStateMachine);
                    iOnRPDataFromTL = this.mSmsRLStateMachine.onRPDataFromTL(smsRPdu3);
                } else {
                    i6 = iIntValue;
                    obj2 = obj;
                    if (i2 == 202) {
                        if (this.mMTTokenMRMap.containsKey(Integer.valueOf(i))) {
                            int iIntValue4 = ((Integer) this.mMTTokenMRMap.get(Integer.valueOf(i))).intValue();
                            this.mMTTokenMRMap.remove(Integer.valueOf(i));
                            this.mSmsRLStateMachine = (SmsRLStateMachine) this.mTokenStateTrackerMap.get(Integer.valueOf(i));
                            iOnRPErrorFromTL = this.mSmsRLStateMachine.onRPAckFromTL(new SmsRPdu(iIntValue4, i2, str, i6, bArr));
                            this.mTokenStateTrackerMap.remove(Integer.valueOf(i));
                        } else {
                            loge("No Corresponding Rp-Data for the RP-Ack");
                            return 10;
                        }
                    } else if (i2 == 203) {
                        if (this.mMTTokenMRMap.containsKey(Integer.valueOf(i))) {
                            int iIntValue5 = ((Integer) this.mMTTokenMRMap.get(Integer.valueOf(i))).intValue();
                            this.mMTTokenMRMap.remove(Integer.valueOf(i));
                            this.mSmsRLStateMachine = (SmsRLStateMachine) this.mTokenStateTrackerMap.get(Integer.valueOf(i));
                            iOnRPErrorFromTL = this.mSmsRLStateMachine.onRPErrorFromTL(new SmsRPdu(iIntValue5, i2, str, i6, bArr));
                            this.mTokenStateTrackerMap.remove(Integer.valueOf(i));
                        } else {
                            loge("No Corresponding Rp-Data for the RP-Error");
                            return 10;
                        }
                    } else if (i2 == 204) {
                        int rPMessageReference4 = getRPMessageReference();
                        this.mMoMRTokenMap.put(Integer.valueOf(rPMessageReference4), Integer.valueOf(i));
                        SmsRPdu smsRPdu4 = new SmsRPdu(rPMessageReference4, i2, str, i6, bArr, z);
                        this.mSmsRLStateMachine = new SmsRLStateMachine(i, 204, this.mMtsController, this.mCallContext, this.mListener, str4, str5);
                        this.mTokenStateTrackerMap.put(Integer.valueOf(i), this.mSmsRLStateMachine);
                        iOnRPDataFromTL = this.mSmsRLStateMachine.onRPDataFromTL(smsRPdu4);
                    } else {
                        loge("Invalid message type");
                        return 7;
                    }
                    iOnRPDataFromTL = iOnRPErrorFromTL;
                }
                return iOnRPDataFromTL;
            }
        } catch (RuntimeException e) {
            loge("SendRPMessage Failed: " + e.getMessage());
            return 4;
        }
    }

    private String decodeSmsc(String str) {
        byte[] bArrHexStringToBytes = ImsUtils.hexStringToBytes(str);
        return PhoneNumberUtils.calledPartyBCDToString(bArrHexStringToBytes, 1, bArrHexStringToBytes[0], 2);
    }

    protected String getPSIValue() {
        String string;
        try {
            synchronized (this.mLock) {
                Uri smscIdentity = AppContext.getSmsManagerProxy(this.mCallContext.getSubId()).getSmscIdentity();
                logi("getPSIValue: " + smscIdentity.toString() + " subId: " + this.mCallContext.getSubId());
                string = smscIdentity.toString();
            }
            return string;
        } catch (RuntimeException e) {
            loge("getPSIValue: " + e.getMessage());
            return null;
        }
    }

    private int getRPMessageReference() {
        return this.mRPMR.incrementAndGet() % 256;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendRPError(int i, SmsRPdu smsRPdu, String str) {
        try {
            byte[] rpduByteArray = new SmsRPdu(smsRPdu.getMessageRef(), 203, smsRPdu.getOrigAddr(), ((Integer) this.mDeliverCause.get(Integer.valueOf(i))).intValue(), null).getRpduByteArray();
            if (DBG) {
                log("Sending Encoded RP-Error: " + ImsLog.hiddenString(ImsUtils.bytesToHexString(rpduByteArray)));
            }
            if (this.mMtsController.sendMessage(1, rpduByteArray, str, smsRPdu.getOrigAddr(), smsRPdu.getMessageRef())) {
                return;
            }
            loge("Failed to send RP-ERROR");
        } catch (RuntimeException e) {
            loge("sendRPError Failed: " + e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void log(String str) {
        ImsLog.d("[GII-SmsRL] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void loge(String str) {
        ImsLog.e("[GII-SmsRL] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logi(String str) {
        ImsLog.i("[GII-SmsRL] " + str);
    }

    class MtsControllerListenerProxy extends MtsController.Listener {
        MtsControllerListenerProxy() {
        }

        @Override // com.android.imsstack.enabler.mts.MtsController.Listener
        public void notifyStatusForOutgoingMessage(int i, int i2, int i3) {
            try {
                SmsRelayLayer.log("notifyStatusForOutgoingMessage :: statusResult = " + i + " format = " + i2 + " messageReference = " + i3);
                Listener listener = SmsRelayLayer.this.mListener;
                if (i == 1) {
                    SmsRelayLayer.logi("SIP 2xx response");
                    return;
                }
                if (listener == null) {
                    SmsRelayLayer.loge("listener is null");
                    return;
                }
                synchronized (SmsRelayLayer.this.mLock) {
                    try {
                        if (SmsRelayLayer.this.mMoMRTokenMap.containsKey(Integer.valueOf(i3))) {
                            Integer num = (Integer) SmsRelayLayer.this.mMoMRTokenMap.get(Integer.valueOf(i3));
                            num.intValue();
                            SmsRelayLayer.this.mMoMRTokenMap.remove(Integer.valueOf(i3));
                            SmsRelayLayer smsRelayLayer = SmsRelayLayer.this;
                            smsRelayLayer.mSmsRLStateMachine = (SmsRLStateMachine) smsRelayLayer.mTokenStateTrackerMap.get(num);
                            int i4 = 2;
                            if (i != 2) {
                                int i5 = 3;
                                if (i == 3) {
                                    i4 = i5;
                                } else {
                                    i5 = 4;
                                    if (i == 4) {
                                        i4 = i5;
                                    }
                                }
                            }
                            SmsRelayLayer.this.mTokenStateTrackerMap.remove(num);
                            if (SmsRelayLayer.this.mSmsRLStateMachine.onSipResponseForRPMessage(false, i4) != 0) {
                                SmsRelayLayer.loge("onSipResponseForRPMessage Failed");
                            }
                            return;
                        }
                        SmsRelayLayer.loge("MessageReference does not exist");
                    } catch (Throwable th) {
                        throw th;
                    }
                }
            } catch (RuntimeException e) {
                SmsRelayLayer.loge("notifyStatusForOutgoingMessage Failed: " + e.getMessage());
            }
        }

        @Override // com.android.imsstack.enabler.mts.MtsController.Listener
        public void notifyIncomingMessage(int i, byte[] bArr) {
            int iNotifyRLDataIndication;
            try {
                SmsRelayLayer.logi("notifyIncomingMessage SmsFormat = " + i);
                Listener listener = SmsRelayLayer.this.mListener;
                if (i == 2) {
                    int iIncrementAndGet = SmsRelayLayer.this.mToken.incrementAndGet() | 1073741824;
                    if (listener == null) {
                        SmsRelayLayer.loge("Listener is null");
                        return;
                    }
                    synchronized (SmsRelayLayer.this.mLock) {
                        iNotifyRLDataIndication = listener.notifyRLDataIndication(iIncrementAndGet, i, 201, bArr);
                    }
                    if (iNotifyRLDataIndication != 0) {
                        SmsRelayLayer.loge("notifyRLDataIndication Failed");
                        return;
                    }
                    return;
                }
                SmsRPdu smsRPdu = new SmsRPdu(bArr);
                if (SmsRelayLayer.DBG) {
                    SmsRelayLayer.log("Rpdu fields new: message type =" + smsRPdu.getMessageType() + " messageRef =" + smsRPdu.getMessageRef() + " Originating Address = " + ImsLog.hiddenString(smsRPdu.getOrigAddr()));
                }
                int messageRef = smsRPdu.getMessageRef();
                String pSIValue = SmsRelayLayer.this.getPSIValue();
                if (pSIValue == null || pSIValue.length() == 0) {
                    pSIValue = smsRPdu.getOrigAddr();
                    if (SmsRelayLayer.DBG) {
                        SmsRelayLayer.log("PSI is null so setting to  orig address" + ImsLog.hiddenString(pSIValue));
                    }
                }
                String str = pSIValue;
                if (listener == null) {
                    SmsRelayLayer.loge("Listener is null");
                    SmsRelayLayer.this.sendRPError(2, smsRPdu, str);
                    return;
                }
                if (smsRPdu.getMessageType() == 202) {
                    synchronized (SmsRelayLayer.this.mLock) {
                        try {
                            if (SmsRelayLayer.this.mMoMRTokenMap.containsKey(Integer.valueOf(messageRef))) {
                                Integer num = (Integer) SmsRelayLayer.this.mMoMRTokenMap.get(Integer.valueOf(messageRef));
                                num.intValue();
                                SmsRelayLayer.this.mMoMRTokenMap.remove(Integer.valueOf(messageRef));
                                SmsRelayLayer smsRelayLayer = SmsRelayLayer.this;
                                smsRelayLayer.mSmsRLStateMachine = (SmsRLStateMachine) smsRelayLayer.mTokenStateTrackerMap.get(num);
                                SmsRelayLayer.this.mSmsRLStateMachine.setRpduData(smsRPdu);
                                SmsRelayLayer.this.mSmsRLStateMachine.onRPAckFromNetwork(smsRPdu);
                                SmsRelayLayer.this.mTokenStateTrackerMap.remove(num);
                                return;
                            }
                            SmsRelayLayer.loge("No Matching RP-Data for Rp-Ack");
                            SmsRelayLayer.this.sendRPError(5, smsRPdu, str);
                            return;
                        } catch (Throwable th) {
                            throw th;
                        }
                    }
                }
                if (smsRPdu.getMessageType() == 201) {
                    int iIncrementAndGet2 = SmsRelayLayer.this.mToken.incrementAndGet() | 1073741824;
                    synchronized (SmsRelayLayer.this.mLock) {
                        try {
                            SmsRelayLayer.this.mMTTokenMRMap.put(Integer.valueOf(iIncrementAndGet2), Integer.valueOf(messageRef));
                            SmsRelayLayer.this.mSmsRLStateMachine = new SmsRLStateMachine(iIncrementAndGet2, 201, SmsRelayLayer.this.mMtsController, SmsRelayLayer.this.mCallContext, SmsRelayLayer.this.mListener, str, smsRPdu.getOrigAddr());
                            SmsRelayLayer.this.mTokenStateTrackerMap.put(Integer.valueOf(iIncrementAndGet2), SmsRelayLayer.this.mSmsRLStateMachine);
                            SmsRelayLayer.this.mSmsRLStateMachine.setRpduData(smsRPdu);
                            if (SmsRelayLayer.this.mSmsRLStateMachine.onRPDataFromNetwork(smsRPdu) != 0) {
                                SmsRelayLayer.loge("onRPDataFromNetwork Failed");
                                SmsRelayLayer.this.sendRPError(2, smsRPdu, str);
                                SmsRelayLayer.this.mMTTokenMRMap.remove(Integer.valueOf(iIncrementAndGet2));
                                SmsRelayLayer.this.mTokenStateTrackerMap.remove(Integer.valueOf(iIncrementAndGet2));
                                return;
                            }
                            return;
                        } catch (Throwable th2) {
                            throw th2;
                        }
                    }
                }
                int messageType = smsRPdu.getMessageType();
                SmsRelayLayer smsRelayLayer2 = SmsRelayLayer.this;
                if (messageType == 203) {
                    if (smsRelayLayer2.mMoMRTokenMap.containsKey(Integer.valueOf(messageRef))) {
                        Integer num2 = (Integer) SmsRelayLayer.this.mMoMRTokenMap.get(Integer.valueOf(messageRef));
                        num2.intValue();
                        SmsRelayLayer.this.mMoMRTokenMap.remove(Integer.valueOf(messageRef));
                        SmsRelayLayer smsRelayLayer3 = SmsRelayLayer.this;
                        smsRelayLayer3.mSmsRLStateMachine = (SmsRLStateMachine) smsRelayLayer3.mTokenStateTrackerMap.get(num2);
                        SmsRelayLayer.this.mSmsRLStateMachine.setRpduData(smsRPdu);
                        SmsRelayLayer.this.mSmsRLStateMachine.onRPErrorFromNetwork(smsRPdu);
                        SmsRelayLayer.this.mTokenStateTrackerMap.remove(num2);
                        return;
                    }
                    SmsRelayLayer.loge("No Matching RP-Data for Rp-Error");
                    return;
                }
                smsRelayLayer2.sendRPError(4, smsRPdu, str);
                return;
            } catch (RuntimeException e) {
                SmsRelayLayer.loge("notifyIncomingMessage Failed: " + e.getMessage());
            }
            SmsRelayLayer.loge("notifyIncomingMessage Failed: " + e.getMessage());
        }
    }
}
