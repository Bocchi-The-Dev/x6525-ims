package com.android.imsstack.enabler.ssc;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.TimerInterface;
import com.android.imsstack.core.agents.dcm.DcFactory;
import com.android.imsstack.core.agents.dcmif.EApnType;
import com.android.imsstack.core.agents.dcmif.EDataState;
import com.android.imsstack.core.agents.dcmif.IApn;
import com.android.imsstack.core.agents.dcmif.IDcApn;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.util.ImsLog;
import java.util.LinkedHashMap;
import java.util.function.BiConsumer;

/* JADX INFO: loaded from: classes.dex */
public class SscNetConnection implements ISscNetConnection {
    private IDcNetWatcher.Listener mNetWatcherListener;
    protected final int mSlotId;
    protected Handler mSscTransactionHandler = null;
    protected Handler mSscNetConnectionHandler = null;
    protected EApnType mApnType = null;
    protected int mConnectionInactivityTimer = 120000;
    private final IApn.Listener mApnListener = new ApnListener();
    protected LinkedHashMap mTimerIdTable = new LinkedHashMap();
    private final TimerInterface.Listener mTimerListener = new AnonymousClass1();

    /* JADX INFO: renamed from: com.android.imsstack.enabler.ssc.SscNetConnection$1, reason: invalid class name */
    class AnonymousClass1 implements TimerInterface.Listener {
        AnonymousClass1() {
        }

