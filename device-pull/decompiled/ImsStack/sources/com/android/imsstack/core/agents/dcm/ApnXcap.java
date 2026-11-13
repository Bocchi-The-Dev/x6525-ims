package com.android.imsstack.core.agents.dcm;

import android.content.Context;
import android.os.Message;
import com.android.imsstack.core.agents.MsgProcInterface;
import com.android.imsstack.core.agents.dcmif.EApnReqState;
import com.android.imsstack.core.agents.dcmif.EApnType;
import com.android.imsstack.core.agents.dcmif.EDataState;
import com.android.imsstack.core.agents.dcmif.EIpVersion;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public final class ApnXcap extends Apn {
    static final int OBTAIN_IPV6_ADDRESS_DELAY_INTERVAL = 2000;

    public ApnXcap(Context context, int i) {
        super(context, i, EApnType.XCAP);
        registerHandler(101, new HandleNetworkAvailable());
        registerHandler(107, new HandleNetworkUnavailable());
        registerHandler(108, new HandleNetworkUnavailable());
        registerHandler(1001, new HandleIpChanged());
        registerHandler(1003, new HandleWaitingIpv6Address());
        registerHandler(1006, new HandleDataConnectionFailed());
    }

    @Override // com.android.imsstack.core.agents.dcm.Apn, com.android.imsstack.core.agents.dcmif.IApn
    public void cleanup() {
        super.cleanup();
    }

    @Override // com.android.imsstack.core.agents.dcm.Apn, com.android.imsstack.core.agents.dcmif.IApn
    public boolean connect() {
        EApnReqState eApnReqState = this.mAPNState;
        EApnReqState eApnReqState2 = EApnReqState.APN_REQUEST_DONE;
        if (eApnReqState == eApnReqState2) {
            ImsLog.i(this.mSlotId, "apn request is already done");
            return true;
        }
        requestNetwork();
        setApnReqState(eApnReqState2);
        setDataState(1);
        return true;
    }

    @Override // com.android.imsstack.core.agents.dcm.Apn, com.android.imsstack.core.agents.dcmif.IApn
    public boolean disconnect() {
        if (this.mAPNState != EApnReqState.APN_REQUEST_DONE) {
            ImsLog.w(this.mSlotId, "apn request is not done");
            return false;
        }
        if (hasMessages(1003)) {
            removeMessages(1003);
        }
        releaseNetwork();
        setApnReqState(EApnReqState.APN_REQUEST_IDLE);
        if (this.mDataState != 0) {
            setDataState(0);
        }
        sendDataStateUpdateMessage(this.mType, EDataState.DATA_STATE_DISCONNECTED);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean procWaitingLocalAddressForIpv6() {
        if (hasLocalAddress(EIpVersion.IPV6.getInt())) {
            return false;
        }
        if (hasMessages(1003)) {
            ImsLog.i("ipv6 is waiting");
            return true;
        }
        sendEmptyMessageDelayed(1003, 2000L);
        return true;
    }

    final class HandleNetworkAvailable implements MsgProcInterface {
        private HandleNetworkAvailable() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            ApnXcap apnXcap = ApnXcap.this;
            if (apnXcap.mAPNState != EApnReqState.APN_REQUEST_DONE) {
                ImsLog.w(apnXcap.mSlotId, "apn is not requested, ignore event");
                return;
            }
            ImsLog.i(apnXcap.mSlotId, "IP Connectivity Access Network : " + ApnXcap.this.mIpcanCategory);
            ApnXcap apnXcap2 = ApnXcap.this;
            if (apnXcap2.mApnProtocol != 0 && apnXcap2.procWaitingLocalAddressForIpv6()) {
                ImsLog.i("can't obtain IPv6, wait 2000ms");
                return;
            }
            ApnXcap apnXcap3 = ApnXcap.this;
            if (apnXcap3.mDataState != 2) {
                ImsLog.i(apnXcap3.mSlotId, "data state :: " + ApnXcap.this.mDataState + " >> 2");
                ApnXcap.this.setDataState(2);
                ApnXcap apnXcap4 = ApnXcap.this;
                apnXcap4.sendDataStateUpdateMessage(apnXcap4.mType, EDataState.DATA_STATE_CONNECTED);
            }
        }
    }

    final class HandleNetworkUnavailable implements MsgProcInterface {
        private HandleNetworkUnavailable() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            if (ApnXcap.this.hasMessages(1003)) {
                ApnXcap.this.removeMessages(1003);
            }
            ApnXcap apnXcap = ApnXcap.this;
            if (apnXcap.mDataState != 0) {
                ImsLog.i(apnXcap.mSlotId, "data state :: " + ApnXcap.this.mDataState + " >> 0");
                ApnXcap.this.setDataState(0);
                ApnXcap apnXcap2 = ApnXcap.this;
                apnXcap2.sendDataStateUpdateMessage(apnXcap2.mType, EDataState.DATA_STATE_DISCONNECTED);
                ApnXcap.this.disconnect();
            }
        }
    }

    final class HandleIpChanged implements MsgProcInterface {
        private HandleIpChanged() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            ImsLog.i(ApnXcap.this.mSlotId, "ip is changed");
            int dataState = ApnXcap.this.getDataState();
            ApnXcap apnXcap = ApnXcap.this;
            if (dataState == 2) {
                boolean zIsIpChanged = apnXcap.isIpChanged();
                ApnXcap apnXcap2 = ApnXcap.this;
                if (!zIsIpChanged) {
                    ImsLog.i(apnXcap2.mSlotId, "ip is changed but ip address is same");
                    return;
                } else {
                    apnXcap2.sendDataStateUpdateMessage(apnXcap2.mType, EDataState.DATA_STATE_IP_CHANGED);
                    return;
                }
            }
            if (apnXcap.hasMessages(1003)) {
                ApnXcap.this.removeMessages(1003);
                ApnXcap.this.setDataState(2);
                ApnXcap apnXcap3 = ApnXcap.this;
                apnXcap3.sendDataStateUpdateMessage(apnXcap3.mType, EDataState.DATA_STATE_CONNECTED);
            }
        }
    }

    final class HandleWaitingIpv6Address implements MsgProcInterface {
        private HandleWaitingIpv6Address() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            ImsLog.i(ApnXcap.this.mSlotId, "apn is delayed, data is updated");
            int dataState = ApnXcap.this.getDataState();
            ApnXcap apnXcap = ApnXcap.this;
            if (dataState == 2) {
                ImsLog.i(apnXcap.mSlotId, "apn is already connected");
                return;
            }
            apnXcap.setDataState(2);
            ApnXcap apnXcap2 = ApnXcap.this;
            apnXcap2.sendDataStateUpdateMessage(apnXcap2.mType, EDataState.DATA_STATE_CONNECTED);
        }
    }

    final class HandleDataConnectionFailed implements MsgProcInterface {
        private HandleDataConnectionFailed() {
        }

        @Override // com.android.imsstack.core.agents.MsgProcInterface
        public void procMsg(Message message) {
            Object obj;
            ImsLog.d(ApnXcap.this.mSlotId, "");
            if (message == null || (obj = message.obj) == null) {
                return;
            }
            if (ApnXcap.this.mAPNState != EApnReqState.APN_REQUEST_DONE) {
                ImsLog.w("apn is not requested, ignore event");
                return;
            }
            int iIntValue = ((Integer) obj).intValue();
            ImsLog.w(ApnXcap.this.mSlotId, "SM cause : " + iIntValue);
            ApnXcap apnXcap = ApnXcap.this;
            apnXcap.notifyPdnConnectionFailed(apnXcap.mType, iIntValue);
        }
    }
}
