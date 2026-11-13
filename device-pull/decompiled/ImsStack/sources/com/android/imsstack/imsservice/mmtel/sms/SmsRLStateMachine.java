package com.android.imsstack.imsservice.mmtel.sms;

import android.os.Handler;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.core.agents.dcm.DcFactory;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.core.config.CarrierConfig;
import com.android.imsstack.enabler.aos.IAosRegistrationListener;
import com.android.imsstack.enabler.mts.MtsController;
import com.android.imsstack.imsservice.mmtel.ImsCallContext;
import com.android.imsstack.imsservice.mmtel.ImsRegistrationTracker;
import com.android.imsstack.imsservice.mmtel.ImsServiceManager;
import com.android.imsstack.imsservice.mmtel.ImsServiceRecord;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.ImsUtils;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.function.IntPredicate;

/* JADX INFO: loaded from: classes.dex */
public class SmsRLStateMachine {
    private static final boolean DBG = ImsLog.isDebuggable();
    private final ImsCallContext mContext;
    public String mDestinationAddress;
    private Handler mHandler;
    private SmsRelayLayer.Listener mListener;
    public int mMessageType;
    private MtsController mMtsController;
    public String mPSISmsc;
    private SmsRPdu mRPduData;
    public int mRpMr;
    public int mToken;
    public int mTpMr;
    public int mRetryCount = 0;
    protected Runnable mTR1TimerHandler = new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.sms.SmsRLStateMachine.1
        @Override // java.lang.Runnable
        public void run() {
            SmsRLStateMachine.this.onTR1TimerExpired();
        }
    };
    protected Runnable mTR2TimerHandler = new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.sms.SmsRLStateMachine.2
        @Override // java.lang.Runnable
        public void run() {
            SmsRLStateMachine.this.onTR2TimerExpired();
        }
    };
    private SmsRLState mCurrentState = SmsRLState.IDLE;
    public int mTimerTr1 = getTimerTR1();
    public int mTimerTr2 = getTimerTR2();

    public SmsRLStateMachine(int i, int i2, MtsController mtsController, ImsCallContext imsCallContext, SmsRelayLayer.Listener listener, String str, String str2) {
        this.mMtsController = null;
        this.mListener = null;
        this.mHandler = null;
        this.mMtsController = mtsController;
        this.mContext = imsCallContext;
        this.mHandler = imsCallContext.getCallHandler();
        this.mMessageType = i2;
        this.mListener = listener;
        this.mPSISmsc = str;
        this.mDestinationAddress = str2;
        this.mToken = i;
    }

    public interface StateEventListener {
        default int onRPDataFromNetwork(SmsRLStateMachine smsRLStateMachine, SmsRPdu smsRPdu) {
            SmsRLStateMachine.loge(smsRLStateMachine.mCurrentState + " State: onRPDataFromNetwork :: Invalid Event");
            return 13;
        }

        default int onRPDataFromTL(SmsRLStateMachine smsRLStateMachine, SmsRPdu smsRPdu) {
            SmsRLStateMachine.loge(smsRLStateMachine.mCurrentState + " State: onRPDataFromTL :: Invalid Event");
            return 13;
        }

        default void onRPAckFromNetwork(SmsRLStateMachine smsRLStateMachine, SmsRPdu smsRPdu) {
            SmsRLStateMachine.loge(smsRLStateMachine.mCurrentState + " State: onRPAckFromNetwork :: Invalid Event");
        }

        default int onRPAckFromTL(SmsRLStateMachine smsRLStateMachine, SmsRPdu smsRPdu) {
            SmsRLStateMachine.loge(smsRLStateMachine.mCurrentState + " State: onRPAckFromTL :: Invalid Event");
            return 13;
        }

        default void onRPErrorFromNetwork(SmsRLStateMachine smsRLStateMachine, SmsRPdu smsRPdu) {
            SmsRLStateMachine.loge(smsRLStateMachine.mCurrentState + " State: onRPErrorFromNetwork :: Invalid Event");
        }

        default int onRPErrorFromTL(SmsRLStateMachine smsRLStateMachine, SmsRPdu smsRPdu) {
            SmsRLStateMachine.loge(smsRLStateMachine.mCurrentState + " State: onRPErrorFromTL :: Invalid Event");
            return 13;
        }

        default void onTR1TimerExpired(SmsRLStateMachine smsRLStateMachine) {
            SmsRLStateMachine.loge(smsRLStateMachine.mCurrentState + " State: onTR1TimerExpired :: Invalid Event");
        }

        default void onTR2TimerExpired(SmsRLStateMachine smsRLStateMachine) {
            SmsRLStateMachine.loge(smsRLStateMachine.mCurrentState + " State: onTR2TimerExpired :: Invalid Event");
        }

        default int onSipResponseForRPMessage(SmsRLStateMachine smsRLStateMachine, boolean z, int i) {
            SmsRLStateMachine.loge(smsRLStateMachine.mCurrentState + " State: onSipResponseForRPMessage :: Invalid Event");
            return 13;
        }
    }

    /* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
    /* JADX WARN: Unknown enum class pattern. Please report as an issue! */
    abstract class SmsRLState implements StateEventListener {
        private static final /* synthetic */ SmsRLState[] $VALUES = $values();
        public static final SmsRLState IDLE;
        public static final SmsRLState WAIT_FOR_RPACK_FROM_NW;
        public static final SmsRLState WAIT_TO_SEND_RPACK_TO_NW;

        /* JADX INFO: renamed from: com.android.imsstack.imsservice.mmtel.sms.SmsRLStateMachine$SmsRLState$1, reason: invalid class name */
        final enum AnonymousClass1 extends SmsRLState {
            private AnonymousClass1(String str, int i) {
                super(str, i);
            }

            @Override // com.android.imsstack.imsservice.mmtel.sms.SmsRLStateMachine.StateEventListener
            public int onRPDataFromNetwork(SmsRLStateMachine smsRLStateMachine, SmsRPdu smsRPdu) {
                SmsRLStateMachine.logi("IDLE State: onRPDataFromNetwork");
                byte[] userData = smsRPdu.getUserData();
                byte[] rpduByteArray = smsRPdu.getRpduByteArray();
                if (smsRLStateMachine.mListener == null) {
                    SmsRLStateMachine.loge("Listener is null");
                    return 2;
                }
                smsRLStateMachine.mRpMr = smsRPdu.getMessageRef();
                byte b = rpduByteArray[2];
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(userData.length + b + 1);
                byteArrayOutputStream.write(b);
                byteArrayOutputStream.write(rpduByteArray, 3, b);
                byteArrayOutputStream.write(userData, 0, userData.length);
                byte[] byteArray = byteArrayOutputStream.toByteArray();
                smsRLStateMachine.mTpMr = userData[1] & 255;
                smsRLStateMachine.mDestinationAddress = smsRPdu.getOrigAddr();
                if (smsRLStateMachine.mListener.notifyRLDataIndication(smsRLStateMachine.mToken, 1, 201, byteArray) != 0) {
                    SmsRLStateMachine.loge("Failed to process Sms");
                    return 3;
                }
                smsRLStateMachine.setState(SmsRLState.WAIT_TO_SEND_RPACK_TO_NW);
                if (smsRLStateMachine.mHandler != null) {
                    smsRLStateMachine.mHandler.postDelayed(smsRLStateMachine.mTR2TimerHandler, smsRLStateMachine.mTimerTr2);
                    return 0;
                }
                smsRLStateMachine.mTR2TimerHandler = null;
                SmsRLStateMachine.loge("Handler is null");
                return 2;
            }

            @Override // com.android.imsstack.imsservice.mmtel.sms.SmsRLStateMachine.StateEventListener
            public int onRPDataFromTL(SmsRLStateMachine smsRLStateMachine, SmsRPdu smsRPdu) {
                SmsRLStateMachine.logi("IDLE State: onRPDataFromTL");
                byte[] userData = smsRPdu.getUserData();
                byte[] rpduByteArray = smsRPdu.getRpduByteArray();
                if (userData != null) {
                    smsRLStateMachine.mTpMr = userData[1] & 255;
                }
                if (rpduByteArray == null) {
                    SmsRLStateMachine.loge("Encoding Failed");
                    return 5;
                }
                if (smsRLStateMachine.mMtsController == null) {
                    SmsRLStateMachine.loge("mMtsController is null");
                    return 2;
                }
                if (SmsRLStateMachine.DBG) {
                    SmsRLStateMachine.log(" Target Address = " + ImsLog.hiddenString(smsRLStateMachine.mPSISmsc) + " Dialled Number = " + ImsLog.hiddenString(smsRLStateMachine.mDestinationAddress) + " messageRef = " + smsRPdu.getMessageRef());
                }
                if (!smsRLStateMachine.mMtsController.sendMessage(1, rpduByteArray, smsRLStateMachine.mPSISmsc, smsRLStateMachine.mDestinationAddress, smsRPdu.getMessageRef(), smsRPdu.isRetry())) {
                    SmsRLStateMachine.loge("Failed to send Sms");
                    return 4;
                }
                smsRLStateMachine.setState(SmsRLState.WAIT_FOR_RPACK_FROM_NW);
                if (smsRLStateMachine.mHandler != null) {
                    smsRLStateMachine.mHandler.postDelayed(smsRLStateMachine.mTR1TimerHandler, smsRLStateMachine.mTimerTr1);
                    return 0;
                }
                smsRLStateMachine.mTR1TimerHandler = null;
                SmsRLStateMachine.loge("Handler is null");
                return 2;
            }
        }

        private static /* synthetic */ SmsRLState[] $values() {
            return new SmsRLState[]{IDLE, WAIT_FOR_RPACK_FROM_NW, WAIT_TO_SEND_RPACK_TO_NW};
        }

        private SmsRLState(String str, int i) {
            super(str, i);
        }

        public static SmsRLState valueOf(String str) {
            return (SmsRLState) Enum.valueOf(SmsRLState.class, str);
        }

        public static SmsRLState[] values() {
            return (SmsRLState[]) $VALUES.clone();
        }

        static {
            IDLE = new AnonymousClass1("IDLE", 0);
            WAIT_FOR_RPACK_FROM_NW = new AnonymousClass2("WAIT_FOR_RPACK_FROM_NW", 1);
            WAIT_TO_SEND_RPACK_TO_NW = new AnonymousClass3("WAIT_TO_SEND_RPACK_TO_NW", 2);
        }

        /* JADX INFO: renamed from: com.android.imsstack.imsservice.mmtel.sms.SmsRLStateMachine$SmsRLState$2, reason: invalid class name */
        final enum AnonymousClass2 extends SmsRLState {
            private AnonymousClass2(String str, int i) {
                super(str, i);
            }

            @Override // com.android.imsstack.imsservice.mmtel.sms.SmsRLStateMachine.StateEventListener
            public void onRPAckFromNetwork(SmsRLStateMachine smsRLStateMachine, SmsRPdu smsRPdu) {
                SmsRLStateMachine.log("WAIT_FOR_RPACK_FROM_NW State: onRPAckFromNetwork");
                if (smsRLStateMachine.mListener == null) {
                    SmsRLStateMachine.loge("Listener is null");
                    return;
                }
                int i = smsRLStateMachine.mToken;
                if (smsRLStateMachine.mHandler != null && smsRLStateMachine.mTR1TimerHandler != null) {
                    smsRLStateMachine.mHandler.removeCallbacks(smsRLStateMachine.mTR1TimerHandler);
                    smsRLStateMachine.mTR1TimerHandler = null;
                } else {
                    SmsRLStateMachine.loge("Handler is null");
                    smsRLStateMachine.mTR1TimerHandler = null;
                }
                smsRLStateMachine.mListener.notifyRLReportIndication(i, smsRLStateMachine.mTpMr, 1, 0, 0);
                smsRLStateMachine.setState(SmsRLState.IDLE);
            }

            @Override // com.android.imsstack.imsservice.mmtel.sms.SmsRLStateMachine.StateEventListener
            public void onRPErrorFromNetwork(SmsRLStateMachine smsRLStateMachine, SmsRPdu smsRPdu) {
                SmsRLStateMachine.log("WAIT_FOR_RPACK_FROM_NW State: onRPErrorFromNetwork");
                if (smsRLStateMachine.mListener == null) {
                    SmsRLStateMachine.loge("Listener is null");
                    return;
                }
                int rPCause = smsRPdu.getRPCause();
                int i = smsRLStateMachine.mToken;
                int i2 = smsRLStateMachine.mTpMr;
                int sendStatus = smsRLStateMachine.getSendStatus(rPCause);
                if (smsRLStateMachine.mHandler != null && smsRLStateMachine.mTR1TimerHandler != null) {
                    smsRLStateMachine.mHandler.removeCallbacks(smsRLStateMachine.mTR1TimerHandler);
                    smsRLStateMachine.mTR1TimerHandler = null;
                } else {
                    SmsRLStateMachine.loge("Handler is null");
                    smsRLStateMachine.mTR1TimerHandler = null;
                }
                smsRLStateMachine.mListener.notifyRLReportIndication(i, i2, sendStatus, SmsRPErrorCause.getSendSmsStatusReasonByRPCauseCode(rPCause), rPCause);
                smsRLStateMachine.setState(SmsRLState.IDLE);
            }

            @Override // com.android.imsstack.imsservice.mmtel.sms.SmsRLStateMachine.StateEventListener
            public void onTR1TimerExpired(SmsRLStateMachine smsRLStateMachine) {
                SmsRLStateMachine.log("WAIT_FOR_RPACK_FROM_NW State: onTR1TimerExpired");
                if (smsRLStateMachine.mListener == null) {
                    SmsRLStateMachine.loge("Listener is null");
                    return;
                }
                SmsRLStateMachine.log("handleMessage: token = " + smsRLStateMachine.mToken + " Tp-MessageReference = " + smsRLStateMachine.mTpMr);
                if (smsRLStateMachine.mMtsController != null) {
                    smsRLStateMachine.mMtsController.notifyMoSmsTimedOut();
                }
                smsRLStateMachine.mListener.notifyRLReportIndication(smsRLStateMachine.mToken, smsRLStateMachine.mTpMr, 3, 1, 0);
                smsRLStateMachine.setState(SmsRLState.IDLE);
            }

            @Override // com.android.imsstack.imsservice.mmtel.sms.SmsRLStateMachine.StateEventListener
            public int onSipResponseForRPMessage(SmsRLStateMachine smsRLStateMachine, boolean z, int i) {
                SmsRLStateMachine.logi("WAIT_FOR_RPACK_FROM_NW State: onSipResponseForRPMessage");
                if (smsRLStateMachine.mListener == null) {
                    SmsRLStateMachine.loge("Listener is  null");
                    return 2;
                }
                if (z) {
                    SmsRLStateMachine.logi("onSipResponseForRPMessage: 2xx received");
                    return 0;
                }
                smsRLStateMachine.mListener.notifyRLReportIndication(smsRLStateMachine.mToken, smsRLStateMachine.mTpMr, i, 17, 0);
                if (smsRLStateMachine.mHandler != null && smsRLStateMachine.mTR1TimerHandler != null) {
                    smsRLStateMachine.mHandler.removeCallbacks(smsRLStateMachine.mTR1TimerHandler);
                    smsRLStateMachine.mTR1TimerHandler = null;
                } else {
                    smsRLStateMachine.mTR1TimerHandler = null;
                }
                smsRLStateMachine.setState(SmsRLState.IDLE);
                return 0;
            }
        }

        /* JADX INFO: renamed from: com.android.imsstack.imsservice.mmtel.sms.SmsRLStateMachine$SmsRLState$3, reason: invalid class name */
        final enum AnonymousClass3 extends SmsRLState {
            private AnonymousClass3(String str, int i) {
                super(str, i);
            }

            @Override // com.android.imsstack.imsservice.mmtel.sms.SmsRLStateMachine.StateEventListener
            public int onRPAckFromTL(SmsRLStateMachine smsRLStateMachine, SmsRPdu smsRPdu) {
                SmsRLStateMachine.log("WAIT_TO_SEND_RPACK_TO_NW: onRPAckFromTL");
                byte[] rpduByteArray = smsRPdu.getRpduByteArray();
                if (rpduByteArray == null) {
                    SmsRLStateMachine.loge("onRPAckFromTL: Encoding Failed");
                    return 13;
                }
                if (smsRLStateMachine.mMtsController == null) {
                    SmsRLStateMachine.loge("onRPAckFromTL: mMtsController is null");
                    return 2;
                }
                if (SmsRLStateMachine.DBG) {
                    SmsRLStateMachine.log("onRPAckFromTL: Encoded RPDU = " + ImsLog.hiddenString(ImsUtils.bytesToHexString(rpduByteArray)) + " dialled number = " + ImsLog.hiddenString(smsRLStateMachine.mDestinationAddress) + " PSI/SMSC = " + ImsLog.hiddenString(smsRLStateMachine.mPSISmsc));
                }
                if (!smsRLStateMachine.mMtsController.sendMessage(1, rpduByteArray, smsRLStateMachine.mPSISmsc, smsRLStateMachine.mDestinationAddress, smsRPdu.getMessageRef())) {
                    SmsRLStateMachine.logi("onRPAckFromTL: failed to send RpAck");
                    return 13;
                }
                if (smsRLStateMachine.mHandler != null && smsRLStateMachine.mTR2TimerHandler != null) {
                    smsRLStateMachine.mHandler.removeCallbacks(smsRLStateMachine.mTR2TimerHandler);
                    smsRLStateMachine.mTR2TimerHandler = null;
                    return 0;
                }
                SmsRLStateMachine.logi("onRPAckFromTL: handler is null");
                smsRLStateMachine.mTR2TimerHandler = null;
                return 0;
            }

            @Override // com.android.imsstack.imsservice.mmtel.sms.SmsRLStateMachine.StateEventListener
            public int onRPErrorFromTL(SmsRLStateMachine smsRLStateMachine, SmsRPdu smsRPdu) {
                SmsRLStateMachine.log("WAIT_TO_SEND_RPACK TO NW : onRPErrorFromTL");
                byte[] rpduByteArray = smsRPdu.getRpduByteArray();
                if (rpduByteArray == null) {
                    SmsRLStateMachine.log("onRPErrorFromTL: Encoding Failed");
                    return 5;
                }
                if (SmsRLStateMachine.DBG) {
                    SmsRLStateMachine.log("onRPErrorFromTL: Encoded RPDU = " + ImsLog.hiddenString(ImsUtils.bytesToHexString(rpduByteArray)) + " dialled number = " + ImsLog.hiddenString(smsRLStateMachine.mDestinationAddress) + " PSI/SMSC = " + ImsLog.hiddenString(smsRLStateMachine.mPSISmsc));
                }
                if (!smsRLStateMachine.mMtsController.sendMessage(1, rpduByteArray, smsRLStateMachine.mPSISmsc, smsRLStateMachine.mDestinationAddress, smsRPdu.getMessageRef())) {
                    SmsRLStateMachine.loge("onRPErrorFromTL: failed to send RpError");
                    return 4;
                }
                if (smsRLStateMachine.mHandler != null && smsRLStateMachine.mTR2TimerHandler != null) {
                    smsRLStateMachine.mHandler.removeCallbacks(smsRLStateMachine.mTR2TimerHandler);
                    smsRLStateMachine.mTR2TimerHandler = null;
                } else {
                    if (SmsRLStateMachine.DBG) {
                        SmsRLStateMachine.log("onRPErrorFromTL: handler is null");
                    }
                    smsRLStateMachine.mTR2TimerHandler = null;
                }
                smsRLStateMachine.setState(SmsRLState.IDLE);
                return 0;
            }

            @Override // com.android.imsstack.imsservice.mmtel.sms.SmsRLStateMachine.StateEventListener
            public void onTR2TimerExpired(SmsRLStateMachine smsRLStateMachine) {
                SmsRLStateMachine.logi("onTR2TimerExpired");
                if (smsRLStateMachine.mMtsController != null) {
                    smsRLStateMachine.mMtsController.notifyMtSmsTimedOut(smsRLStateMachine.mRpMr);
                }
                smsRLStateMachine.setState(SmsRLState.IDLE);
            }
        }
    }

    public void setState(SmsRLState smsRLState) {
        this.mCurrentState = smsRLState;
    }

    public void setRpduData(SmsRPdu smsRPdu) {
        this.mRPduData = smsRPdu;
    }

    public SmsRPdu getRpduData() {
        return this.mRPduData;
    }

    public int getSendStatus(final int i) {
        int sendSmsStatusByRPCauseCode = SmsRPErrorCause.getSendSmsStatusByRPCauseCode(i);
        if (needToCheckNetworkStatus(i) && isImsRegisteredOnWifi() && (isRoaming() || !isCellularNetworkAvailable())) {
            return 2;
        }
        int[] intArray = getConfigInterface(this.mContext.getSlotId()).getCarrierConfig().getIntArray("imssms.sms_rp_cause_values_to_retry_over_ims_int_array");
        if (intArray != null && Arrays.stream(intArray).anyMatch(new IntPredicate() { // from class: com.android.imsstack.imsservice.mmtel.sms.SmsRLStateMachine$$ExternalSyntheticLambda1
            @Override // java.util.function.IntPredicate
            public final boolean test(int i2) {
                return SmsRLStateMachine.$r8$lambda$bEjioqMjT9TOlGyvP65GMKF13_c(i, i2);
            }
        })) {
            sendSmsStatusByRPCauseCode = 3;
        }
        int[] intArray2 = getConfigInterface(this.mContext.getSlotId()).getCarrierConfig().getIntArray("imssms.sms_rp_cause_values_to_fallback_int_array");
        if (intArray2 == null || !Arrays.stream(intArray2).anyMatch(new IntPredicate() { // from class: com.android.imsstack.imsservice.mmtel.sms.SmsRLStateMachine$$ExternalSyntheticLambda2
            @Override // java.util.function.IntPredicate
            public final boolean test(int i2) {
                return SmsRLStateMachine.$r8$lambda$guEoXnew58JqxIs7m7SUqfBWF6w(i, i2);
            }
        })) {
            return sendSmsStatusByRPCauseCode;
        }
        return 4;
    }

    public static /* synthetic */ boolean $r8$lambda$bEjioqMjT9TOlGyvP65GMKF13_c(int i, int i2) {
        return i2 == i;
    }

    public static /* synthetic */ boolean $r8$lambda$guEoXnew58JqxIs7m7SUqfBWF6w(int i, int i2) {
        return i2 == i;
    }

    protected boolean isImsRegisteredOnWifi() {
        ImsRegistrationTracker registrationTracker;
        ImsServiceRecord serviceRecord = ImsServiceManager.getServiceRecord(this.mContext.getPhoneId());
        return (serviceRecord == null || (registrationTracker = serviceRecord.getRegistrationTracker()) == null || registrationTracker.getRegisteredNetworkType() != IAosRegistrationListener.NetworkType.IWLAN) ? false : true;
    }

    protected boolean isRoaming() {
        IDcNetWatcher networkWatcher = getNetworkWatcher();
        return networkWatcher != null && networkWatcher.isRoaming();
    }

    protected boolean isCellularNetworkAvailable() {
        IDcNetWatcher networkWatcher = getNetworkWatcher();
        return networkWatcher != null && networkWatcher.getCellularDataServiceState() == 0;
    }

    protected boolean needToCheckNetworkStatus(final int i) {
        int[] intArray;
        ConfigInterface configInterface = getConfigInterface(this.mContext.getSlotId());
        CarrierConfig carrierConfig = configInterface != null ? configInterface.getCarrierConfig() : null;
        return (carrierConfig == null || (intArray = carrierConfig.getIntArray("imssms.sms_evaluate_radio_status_for_rp_error_causes_int_array")) == null || !Arrays.stream(intArray).anyMatch(new IntPredicate() { // from class: com.android.imsstack.imsservice.mmtel.sms.SmsRLStateMachine$$ExternalSyntheticLambda0
            @Override // java.util.function.IntPredicate
            public final boolean test(int i2) {
                return SmsRLStateMachine.m769$r8$lambda$tqk6uzBtzVPS3ggZuifImfTFNc(i, i2);
            }
        })) ? false : true;
    }

    /* JADX INFO: renamed from: $r8$lambda$tqk6uzBtzVPS3ggZui-fImfTFNc, reason: not valid java name */
    public static /* synthetic */ boolean m769$r8$lambda$tqk6uzBtzVPS3ggZuifImfTFNc(int i, int i2) {
        return i2 == i;
    }

    private IDcNetWatcher getNetworkWatcher() {
        return (IDcNetWatcher) DcFactory.getDcAgent(IDcNetWatcher.class, this.mContext.getSlotId());
    }

    public SmsRLState getState() {
        return this.mCurrentState;
    }

    public int getTimerTR1() {
        return getConfigInterface(this.mContext.getSlotId()).getCarrierConfig().getInt("imssms.sms_tr1_timer_millis_int");
    }

    public int getTimerTR2() {
        return getConfigInterface(this.mContext.getSlotId()).getCarrierConfig().getInt("imssms.sms_tr2_timer_millis_int");
    }

    public int onRPDataFromNetwork(SmsRPdu smsRPdu) {
        return this.mCurrentState.onRPDataFromNetwork(this, smsRPdu);
    }

    public int onRPDataFromTL(SmsRPdu smsRPdu) {
        return this.mCurrentState.onRPDataFromTL(this, smsRPdu);
    }

    public void onRPAckFromNetwork(SmsRPdu smsRPdu) {
        this.mCurrentState.onRPAckFromNetwork(this, smsRPdu);
    }

    public int onRPAckFromTL(SmsRPdu smsRPdu) {
        return this.mCurrentState.onRPAckFromTL(this, smsRPdu);
    }

    public void onRPErrorFromNetwork(SmsRPdu smsRPdu) {
        this.mCurrentState.onRPErrorFromNetwork(this, smsRPdu);
    }

    public int onRPErrorFromTL(SmsRPdu smsRPdu) {
        return this.mCurrentState.onRPErrorFromTL(this, smsRPdu);
    }

    public void onTR1TimerExpired() {
        this.mCurrentState.onTR1TimerExpired(this);
    }

    public void onTR2TimerExpired() {
        this.mCurrentState.onTR2TimerExpired(this);
    }

    public int onSipResponseForRPMessage(boolean z, int i) {
        return this.mCurrentState.onSipResponseForRPMessage(this, z, i);
    }

    public static ConfigInterface getConfigInterface(int i) {
        return (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void log(String str) {
        ImsLog.d("[GII-SmsRLSM] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void loge(String str) {
        ImsLog.e("[GII-SmsRLSM] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logi(String str) {
        ImsLog.i("[GII-SmsRLSM] " + str);
    }
}