        @Override // com.android.imsstack.core.agents.TimerInterface.Listener
        public void onTimerExpired(final long j) {
            Handler handler = SscNetConnection.this.mSscNetConnectionHandler;
            if (handler != null) {
                handler.post(new Runnable() { // from class: com.android.imsstack.enabler.ssc.SscNetConnection$1$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onTimerExpired$1(j);
                    }
                });
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onTimerExpired$1(final long j) {
            SscNetConnection.this.mTimerIdTable.forEach(new BiConsumer() { // from class: com.android.imsstack.enabler.ssc.SscNetConnection$1$$ExternalSyntheticLambda1
                @Override // java.util.function.BiConsumer
                public final void accept(Object obj, Object obj2) {
                    this.f$0.lambda$onTimerExpired$0(j, (Integer) obj, (Long) obj2);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onTimerExpired$0(long j, Integer num, Long l) {
            if (j == l.longValue()) {
                SscNetConnection.this.mSscNetConnectionHandler.sendEmptyMessage(num.intValue());
            }
        }
    }

    protected SscNetConnection(int i) {
        this.mSlotId = i;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public void init(EApnType eApnType) {
        IDcNetWatcher iDcNetWatcher;
        this.mApnType = eApnType;
        HandlerThread handlerThread = new HandlerThread("SscNetConnectionHandler");
        handlerThread.start();
        this.mSscNetConnectionHandler = new SscNetConnectionHandler(handlerThread.getLooper());
        Object[] objArr = 0;
        if (this.mNetWatcherListener == null && (iDcNetWatcher = (IDcNetWatcher) DcFactory.getDcAgent(IDcNetWatcher.class, this.mSlotId)) != null) {
            NetWatcherListener netWatcherListener = new NetWatcherListener();
            this.mNetWatcherListener = netWatcherListener;
            iDcNetWatcher.addListener(netWatcherListener);
        }
        if (this.mApnType != null) {
            IDcApn iDcApn = (IDcApn) DcFactory.getDcAgent(IDcApn.class, this.mSlotId);
            IApn apnControl = iDcApn != null ? iDcApn.getApnControl(this.mApnType.getType()) : null;
            if (apnControl != null) {
                apnControl.addListener(this.mApnListener);
            }
        }
        this.mConnectionInactivityTimer = SscConfig.getXcapApnInactivityTimer(this.mSlotId);
    }

    @Override // com.android.imsstack.enabler.ssc.ISscNetConnection
    public void cleanup() {
        ImsLog.d(this.mSlotId, "cleanup");
        disconnect();
        if (this.mApnType != null) {
            IDcApn iDcApn = (IDcApn) DcFactory.getDcAgent(IDcApn.class, this.mSlotId);
            IApn apnControl = iDcApn != null ? iDcApn.getApnControl(this.mApnType.getType()) : null;
            if (apnControl != null) {
                apnControl.removeListener(this.mApnListener);
            }
        }
        if (this.mNetWatcherListener != null) {
            IDcNetWatcher iDcNetWatcher = (IDcNetWatcher) DcFactory.getDcAgent(IDcNetWatcher.class, this.mSlotId);
            if (iDcNetWatcher != null) {
                iDcNetWatcher.removeListener(this.mNetWatcherListener);
            }
            this.mNetWatcherListener = null;
        }
        Handler handler = this.mSscNetConnectionHandler;
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
            this.mSscNetConnectionHandler.getLooper().quit();
            this.mSscNetConnectionHandler = null;
        }
    }

    @Override // com.android.imsstack.enabler.ssc.ISscNetConnection
    public boolean isConnected() {
        int iConvertFromTMtoImsType;
        EApnType eApnType = this.mApnType;
        int i = this.mSlotId;
        if (eApnType == null) {
            ImsLog.e(i, "mApnType is null");
            return false;
        }
        IDcApn iDcApn = (IDcApn) DcFactory.getDcAgent(IDcApn.class, i);
        if (iDcApn != null) {
            iConvertFromTMtoImsType = iDcApn.getDataState(this.mApnType.getType());
        } else {
            iConvertFromTMtoImsType = EDataState.convertFromTMtoImsType(0);
        }
        EDataState eDataStateConvertIntTypeToEnum = EDataState.convertIntTypeToEnum(iConvertFromTMtoImsType);
        ImsLog.i(this.mSlotId, "ApnType : " + this.mApnType.getType() + ", DataState : " + eDataStateConvertIntTypeToEnum + ", NetworkTye : " + getNetworkType());
        return eDataStateConvertIntTypeToEnum == EDataState.DATA_STATE_CONNECTED;
    }

    @Override // com.android.imsstack.enabler.ssc.ISscNetConnection
    public boolean connect(long j) {
        if (j <= 0) {
            ImsLog.e(this.mSlotId, "invalid timeoutMs : " + j);
            return false;
        }
        if (this.mApnType == null) {
            ImsLog.e(this.mSlotId, "mApnType is null");
            return false;
        }
        boolean zIsConnected = isConnected();
        int i = this.mSlotId;
        if (zIsConnected) {
            ImsLog.e(i, "PDN is already connected");
            return true;
        }
        IDcApn iDcApn = (IDcApn) DcFactory.getDcAgent(IDcApn.class, i);
        if (iDcApn == null) {
            ImsLog.e(this.mSlotId, "dcApn is null");
            return false;
        }
        if (!iDcApn.connect(this.mApnType.getType())) {
            return false;
        }
        startTimer(1002, j);
        return true;
    }

    public void disconnect() {
        ImsLog.d(this.mSlotId, "");
        stopTimer(1002);
        stopTimer(1004);
        EApnType eApnType = this.mApnType;
        EApnType eApnType2 = EApnType.XCAP;
        int i = this.mSlotId;
        if (eApnType != eApnType2) {
            ImsLog.e(i, "Don't need to disconnect unless XCAP APN");
            return;
        }
        IDcApn iDcApn = (IDcApn) DcFactory.getDcAgent(IDcApn.class, i);
        if (iDcApn != null) {
            iDcApn.disconnect(this.mApnType.getType());
        }
    }

    @Override // com.android.imsstack.enabler.ssc.ISscNetConnection
    public int getNetworkType() {
        IDcApn iDcApn = (IDcApn) DcFactory.getDcAgent(IDcApn.class, this.mSlotId);
        if ((iDcApn != null ? iDcApn.getIpcanCategory(this.mApnType.getType()) : 0) == 1) {
            return 18;
        }
        IDcNetWatcher iDcNetWatcher = (IDcNetWatcher) DcFactory.getDcAgent(IDcNetWatcher.class, this.mSlotId);
        if (iDcNetWatcher != null) {
            return iDcNetWatcher.getNetworkType();
        }
        return 0;
    }

    @Override // com.android.imsstack.enabler.ssc.ISscNetConnection
    public void setCallbackHandler(Handler handler) {
        this.mSscTransactionHandler = handler;
    }

    @Override // com.android.imsstack.enabler.ssc.ISscNetConnection
    public void refreshConnectionTimer() {
        ImsLog.d(this.mSlotId, "");
        startTimer(1004, this.mConnectionInactivityTimer);
    }

    protected TimerInterface getTimerInterface() {
        return (TimerInterface) AgentFactory.getInstance().getAgent(TimerInterface.class);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startTimer(int i, long j) {
        ImsLog.d(this.mSlotId, "EventNumber : " + i + ", Time : " + j);
        TimerInterface timerInterface = getTimerInterface();
        if (timerInterface == null) {
            ImsLog.e(this.mSlotId, "TimerInterface is null");
            return;
        }
        long jStartTimer = timerInterface.startTimer(j, this.mTimerListener);
        if (jStartTimer == -1) {
            ImsLog.e(this.mSlotId, "Starting a timer failed");
            return;
        }
        if (this.mTimerIdTable.containsKey(Integer.valueOf(i))) {
            ImsLog.d(this.mSlotId, "Restart Timer with Event " + i);
            stopTimer(i);
            this.mTimerIdTable.remove(Integer.valueOf(i));
        }
        this.mTimerIdTable.put(Integer.valueOf(i), Long.valueOf(jStartTimer));
        ImsLog.d(this.mSlotId, i + " timer is started - tid[" + jStartTimer + "], duration[" + j + "]");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopTimer(int i) {
        ImsLog.d(this.mSlotId, "EventNumber : " + i);
        Long l = (Long) this.mTimerIdTable.get(Integer.valueOf(i));
        if (l == null) {
            return;
        }
        TimerInterface timerInterface = getTimerInterface();
        if (timerInterface != null) {
            timerInterface.stopTimer(l.longValue());
        }
        this.mTimerIdTable.remove(Integer.valueOf(i));
    }

    final class ApnListener implements IApn.Listener {
        private ApnListener() {
        }

        @Override // com.android.imsstack.core.agents.dcmif.IApn.Listener
        public void onIpcanCategoryChanged(int i, int i2) {
            ImsLog.d(SscNetConnection.this.mSlotId, "IPCAN changed : " + i2);
            Handler handler = SscNetConnection.this.mSscTransactionHandler;
            if (handler != null) {
                handler.sendEmptyMessage(2003);
            }
        }
    }

    final class NetWatcherListener implements IDcNetWatcher.Listener {
        private NetWatcherListener() {
        }

        @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher.Listener
        public void onDataConnectionStateChanged(EApnType eApnType, EDataState eDataState) {
            SscNetConnection sscNetConnection = SscNetConnection.this;
            if (sscNetConnection.mSscTransactionHandler != null) {
                Message.obtain(sscNetConnection.mSscNetConnectionHandler, 1001, eApnType.getType(), eDataState.getState()).sendToTarget();
            }
        }

        @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher.Listener
        public void onPdnConnectionFailed(EApnType eApnType, int i) {
            SscNetConnection sscNetConnection = SscNetConnection.this;
            if (sscNetConnection.mSscTransactionHandler != null) {
                Message.obtain(sscNetConnection.mSscNetConnectionHandler, 1003, eApnType.getType(), i).sendToTarget();
            }
        }
    }

    final class SscNetConnectionHandler extends Handler {
        SscNetConnectionHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            SscNetConnection sscNetConnection = SscNetConnection.this;
            if (message == null) {
                ImsLog.e(sscNetConnection.mSlotId, "msg is null");
            }
            ImsLog.d(sscNetConnection.mSlotId, "received a message[" + message.what + "]");
            switch (message.what) {
                case 1001:
                    proc_dataStateChanged(message);
                    break;
                case 1002:
                    proc_connectionTimeout();
                    break;
                case 1003:
                    proc_connectionFailed(message);
                    break;
                case 1004:
                    proc_connectionTimerExpired();
                    break;
            }
        }

        private void proc_dataStateChanged(Message message) {
            EApnType eApnType = SscNetConnection.this.mApnType;
            if (eApnType == null || eApnType.getType() != message.arg1) {
                return;
            }
            EDataState eDataStateConvertIntTypeToEnum = EDataState.convertIntTypeToEnum(message.arg2);
            ImsLog.i(SscNetConnection.this.mSlotId, "apnType[" + SscNetConnection.this.mApnType + "], state[" + eDataStateConvertIntTypeToEnum + "]");
            if (eDataStateConvertIntTypeToEnum == EDataState.DATA_STATE_CONNECTED) {
                SscNetConnection.this.stopTimer(1002);
                SscNetConnection sscNetConnection = SscNetConnection.this;
                sscNetConnection.startTimer(1004, sscNetConnection.mConnectionInactivityTimer);
                Handler handler = SscNetConnection.this.mSscTransactionHandler;
                if (handler != null) {
                    handler.sendEmptyMessage(2001);
                    return;
                }
                return;
            }
            if (eDataStateConvertIntTypeToEnum == EDataState.DATA_STATE_DISCONNECTED) {
                SscNetConnection.this.startTimer(1004, 1000L);
                Handler handler2 = SscNetConnection.this.mSscTransactionHandler;
                if (handler2 != null) {
                    handler2.sendEmptyMessage(2002);
                }
            }
        }

        private void proc_connectionFailed(Message message) {
            EApnType eApnType = SscNetConnection.this.mApnType;
            EApnType eApnType2 = EApnType.XCAP;
            if (eApnType == eApnType2 && message.arg1 == eApnType2.getType()) {
                ImsLog.d(SscNetConnection.this.mSlotId, "smCause : " + message.arg2);
                SscServiceStateAgent.getInstance().setPdnConnectionFailed(SscNetConnection.this.mSlotId, message.arg2);
                Handler handler = SscNetConnection.this.mSscTransactionHandler;
                if (handler != null) {
                    handler.sendEmptyMessage(1003);
                }
                SscNetConnection.this.disconnect();
            }
        }

        private void proc_connectionTimeout() {
            SscServiceStateAgent.getInstance().setPdnConnectionTimeout(SscNetConnection.this.mSlotId, true);
            Handler handler = SscNetConnection.this.mSscTransactionHandler;
            if (handler != null) {
                handler.sendEmptyMessage(1002);
            }
            SscNetConnection.this.disconnect();
        }

        private void proc_connectionTimerExpired() {
            SscNetConnection.this.disconnect();
        }
    }
}
