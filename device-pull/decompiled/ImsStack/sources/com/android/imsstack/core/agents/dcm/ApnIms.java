package com.android.imsstack.core.agents.dcm;

import android.content.Context;
import android.os.Message;
import com.android.imsstack.base.DeviceConfig;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.MsgProcInterface;
import com.android.imsstack.core.agents.SubsInfoInterface;
import com.android.imsstack.core.agents.dcmif.EApnReqState;
import com.android.imsstack.core.agents.dcmif.EApnType;
import com.android.imsstack.core.agents.dcmif.EDataState;
import com.android.imsstack.core.agents.dcmif.IApn;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.core.agents.dcmif.IDcSettings;
import com.android.imsstack.util.ImsLog;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public final class ApnIms extends Apn {
    private DefaultNetworkCallback mDefaultNetworkCallback;
    boolean mIsCellularDefaultNetwork;
    boolean mIsConnectedOverCrossSim;

    public ApnIms(Context context, int i) {
        super(context, i, EApnType.IMS);
        this.mIsCellularDefaultNetwork = false;
        this.mIsConnectedOverCrossSim = false;
        this.mDefaultNetworkCallback = null;
        registerHandler(101, new HandleNetworkAvailable());
        registerHandler(107, new HandleNetworkLost());
        registerHandler(1001, new HandleIpChanged());
        registerHandler(1002, new HandlePcscfChanged());
        registerHandler(1006, new HandleDataConnectionFailed());
        registerHandler(1007, new HandleDefaultNetworkStatusChanged());
        registerConfigListener();
        registerSystemDefaultNetworkCallback();
    }

    @Override // com.android.imsstack.core.agents.dcm.Apn, com.android.imsstack.core.agents.dcmif.IApn
    public void cleanup() {
        ImsLog.d(this.mSlotId, "clean up");
        unregisterSystemDefaultNetworkCallback();
        super.cleanup();
    }

    @Override // com.android.imsstack.core.agents.dcm.Apn, com.android.imsstack.core.agents.dcmif.IApn
    public boolean connect() {
        synchronized (this) {
            try {
                SubsInfoInterface subsInfoInterface = (SubsInfoInterface) AgentFactory.getInstance().getAgent(SubsInfoInterface.class, this.mSlotId);
                if (subsInfoInterface != null && !subsInfoInterface.isImsEnabled()) {
                    ImsLog.w(this.mSlotId, "ims is off");
                    return false;
                }
                EApnReqState eApnReqState = this.mAPNState;
                EApnReqState eApnReqState2 = EApnReqState.APN_REQUEST_DONE;
                if (eApnReqState == eApnReqState2) {
                    ImsLog.i(this.mSlotId, "apn request is already done");
                    return true;
                }
                setApnReqState(eApnReqState2);
                requestNetwork();
                setDataState(1);
                return true;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.android.imsstack.core.agents.dcm.Apn, com.android.imsstack.core.agents.dcmif.IApn
    public boolean disconnect() {
        synchronized (this) {
            try {
                if (this.mAPNState != EApnReqState.APN_REQUEST_DONE) {
                    ImsLog.w(this.mSlotId, "apn request is not done");
                    return false;
                }
                releaseNetwork();
                setApnReqState(EApnReqState.APN_REQUEST_IDLE);
                if (this.mDataState != 0) {
                    ImsLog.w(this.mSlotId, "data state :: " + this.mDataState + " >> 0");
                    setDataState(0);
                }
                sendDataStateUpdateMessage(this.mType, EDataState.DATA_STATE_DISCONNECTED);
                return true;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.android.imsstack.core.agents.dcm.Apn, com.android.imsstack.core.agents.dcmif.IApn
    public String getApn() {
        String str = this.mApnString;
        return str != null ? str : super.getApn();
    }

    @Override // com.android.imsstack.core.agents.dcm.Apn
    protected void handleCarrierConfigChanged(int i, int i2) {
        super.handleCarrierConfigChanged(i, i2);
        if (this.mSlotId != i) {
            return;
        }
        unregisterSystemDefaultNetworkCallback();
        registerSystemDefaultNetworkCallback();
    }

    @Override // com.android.imsstack.core.agents.dcm.Apn
    protected void updateCrossSimStatus(int i, int i2) {
        IDcNetWatcher iDcNetWatcher = this.mDcNetWatcher;
        if (iDcNetWatcher != null && !iDcNetWatcher.isCrossSimCapabilityEnabled() && !this.mIsConnectedOverCrossSim) {
            ImsLog.d(this.mSlotId, "IMS service capabilities are disabled for CrossSim");
            return;
        }
        boolean z = false;
        boolean z2 = i2 == 18;
        boolean z3 = i == 2;
        if (this.mIsCellularDefaultNetwork && z2 && z3) {
            z = true;
        }
        if (this.mIsConnectedOverCrossSim != z) {
            ImsLog.i(this.mSlotId, "Update CrossSim status from " + this.mIsConnectedOverCrossSim + " to " + z);
            this.mIsConnectedOverCrossSim = z;
            Iterator it = this.mListeners.iterator();
            while (it.hasNext()) {
                ((IApn.Listener) it.next()).onCrossSimStatusChanged(this.mIsConnectedOverCrossSim, z2);
            }
        }
    }

    void registerSystemDefaultNetworkCallback() {
        if (!DeviceConfig.isMultiSimEnabled()) {
            ImsLog.i(this.mSlotId, "MultiSim is not enabled");
            return;
        }
        IDcSettings iDcSettings = this.mDcSettings;
        if (iDcSettings == null || !iDcSettings.isCrossSimEnabledByPlatform()) {
            ImsLog.i(this.mSlotId, "CrossSim is not enabled");
            return;
        }
        DefaultNetworkCallback defaultNetworkCallback = this.mDefaultNetworkCallback;
        int i = this.mSlotId;
        if (defaultNetworkCallback != null) {
            ImsLog.i(i, "Default network callback already has been registered");
            return;
        }
        ImsLog.i(i, "registerSystemDefaultNetworkCallback");
        SystemServiceProxy.ConnectivityManagerProxy connectivityManagerProxy = Apn.getConnectivityManagerProxy();
        DefaultNetworkCallback defaultNetworkCallback2 = new DefaultNetworkCallback(this.mSlotId, this);
        this.mDefaultNetworkCallback = defaultNetworkCallback2;
        try {
            connectivityManagerProxy.registerSystemDefaultNetworkCallback(defaultNetworkCallback2, this);
        } catch (RuntimeException e) {
            ImsLog.e(this.mSlotId, "registerSystemDefaultNetworkCallback: " + e.getMessage());
            this.mDefaultNetworkCallback = null;
        }
    }

    void unregisterSystemDefaultNetworkCallback() {
        DefaultNetworkCallback defaultNetworkCallback = this.mDefaultNetworkCallback;
        int i = this.mSlotId;
        if (defaultNetworkCallback == null) {
            ImsLog.i(i, "Default network callback has been not registered");
            return;
        }
        ImsLog.i(i, "unregisterSystemDefaultNetworkCallback");
        try {
            Apn.getConnectivityManagerProxy().unregisterNetworkCallback(this.mDefaultNetworkCallback);
        } catch (RuntimeException e) {
            ImsLog.e(this.mSlotId, "unregisterSystemDefaultNetworkCallback: " + e.getMessage());
        }
        this.mDefaultNetworkCallback = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean shouldDisableN1Mode() {
        return this.mDcSettings.disableN1ModeOnImsPduEstablishFailure() && this.mDcNetWatcher.getNetworkType() == 20;
    }

    final class HandleNetworkAvailable implements MsgProcInterface {
        private HandleNetworkAvailable() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            ApnIms apnIms = ApnIms.this;
            if (apnIms.mAPNState != EApnReqState.APN_REQUEST_DONE) {
                ImsLog.w(apnIms.mSlotId, "apn is not requested, ignore event");
                return;
            }
            if (apnIms.mDataState != 2) {
                ImsLog.w(apnIms.mSlotId, "data state :: " + ApnIms.this.mDataState + " >> 2, apn string = " + ApnIms.this.mApnString + ", network type = " + ApnIms.this.mNetworkType);
                ApnIms.this.setDataState(2);
                ApnIms apnIms2 = ApnIms.this;
                apnIms2.sendDataStateUpdateMessage(apnIms2.mType, EDataState.DATA_STATE_CONNECTED);
            }
        }
    }

    final class HandleNetworkLost implements MsgProcInterface {
        private HandleNetworkLost() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            ApnIms apnIms = ApnIms.this;
            if (apnIms.mAPNState != EApnReqState.APN_REQUEST_DONE) {
                ImsLog.w(apnIms.mSlotId, "apn is not requested");
                ApnIms apnIms2 = ApnIms.this;
                if (apnIms2.mDataState != 2) {
                    ImsLog.w(apnIms2.mSlotId, "data is not connected");
                    return;
                }
            }
            ApnIms apnIms3 = ApnIms.this;
            if (apnIms3.mDataState != 0) {
                ImsLog.i(apnIms3.mSlotId, "data state :: " + ApnIms.this.mDataState + " >> 0");
                ApnIms.this.setDataState(0);
                ApnIms apnIms4 = ApnIms.this;
                apnIms4.sendDataStateUpdateMessage(apnIms4.mType, EDataState.DATA_STATE_DISCONNECTED);
            }
        }
    }

    final class HandleIpChanged implements MsgProcInterface {
        private HandleIpChanged() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            ImsLog.i(ApnIms.this.mSlotId, "ip is changed");
            if (ApnIms.this.getDataState() != 2) {
                return;
            }
            boolean zIsIpChanged = ApnIms.this.isIpChanged();
            ApnIms apnIms = ApnIms.this;
            if (!zIsIpChanged) {
                ImsLog.i(apnIms.mSlotId, "ip is changed but ip address is same");
            } else {
                apnIms.sendDataStateUpdateMessage(apnIms.mType, EDataState.DATA_STATE_IP_CHANGED);
            }
        }
    }

    final class HandlePcscfChanged implements MsgProcInterface {
        private HandlePcscfChanged() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            ImsLog.i(ApnIms.this.mSlotId, "PCSCF address is changed");
            ApnIms apnIms = ApnIms.this;
            apnIms.sendDataStateUpdateMessage(apnIms.mType, EDataState.DATA_STATE_PCSCF_CHANGED);
        }
    }

    final class HandleDataConnectionFailed implements MsgProcInterface {
        private HandleDataConnectionFailed() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            Object obj;
            ImsLog.d(ApnIms.this.mSlotId, "");
            if (message == null || (obj = message.obj) == null) {
                return;
            }
            if (ApnIms.this.mAPNState != EApnReqState.APN_REQUEST_DONE) {
                ImsLog.w("apn is not requested, ignore event");
                return;
            }
            int iIntValue = ((Integer) obj).intValue();
            ApnIms apnIms = ApnIms.this;
            IDcSettings iDcSettings = apnIms.mDcSettings;
            if (iDcSettings != null) {
                if (iDcSettings.isPermanentFailure(apnIms.mType, iIntValue) || ApnIms.this.shouldDisableN1Mode()) {
                    ApnIms apnIms2 = ApnIms.this;
                    apnIms2.sendDataStateUpdateMessage(apnIms2.mType, EDataState.DATA_STATE_CONNECT_FAILED);
                }
            }
        }
    }

    final class HandleDefaultNetworkStatusChanged implements MsgProcInterface {
        private HandleDefaultNetworkStatusChanged() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            Object obj;
            ImsLog.d(ApnIms.this.mSlotId, "");
            if (message == null || (obj = message.obj) == null) {
                return;
            }
            boolean zBooleanValue = ((Boolean) obj).booleanValue();
            ApnIms apnIms = ApnIms.this;
            if (apnIms.mIsCellularDefaultNetwork != zBooleanValue) {
                apnIms.mIsCellularDefaultNetwork = zBooleanValue;
                apnIms.updateCrossSimStatus(apnIms.mPreciseDcState, apnIms.mNetworkType);
            }
        }
    }
}
