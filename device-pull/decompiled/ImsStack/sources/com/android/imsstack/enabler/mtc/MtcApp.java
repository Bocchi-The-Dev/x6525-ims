package com.android.imsstack.enabler.mtc;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Parcel;
import android.os.SystemClock;
import com.android.imsstack.core.agents.NativeStateInterface;
import com.android.imsstack.enabler.IBaseContext;
import com.android.imsstack.enabler.mtc.externalcalls.ExternalCalls;
import com.android.imsstack.internal.ImsStackRegistry;
import com.android.imsstack.internal.imsservice.ImsServiceRegistry;
import com.android.imsstack.internal.imsservice.MmTelFeatureRegistry;
import com.android.imsstack.jni.JniImsListener;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.IndentingPrintWriter;
import java.io.Closeable;

/* JADX INFO: loaded from: classes.dex */
public class MtcApp implements Closeable {
    private final IMtcCallManager mCM;
    private final IBaseContext mContext;
    private final MtcEmergencyServiceManager mEmergencyServiceManager;
    private final MtcAppHandler mHandler;
    private MtcJniProxy mMtcJniProxy;
    private NativeStateInterface.Listener mNativeStateListener;
    private final MtcTerminalBasedSupplementaryServiceNotifier mTbSsNotifier;
    private long mNativeObject = 0;
    private JNIImsListenerProxy mNativeListener = new JNIImsListenerProxy();
    private ServiceStateListener mServiceStateListener = null;
    private CallListener mCallListener = null;
    protected MmtelFeatureListener mMmtelFeatureListener = null;
    private long mPreIncomingNativeCallId = 0;
    private long mIncomingCallKey = 0;

    public abstract class CallListener {
        public void onExternalCallStateChanged(MtcApp mtcApp, ExternalCalls externalCalls) {
        }

        public abstract void onPreIncomingCallReceived(MtcApp mtcApp, long j);
    }

    public abstract class ServiceStateListener {
        public abstract void onEmergencyServiceStateChanged(MtcApp mtcApp, int i, int i2);

        public abstract void onServiceStateChanged(MtcApp mtcApp, int i, int i2);
    }

    public MtcApp(IBaseContext iBaseContext) {
        this.mContext = iBaseContext;
        MtcCallManager mtcCallManager = new MtcCallManager(iBaseContext);
        this.mCM = mtcCallManager;
        this.mHandler = new MtcAppHandler(iBaseContext.getCallLooper());
        this.mEmergencyServiceManager = new MtcEmergencyServiceManager(iBaseContext, mtcCallManager.getCallStateTracker());
        this.mTbSsNotifier = new MtcTerminalBasedSupplementaryServiceNotifier(iBaseContext.getSlotId(), iBaseContext.getCallLooper());
        this.mMtcJniProxy = MtcJniProxy.getInstance();
        init();
    }

    public MtcApp(IBaseContext iBaseContext, IMtcCallManager iMtcCallManager, Looper looper, MtcEmergencyServiceManager mtcEmergencyServiceManager, MtcTerminalBasedSupplementaryServiceNotifier mtcTerminalBasedSupplementaryServiceNotifier, MtcJniProxy mtcJniProxy) {
        this.mContext = iBaseContext;
        this.mCM = iMtcCallManager;
        this.mHandler = new MtcAppHandler(looper);
        this.mEmergencyServiceManager = mtcEmergencyServiceManager;
        this.mTbSsNotifier = mtcTerminalBasedSupplementaryServiceNotifier;
        this.mMtcJniProxy = mtcJniProxy;
    }

    public void init() {
        log("init");
        initializeState();
        this.mCM.init();
        this.mContext.addImsServiceListener(this.mHandler);
        this.mEmergencyServiceManager.init();
        this.mTbSsNotifier.init();
        MmTelFeatureRegistry mmTelFeatureRegistry = ImsServiceRegistry.getInstance(this.mContext.getSlotId()).getMmTelFeatureRegistry();
        if (mmTelFeatureRegistry != null) {
            MmtelFeatureListener mmtelFeatureListener = new MmtelFeatureListener();
            this.mMmtelFeatureListener = mmtelFeatureListener;
            mmTelFeatureRegistry.addListener(mmtelFeatureListener);
        }
        bindJNIService();
    }

