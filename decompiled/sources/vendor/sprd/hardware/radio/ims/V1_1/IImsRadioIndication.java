package vendor.sprd.hardware.radio.ims.V1_1;

import android.hidl.base.V1_0.DebugInfo;
import android.hidl.base.V1_0.IBase;
import android.os.HidlSupport;
import android.os.HwBinder;
import android.os.HwBlob;
import android.os.HwParcel;
import android.os.IHwBinder;
import android.os.IHwInterface;
import android.os.NativeHandle;
import android.os.RemoteException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import vendor.sprd.hardware.radio.ims.V1_0.ImsErrorCauseInfo;
import vendor.sprd.hardware.radio.ims.V1_0.ImsNetworkInfo;
import vendor.sprd.hardware.radio.ims.V1_0.SimRefreshResult;
import vendor.sprd.hardware.radio.ims.V1_0.SuppSvcNotification;
import vendor.unisoc.hardware.radio.ims.NrQosExt;
import vendor.unisoc.hardware.radio.ims.QosFilterExt;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public interface IImsRadioIndication extends vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication {
    public static final String kInterfaceName = "vendor.sprd.hardware.radio.ims@1.1::IImsRadioIndication";

    void ImsConfigurationChangedInd(int i, SipDelegateImsConfigurationInfo sipDelegateImsConfigurationInfo) throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
    IHwBinder asBinder();

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
    void debug(NativeHandle nativeHandle, ArrayList<String> arrayList) throws RemoteException;

    void featureTagRegistrationChangedInd(int i, ArrayList<DelegateRegistrationStateInfo> arrayList) throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
    DebugInfo getDebugInfo() throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
    ArrayList<byte[]> getHashChain() throws RemoteException;

    void holdToneInd(int i, int i2) throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
    ArrayList<String> interfaceChain() throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
    String interfaceDescriptor() throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
    boolean linkToDeath(IHwBinder.DeathRecipient deathRecipient, long j) throws RemoteException;

    void notifyCapabilitiesChangedInd(int i, ArrayList<String> arrayList) throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
    void notifySyspropsChanged() throws RemoteException;

    void onImsUssd(int i, int i2, String str) throws RemoteException;

    void onRemoteCapabilitiesDemandInd(int i, String str, ArrayList<String> arrayList) throws RemoteException;

    void onResourceTerminatedInd(int i, ArrayList<TerminatedReason> arrayList) throws RemoteException;

    void onTerminatedInd(int i, String str, long j) throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
    void ping() throws RemoteException;

    void receiveSipMessageInd(int i, RcsSipMessage rcsSipMessage) throws RemoteException;

    void sendSipMessageResultInd(int i, int i2, String str, int i3) throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
    void setHALInstrumentation() throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
    boolean unlinkToDeath(IHwBinder.DeathRecipient deathRecipient) throws RemoteException;

    static IImsRadioIndication asInterface(IHwBinder binder) {
        if (binder == null) {
            return null;
        }
        IHwInterface iface = binder.queryLocalInterface(kInterfaceName);
        if (iface != null && (iface instanceof IImsRadioIndication)) {
            return (IImsRadioIndication) iface;
        }
        IImsRadioIndication proxy = new Proxy(binder);
        try {
            for (String descriptor : proxy.interfaceChain()) {
                if (descriptor.equals(kInterfaceName)) {
                    return proxy;
                }
            }
        } catch (RemoteException e) {
        }
        return null;
    }

    static IImsRadioIndication castFrom(IHwInterface iface) {
        if (iface == null) {
            return null;
        }
        return asInterface(iface.asBinder());
    }

    static IImsRadioIndication getService(String serviceName, boolean retry) throws RemoteException {
        return asInterface(HwBinder.getService(kInterfaceName, serviceName, retry));
    }

    static IImsRadioIndication getService(boolean retry) throws RemoteException {
        return getService("default", retry);
    }

    @Deprecated
    static IImsRadioIndication getService(String serviceName) throws RemoteException {
        return asInterface(HwBinder.getService(kInterfaceName, serviceName));
    }

    @Deprecated
    static IImsRadioIndication getService() throws RemoteException {
        return getService("default");
    }

    public static final class Proxy implements IImsRadioIndication {
        private IHwBinder mRemote;

        public Proxy(IHwBinder remote) {
            this.mRemote = (IHwBinder) Objects.requireNonNull(remote);
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public IHwBinder asBinder() {
            return this.mRemote;
        }

        public String toString() {
            try {
                return interfaceDescriptor() + "@Proxy";
            } catch (RemoteException e) {
                return "[class or subclass of vendor.sprd.hardware.radio.ims@1.1::IImsRadioIndication]@Proxy";
            }
        }

        public final boolean equals(Object other) {
            return HidlSupport.interfacesEqual(this, other);
        }

        public final int hashCode() {
            return asBinder().hashCode();
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void radioStateChanged(int type, int radioState) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeInt32(radioState);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(1, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void callStateChanged(int type) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(2, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void srvccStateNotify(int type, int state) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeInt32(state);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(3, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void suppSvcNotify(int type, SuppSvcNotification suppSvc) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            suppSvc.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(4, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void simRefresh(int type, SimRefreshResult refreshResult) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            refreshResult.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(5, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void ImsCallStateChanged(int type) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(6, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void ImsBearerEstablished(int type, int status) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeInt32(status);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(7, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void videoQualityInd(int type, ArrayList<Integer> data) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeInt32Vector(data);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(8, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void ImsNetworkStateChanged(int type, int status) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeInt32(status);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(9, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void ImsHandoverRequestInd(int type, int status) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeInt32(status);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(10, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void ImsHandoverStatusChanged(int type, int status) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeInt32(status);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(11, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void ImsNetworkInfoChanged(int type, ImsNetworkInfo nwInfo) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            nwInfo.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(12, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void ImsRegisterAddressChanged(int type, ArrayList<String> data) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeStringVector(data);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(13, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void ImsWifiParamInd(int type, ArrayList<Integer> data) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeInt32Vector(data);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(14, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void ImsErrorCauseInd(int type, ImsErrorCauseInfo errCauseInfo) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            errCauseInfo.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(15, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void ImsCsfbVendorCauseInd(int type, String csfbVendorCause) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeString(csfbVendorCause);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(16, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void earlyMediaInd(int type, int data) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeInt32(data);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(17, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void ImsNewSmsStatusReportInd(int type, ArrayList<Byte> pdu) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeInt8Vector(pdu);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(18, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void RttCPSCapabilityChangeInd(int type, int call_id, int status) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeInt32(call_id);
            _hidl_request.writeInt32(status);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(19, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void RttMessageReceived(int type, ArrayList<Byte> response) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeInt8Vector(response);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(20, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void voWifiAttachStateChangedInd(int type, int status) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeInt32(status);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(21, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void IMSHandoverStateChangedInd(int type, int handoverType, int status) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeInt32(handoverType);
            _hidl_request.writeInt32(status);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(22, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void airPlaneModeExitRequestInd(int type) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(23, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void volteEmergencyBearerStateChangedInd(int type, int status) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeInt32(status);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(24, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void voWifiEmergencyAttachStateChangedInd(int type, int status) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeInt32(status);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(25, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication
        public void simMgrSimStatusChangedInd(int type, int data) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeInt32(data);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(26, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication
        public void onRemoteCapabilitiesDemandInd(int type, String contactUri, ArrayList<String> remoteCapabilities) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeString(contactUri);
            _hidl_request.writeStringVector(remoteCapabilities);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(27, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication
        public void notifyCapabilitiesChangedInd(int type, ArrayList<String> pidfXmls) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeStringVector(pidfXmls);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(28, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication
        public void onResourceTerminatedInd(int type, ArrayList<TerminatedReason> uriTerminatedReasons) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            TerminatedReason.writeVectorToParcel(_hidl_request, uriTerminatedReasons);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(29, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication
        public void onTerminatedInd(int type, String reason, long retryAfterMilliseconds) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeString(reason);
            _hidl_request.writeInt64(retryAfterMilliseconds);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(30, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication
        public void sendSipMessageResultInd(int type, int delegateId, String viaBranch, int failCause) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeInt32(delegateId);
            _hidl_request.writeString(viaBranch);
            _hidl_request.writeInt32(failCause);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(31, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication
        public void receiveSipMessageInd(int type, RcsSipMessage message) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            message.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(32, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication
        public void ImsConfigurationChangedInd(int type, SipDelegateImsConfigurationInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(33, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication
        public void featureTagRegistrationChangedInd(int type, ArrayList<DelegateRegistrationStateInfo> info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            DelegateRegistrationStateInfo.writeVectorToParcel(_hidl_request, info);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(34, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication
        public void onImsUssd(int type, int modeType, String msg) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeInt32(modeType);
            _hidl_request.writeString(msg);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(35, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication
        public void holdToneInd(int type, int data) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioIndication.kInterfaceName);
            _hidl_request.writeInt32(type);
            _hidl_request.writeInt32(data);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(36, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public ArrayList<String> interfaceChain() throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IBase.kInterfaceName);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(256067662, _hidl_request, _hidl_reply, 0);
                _hidl_reply.verifySuccess();
                _hidl_request.releaseTemporaryStorage();
                ArrayList<String> _hidl_out_descriptors = _hidl_reply.readStringVector();
                return _hidl_out_descriptors;
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public void debug(NativeHandle fd, ArrayList<String> options) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IBase.kInterfaceName);
            _hidl_request.writeNativeHandle(fd);
            _hidl_request.writeStringVector(options);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(256131655, _hidl_request, _hidl_reply, 0);
                _hidl_reply.verifySuccess();
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public String interfaceDescriptor() throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IBase.kInterfaceName);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(256136003, _hidl_request, _hidl_reply, 0);
                _hidl_reply.verifySuccess();
                _hidl_request.releaseTemporaryStorage();
                String _hidl_out_descriptor = _hidl_reply.readString();
                return _hidl_out_descriptor;
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public ArrayList<byte[]> getHashChain() throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IBase.kInterfaceName);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(256398152, _hidl_request, _hidl_reply, 0);
                _hidl_reply.verifySuccess();
                _hidl_request.releaseTemporaryStorage();
                ArrayList<byte[]> _hidl_out_hashchain = new ArrayList<>();
                HwBlob _hidl_blob = _hidl_reply.readBuffer(16L);
                int _hidl_vec_size = _hidl_blob.getInt32(8L);
                HwBlob childBlob = _hidl_reply.readEmbeddedBuffer(_hidl_vec_size * 32, _hidl_blob.handle(), 0L, true);
                _hidl_out_hashchain.clear();
                for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
                    byte[] _hidl_vec_element = new byte[32];
                    long _hidl_array_offset_1 = _hidl_index_0 * 32;
                    childBlob.copyToInt8Array(_hidl_array_offset_1, _hidl_vec_element, 32);
                    _hidl_out_hashchain.add(_hidl_vec_element);
                }
                _hidl_reply.release();
                return _hidl_out_hashchain;
            } catch (Throwable th) {
                _hidl_reply.release();
                throw th;
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public void setHALInstrumentation() throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IBase.kInterfaceName);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(256462420, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public boolean linkToDeath(IHwBinder.DeathRecipient recipient, long cookie) throws RemoteException {
            return this.mRemote.linkToDeath(recipient, cookie);
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public void ping() throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IBase.kInterfaceName);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(256921159, _hidl_request, _hidl_reply, 0);
                _hidl_reply.verifySuccess();
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public DebugInfo getDebugInfo() throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IBase.kInterfaceName);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(257049926, _hidl_request, _hidl_reply, 0);
                _hidl_reply.verifySuccess();
                _hidl_request.releaseTemporaryStorage();
                DebugInfo _hidl_out_info = new DebugInfo();
                _hidl_out_info.readFromParcel(_hidl_reply);
                return _hidl_out_info;
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public void notifySyspropsChanged() throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IBase.kInterfaceName);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(257120595, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public boolean unlinkToDeath(IHwBinder.DeathRecipient recipient) throws RemoteException {
            return this.mRemote.unlinkToDeath(recipient);
        }
    }

    public static abstract class Stub extends HwBinder implements IImsRadioIndication {
        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public IHwBinder asBinder() {
            return this;
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public final ArrayList<String> interfaceChain() {
            return new ArrayList<>(Arrays.asList(IImsRadioIndication.kInterfaceName, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName, IBase.kInterfaceName));
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public void debug(NativeHandle fd, ArrayList<String> options) {
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public final String interfaceDescriptor() {
            return IImsRadioIndication.kInterfaceName;
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public final ArrayList<byte[]> getHashChain() {
            return new ArrayList<>(Arrays.asList(new byte[]{-32, -128, 22, -66, -92, 100, QosFilterExt.PROTOCOL_ESP, 48, 75, 19, -3, -77, -22, -78, -3, 100, -16, 75, -1, 102, -62, 32, -59, -83, -92, 124, -84, -8, 122, -84, 18, 6}, new byte[]{-76, -85, -25, -118, -90, 84, -38, 48, 42, 43, -30, 33, -4, -15, 46, -87, 118, 94, 30, -9, NrQosExt.FLOW_ID_RANGE_MAX, 69, QosFilterExt.PROTOCOL_ESP, 70, 21, 37, 16, 62, -56, -31, -85, -6}, new byte[]{-20, 127, -41, -98, -48, 45, -6, -123, -68, 73, -108, 38, -83, -82, 62, -66, 35, -17, 5, 36, -13, -51, 105, 87, 19, -109, 36, -72, 59, 24, -54, 76}));
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public final void setHALInstrumentation() {
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public final boolean linkToDeath(IHwBinder.DeathRecipient recipient, long cookie) {
            return true;
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public final void ping() {
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public final DebugInfo getDebugInfo() {
            DebugInfo info = new DebugInfo();
            info.pid = HidlSupport.getPidIfSharable();
            info.ptr = 0L;
            info.arch = 0;
            return info;
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public final void notifySyspropsChanged() {
            HwBinder.enableInstrumentation();
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioIndication, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication, android.hidl.base.V1_0.IBase
        public final boolean unlinkToDeath(IHwBinder.DeathRecipient recipient) {
            return true;
        }

        public IHwInterface queryLocalInterface(String descriptor) {
            if (IImsRadioIndication.kInterfaceName.equals(descriptor)) {
                return this;
            }
            return null;
        }

        public void registerAsService(String serviceName) throws RemoteException {
            registerService(serviceName);
        }

        public String toString() {
            return interfaceDescriptor() + "@Stub";
        }

        public void onTransact(int _hidl_code, HwParcel _hidl_request, HwParcel _hidl_reply, int _hidl_flags) throws RemoteException {
            switch (_hidl_code) {
                case 1:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type = _hidl_request.readInt32();
                    int radioState = _hidl_request.readInt32();
                    radioStateChanged(type, radioState);
                    return;
                case 2:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type2 = _hidl_request.readInt32();
                    callStateChanged(type2);
                    return;
                case 3:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type3 = _hidl_request.readInt32();
                    int state = _hidl_request.readInt32();
                    srvccStateNotify(type3, state);
                    return;
                case 4:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type4 = _hidl_request.readInt32();
                    SuppSvcNotification suppSvc = new SuppSvcNotification();
                    suppSvc.readFromParcel(_hidl_request);
                    suppSvcNotify(type4, suppSvc);
                    return;
                case 5:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type5 = _hidl_request.readInt32();
                    SimRefreshResult refreshResult = new SimRefreshResult();
                    refreshResult.readFromParcel(_hidl_request);
                    simRefresh(type5, refreshResult);
                    return;
                case 6:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type6 = _hidl_request.readInt32();
                    ImsCallStateChanged(type6);
                    return;
                case 7:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type7 = _hidl_request.readInt32();
                    int status = _hidl_request.readInt32();
                    ImsBearerEstablished(type7, status);
                    return;
                case 8:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type8 = _hidl_request.readInt32();
                    ArrayList<Integer> data = _hidl_request.readInt32Vector();
                    videoQualityInd(type8, data);
                    return;
                case 9:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type9 = _hidl_request.readInt32();
                    int status2 = _hidl_request.readInt32();
                    ImsNetworkStateChanged(type9, status2);
                    return;
                case 10:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type10 = _hidl_request.readInt32();
                    int status3 = _hidl_request.readInt32();
                    ImsHandoverRequestInd(type10, status3);
                    return;
                case 11:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type11 = _hidl_request.readInt32();
                    int status4 = _hidl_request.readInt32();
                    ImsHandoverStatusChanged(type11, status4);
                    return;
                case 12:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type12 = _hidl_request.readInt32();
                    ImsNetworkInfo nwInfo = new ImsNetworkInfo();
                    nwInfo.readFromParcel(_hidl_request);
                    ImsNetworkInfoChanged(type12, nwInfo);
                    return;
                case 13:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type13 = _hidl_request.readInt32();
                    ArrayList<String> data2 = _hidl_request.readStringVector();
                    ImsRegisterAddressChanged(type13, data2);
                    return;
                case 14:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type14 = _hidl_request.readInt32();
                    ArrayList<Integer> data3 = _hidl_request.readInt32Vector();
                    ImsWifiParamInd(type14, data3);
                    return;
                case 15:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type15 = _hidl_request.readInt32();
                    ImsErrorCauseInfo errCauseInfo = new ImsErrorCauseInfo();
                    errCauseInfo.readFromParcel(_hidl_request);
                    ImsErrorCauseInd(type15, errCauseInfo);
                    return;
                case 16:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type16 = _hidl_request.readInt32();
                    String csfbVendorCause = _hidl_request.readString();
                    ImsCsfbVendorCauseInd(type16, csfbVendorCause);
                    return;
                case 17:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type17 = _hidl_request.readInt32();
                    int data4 = _hidl_request.readInt32();
                    earlyMediaInd(type17, data4);
                    return;
                case 18:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type18 = _hidl_request.readInt32();
                    ArrayList<Byte> pdu = _hidl_request.readInt8Vector();
                    ImsNewSmsStatusReportInd(type18, pdu);
                    return;
                case 19:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type19 = _hidl_request.readInt32();
                    int call_id = _hidl_request.readInt32();
                    int status5 = _hidl_request.readInt32();
                    RttCPSCapabilityChangeInd(type19, call_id, status5);
                    return;
                case 20:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type20 = _hidl_request.readInt32();
                    ArrayList<Byte> response = _hidl_request.readInt8Vector();
                    RttMessageReceived(type20, response);
                    return;
                case 21:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type21 = _hidl_request.readInt32();
                    int status6 = _hidl_request.readInt32();
                    voWifiAttachStateChangedInd(type21, status6);
                    return;
                case 22:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type22 = _hidl_request.readInt32();
                    int handoverType = _hidl_request.readInt32();
                    int status7 = _hidl_request.readInt32();
                    IMSHandoverStateChangedInd(type22, handoverType, status7);
                    return;
                case 23:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type23 = _hidl_request.readInt32();
                    airPlaneModeExitRequestInd(type23);
                    return;
                case 24:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type24 = _hidl_request.readInt32();
                    int status8 = _hidl_request.readInt32();
                    volteEmergencyBearerStateChangedInd(type24, status8);
                    return;
                case 25:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type25 = _hidl_request.readInt32();
                    int status9 = _hidl_request.readInt32();
                    voWifiEmergencyAttachStateChangedInd(type25, status9);
                    return;
                case 26:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.kInterfaceName);
                    int type26 = _hidl_request.readInt32();
                    int data5 = _hidl_request.readInt32();
                    simMgrSimStatusChangedInd(type26, data5);
                    return;
                case 27:
                    _hidl_request.enforceInterface(IImsRadioIndication.kInterfaceName);
                    int type27 = _hidl_request.readInt32();
                    String contactUri = _hidl_request.readString();
                    ArrayList<String> remoteCapabilities = _hidl_request.readStringVector();
                    onRemoteCapabilitiesDemandInd(type27, contactUri, remoteCapabilities);
                    return;
                case 28:
                    _hidl_request.enforceInterface(IImsRadioIndication.kInterfaceName);
                    int type28 = _hidl_request.readInt32();
                    ArrayList<String> pidfXmls = _hidl_request.readStringVector();
                    notifyCapabilitiesChangedInd(type28, pidfXmls);
                    return;
                case 29:
                    _hidl_request.enforceInterface(IImsRadioIndication.kInterfaceName);
                    int type29 = _hidl_request.readInt32();
                    ArrayList<TerminatedReason> uriTerminatedReasons = TerminatedReason.readVectorFromParcel(_hidl_request);
                    onResourceTerminatedInd(type29, uriTerminatedReasons);
                    return;
                case 30:
                    _hidl_request.enforceInterface(IImsRadioIndication.kInterfaceName);
                    int type30 = _hidl_request.readInt32();
                    String reason = _hidl_request.readString();
                    long retryAfterMilliseconds = _hidl_request.readInt64();
                    onTerminatedInd(type30, reason, retryAfterMilliseconds);
                    return;
                case 31:
                    _hidl_request.enforceInterface(IImsRadioIndication.kInterfaceName);
                    int type31 = _hidl_request.readInt32();
                    int delegateId = _hidl_request.readInt32();
                    String viaBranch = _hidl_request.readString();
                    int failCause = _hidl_request.readInt32();
                    sendSipMessageResultInd(type31, delegateId, viaBranch, failCause);
                    return;
                case 32:
                    _hidl_request.enforceInterface(IImsRadioIndication.kInterfaceName);
                    int type32 = _hidl_request.readInt32();
                    RcsSipMessage message = new RcsSipMessage();
                    message.readFromParcel(_hidl_request);
                    receiveSipMessageInd(type32, message);
                    return;
                case 33:
                    _hidl_request.enforceInterface(IImsRadioIndication.kInterfaceName);
                    int type33 = _hidl_request.readInt32();
                    SipDelegateImsConfigurationInfo info = new SipDelegateImsConfigurationInfo();
                    info.readFromParcel(_hidl_request);
                    ImsConfigurationChangedInd(type33, info);
                    return;
                case 34:
                    _hidl_request.enforceInterface(IImsRadioIndication.kInterfaceName);
                    int type34 = _hidl_request.readInt32();
                    featureTagRegistrationChangedInd(type34, DelegateRegistrationStateInfo.readVectorFromParcel(_hidl_request));
                    return;
                case 35:
                    _hidl_request.enforceInterface(IImsRadioIndication.kInterfaceName);
                    int type35 = _hidl_request.readInt32();
                    int modeType = _hidl_request.readInt32();
                    String msg = _hidl_request.readString();
                    onImsUssd(type35, modeType, msg);
                    return;
                case 36:
                    _hidl_request.enforceInterface(IImsRadioIndication.kInterfaceName);
                    int type36 = _hidl_request.readInt32();
                    int data6 = _hidl_request.readInt32();
                    holdToneInd(type36, data6);
                    return;
                case 256067662:
                    _hidl_request.enforceInterface(IBase.kInterfaceName);
                    ArrayList<String> _hidl_out_descriptors = interfaceChain();
                    _hidl_reply.writeStatus(0);
                    _hidl_reply.writeStringVector(_hidl_out_descriptors);
                    _hidl_reply.send();
                    return;
                case 256131655:
                    _hidl_request.enforceInterface(IBase.kInterfaceName);
                    NativeHandle fd = _hidl_request.readNativeHandle();
                    ArrayList<String> options = _hidl_request.readStringVector();
                    debug(fd, options);
                    _hidl_reply.writeStatus(0);
                    _hidl_reply.send();
                    return;
                case 256136003:
                    _hidl_request.enforceInterface(IBase.kInterfaceName);
                    String _hidl_out_descriptor = interfaceDescriptor();
                    _hidl_reply.writeStatus(0);
                    _hidl_reply.writeString(_hidl_out_descriptor);
                    _hidl_reply.send();
                    return;
                case 256398152:
                    _hidl_request.enforceInterface(IBase.kInterfaceName);
                    ArrayList<byte[]> _hidl_out_hashchain = getHashChain();
                    _hidl_reply.writeStatus(0);
                    HwBlob _hidl_blob = new HwBlob(16);
                    int _hidl_vec_size = _hidl_out_hashchain.size();
                    _hidl_blob.putInt32(8L, _hidl_vec_size);
                    _hidl_blob.putBool(12L, false);
                    HwBlob childBlob = new HwBlob(_hidl_vec_size * 32);
                    for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
                        long _hidl_array_offset_1 = _hidl_index_0 * 32;
                        byte[] _hidl_array_item_1 = _hidl_out_hashchain.get(_hidl_index_0);
                        if (_hidl_array_item_1 == null || _hidl_array_item_1.length != 32) {
                            throw new IllegalArgumentException("Array element is not of the expected length");
                        }
                        childBlob.putInt8Array(_hidl_array_offset_1, _hidl_array_item_1);
                    }
                    _hidl_blob.putBlob(0L, childBlob);
                    _hidl_reply.writeBuffer(_hidl_blob);
                    _hidl_reply.send();
                    return;
                case 256462420:
                    _hidl_request.enforceInterface(IBase.kInterfaceName);
                    setHALInstrumentation();
                    return;
                case 256660548:
                default:
                    return;
                case 256921159:
                    _hidl_request.enforceInterface(IBase.kInterfaceName);
                    ping();
                    _hidl_reply.writeStatus(0);
                    _hidl_reply.send();
                    return;
                case 257049926:
                    _hidl_request.enforceInterface(IBase.kInterfaceName);
                    DebugInfo _hidl_out_info = getDebugInfo();
                    _hidl_reply.writeStatus(0);
                    _hidl_out_info.writeToParcel(_hidl_reply);
                    _hidl_reply.send();
                    return;
                case 257120595:
                    _hidl_request.enforceInterface(IBase.kInterfaceName);
                    notifySyspropsChanged();
                    return;
            }
        }
    }
}
