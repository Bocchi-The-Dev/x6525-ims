package com.android.imsstack.core.agents.dcm;

import android.content.Context;
import android.os.Message;
import com.android.imsstack.core.agents.MsgProcInterface;
import com.android.imsstack.core.agents.dcmif.EApnReqState;
import com.android.imsstack.core.agents.dcmif.EApnType;
import com.android.imsstack.core.agents.dcmif.EDataState;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.core.agents.dcmif.IDcSettings;
import com.android.imsstack.core.agents.dcmif.IDcUtils;
import com.android.imsstack.enabler.mtc.Call;
import com.android.imsstack.internal.enabler.MtcCallRegistry;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public final class ApnEmergency extends Apn {
    private IDcUtils mDcUtils;
    boolean mIsWaitForTransportChange;
    final MtcCallRegistryListener mMtcCallRegistryListener;

    public ApnEmergency(Context context, int i) {
        super(context, i, EApnType.EMERGENCY);
        this.mIsWaitForTransportChange = false;
        MtcCallRegistryListener mtcCallRegistryListener = new MtcCallRegistryListener();
        this.mMtcCallRegistryListener = mtcCallRegistryListener;
        this.mDcUtils = (IDcUtils) DcFactory.getDcAgent(IDcUtils.class, i);
        registerHandler(101, new HandleNetworkAvailable());
        registerHandler(107, new HandleNetworkLost());
        registerHandler(1001, new HandleIpChanged());
        registerHandler(1006, new HandleDataConnectionFailed());
        registerHandler(1008, new HandleDelayedDisconnect());
        registerHandler(1009, new HandleCallCreated());
        registerHandler(1010, new HandleCallDestroyed());
        MtcCallRegistry.getInstance(this.mSlotId).addListener(mtcCallRegistryListener);
    }

    @Override // com.android.imsstack.core.agents.dcm.Apn, com.android.imsstack.core.agents.dcmif.IApn
    public void cleanup() {
        MtcCallRegistry.getInstance(this.mSlotId).removeListener(this.mMtcCallRegistryListener);
        this.mIsWaitForTransportChange = false;
        super.cleanup();
    }

    @Override // com.android.imsstack.core.agents.dcm.Apn, com.android.imsstack.core.agents.dcmif.IApn
    public boolean connect() {
        this.mIsWaitForTransportChange = false;
        removeMessages(1008);
        EApnReqState eApnReqState = this.mAPNState;
        EApnReqState eApnReqState2 = EApnReqState.APN_REQUEST_DONE;
        if (eApnReqState == eApnReqState2) {
            ImsLog.w(this.mSlotId, "request is already done");
            return true;
        }
        IDcNetWatcher iDcNetWatcher = this.mDcNetWatcher;
        if (iDcNetWatcher != null) {
            iDcNetWatcher.clearNetworkRegistrationRejectCause();
        }
        setApnReqState(eApnReqState2);
        requestNetwork();
        setDataState(1);
        return true;
    }

    @Override // com.android.imsstack.core.agents.dcm.Apn, com.android.imsstack.core.agents.dcmif.IApn
    public boolean disconnect() {
        if (this.mAPNState != EApnReqState.APN_REQUEST_DONE) {
            ImsLog.w(this.mSlotId, "request is not done");
            return false;
        }
        if (this.mIsWaitForTransportChange) {
            ImsLog.w(this.mSlotId, "wait for transport change before disconnect");
            if (!hasMessages(1008)) {
                sendEmptyMessageDelayed(1008, 1000L);
            }
            return true;
        }
        releaseNetwork();
        setDataState(0);
        setApnReqState(EApnReqState.APN_REQUEST_IDLE);
        if (isConnected()) {
            sendDataStateUpdateMessage(this.mType, EDataState.DATA_STATE_DISCONNECTED);
        }
        return true;
    }

    @Override // com.android.imsstack.core.agents.dcm.Apn, com.android.imsstack.core.agents.dcmif.IApn
    public String getApn() {
        String str = this.mApnString;
        return str != null ? str : super.getApn();
    }

    public class MtcCallRegistryListener implements MtcCallRegistry.Listener {
        protected MtcCallRegistryListener() {
        }

        @Override // com.android.imsstack.internal.enabler.MtcCallRegistry.Listener
        public void onCallCreated(Call call) {
            if (call.getCallExtraBoolean("e_call", false) && ApnEmergency.this.getDataState() == 2) {
                ApnEmergency apnEmergency = ApnEmergency.this;
                apnEmergency.sendMessage(apnEmergency.obtainMessage(1009, Boolean.valueOf(call.getCallExtraBoolean("wifi_e_call", false))));
            }
        }

        @Override // com.android.imsstack.internal.enabler.MtcCallRegistry.Listener
        public void onCallDestroyed(Call call) {
            if (call.getCallExtraBoolean("e_call", false)) {
                ApnEmergency apnEmergency = ApnEmergency.this;
                apnEmergency.sendMessage(apnEmergency.obtainMessage(1010));
            }
        }
    }

    final class HandleNetworkAvailable implements MsgProcInterface {
        private HandleNetworkAvailable() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            ApnEmergency apnEmergency = ApnEmergency.this;
            if (apnEmergency.mAPNState != EApnReqState.APN_REQUEST_DONE) {
                ImsLog.w(apnEmergency.mSlotId, "apn is not requested, ignore event");
                return;
            }
            apnEmergency.mIsWaitForTransportChange = false;
            apnEmergency.removeMessages(1008);
            ApnEmergency apnEmergency2 = ApnEmergency.this;
            if (apnEmergency2.mDataState != 2 && apnEmergency2.mDcUtils != null) {
                ApnEmergency.this.mDcUtils.updateAllCellInfoForcinglyOnLimitedServiceState();
            }
            ApnEmergency apnEmergency3 = ApnEmergency.this;
            if (apnEmergency3.mDataState != 2) {
                ImsLog.i(apnEmergency3.mSlotId, "data state :: " + ApnEmergency.this.mDataState + " >> 2, apn string = " + ApnEmergency.this.mApnString + ", network type = " + ApnEmergency.this.mNetworkType);
                ApnEmergency.this.setDataState(2);
                ApnEmergency apnEmergency4 = ApnEmergency.this;
                apnEmergency4.sendDataStateUpdateMessage(apnEmergency4.mType, EDataState.DATA_STATE_CONNECTED);
            }
        }
    }

    final class HandleNetworkLost implements MsgProcInterface {
        private HandleNetworkLost() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            ApnEmergency apnEmergency = ApnEmergency.this;
            if (apnEmergency.mAPNState != EApnReqState.APN_REQUEST_DONE) {
                ImsLog.w(apnEmergency.mSlotId, "apn is not requested");
                return;
            }
            if (apnEmergency.mDataState != 0) {
                ImsLog.i(apnEmergency.mSlotId, "data state :: " + ApnEmergency.this.mDataState + " >> 0");
                ApnEmergency.this.setDataState(0);
                IDcSettings iDcSettings = ApnEmergency.this.mDcSettings;
                if (iDcSettings != null && !iDcSettings.isEmergencyCallbackModeSupported()) {
                    ImsLog.d(ApnEmergency.this.mSlotId, "network release due to not support ECBM");
                    ApnEmergency.this.disconnect();
                }
                ApnEmergency apnEmergency2 = ApnEmergency.this;
                apnEmergency2.sendDataStateUpdateMessage(apnEmergency2.mType, EDataState.DATA_STATE_DISCONNECTED);
            }
        }
    }

    final class HandleIpChanged implements MsgProcInterface {
        private HandleIpChanged() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            ImsLog.i(ApnEmergency.this.mSlotId, "ip is changed");
            if (ApnEmergency.this.getDataState() != 2) {
                return;
            }
            boolean zIsIpChanged = ApnEmergency.this.isIpChanged();
            ApnEmergency apnEmergency = ApnEmergency.this;
            if (!zIsIpChanged) {
                ImsLog.i(apnEmergency.mSlotId, "ip is changed but ip address is same");
            } else {
                apnEmergency.sendDataStateUpdateMessage(apnEmergency.mType, EDataState.DATA_STATE_IP_CHANGED);
            }
        }
    }

    final class HandleDataConnectionFailed implements MsgProcInterface {
        private HandleDataConnectionFailed() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            Object obj;
            IDcNetWatcher iDcNetWatcher;
            if (message == null || (obj = message.obj) == null) {
                return;
            }
            ApnEmergency apnEmergency = ApnEmergency.this;
            if (apnEmergency.mAPNState != EApnReqState.APN_REQUEST_DONE) {
                ImsLog.w("apn is not requested, ignore event");
                return;
            }
            if (apnEmergency.mDcSettings != null) {
                int iIntValue = ((Integer) obj).intValue();
                ApnEmergency apnEmergency2 = ApnEmergency.this;
                if (apnEmergency2.mDcSettings.isCrossStackRedialCause(apnEmergency2.mType, iIntValue)) {
                    ApnEmergency apnEmergency3 = ApnEmergency.this;
                    apnEmergency3.sendDataStateUpdateMessage(apnEmergency3.mType, EDataState.DATA_STATE_CONNECT_FAILED);
                    return;
                }
                if (iIntValue == 65535 && (iDcNetWatcher = ApnEmergency.this.mDcNetWatcher) != null) {
                    int networkRegistrationRejectCause = iDcNetWatcher.getNetworkRegistrationRejectCause();
                    ApnEmergency apnEmergency4 = ApnEmergency.this;
                    if (apnEmergency4.mDcSettings.isCrossStackRedialCause(apnEmergency4.mType, networkRegistrationRejectCause)) {
                        ImsLog.d(ApnEmergency.this.mSlotId, "nwRejectCause : " + networkRegistrationRejectCause);
                        ApnEmergency apnEmergency5 = ApnEmergency.this;
                        apnEmergency5.sendDataStateUpdateMessage(apnEmergency5.mType, EDataState.DATA_STATE_CONNECT_FAILED);
                        return;
                    }
                }
            }
            ApnEmergency apnEmergency6 = ApnEmergency.this;
            apnEmergency6.sendDataStateUpdateMessage(apnEmergency6.mType, EDataState.DATA_STATE_DISCONNECTED);
        }
    }

    final class HandleDelayedDisconnect implements MsgProcInterface {
        private HandleDelayedDisconnect() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            ImsLog.i(ApnEmergency.this.mSlotId, "handle delayed disconnect");
            ApnEmergency apnEmergency = ApnEmergency.this;
            apnEmergency.mIsWaitForTransportChange = false;
            apnEmergency.disconnect();
        }
    }

    final class HandleCallCreated implements MsgProcInterface {
        private HandleCallCreated() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            Object obj;
            if (message == null || (obj = message.obj) == null) {
                return;
            }
            boolean zBooleanValue = ((Boolean) obj).booleanValue();
            ApnEmergency apnEmergency = ApnEmergency.this;
            apnEmergency.mIsWaitForTransportChange = zBooleanValue != apnEmergency.mIpcanCategory;
            int i = apnEmergency.mSlotId;
            StringBuilder sb = new StringBuilder("Telephony selected: ");
            sb.append(zBooleanValue ? "WLAN" : "WWAN");
            sb.append(", Wait for change: ");
            sb.append(ApnEmergency.this.mIsWaitForTransportChange);
            ImsLog.i(i, sb.toString());
        }
    }

    final class HandleCallDestroyed implements MsgProcInterface {
        private HandleCallDestroyed() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            ApnEmergency apnEmergency = ApnEmergency.this;
            apnEmergency.mIsWaitForTransportChange = false;
            if (apnEmergency.hasMessages(1008)) {
                ApnEmergency.this.removeMessages(1008);
                ApnEmergency.this.disconnect();
            }
        }
    }
}
