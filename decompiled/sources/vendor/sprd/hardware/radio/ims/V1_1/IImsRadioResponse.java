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
import com.spreadtrum.ims.srmi.rcs.Constants;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import vendor.sprd.hardware.radio.ims.V1_0.CallForwardInfoUri;
import vendor.sprd.hardware.radio.ims.V1_0.CallVoLTE;
import vendor.sprd.hardware.radio.ims.V1_0.ImsNetworkInfo;
import vendor.sprd.hardware.radio.ims.V1_0.ImsRadioResponseInfo;
import vendor.sprd.hardware.radio.ims.V1_0.LastCallFailCauseInfo;
import vendor.unisoc.hardware.radio.ims.NrQosExt;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public interface IImsRadioResponse extends vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse {
    public static final String kInterfaceName = "vendor.sprd.hardware.radio.ims@1.1::IImsRadioResponse";

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
    IHwBinder asBinder();

    void bootstrapAuthenticationResponse(ImsRadioResponseInfo imsRadioResponseInfo, GbaResult gbaResult) throws RemoteException;

    void closeDialogResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
    void debug(NativeHandle nativeHandle, ArrayList<String> arrayList) throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
    DebugInfo getDebugInfo() throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
    ArrayList<byte[]> getHashChain() throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
    ArrayList<String> interfaceChain() throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
    String interfaceDescriptor() throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
    boolean linkToDeath(IHwBinder.DeathRecipient deathRecipient, long j) throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
    void notifySyspropsChanged() throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
    void ping() throws RemoteException;

    void publishCapabilitiesResponse(ImsRadioResponseInfo imsRadioResponseInfo, PublishAndSubscribeResponseInfo publishAndSubscribeResponseInfo) throws RemoteException;

    void sendOptionsCapabilityRequestResponse(ImsRadioResponseInfo imsRadioResponseInfo, OptionsResponseInfo optionsResponseInfo) throws RemoteException;

    void sendSipMessageResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void setCarrierImsUserAgentResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
    void setHALInstrumentation() throws RemoteException;

    void setLocalToneResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void setUceCapabilitiesResponse(ImsRadioResponseInfo imsRadioResponseInfo, ArrayList<UceCapabilitiesResponseInfo> arrayList) throws RemoteException;

    void subscribeForCapabilitiesResponse(ImsRadioResponseInfo imsRadioResponseInfo, PublishAndSubscribeResponseInfo publishAndSubscribeResponseInfo) throws RemoteException;

    void triggerFullNetworkRegistrationResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    void triggerSipDelegateDeregistrationResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
    boolean unlinkToDeath(IHwBinder.DeathRecipient deathRecipient) throws RemoteException;

    void updateSipDelegateRegistrationResponse(ImsRadioResponseInfo imsRadioResponseInfo) throws RemoteException;

    static IImsRadioResponse asInterface(IHwBinder binder) {
        if (binder == null) {
            return null;
        }
        IHwInterface iface = binder.queryLocalInterface(kInterfaceName);
        if (iface != null && (iface instanceof IImsRadioResponse)) {
            return (IImsRadioResponse) iface;
        }
        IImsRadioResponse proxy = new Proxy(binder);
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

    static IImsRadioResponse castFrom(IHwInterface iface) {
        if (iface == null) {
            return null;
        }
        return asInterface(iface.asBinder());
    }

    static IImsRadioResponse getService(String serviceName, boolean retry) throws RemoteException {
        return asInterface(HwBinder.getService(kInterfaceName, serviceName, retry));
    }

    static IImsRadioResponse getService(boolean retry) throws RemoteException {
        return getService("default", retry);
    }

    @Deprecated
    static IImsRadioResponse getService(String serviceName) throws RemoteException {
        return asInterface(HwBinder.getService(kInterfaceName, serviceName));
    }

    @Deprecated
    static IImsRadioResponse getService() throws RemoteException {
        return getService("default");
    }

    public static final class Proxy implements IImsRadioResponse {
        private IHwBinder mRemote;

        public Proxy(IHwBinder remote) {
            this.mRemote = (IHwBinder) Objects.requireNonNull(remote);
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
        public IHwBinder asBinder() {
            return this.mRemote;
        }

        public String toString() {
            try {
                return interfaceDescriptor() + "@Proxy";
            } catch (RemoteException e) {
                return "[class or subclass of vendor.sprd.hardware.radio.ims@1.1::IImsRadioResponse]@Proxy";
            }
        }

        public final boolean equals(Object other) {
            return HidlSupport.interfacesEqual(this, other);
        }

        public final int hashCode() {
            return asBinder().hashCode();
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getImsRegistrationStateResponse(ImsRadioResponseInfo info, boolean isRegistered, int ratFamily) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeBool(isRegistered);
            _hidl_request.writeInt32(ratFamily);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(1, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void dialResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(2, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void emergencyDialResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(3, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void hangupResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(4, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void hangupWaitingOrBackgroundResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(5, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void hangupForegroundResumeBackgroundResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(6, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void switchWaitingOrHoldingAndActiveResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(7, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void conferenceResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(8, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void acceptCallResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(9, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void rejectCallResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(10, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getLastCallFailCauseResponse(ImsRadioResponseInfo info, LastCallFailCauseInfo failCauseinfo) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            failCauseinfo.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(11, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void startDtmfResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(12, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void sendDtmfResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(13, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void stopDtmfResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(14, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getClirResponse(ImsRadioResponseInfo info, int n, int m) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeInt32(n);
            _hidl_request.writeInt32(m);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(15, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void setClirResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(16, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getClipResponse(ImsRadioResponseInfo info, int status) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeInt32(status);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(17, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getCallWaitingResponse(ImsRadioResponseInfo info, boolean enable, int serviceClass) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeBool(enable);
            _hidl_request.writeInt32(serviceClass);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(18, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void setCallWaitingResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(19, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void separateConnectionResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(20, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void setMuteResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(21, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void explicitCallTransferResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(22, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void setBarringPasswordResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(23, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getFacilityLockForAppResponse(ImsRadioResponseInfo info, int status) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeInt32(status);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(24, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void setFacilityLockForAppResponse(ImsRadioResponseInfo info, int retry) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeInt32(retry);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(25, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void sendUssdResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(26, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void initISIMResponse(ImsRadioResponseInfo info, int response) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeInt32(response);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(27, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void enableImsResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(28, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void videoPhoneDialResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(29, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getImsCurrentCallsResponse(ImsRadioResponseInfo info, ArrayList<CallVoLTE> calls) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            CallVoLTE.writeVectorToParcel(_hidl_request, calls);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(30, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void volteCallFallBackToVoiceResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(31, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void ImsInitialGroupCallResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(32, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void ImsAddGroupCallResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(33, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void ImsHandoverResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(34, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void notifyImsHandoverStatusUpdateResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(35, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void notifyImsNetworkInfoChangedResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(36, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void notifyImsCallEndResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(37, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void ImsHoldSingleCallResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(38, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void ImsMuteSingleCallResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(39, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void ImsSilenceSingleCallResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(40, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void ImsEnableLocalConferenceResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(41, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void setImsVoiceCallAvailabilityResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(42, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getImsVoiceCallAvailabilityResponse(ImsRadioResponseInfo info, int state) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeInt32(state);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(43, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void requestVolteCallMediaChangeResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(44, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void responseVolteCallMediaChangeResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(45, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void queryColpResponse(ImsRadioResponseInfo info, int result) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeInt32(result);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(46, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void queryColrResponse(ImsRadioResponseInfo info, int result) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeInt32(result);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(47, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void updateCLIPResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(48, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getCallForwardStatusUriResponse(ImsRadioResponseInfo info, ArrayList<CallForwardInfoUri> callForwardInfos) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            CallForwardInfoUri.writeVectorToParcel(_hidl_request, callForwardInfos);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(49, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void setCallForwardUriResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(50, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void setImsInitialAttachApnResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(51, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void setImsSmscAddressResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(52, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getImsBearerStateResponse(ImsRadioResponseInfo info, int state) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeInt32(state);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(53, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void notifyVoWifiEnableResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(54, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void notifyVoWifiCallStateChangedResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(55, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void notifyDataRouterUpdateResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(56, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void notifyHandoverCallInfoResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(57, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getVideoResolutionResponse(ImsRadioResponseInfo info, int res) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeInt32(res);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(58, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void setVideoResolutionResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(59, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void enableLocalHoldResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(60, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void enableWiFiParamReportResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(61, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void callMediaChangeRequestTimeOutResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(62, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getSpecialRatcapResponse(ImsRadioResponseInfo info, int domain) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeInt32(domain);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(63, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getImsPaniInfoResponse(ImsRadioResponseInfo info, ImsNetworkInfo networkInfo) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            networkInfo.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(64, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getSrvccCapbilityResponse(ImsRadioResponseInfo info, int response) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeInt32(response);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(65, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getImsPcscfAddressResponse(ImsRadioResponseInfo info, String addr) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeString(addr);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(66, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void setImsPcscfAddressResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(67, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getImsRegAddressResponse(ImsRadioResponseInfo info, ArrayList<String> data) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeStringVector(data);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(68, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void setImsRegAddressResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(69, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void setSmsBearerResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(70, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getSmsBearerResponse(ImsRadioResponseInfo info, int result) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeInt32(result);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(71, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getVoLTEAllowedPLMNResponse(ImsRadioResponseInfo info, int delta) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeInt32(delta);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(72, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void holdActiveCallResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(73, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void setPAUResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(74, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void setRTTEnableResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(75, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getRTTAllowedPLMNResponse(ImsRadioResponseInfo info, int result) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeInt32(result);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(76, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void dialRTTResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(77, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void emergencyDialRTTResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(78, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void setRTTChannelEnableResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(79, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void sendRTTMessageResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(80, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getPAUResponse(ImsRadioResponseInfo info, String pau) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeString(pau);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(81, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void notifyVoWifiWhiteListResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(82, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getImsStackVersionResponse(ImsRadioResponseInfo info, int version) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeInt32(version);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(83, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse
        public void getImsUserAgentResponse(ImsRadioResponseInfo info, String userAgent) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            _hidl_request.writeString(userAgent);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(84, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
        public void setCarrierImsUserAgentResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(85, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
        public void bootstrapAuthenticationResponse(ImsRadioResponseInfo info, GbaResult gbaResult) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            gbaResult.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(86, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
        public void setUceCapabilitiesResponse(ImsRadioResponseInfo info, ArrayList<UceCapabilitiesResponseInfo> response) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            UceCapabilitiesResponseInfo.writeVectorToParcel(_hidl_request, response);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(87, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
        public void publishCapabilitiesResponse(ImsRadioResponseInfo info, PublishAndSubscribeResponseInfo response) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            response.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(88, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
        public void subscribeForCapabilitiesResponse(ImsRadioResponseInfo info, PublishAndSubscribeResponseInfo response) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            response.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(89, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
        public void sendOptionsCapabilityRequestResponse(ImsRadioResponseInfo info, OptionsResponseInfo response) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            response.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(90, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
        public void sendSipMessageResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(91, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
        public void updateSipDelegateRegistrationResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(92, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
        public void triggerSipDelegateDeregistrationResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(93, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
        public void triggerFullNetworkRegistrationResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(94, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
        public void closeDialogResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(95, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse
        public void setLocalToneResponse(ImsRadioResponseInfo info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadioResponse.kInterfaceName);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(96, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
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

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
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

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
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

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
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

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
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

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
        public boolean linkToDeath(IHwBinder.DeathRecipient recipient, long cookie) throws RemoteException {
            return this.mRemote.linkToDeath(recipient, cookie);
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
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

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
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

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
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

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
        public boolean unlinkToDeath(IHwBinder.DeathRecipient recipient) throws RemoteException {
            return this.mRemote.unlinkToDeath(recipient);
        }
    }

    public static abstract class Stub extends HwBinder implements IImsRadioResponse {
        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
        public IHwBinder asBinder() {
            return this;
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
        public final ArrayList<String> interfaceChain() {
            return new ArrayList<>(Arrays.asList(IImsRadioResponse.kInterfaceName, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName, IBase.kInterfaceName));
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
        public void debug(NativeHandle fd, ArrayList<String> options) {
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
        public final String interfaceDescriptor() {
            return IImsRadioResponse.kInterfaceName;
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
        public final ArrayList<byte[]> getHashChain() {
            return new ArrayList<>(Arrays.asList(new byte[]{105, -85, -80, -55, 73, -114, 13, -40, -43, 70, NrQosExt.FLOW_ID_RANGE_MAX, -33, -98, 100, 84, -104, -99, 2, 49, 98, -3, -42, 109, 92, -37, -97, -90, 13, -88, 32, -59, -81}, new byte[]{-16, -127, 70, -32, 56, 68, -18, 110, -97, -22, 106, -76, 108, -28, 47, 71, 99, 108, 54, 11, 43, -67, 85, 55, -46, 104, -128, -93, 35, 79, -26, -2}, new byte[]{-20, 127, -41, -98, -48, 45, -6, -123, -68, 73, -108, 38, -83, -82, 62, -66, 35, -17, 5, 36, -13, -51, 105, 87, 19, -109, 36, -72, 59, 24, -54, 76}));
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
        public final void setHALInstrumentation() {
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
        public final boolean linkToDeath(IHwBinder.DeathRecipient recipient, long cookie) {
            return true;
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
        public final void ping() {
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
        public final DebugInfo getDebugInfo() {
            DebugInfo info = new DebugInfo();
            info.pid = HidlSupport.getPidIfSharable();
            info.ptr = 0L;
            info.arch = 0;
            return info;
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
        public final void notifySyspropsChanged() {
            HwBinder.enableInstrumentation();
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse, android.hidl.base.V1_0.IBase
        public final boolean unlinkToDeath(IHwBinder.DeathRecipient recipient) {
            return true;
        }

        public IHwInterface queryLocalInterface(String descriptor) {
            if (IImsRadioResponse.kInterfaceName.equals(descriptor)) {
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
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info = new ImsRadioResponseInfo();
                    info.readFromParcel(_hidl_request);
                    boolean isRegistered = _hidl_request.readBool();
                    int ratFamily = _hidl_request.readInt32();
                    getImsRegistrationStateResponse(info, isRegistered, ratFamily);
                    return;
                case 2:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info2 = new ImsRadioResponseInfo();
                    info2.readFromParcel(_hidl_request);
                    dialResponse(info2);
                    return;
                case 3:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info3 = new ImsRadioResponseInfo();
                    info3.readFromParcel(_hidl_request);
                    emergencyDialResponse(info3);
                    return;
                case 4:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info4 = new ImsRadioResponseInfo();
                    info4.readFromParcel(_hidl_request);
                    hangupResponse(info4);
                    return;
                case 5:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info5 = new ImsRadioResponseInfo();
                    info5.readFromParcel(_hidl_request);
                    hangupWaitingOrBackgroundResponse(info5);
                    return;
                case 6:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info6 = new ImsRadioResponseInfo();
                    info6.readFromParcel(_hidl_request);
                    hangupForegroundResumeBackgroundResponse(info6);
                    return;
                case 7:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info7 = new ImsRadioResponseInfo();
                    info7.readFromParcel(_hidl_request);
                    switchWaitingOrHoldingAndActiveResponse(info7);
                    return;
                case 8:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info8 = new ImsRadioResponseInfo();
                    info8.readFromParcel(_hidl_request);
                    conferenceResponse(info8);
                    return;
                case 9:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info9 = new ImsRadioResponseInfo();
                    info9.readFromParcel(_hidl_request);
                    acceptCallResponse(info9);
                    return;
                case 10:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info10 = new ImsRadioResponseInfo();
                    info10.readFromParcel(_hidl_request);
                    rejectCallResponse(info10);
                    return;
                case 11:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info11 = new ImsRadioResponseInfo();
                    info11.readFromParcel(_hidl_request);
                    LastCallFailCauseInfo failCauseinfo = new LastCallFailCauseInfo();
                    failCauseinfo.readFromParcel(_hidl_request);
                    getLastCallFailCauseResponse(info11, failCauseinfo);
                    return;
                case 12:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info12 = new ImsRadioResponseInfo();
                    info12.readFromParcel(_hidl_request);
                    startDtmfResponse(info12);
                    return;
                case 13:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info13 = new ImsRadioResponseInfo();
                    info13.readFromParcel(_hidl_request);
                    sendDtmfResponse(info13);
                    return;
                case 14:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info14 = new ImsRadioResponseInfo();
                    info14.readFromParcel(_hidl_request);
                    stopDtmfResponse(info14);
                    return;
                case 15:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info15 = new ImsRadioResponseInfo();
                    info15.readFromParcel(_hidl_request);
                    int n = _hidl_request.readInt32();
                    int m = _hidl_request.readInt32();
                    getClirResponse(info15, n, m);
                    return;
                case 16:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info16 = new ImsRadioResponseInfo();
                    info16.readFromParcel(_hidl_request);
                    setClirResponse(info16);
                    return;
                case 17:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info17 = new ImsRadioResponseInfo();
                    info17.readFromParcel(_hidl_request);
                    int status = _hidl_request.readInt32();
                    getClipResponse(info17, status);
                    return;
                case 18:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info18 = new ImsRadioResponseInfo();
                    info18.readFromParcel(_hidl_request);
                    boolean enable = _hidl_request.readBool();
                    int serviceClass = _hidl_request.readInt32();
                    getCallWaitingResponse(info18, enable, serviceClass);
                    return;
                case 19:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info19 = new ImsRadioResponseInfo();
                    info19.readFromParcel(_hidl_request);
                    setCallWaitingResponse(info19);
                    return;
                case 20:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info20 = new ImsRadioResponseInfo();
                    info20.readFromParcel(_hidl_request);
                    separateConnectionResponse(info20);
                    return;
                case 21:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info21 = new ImsRadioResponseInfo();
                    info21.readFromParcel(_hidl_request);
                    setMuteResponse(info21);
                    return;
                case 22:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info22 = new ImsRadioResponseInfo();
                    info22.readFromParcel(_hidl_request);
                    explicitCallTransferResponse(info22);
                    return;
                case 23:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info23 = new ImsRadioResponseInfo();
                    info23.readFromParcel(_hidl_request);
                    setBarringPasswordResponse(info23);
                    return;
                case 24:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info24 = new ImsRadioResponseInfo();
                    info24.readFromParcel(_hidl_request);
                    int status2 = _hidl_request.readInt32();
                    getFacilityLockForAppResponse(info24, status2);
                    return;
                case 25:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info25 = new ImsRadioResponseInfo();
                    info25.readFromParcel(_hidl_request);
                    int retry = _hidl_request.readInt32();
                    setFacilityLockForAppResponse(info25, retry);
                    return;
                case 26:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info26 = new ImsRadioResponseInfo();
                    info26.readFromParcel(_hidl_request);
                    sendUssdResponse(info26);
                    return;
                case 27:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info27 = new ImsRadioResponseInfo();
                    info27.readFromParcel(_hidl_request);
                    int response = _hidl_request.readInt32();
                    initISIMResponse(info27, response);
                    return;
                case 28:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info28 = new ImsRadioResponseInfo();
                    info28.readFromParcel(_hidl_request);
                    enableImsResponse(info28);
                    return;
                case 29:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info29 = new ImsRadioResponseInfo();
                    info29.readFromParcel(_hidl_request);
                    videoPhoneDialResponse(info29);
                    return;
                case 30:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info30 = new ImsRadioResponseInfo();
                    info30.readFromParcel(_hidl_request);
                    ArrayList<CallVoLTE> calls = CallVoLTE.readVectorFromParcel(_hidl_request);
                    getImsCurrentCallsResponse(info30, calls);
                    return;
                case 31:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info31 = new ImsRadioResponseInfo();
                    info31.readFromParcel(_hidl_request);
                    volteCallFallBackToVoiceResponse(info31);
                    return;
                case 32:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info32 = new ImsRadioResponseInfo();
                    info32.readFromParcel(_hidl_request);
                    ImsInitialGroupCallResponse(info32);
                    return;
                case 33:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info33 = new ImsRadioResponseInfo();
                    info33.readFromParcel(_hidl_request);
                    ImsAddGroupCallResponse(info33);
                    return;
                case 34:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info34 = new ImsRadioResponseInfo();
                    info34.readFromParcel(_hidl_request);
                    ImsHandoverResponse(info34);
                    return;
                case 35:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info35 = new ImsRadioResponseInfo();
                    info35.readFromParcel(_hidl_request);
                    notifyImsHandoverStatusUpdateResponse(info35);
                    return;
                case 36:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info36 = new ImsRadioResponseInfo();
                    info36.readFromParcel(_hidl_request);
                    notifyImsNetworkInfoChangedResponse(info36);
                    return;
                case 37:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info37 = new ImsRadioResponseInfo();
                    info37.readFromParcel(_hidl_request);
                    notifyImsCallEndResponse(info37);
                    return;
                case 38:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info38 = new ImsRadioResponseInfo();
                    info38.readFromParcel(_hidl_request);
                    ImsHoldSingleCallResponse(info38);
                    return;
                case 39:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info39 = new ImsRadioResponseInfo();
                    info39.readFromParcel(_hidl_request);
                    ImsMuteSingleCallResponse(info39);
                    return;
                case 40:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info40 = new ImsRadioResponseInfo();
                    info40.readFromParcel(_hidl_request);
                    ImsSilenceSingleCallResponse(info40);
                    return;
                case 41:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info41 = new ImsRadioResponseInfo();
                    info41.readFromParcel(_hidl_request);
                    ImsEnableLocalConferenceResponse(info41);
                    return;
                case 42:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info42 = new ImsRadioResponseInfo();
                    info42.readFromParcel(_hidl_request);
                    setImsVoiceCallAvailabilityResponse(info42);
                    return;
                case 43:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info43 = new ImsRadioResponseInfo();
                    info43.readFromParcel(_hidl_request);
                    int state = _hidl_request.readInt32();
                    getImsVoiceCallAvailabilityResponse(info43, state);
                    return;
                case 44:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info44 = new ImsRadioResponseInfo();
                    info44.readFromParcel(_hidl_request);
                    requestVolteCallMediaChangeResponse(info44);
                    return;
                case 45:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info45 = new ImsRadioResponseInfo();
                    info45.readFromParcel(_hidl_request);
                    responseVolteCallMediaChangeResponse(info45);
                    return;
                case 46:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info46 = new ImsRadioResponseInfo();
                    info46.readFromParcel(_hidl_request);
                    int result = _hidl_request.readInt32();
                    queryColpResponse(info46, result);
                    return;
                case 47:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info47 = new ImsRadioResponseInfo();
                    info47.readFromParcel(_hidl_request);
                    int result2 = _hidl_request.readInt32();
                    queryColrResponse(info47, result2);
                    return;
                case 48:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info48 = new ImsRadioResponseInfo();
                    info48.readFromParcel(_hidl_request);
                    updateCLIPResponse(info48);
                    return;
                case 49:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info49 = new ImsRadioResponseInfo();
                    info49.readFromParcel(_hidl_request);
                    ArrayList<CallForwardInfoUri> callForwardInfos = CallForwardInfoUri.readVectorFromParcel(_hidl_request);
                    getCallForwardStatusUriResponse(info49, callForwardInfos);
                    return;
                case 50:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info50 = new ImsRadioResponseInfo();
                    info50.readFromParcel(_hidl_request);
                    setCallForwardUriResponse(info50);
                    return;
                case 51:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info51 = new ImsRadioResponseInfo();
                    info51.readFromParcel(_hidl_request);
                    setImsInitialAttachApnResponse(info51);
                    return;
                case 52:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info52 = new ImsRadioResponseInfo();
                    info52.readFromParcel(_hidl_request);
                    setImsSmscAddressResponse(info52);
                    return;
                case 53:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info53 = new ImsRadioResponseInfo();
                    info53.readFromParcel(_hidl_request);
                    int state2 = _hidl_request.readInt32();
                    getImsBearerStateResponse(info53, state2);
                    return;
                case 54:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info54 = new ImsRadioResponseInfo();
                    info54.readFromParcel(_hidl_request);
                    notifyVoWifiEnableResponse(info54);
                    return;
                case 55:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info55 = new ImsRadioResponseInfo();
                    info55.readFromParcel(_hidl_request);
                    notifyVoWifiCallStateChangedResponse(info55);
                    return;
                case 56:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info56 = new ImsRadioResponseInfo();
                    info56.readFromParcel(_hidl_request);
                    notifyDataRouterUpdateResponse(info56);
                    return;
                case 57:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info57 = new ImsRadioResponseInfo();
                    info57.readFromParcel(_hidl_request);
                    notifyHandoverCallInfoResponse(info57);
                    return;
                case 58:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info58 = new ImsRadioResponseInfo();
                    info58.readFromParcel(_hidl_request);
                    int res = _hidl_request.readInt32();
                    getVideoResolutionResponse(info58, res);
                    return;
                case 59:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info59 = new ImsRadioResponseInfo();
                    info59.readFromParcel(_hidl_request);
                    setVideoResolutionResponse(info59);
                    return;
                case 60:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info60 = new ImsRadioResponseInfo();
                    info60.readFromParcel(_hidl_request);
                    enableLocalHoldResponse(info60);
                    return;
                case 61:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info61 = new ImsRadioResponseInfo();
                    info61.readFromParcel(_hidl_request);
                    enableWiFiParamReportResponse(info61);
                    return;
                case 62:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info62 = new ImsRadioResponseInfo();
                    info62.readFromParcel(_hidl_request);
                    callMediaChangeRequestTimeOutResponse(info62);
                    return;
                case 63:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info63 = new ImsRadioResponseInfo();
                    info63.readFromParcel(_hidl_request);
                    int domain = _hidl_request.readInt32();
                    getSpecialRatcapResponse(info63, domain);
                    return;
                case 64:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info64 = new ImsRadioResponseInfo();
                    info64.readFromParcel(_hidl_request);
                    ImsNetworkInfo networkInfo = new ImsNetworkInfo();
                    networkInfo.readFromParcel(_hidl_request);
                    getImsPaniInfoResponse(info64, networkInfo);
                    return;
                case 65:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info65 = new ImsRadioResponseInfo();
                    info65.readFromParcel(_hidl_request);
                    int response2 = _hidl_request.readInt32();
                    getSrvccCapbilityResponse(info65, response2);
                    return;
                case 66:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info66 = new ImsRadioResponseInfo();
                    info66.readFromParcel(_hidl_request);
                    String addr = _hidl_request.readString();
                    getImsPcscfAddressResponse(info66, addr);
                    return;
                case Constants.RCSSRAttr.TYPE_ID_SERVICE_ROUTE_HEADER /* 67 */:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info67 = new ImsRadioResponseInfo();
                    info67.readFromParcel(_hidl_request);
                    setImsPcscfAddressResponse(info67);
                    return;
                case 68:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info68 = new ImsRadioResponseInfo();
                    info68.readFromParcel(_hidl_request);
                    ArrayList<String> data = _hidl_request.readStringVector();
                    getImsRegAddressResponse(info68, data);
                    return;
                case 69:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info69 = new ImsRadioResponseInfo();
                    info69.readFromParcel(_hidl_request);
                    setImsRegAddressResponse(info69);
                    return;
                case 70:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info70 = new ImsRadioResponseInfo();
                    info70.readFromParcel(_hidl_request);
                    setSmsBearerResponse(info70);
                    return;
                case Constants.RCSSRAttr.TYPE_ID_URI_USER_PART /* 71 */:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info71 = new ImsRadioResponseInfo();
                    info71.readFromParcel(_hidl_request);
                    int result3 = _hidl_request.readInt32();
                    getSmsBearerResponse(info71, result3);
                    return;
                case Constants.RCSSRAttr.TYPE_ID_P_ACCESS_NETWORK_INFO_HEADER /* 72 */:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info72 = new ImsRadioResponseInfo();
                    info72.readFromParcel(_hidl_request);
                    int delta = _hidl_request.readInt32();
                    getVoLTEAllowedPLMNResponse(info72, delta);
                    return;
                case Constants.RCSSRAttr.TYPE_ID_P_LAST_ACCESS_NETWORK_INFO_HEADER /* 73 */:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info73 = new ImsRadioResponseInfo();
                    info73.readFromParcel(_hidl_request);
                    holdActiveCallResponse(info73);
                    return;
                case Constants.RCSSRAttr.TYPE_ID_CELLULAR_NETWORK_INFO_HEADER /* 74 */:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info74 = new ImsRadioResponseInfo();
                    info74.readFromParcel(_hidl_request);
                    setPAUResponse(info74);
                    return;
                case Constants.RCSSRAttr.TYPE_ID_P_ASSOCIATED_URI_HEADER /* 75 */:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info75 = new ImsRadioResponseInfo();
                    info75.readFromParcel(_hidl_request);
                    setRTTEnableResponse(info75);
                    return;
                case Constants.RCSSRAttr.TYPE_ID_RCSSR_END /* 76 */:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info76 = new ImsRadioResponseInfo();
                    info76.readFromParcel(_hidl_request);
                    int result4 = _hidl_request.readInt32();
                    getRTTAllowedPLMNResponse(info76, result4);
                    return;
                case 77:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info77 = new ImsRadioResponseInfo();
                    info77.readFromParcel(_hidl_request);
                    dialRTTResponse(info77);
                    return;
                case 78:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info78 = new ImsRadioResponseInfo();
                    info78.readFromParcel(_hidl_request);
                    emergencyDialRTTResponse(info78);
                    return;
                case 79:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info79 = new ImsRadioResponseInfo();
                    info79.readFromParcel(_hidl_request);
                    setRTTChannelEnableResponse(info79);
                    return;
                case 80:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info80 = new ImsRadioResponseInfo();
                    info80.readFromParcel(_hidl_request);
                    sendRTTMessageResponse(info80);
                    return;
                case 81:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info81 = new ImsRadioResponseInfo();
                    info81.readFromParcel(_hidl_request);
                    String pau = _hidl_request.readString();
                    getPAUResponse(info81, pau);
                    return;
                case 82:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info82 = new ImsRadioResponseInfo();
                    info82.readFromParcel(_hidl_request);
                    notifyVoWifiWhiteListResponse(info82);
                    return;
                case 83:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info83 = new ImsRadioResponseInfo();
                    info83.readFromParcel(_hidl_request);
                    int version = _hidl_request.readInt32();
                    getImsStackVersionResponse(info83, version);
                    return;
                case 84:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info84 = new ImsRadioResponseInfo();
                    info84.readFromParcel(_hidl_request);
                    String userAgent = _hidl_request.readString();
                    getImsUserAgentResponse(info84, userAgent);
                    return;
                case 85:
                    _hidl_request.enforceInterface(IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info85 = new ImsRadioResponseInfo();
                    info85.readFromParcel(_hidl_request);
                    setCarrierImsUserAgentResponse(info85);
                    return;
                case 86:
                    _hidl_request.enforceInterface(IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info86 = new ImsRadioResponseInfo();
                    info86.readFromParcel(_hidl_request);
                    GbaResult gbaResult = new GbaResult();
                    gbaResult.readFromParcel(_hidl_request);
                    bootstrapAuthenticationResponse(info86, gbaResult);
                    return;
                case 87:
                    _hidl_request.enforceInterface(IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info87 = new ImsRadioResponseInfo();
                    info87.readFromParcel(_hidl_request);
                    ArrayList<UceCapabilitiesResponseInfo> response3 = UceCapabilitiesResponseInfo.readVectorFromParcel(_hidl_request);
                    setUceCapabilitiesResponse(info87, response3);
                    return;
                case 88:
                    _hidl_request.enforceInterface(IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info88 = new ImsRadioResponseInfo();
                    info88.readFromParcel(_hidl_request);
                    PublishAndSubscribeResponseInfo response4 = new PublishAndSubscribeResponseInfo();
                    response4.readFromParcel(_hidl_request);
                    publishCapabilitiesResponse(info88, response4);
                    return;
                case 89:
                    _hidl_request.enforceInterface(IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info89 = new ImsRadioResponseInfo();
                    info89.readFromParcel(_hidl_request);
                    PublishAndSubscribeResponseInfo response5 = new PublishAndSubscribeResponseInfo();
                    response5.readFromParcel(_hidl_request);
                    subscribeForCapabilitiesResponse(info89, response5);
                    return;
                case 90:
                    _hidl_request.enforceInterface(IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info90 = new ImsRadioResponseInfo();
                    info90.readFromParcel(_hidl_request);
                    OptionsResponseInfo response6 = new OptionsResponseInfo();
                    response6.readFromParcel(_hidl_request);
                    sendOptionsCapabilityRequestResponse(info90, response6);
                    return;
                case 91:
                    _hidl_request.enforceInterface(IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info91 = new ImsRadioResponseInfo();
                    info91.readFromParcel(_hidl_request);
                    sendSipMessageResponse(info91);
                    return;
                case 92:
                    _hidl_request.enforceInterface(IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info92 = new ImsRadioResponseInfo();
                    info92.readFromParcel(_hidl_request);
                    updateSipDelegateRegistrationResponse(info92);
                    return;
                case 93:
                    _hidl_request.enforceInterface(IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info93 = new ImsRadioResponseInfo();
                    info93.readFromParcel(_hidl_request);
                    triggerSipDelegateDeregistrationResponse(info93);
                    return;
                case 94:
                    _hidl_request.enforceInterface(IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info94 = new ImsRadioResponseInfo();
                    info94.readFromParcel(_hidl_request);
                    triggerFullNetworkRegistrationResponse(info94);
                    return;
                case 95:
                    _hidl_request.enforceInterface(IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info95 = new ImsRadioResponseInfo();
                    info95.readFromParcel(_hidl_request);
                    closeDialogResponse(info95);
                    return;
                case 96:
                    _hidl_request.enforceInterface(IImsRadioResponse.kInterfaceName);
                    ImsRadioResponseInfo info96 = new ImsRadioResponseInfo();
                    info96.readFromParcel(_hidl_request);
                    setLocalToneResponse(info96);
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