    public void clear() {
        log("clear");
        unbindJNIService();
        this.mEmergencyServiceManager.clear();
        this.mContext.removeImsServiceListener(this.mHandler);
        this.mCM.clear();
        this.mTbSsNotifier.deinit();
        initializeState();
        if (this.mMmtelFeatureListener != null) {
            MmTelFeatureRegistry mmTelFeatureRegistry = ImsServiceRegistry.getInstance(this.mContext.getSlotId()).getMmTelFeatureRegistry();
            if (mmTelFeatureRegistry != null) {
                mmTelFeatureRegistry.removeListener(this.mMmtelFeatureListener);
            }
            this.mMmtelFeatureListener = null;
        }
        if (this.mNativeStateListener != null) {
            NativeStateInterface nativeStateInterface = this.mContext.getNativeStateInterface();
            if (nativeStateInterface != null) {
                nativeStateInterface.removeListener(this.mNativeStateListener);
            }
            this.mNativeStateListener = null;
        }
        this.mPreIncomingNativeCallId = 0L;
        this.mIncomingCallKey = 0L;
    }

    public IMtcCallManager getCallManager() {
        return this.mCM;
    }

    public MtcEmergencyServiceManager getMtcEmergencyServiceManager() {
        return this.mEmergencyServiceManager;
    }

    public void openEmergencyService(MtcCall mtcCall, int i) {
        this.mEmergencyServiceManager.setCall(mtcCall);
        this.mEmergencyServiceManager.openEmergencyService(i, this.mContext.getServiceStateTracker());
    }

    public MtcCall createMtcCallAndAttach(int i) {
        return createMtcCallAndAttach(i, "");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public MtcCall createMtcCallAndAttach(int i, String str) {
        if (getJNIService() == 0) {
            bindJNIService();
            if (getJNIService() == 0) {
                loge("Native object is null");
                return null;
            }
        }
        MtcCall mtcCallCreateMtcCall = createMtcCall(i, str);
        boolean zIsMO = mtcCallCreateMtcCall.isMO();
        IMtcCallManager iMtcCallManager = this.mCM;
        if (zIsMO) {
            iMtcCallManager.attachCall(mtcCallCreateMtcCall);
            return mtcCallCreateMtcCall;
        }
        iMtcCallManager.attachPreIncomingCall(mtcCallCreateMtcCall);
        return mtcCallCreateMtcCall;
    }

    public MtcCall createMtcCall(int i, String str) {
        return new MtcCall(this.mContext, this.mCM.getCallTracker(), i, this.mCM.getNextCallIndex(), str);
    }

    public MtcCall getPendingCall(long j) {
        logi("getPendingCall :: callId=" + Long.toHexString(j));
        MtcCall mtcCall = (MtcCall) this.mCM.getPendingCall(j);
        if (mtcCall == null) {
            return null;
        }
        if (!mtcCall.isTerminated()) {
            return mtcCall;
        }
        log("Call is cancelled or terminated");
        mtcCall.close();
        return null;
    }

    public void onIncomingCallTaken(MtcCall mtcCall) {
        if (this.mPreIncomingNativeCallId == mtcCall.getNativeCallId()) {
            this.mPreIncomingNativeCallId = 0L;
            this.mIncomingCallKey = 0L;
        }
    }

    public void setCallListener(CallListener callListener) {
        this.mCallListener = callListener;
    }

    public void setServiceStateListener(ServiceStateListener serviceStateListener) {
        this.mServiceStateListener = serviceStateListener;
    }

    @Override // java.io.Closeable, java.lang.AutoCloseable
    public void close() {
        log("close :: nativeObject=" + getJNIService());
        unbindJNIService();
        this.mContext.removeImsServiceListener(this.mHandler);
        this.mCM.dispose();
        initializeState();
        if (this.mNativeStateListener != null) {
            NativeStateInterface nativeStateInterface = this.mContext.getNativeStateInterface();
            if (nativeStateInterface != null) {
                nativeStateInterface.removeListener(this.mNativeStateListener);
            }
            this.mNativeStateListener = null;
        }
    }

    public class MmtelFeatureListener implements MmTelFeatureRegistry.Listener {
        protected MmtelFeatureListener() {
        }

        @Override // com.android.imsstack.internal.imsservice.MmTelFeatureRegistry.Listener
        public void onSrvccStateChanged(int i) {
            MtcApp.logi("onSrvccStateChanged :: SRVCC State = " + i);
            Parcel parcelObtain = Parcel.obtain();
            parcelObtain.writeInt(1005);
            parcelObtain.writeInt(i);
            MtcApp.this.sendNotification(parcelObtain);
        }
    }

    public boolean isServiceValid() {
        return this.mNativeObject != 0;
    }

    public void initializeState() {
        MtcStateUtils.initializeState(this.mContext.getContext(), this.mContext.getSlotId());
    }

    public JniImsListener getNativeListener() {
        return this.mNativeListener;
    }

    public void setNativeObj(long j) {
        this.mNativeObject = j;
    }

    public long getJNIService() {
        return this.mNativeObject;
    }

    public boolean isOutgoingCallBarringActivated(int i, String str) {
        return this.mTbSsNotifier.isOutgoingCallBarringActivated(i, str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void bindJNIService() {
        NativeStateInterface.Listener listener;
        if (this.mNativeObject != 0) {
            log("bindJNIService :: Object already exists");
            return;
        }
        if (!this.mContext.isImsServiceStarted()) {
            log("bindJNIService :: Wait for IMS service start.");
            return;
        }
        NativeStateInterface nativeStateInterface = this.mContext.getNativeStateInterface();
        if (nativeStateInterface != null && !nativeStateInterface.isServiceReady()) {
            NativeStateInterface.Listener listener2 = this.mNativeStateListener;
            if (listener2 == null) {
                this.mNativeStateListener = new NativeStateInterface.Listener() { // from class: com.android.imsstack.enabler.mtc.MtcApp.1
                    @Override // com.android.imsstack.core.agents.NativeStateInterface.Listener
                    public void onNativeServiceReady() {
                        MtcApp.log("bindJNIService :: onNativeServiceReady.");
                        MtcApp.this.bindJNIService();
                    }
                };
            } else {
                nativeStateInterface.removeListener(listener2);
            }
            nativeStateInterface.addListener(this.mNativeStateListener);
            log("bindJNIService :: Wait for native ready...");
            return;
        }
        long jniInterfaceAndSetListener = this.mMtcJniProxy.getJniInterfaceAndSetListener(this.mContext.getSlotId(), 12, this.mNativeListener);
        this.mNativeObject = jniInterfaceAndSetListener;
        if (jniInterfaceAndSetListener != 0) {
            if (nativeStateInterface != null && (listener = this.mNativeStateListener) != null) {
                nativeStateInterface.removeListener(listener);
                this.mNativeStateListener = null;
            }
            this.mEmergencyServiceManager.setNativeObject(this.mNativeObject);
            this.mTbSsNotifier.setHandler(this.mHandler);
            this.mTbSsNotifier.notifyInfo();
        }
    }

    private void unbindJNIService() {
        long j = this.mNativeObject;
        if (j != 0) {
            this.mMtcJniProxy.releaseJniInterfaceAndrRemoveListener(j, this.mNativeListener);
            this.mNativeObject = 0L;
            this.mEmergencyServiceManager.setNativeObject(0L);
            this.mTbSsNotifier.setHandler(null);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void rejectAndCloseCall(final MtcCall mtcCall) {
        if (mtcCall == null) {
            return;
        }
        this.mContext.getExecutor().execute(new Runnable(this) { // from class: com.android.imsstack.enabler.mtc.MtcApp.2
            @Override // java.lang.Runnable
            public void run() {
                mtcCall.reject(502);
                SystemClock.sleep(200L);
                mtcCall.close();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendNotification(Parcel parcel) {
        if (!isServiceValid()) {
            parcel.recycle();
            loge("Service is not valid");
        } else {
            Message.obtain(this.mHandler, 2, parcel).sendToTarget();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void loge(String str) {
        ImsLog.e("[ISIL] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }

    class JNIImsListenerProxy implements JniImsListener {
        private JNIImsListenerProxy() {
        }

        @Override // com.android.imsstack.jni.JniImsListener
        public void onMessage(Parcel parcel) {
            byte[] bArrMarshall = parcel.marshall();
            if (bArrMarshall == null) {
                return;
            }
            Message.obtain(MtcApp.this.mHandler, 3, bArrMarshall).sendToTarget();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void handleMessage(Parcel parcel) {
            int i = parcel.readInt();
            MtcApp.logi("MtcApp::Mtc-MSG=" + i);
            switch (i) {
                case 1101:
                case 1102:
                case 1105:
                    onMessageForRegApp(i, parcel);
                    break;
                case 1103:
                case 1104:
                case 1106:
                    onMessageForCallApp(i, parcel);
                    break;
            }
        }

        private void onMessageForCallApp(int i, Parcel parcel) {
            MtcCall pendingCall;
            if (i == 1103) {
                long j = parcel.readLong();
                if (MtcApp.this.mIncomingCallKey != 0 && MtcApp.this.mIncomingCallKey != j) {
                    MtcApp.loge("Only one incoming call can be processed at a time");
                    return;
                }
                MtcApp.this.mIncomingCallKey = j;
                MtcCall mtcCallCreateMtcCallAndAttach = MtcApp.this.createMtcCallAndAttach(0, parcel.readString());
                mtcCallCreateMtcCallAndAttach.attach(j);
                CallListener callListener = MtcApp.this.mCallListener;
                MtcApp mtcApp = MtcApp.this;
                if (callListener != null) {
                    mtcApp.mPreIncomingNativeCallId = mtcCallCreateMtcCallAndAttach.getNativeCallId();
                    CallListener callListener2 = MtcApp.this.mCallListener;
                    MtcApp mtcApp2 = MtcApp.this;
                    callListener2.onPreIncomingCallReceived(mtcApp2, mtcApp2.mPreIncomingNativeCallId);
                    return;
                }
                mtcApp.rejectAndCloseCall(mtcCallCreateMtcCallAndAttach);
                return;
            }
            if (i != 1104) {
                if (i == 1106) {
                    ExternalCalls externalCalls = new ExternalCalls(parcel);
                    if (MtcApp.this.mCallListener != null) {
                        MtcApp.this.mCallListener.onExternalCallStateChanged(MtcApp.this, externalCalls);
                        return;
                    }
                    return;
                }
                return;
            }
            long j2 = parcel.readLong();
            if (MtcApp.this.mIncomingCallKey == j2) {
                parcel.readString();
                MtcApp mtcApp3 = MtcApp.this;
                pendingCall = mtcApp3.getPendingCall(mtcApp3.mPreIncomingNativeCallId);
            } else {
                MtcCall mtcCallCreateMtcCallAndAttach2 = MtcApp.this.createMtcCallAndAttach(0, parcel.readString());
                mtcCallCreateMtcCallAndAttach2.attach(j2);
                if (MtcApp.this.mCallListener != null) {
                    MtcApp.this.mCallListener.onPreIncomingCallReceived(MtcApp.this, mtcCallCreateMtcCallAndAttach2.getNativeCallId());
                }
                pendingCall = mtcCallCreateMtcCallAndAttach2;
            }
            pendingCall.invokeIncomingCallReceivedForAutoRejecting(new IncomingRejectedMtcCall(parcel));
        }

        private void onMessageForRegApp(int i, Parcel parcel) {
            if (i == 1101) {
                int i2 = parcel.readInt();
                int i3 = parcel.readInt();
                MtcApp.logi("VOLTE-REG :: state=" + i2 + ", reason=" + i3);
                if (MtcApp.this.mServiceStateListener != null) {
                    MtcApp.this.mServiceStateListener.onServiceStateChanged(MtcApp.this, i2, i3);
                    return;
                }
                return;
            }
            if (i == 1102) {
                int i4 = parcel.readInt();
                int i5 = parcel.readInt();
                int i6 = parcel.readInt();
                MtcApp.logi("VOLTE-E-REG :: state=" + i4 + ", reason=" + i5 + ", serviceType=" + i6);
                MtcApp.this.mEmergencyServiceManager.onEmergencyServiceStateChanged(i4, i5, i6);
                if (MtcApp.this.mServiceStateListener != null) {
                    MtcApp.this.mServiceStateListener.onEmergencyServiceStateChanged(MtcApp.this, i4, i5);
                }
            }
        }
    }

    public class MtcAppHandler extends Handler implements ImsStackRegistry.ImsServiceListener {
        public MtcAppHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 1) {
                MtcApp.log("bindJNIService :: onImsServiceStarted");
                MtcApp.this.bindJNIService();
                return;
            }
            if (i == 2) {
                MtcApp.log("MtcApp :: sendNotification");
                MtcApp.this.mMtcJniProxy.sendDataToNative(MtcApp.this.getJNIService(), (Parcel) message.obj);
            } else {
                if (i != 3) {
                    return;
                }
                byte[] bArr = (byte[]) message.obj;
                Parcel parcelObtain = Parcel.obtain();
                parcelObtain.unmarshall(bArr, 0, bArr.length);
                parcelObtain.setDataPosition(0);
                try {
                    MtcApp.this.mNativeListener.handleMessage(parcelObtain);
                } finally {
                    parcelObtain.recycle();
                }
            }
        }

        @Override // com.android.imsstack.internal.ImsStackRegistry.ImsServiceListener
        public void onImsServiceStarted(int i) {
            MtcApp.logi("onImsServiceStarted: slotId=" + i + ", mySlotId=" + MtcApp.this.mContext.getSlotId());
            if (i != MtcApp.this.mContext.getSlotId()) {
                return;
            }
            sendEmptyMessage(1);
        }

        @Override // com.android.imsstack.internal.ImsStackRegistry.ImsServiceListener
        public void onImsServiceStopped(int i) {
            MtcApp.logi("onImsServiceStopped: slotId=" + i);
        }
    }

    public void dump(IndentingPrintWriter indentingPrintWriter) {
        indentingPrintWriter.println("Mtc:");
        indentingPrintWriter.increaseIndent();
        indentingPrintWriter.println("jniService=" + getJNIService());
        indentingPrintWriter.decreaseIndent();
    }
}
