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
import vendor.sprd.hardware.radio.ims.V1_0.DataProfileInfo;
import vendor.sprd.hardware.radio.ims.V1_0.Dial;
import vendor.sprd.hardware.radio.ims.V1_0.ImsNetworkInfo;
import vendor.sprd.hardware.radio.ims.V1_0.VideoPhoneDial;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public interface IImsRadio extends vendor.sprd.hardware.radio.ims.V1_0.IImsRadio {
    public static final String kInterfaceName = "vendor.sprd.hardware.radio.ims@1.1::IImsRadio";

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
    IHwBinder asBinder();

    void bootstrapAuthentication(int i, int i2, int i3, String str, ArrayList<Byte> arrayList, boolean z) throws RemoteException;

    void closeDialog(int i, String str) throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
    void debug(NativeHandle nativeHandle, ArrayList<String> arrayList) throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
    DebugInfo getDebugInfo() throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
    ArrayList<byte[]> getHashChain() throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
    ArrayList<String> interfaceChain() throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
    String interfaceDescriptor() throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
    boolean linkToDeath(IHwBinder.DeathRecipient deathRecipient, long j) throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
    void notifySyspropsChanged() throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
    void ping() throws RemoteException;

    void publishCapabilities(int i, String str) throws RemoteException;

    void sendOptionsCapabilityRequest(int i, String str, ArrayList<String> arrayList) throws RemoteException;

    void sendSipMessage(int i, RcsSipMessage rcsSipMessage) throws RemoteException;

    void setCarrierImsUserAgent(int i, String str) throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
    void setHALInstrumentation() throws RemoteException;

    void setLocalTone(int i, int i2) throws RemoteException;

    void setUceCapabilities(int i, ArrayList<UceCapabilitiesInfo> arrayList) throws RemoteException;

    void subscribeForCapabilities(int i, ArrayList<String> arrayList) throws RemoteException;

    void triggerFullNetworkRegistration(int i, int i2, String str) throws RemoteException;

    void triggerSipDelegateDeregistration(int i) throws RemoteException;

    @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
    boolean unlinkToDeath(IHwBinder.DeathRecipient deathRecipient) throws RemoteException;

    void updateSipDelegateRegistration(int i, ArrayList<String> arrayList) throws RemoteException;

    static IImsRadio asInterface(IHwBinder binder) {
        if (binder == null) {
            return null;
        }
        IHwInterface iface = binder.queryLocalInterface(kInterfaceName);
        if (iface != null && (iface instanceof IImsRadio)) {
            return (IImsRadio) iface;
        }
        IImsRadio proxy = new Proxy(binder);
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

    static IImsRadio castFrom(IHwInterface iface) {
        if (iface == null) {
            return null;
        }
        return asInterface(iface.asBinder());
    }

    static IImsRadio getService(String serviceName, boolean retry) throws RemoteException {
        return asInterface(HwBinder.getService(kInterfaceName, serviceName, retry));
    }

    static IImsRadio getService(boolean retry) throws RemoteException {
        return getService("default", retry);
    }

    @Deprecated
    static IImsRadio getService(String serviceName) throws RemoteException {
        return asInterface(HwBinder.getService(kInterfaceName, serviceName));
    }

    @Deprecated
    static IImsRadio getService() throws RemoteException {
        return getService("default");
    }

    public static final class Proxy implements IImsRadio {
        private IHwBinder mRemote;

        public Proxy(IHwBinder remote) {
            this.mRemote = (IHwBinder) Objects.requireNonNull(remote);
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
        public IHwBinder asBinder() {
            return this.mRemote;
        }

        public String toString() {
            try {
                return interfaceDescriptor() + "@Proxy";
            } catch (RemoteException e) {
                return "[class or subclass of vendor.sprd.hardware.radio.ims@1.1::IImsRadio]@Proxy";
            }
        }

        public final boolean equals(Object other) {
            return HidlSupport.interfacesEqual(this, other);
        }

        public final int hashCode() {
            return asBinder().hashCode();
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void setImsResponseFunctions(vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse radioResponse, vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication radioIndication) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeStrongBinder(radioResponse == null ? null : radioResponse.asBinder());
            _hidl_request.writeStrongBinder(radioIndication != null ? radioIndication.asBinder() : null);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(1, _hidl_request, _hidl_reply, 0);
                _hidl_reply.verifySuccess();
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void responseAcknowledgement() throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(2, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getImsRegistrationState(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(3, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void dial(int serial, Dial dialInfo) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            dialInfo.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(4, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void emergencyDial(int serial, Dial dialInfo, int categories, ArrayList<String> urns, int routing, boolean hasKnownUserIntentEmergency, boolean isTesting) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            dialInfo.writeToParcel(_hidl_request);
            _hidl_request.writeInt32(categories);
            _hidl_request.writeStringVector(urns);
            _hidl_request.writeInt32(routing);
            _hidl_request.writeBool(hasKnownUserIntentEmergency);
            _hidl_request.writeBool(isTesting);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(5, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void hangup(int serial, int gsmIndex) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(gsmIndex);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(6, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void hangupWaitingOrBackground(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(7, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void hangupForegroundResumeBackground(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(8, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void switchWaitingOrHoldingAndActive(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(9, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void conference(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(10, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void acceptCall(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(11, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void rejectCall(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(12, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getLastCallFailCause(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(13, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void startDtmf(int serial, String s) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeString(s);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(14, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void sendDtmf(int serial, String s) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeString(s);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(15, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void stopDtmf(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(16, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getClir(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(17, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void setClir(int serial, int status) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(status);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(18, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getClip(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(19, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getCallWaiting(int serial, int serviceClass) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(serviceClass);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(20, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void setCallWaiting(int serial, boolean enable, int serviceClass) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeBool(enable);
            _hidl_request.writeInt32(serviceClass);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(21, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void separateConnection(int serial, int gsmIndex) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(gsmIndex);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(22, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void setMute(int serial, boolean enable) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeBool(enable);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(23, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void explicitCallTransfer(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(24, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void setBarringPassword(int serial, String facility, String oldPassword, String newPassword) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeString(facility);
            _hidl_request.writeString(oldPassword);
            _hidl_request.writeString(newPassword);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(25, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getFacilityLockForApp(int serial, String facility, String password, int serviceClass, String appId) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeString(facility);
            _hidl_request.writeString(password);
            _hidl_request.writeInt32(serviceClass);
            _hidl_request.writeString(appId);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(26, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void setFacilityLockForApp(int serial, String facility, boolean lockState, String password, int serviceClass, String appId) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeString(facility);
            _hidl_request.writeBool(lockState);
            _hidl_request.writeString(password);
            _hidl_request.writeInt32(serviceClass);
            _hidl_request.writeString(appId);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(27, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void sendUssd(int serial, String ussd) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeString(ussd);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(28, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void initISIM(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(29, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void enableIms(int serial, boolean enabled) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeBool(enabled);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(30, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void videoPhoneDial(int serial, VideoPhoneDial dialInfo) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            dialInfo.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(31, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getImsCurrentCalls(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(32, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void volteCallFallBackToVoice(int serial, int callID) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(callID);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(33, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void ImsInitialGroupCall(int serial, String numbers) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeString(numbers);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(34, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void ImsAddGroupCall(int serial, String numbers) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeString(numbers);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(35, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void ImsHandover(int serial, int type) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(type);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(36, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void notifyImsHandoverStatusUpdate(int serial, int status) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(status);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(37, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void notifyImsNetworkInfoChanged(int serial, ImsNetworkInfo networkInfo) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            networkInfo.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(38, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void notifyImsCallEnd(int serial, int type) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(type);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(39, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void ImsHoldSingleCall(int serial, int callId, boolean enable) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(callId);
            _hidl_request.writeBool(enable);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(40, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void ImsMuteSingleCall(int serial, int callId, boolean enable) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(callId);
            _hidl_request.writeBool(enable);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(41, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void ImsSilenceSingleCall(int serial, int callId, boolean enable) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(callId);
            _hidl_request.writeBool(enable);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(42, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void ImsEnableLocalConference(int serial, boolean enable) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeBool(enable);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(43, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void setImsVoiceCallAvailability(int serial, int state) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(state);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(44, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getImsVoiceCallAvailability(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(45, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void requestVolteCallMediaChange(int serial, int callID, int mediaRequest) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(callID);
            _hidl_request.writeInt32(mediaRequest);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(46, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void responseVolteCallMediaChange(int serial, int callID, boolean isAccept, int videoCallMediaDirection) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(callID);
            _hidl_request.writeBool(isAccept);
            _hidl_request.writeInt32(videoCallMediaDirection);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(47, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void queryColp(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(48, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void queryColr(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(49, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void updateCLIP(int serial, int enable) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(enable);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(50, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getCallForwardStatusUri(int serial, CallForwardInfoUri info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(51, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void setCallForwardUri(int serial, CallForwardInfoUri info) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            info.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(52, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void setImsInitialAttachApn(int serial, DataProfileInfo dataProfileInfo) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            dataProfileInfo.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(53, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void setImsSmscAddress(int serial, String smsc) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeString(smsc);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(54, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getImsBearerState(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(55, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void notifyVoWifiEnable(int serial, boolean enable) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeBool(enable);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(56, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void notifyVoWifiCallStateChanged(int serial, boolean inCall) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeBool(inCall);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(57, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void notifyDataRouterUpdate(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(58, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void notifyHandoverCallInfo(int serial, String callInfo) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeString(callInfo);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(59, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getVideoResolution(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(60, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void setVideoResolution(int serial, int resolution) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(resolution);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(61, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void enableLocalHold(int serial, boolean enable) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeBool(enable);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(62, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void enableWiFiParamReport(int serial, boolean enable) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeBool(enable);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(63, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void callMediaChangeRequestTimeOut(int serial, int callId) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(callId);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(64, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getSpecialRatcap(int serial, int value) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(value);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(65, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getImsPaniInfo(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(66, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getSrvccCapbility(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(67, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getImsPcscfAddress(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(68, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void setImsPcscfAddress(int serial, String addr) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeString(addr);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(69, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getImsRegAddress(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(70, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void setImsRegAddress(int serial, int IPType, String address) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(IPType);
            _hidl_request.writeString(address);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(71, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void setSmsBearer(int serial, int type) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(type);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(72, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getSmsBearer(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(73, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getVoLTEAllowedPLMN(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(74, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void holdActiveCall(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(75, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void setPAU(int serial, String PAUstr) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeString(PAUstr);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(76, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void setRTTEnable(int serial, int enable) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(enable);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(77, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getRTTAllowedPLMN(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(78, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void dialRTT(int serial, Dial dialInfo) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            dialInfo.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(79, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void emergencyDialRTT(int serial, Dial dialInfo, int categories, ArrayList<String> urns, int routing, boolean hasKnownUserIntentEmergency, boolean isTesting) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            dialInfo.writeToParcel(_hidl_request);
            _hidl_request.writeInt32(categories);
            _hidl_request.writeStringVector(urns);
            _hidl_request.writeInt32(routing);
            _hidl_request.writeBool(hasKnownUserIntentEmergency);
            _hidl_request.writeBool(isTesting);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(80, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void setRTTChannelEnable(int serial, int enable) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(enable);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(81, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void sendRTTMessage(int serial, String rttMessage) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeString(rttMessage);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(82, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getPAU(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(83, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void notifyVoWifiWhiteList(int serial, int type) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(type);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(84, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getImsStackVersion(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(85, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_0.IImsRadio
        public void getImsUserAgent(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(86, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio
        public void setCarrierImsUserAgent(int serial, String userAgentName) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeString(userAgentName);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(87, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio
        public void bootstrapAuthentication(int serial, int token, int appType, String nafUrl, ArrayList<Byte> securityProtocol, boolean forceBootStrapping) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(token);
            _hidl_request.writeInt32(appType);
            _hidl_request.writeString(nafUrl);
            _hidl_request.writeInt8Vector(securityProtocol);
            _hidl_request.writeBool(forceBootStrapping);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(88, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio
        public void setUceCapabilities(int serial, ArrayList<UceCapabilitiesInfo> capabilities) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            UceCapabilitiesInfo.writeVectorToParcel(_hidl_request, capabilities);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(89, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio
        public void publishCapabilities(int serial, String pidfXml) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeString(pidfXml);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(90, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio
        public void subscribeForCapabilities(int serial, ArrayList<String> uris) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeStringVector(uris);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(91, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio
        public void sendOptionsCapabilityRequest(int serial, String contactUri, ArrayList<String> optionsCapabilities) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeString(contactUri);
            _hidl_request.writeStringVector(optionsCapabilities);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(92, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio
        public void sendSipMessage(int serial, RcsSipMessage message) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            message.writeToParcel(_hidl_request);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(93, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio
        public void updateSipDelegateRegistration(int serial, ArrayList<String> featureTagList) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeStringVector(featureTagList);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(94, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio
        public void triggerSipDelegateDeregistration(int serial) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(95, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio
        public void triggerFullNetworkRegistration(int serial, int sipCode, String sipReason) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(sipCode);
            _hidl_request.writeString(sipReason);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(96, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio
        public void closeDialog(int serial, String callId) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeString(callId);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(97, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio
        public void setLocalTone(int serial, int state) throws RemoteException {
            HwParcel _hidl_request = new HwParcel();
            _hidl_request.writeInterfaceToken(IImsRadio.kInterfaceName);
            _hidl_request.writeInt32(serial);
            _hidl_request.writeInt32(state);
            HwParcel _hidl_reply = new HwParcel();
            try {
                this.mRemote.transact(98, _hidl_request, _hidl_reply, 1);
                _hidl_request.releaseTemporaryStorage();
            } finally {
                _hidl_reply.release();
            }
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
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

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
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

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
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

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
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

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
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

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
        public boolean linkToDeath(IHwBinder.DeathRecipient recipient, long cookie) throws RemoteException {
            return this.mRemote.linkToDeath(recipient, cookie);
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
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

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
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

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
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

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
        public boolean unlinkToDeath(IHwBinder.DeathRecipient recipient) throws RemoteException {
            return this.mRemote.unlinkToDeath(recipient);
        }
    }

    public static abstract class Stub extends HwBinder implements IImsRadio {
        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
        public IHwBinder asBinder() {
            return this;
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
        public final ArrayList<String> interfaceChain() {
            return new ArrayList<>(Arrays.asList(IImsRadio.kInterfaceName, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName, IBase.kInterfaceName));
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
        public void debug(NativeHandle fd, ArrayList<String> options) {
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
        public final String interfaceDescriptor() {
            return IImsRadio.kInterfaceName;
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
        public final ArrayList<byte[]> getHashChain() {
            return new ArrayList<>(Arrays.asList(new byte[]{-1, 41, -121, 96, -109, 64, 108, 9, 56, 46, 22, -93, -123, -43, 115, 89, -8, -53, 94, -51, -124, -23, -40, -16, -47, 7, 86, 42, -80, 6, -110, -34}, new byte[]{87, -57, -48, -40, -60, 95, -97, -66, 22, 122, 116, 2, 73, -8, -85, 97, 44, -4, -127, -98, -39, -119, -76, 109, 30, -96, 36, 102, 73, 35, 47, -85}, new byte[]{-20, 127, -41, -98, -48, 45, -6, -123, -68, 73, -108, 38, -83, -82, 62, -66, 35, -17, 5, 36, -13, -51, 105, 87, 19, -109, 36, -72, 59, 24, -54, 76}));
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
        public final void setHALInstrumentation() {
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
        public final boolean linkToDeath(IHwBinder.DeathRecipient recipient, long cookie) {
            return true;
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
        public final void ping() {
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
        public final DebugInfo getDebugInfo() {
            DebugInfo info = new DebugInfo();
            info.pid = HidlSupport.getPidIfSharable();
            info.ptr = 0L;
            info.arch = 0;
            return info;
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
        public final void notifySyspropsChanged() {
            HwBinder.enableInstrumentation();
        }

        @Override // vendor.sprd.hardware.radio.ims.V1_1.IImsRadio, vendor.sprd.hardware.radio.ims.V1_0.IImsRadio, android.hidl.base.V1_0.IBase
        public final boolean unlinkToDeath(IHwBinder.DeathRecipient recipient) {
            return true;
        }

        public IHwInterface queryLocalInterface(String descriptor) {
            if (IImsRadio.kInterfaceName.equals(descriptor)) {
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
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse radioResponse = vendor.sprd.hardware.radio.ims.V1_0.IImsRadioResponse.asInterface(_hidl_request.readStrongBinder());
                    vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication radioIndication = vendor.sprd.hardware.radio.ims.V1_0.IImsRadioIndication.asInterface(_hidl_request.readStrongBinder());
                    setImsResponseFunctions(radioResponse, radioIndication);
                    _hidl_reply.writeStatus(0);
                    _hidl_reply.send();
                    return;
                case 2:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    responseAcknowledgement();
                    return;
                case 3:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial = _hidl_request.readInt32();
                    getImsRegistrationState(serial);
                    return;
                case 4:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial2 = _hidl_request.readInt32();
                    Dial dialInfo = new Dial();
                    dialInfo.readFromParcel(_hidl_request);
                    dial(serial2, dialInfo);
                    return;
                case 5:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial3 = _hidl_request.readInt32();
                    Dial dialInfo2 = new Dial();
                    dialInfo2.readFromParcel(_hidl_request);
                    int categories = _hidl_request.readInt32();
                    ArrayList<String> urns = _hidl_request.readStringVector();
                    int routing = _hidl_request.readInt32();
                    boolean hasKnownUserIntentEmergency = _hidl_request.readBool();
                    boolean isTesting = _hidl_request.readBool();
                    emergencyDial(serial3, dialInfo2, categories, urns, routing, hasKnownUserIntentEmergency, isTesting);
                    return;
                case 6:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial4 = _hidl_request.readInt32();
                    int gsmIndex = _hidl_request.readInt32();
                    hangup(serial4, gsmIndex);
                    return;
                case 7:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial5 = _hidl_request.readInt32();
                    hangupWaitingOrBackground(serial5);
                    return;
                case 8:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial6 = _hidl_request.readInt32();
                    hangupForegroundResumeBackground(serial6);
                    return;
                case 9:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial7 = _hidl_request.readInt32();
                    switchWaitingOrHoldingAndActive(serial7);
                    return;
                case 10:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial8 = _hidl_request.readInt32();
                    conference(serial8);
                    return;
                case 11:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial9 = _hidl_request.readInt32();
                    acceptCall(serial9);
                    return;
                case 12:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial10 = _hidl_request.readInt32();
                    rejectCall(serial10);
                    return;
                case 13:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial11 = _hidl_request.readInt32();
                    getLastCallFailCause(serial11);
                    return;
                case 14:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial12 = _hidl_request.readInt32();
                    String s = _hidl_request.readString();
                    startDtmf(serial12, s);
                    return;
                case 15:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial13 = _hidl_request.readInt32();
                    String s2 = _hidl_request.readString();
                    sendDtmf(serial13, s2);
                    return;
                case 16:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial14 = _hidl_request.readInt32();
                    stopDtmf(serial14);
                    return;
                case 17:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial15 = _hidl_request.readInt32();
                    getClir(serial15);
                    return;
                case 18:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial16 = _hidl_request.readInt32();
                    int status = _hidl_request.readInt32();
                    setClir(serial16, status);
                    return;
                case 19:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial17 = _hidl_request.readInt32();
                    getClip(serial17);
                    return;
                case 20:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial18 = _hidl_request.readInt32();
                    int serviceClass = _hidl_request.readInt32();
                    getCallWaiting(serial18, serviceClass);
                    return;
                case 21:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial19 = _hidl_request.readInt32();
                    boolean enable = _hidl_request.readBool();
                    int serviceClass2 = _hidl_request.readInt32();
                    setCallWaiting(serial19, enable, serviceClass2);
                    return;
                case 22:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial20 = _hidl_request.readInt32();
                    int gsmIndex2 = _hidl_request.readInt32();
                    separateConnection(serial20, gsmIndex2);
                    return;
                case 23:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial21 = _hidl_request.readInt32();
                    boolean enable2 = _hidl_request.readBool();
                    setMute(serial21, enable2);
                    return;
                case 24:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial22 = _hidl_request.readInt32();
                    explicitCallTransfer(serial22);
                    return;
                case 25:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial23 = _hidl_request.readInt32();
                    String facility = _hidl_request.readString();
                    String oldPassword = _hidl_request.readString();
                    String newPassword = _hidl_request.readString();
                    setBarringPassword(serial23, facility, oldPassword, newPassword);
                    return;
                case 26:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial24 = _hidl_request.readInt32();
                    String facility2 = _hidl_request.readString();
                    String password = _hidl_request.readString();
                    int serviceClass3 = _hidl_request.readInt32();
                    String appId = _hidl_request.readString();
                    getFacilityLockForApp(serial24, facility2, password, serviceClass3, appId);
                    return;
                case 27:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial25 = _hidl_request.readInt32();
                    String facility3 = _hidl_request.readString();
                    boolean lockState = _hidl_request.readBool();
                    String password2 = _hidl_request.readString();
                    int serviceClass4 = _hidl_request.readInt32();
                    String appId2 = _hidl_request.readString();
                    setFacilityLockForApp(serial25, facility3, lockState, password2, serviceClass4, appId2);
                    return;
                case 28:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial26 = _hidl_request.readInt32();
                    String ussd = _hidl_request.readString();
                    sendUssd(serial26, ussd);
                    return;
                case 29:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial27 = _hidl_request.readInt32();
                    initISIM(serial27);
                    return;
                case 30:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial28 = _hidl_request.readInt32();
                    boolean enabled = _hidl_request.readBool();
                    enableIms(serial28, enabled);
                    return;
                case 31:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial29 = _hidl_request.readInt32();
                    VideoPhoneDial dialInfo3 = new VideoPhoneDial();
                    dialInfo3.readFromParcel(_hidl_request);
                    videoPhoneDial(serial29, dialInfo3);
                    return;
                case 32:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial30 = _hidl_request.readInt32();
                    getImsCurrentCalls(serial30);
                    return;
                case 33:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial31 = _hidl_request.readInt32();
                    int callID = _hidl_request.readInt32();
                    volteCallFallBackToVoice(serial31, callID);
                    return;
                case 34:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial32 = _hidl_request.readInt32();
                    String numbers = _hidl_request.readString();
                    ImsInitialGroupCall(serial32, numbers);
                    return;
                case 35:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial33 = _hidl_request.readInt32();
                    String numbers2 = _hidl_request.readString();
                    ImsAddGroupCall(serial33, numbers2);
                    return;
                case 36:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial34 = _hidl_request.readInt32();
                    int type = _hidl_request.readInt32();
                    ImsHandover(serial34, type);
                    return;
                case 37:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial35 = _hidl_request.readInt32();
                    int status2 = _hidl_request.readInt32();
                    notifyImsHandoverStatusUpdate(serial35, status2);
                    return;
                case 38:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial36 = _hidl_request.readInt32();
                    ImsNetworkInfo networkInfo = new ImsNetworkInfo();
                    networkInfo.readFromParcel(_hidl_request);
                    notifyImsNetworkInfoChanged(serial36, networkInfo);
                    return;
                case 39:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial37 = _hidl_request.readInt32();
                    int type2 = _hidl_request.readInt32();
                    notifyImsCallEnd(serial37, type2);
                    return;
                case 40:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial38 = _hidl_request.readInt32();
                    int callId = _hidl_request.readInt32();
                    boolean enable3 = _hidl_request.readBool();
                    ImsHoldSingleCall(serial38, callId, enable3);
                    return;
                case 41:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial39 = _hidl_request.readInt32();
                    int callId2 = _hidl_request.readInt32();
                    boolean enable4 = _hidl_request.readBool();
                    ImsMuteSingleCall(serial39, callId2, enable4);
                    return;
                case 42:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial40 = _hidl_request.readInt32();
                    int callId3 = _hidl_request.readInt32();
                    boolean enable5 = _hidl_request.readBool();
                    ImsSilenceSingleCall(serial40, callId3, enable5);
                    return;
                case 43:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial41 = _hidl_request.readInt32();
                    boolean enable6 = _hidl_request.readBool();
                    ImsEnableLocalConference(serial41, enable6);
                    return;
                case 44:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial42 = _hidl_request.readInt32();
                    int state = _hidl_request.readInt32();
                    setImsVoiceCallAvailability(serial42, state);
                    return;
                case 45:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial43 = _hidl_request.readInt32();
                    getImsVoiceCallAvailability(serial43);
                    return;
                case 46:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial44 = _hidl_request.readInt32();
                    int callID2 = _hidl_request.readInt32();
                    int mediaRequest = _hidl_request.readInt32();
                    requestVolteCallMediaChange(serial44, callID2, mediaRequest);
                    return;
                case 47:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial45 = _hidl_request.readInt32();
                    int callID3 = _hidl_request.readInt32();
                    boolean isAccept = _hidl_request.readBool();
                    int videoCallMediaDirection = _hidl_request.readInt32();
                    responseVolteCallMediaChange(serial45, callID3, isAccept, videoCallMediaDirection);
                    return;
                case 48:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial46 = _hidl_request.readInt32();
                    queryColp(serial46);
                    return;
                case 49:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial47 = _hidl_request.readInt32();
                    queryColr(serial47);
                    return;
                case 50:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial48 = _hidl_request.readInt32();
                    int enable7 = _hidl_request.readInt32();
                    updateCLIP(serial48, enable7);
                    return;
                case 51:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial49 = _hidl_request.readInt32();
                    CallForwardInfoUri info = new CallForwardInfoUri();
                    info.readFromParcel(_hidl_request);
                    getCallForwardStatusUri(serial49, info);
                    return;
                case 52:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial50 = _hidl_request.readInt32();
                    CallForwardInfoUri info2 = new CallForwardInfoUri();
                    info2.readFromParcel(_hidl_request);
                    setCallForwardUri(serial50, info2);
                    return;
                case 53:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial51 = _hidl_request.readInt32();
                    DataProfileInfo dataProfileInfo = new DataProfileInfo();
                    dataProfileInfo.readFromParcel(_hidl_request);
                    setImsInitialAttachApn(serial51, dataProfileInfo);
                    return;
                case 54:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial52 = _hidl_request.readInt32();
                    String smsc = _hidl_request.readString();
                    setImsSmscAddress(serial52, smsc);
                    return;
                case 55:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial53 = _hidl_request.readInt32();
                    getImsBearerState(serial53);
                    return;
                case 56:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial54 = _hidl_request.readInt32();
                    boolean enable8 = _hidl_request.readBool();
                    notifyVoWifiEnable(serial54, enable8);
                    return;
                case 57:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial55 = _hidl_request.readInt32();
                    boolean inCall = _hidl_request.readBool();
                    notifyVoWifiCallStateChanged(serial55, inCall);
                    return;
                case 58:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial56 = _hidl_request.readInt32();
                    notifyDataRouterUpdate(serial56);
                    return;
                case 59:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial57 = _hidl_request.readInt32();
                    String callInfo = _hidl_request.readString();
                    notifyHandoverCallInfo(serial57, callInfo);
                    return;
                case 60:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial58 = _hidl_request.readInt32();
                    getVideoResolution(serial58);
                    return;
                case 61:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial59 = _hidl_request.readInt32();
                    int resolution = _hidl_request.readInt32();
                    setVideoResolution(serial59, resolution);
                    return;
                case 62:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial60 = _hidl_request.readInt32();
                    boolean enable9 = _hidl_request.readBool();
                    enableLocalHold(serial60, enable9);
                    return;
                case 63:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial61 = _hidl_request.readInt32();
                    boolean enable10 = _hidl_request.readBool();
                    enableWiFiParamReport(serial61, enable10);
                    return;
                case 64:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial62 = _hidl_request.readInt32();
                    int callId4 = _hidl_request.readInt32();
                    callMediaChangeRequestTimeOut(serial62, callId4);
                    return;
                case 65:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial63 = _hidl_request.readInt32();
                    int value = _hidl_request.readInt32();
                    getSpecialRatcap(serial63, value);
                    return;
                case 66:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial64 = _hidl_request.readInt32();
                    getImsPaniInfo(serial64);
                    return;
                case Constants.RCSSRAttr.TYPE_ID_SERVICE_ROUTE_HEADER /* 67 */:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial65 = _hidl_request.readInt32();
                    getSrvccCapbility(serial65);
                    return;
                case 68:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial66 = _hidl_request.readInt32();
                    getImsPcscfAddress(serial66);
                    return;
                case 69:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial67 = _hidl_request.readInt32();
                    String addr = _hidl_request.readString();
                    setImsPcscfAddress(serial67, addr);
                    return;
                case 70:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial68 = _hidl_request.readInt32();
                    getImsRegAddress(serial68);
                    return;
                case Constants.RCSSRAttr.TYPE_ID_URI_USER_PART /* 71 */:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial69 = _hidl_request.readInt32();
                    int IPType = _hidl_request.readInt32();
                    String address = _hidl_request.readString();
                    setImsRegAddress(serial69, IPType, address);
                    return;
                case Constants.RCSSRAttr.TYPE_ID_P_ACCESS_NETWORK_INFO_HEADER /* 72 */:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial70 = _hidl_request.readInt32();
                    int type3 = _hidl_request.readInt32();
                    setSmsBearer(serial70, type3);
                    return;
                case Constants.RCSSRAttr.TYPE_ID_P_LAST_ACCESS_NETWORK_INFO_HEADER /* 73 */:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial71 = _hidl_request.readInt32();
                    getSmsBearer(serial71);
                    return;
                case Constants.RCSSRAttr.TYPE_ID_CELLULAR_NETWORK_INFO_HEADER /* 74 */:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial72 = _hidl_request.readInt32();
                    getVoLTEAllowedPLMN(serial72);
                    return;
                case Constants.RCSSRAttr.TYPE_ID_P_ASSOCIATED_URI_HEADER /* 75 */:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial73 = _hidl_request.readInt32();
                    holdActiveCall(serial73);
                    return;
                case Constants.RCSSRAttr.TYPE_ID_RCSSR_END /* 76 */:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial74 = _hidl_request.readInt32();
                    String PAUstr = _hidl_request.readString();
                    setPAU(serial74, PAUstr);
                    return;
                case 77:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial75 = _hidl_request.readInt32();
                    int enable11 = _hidl_request.readInt32();
                    setRTTEnable(serial75, enable11);
                    return;
                case 78:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial76 = _hidl_request.readInt32();
                    getRTTAllowedPLMN(serial76);
                    return;
                case 79:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial77 = _hidl_request.readInt32();
                    Dial dialInfo4 = new Dial();
                    dialInfo4.readFromParcel(_hidl_request);
                    dialRTT(serial77, dialInfo4);
                    return;
                case 80:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial78 = _hidl_request.readInt32();
                    Dial dialInfo5 = new Dial();
                    dialInfo5.readFromParcel(_hidl_request);
                    int categories2 = _hidl_request.readInt32();
                    ArrayList<String> urns2 = _hidl_request.readStringVector();
                    int routing2 = _hidl_request.readInt32();
                    boolean hasKnownUserIntentEmergency2 = _hidl_request.readBool();
                    boolean isTesting2 = _hidl_request.readBool();
                    emergencyDialRTT(serial78, dialInfo5, categories2, urns2, routing2, hasKnownUserIntentEmergency2, isTesting2);
                    return;
                case 81:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial79 = _hidl_request.readInt32();
                    int enable12 = _hidl_request.readInt32();
                    setRTTChannelEnable(serial79, enable12);
                    return;
                case 82:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial80 = _hidl_request.readInt32();
                    String rttMessage = _hidl_request.readString();
                    sendRTTMessage(serial80, rttMessage);
                    return;
                case 83:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial81 = _hidl_request.readInt32();
                    getPAU(serial81);
                    return;
                case 84:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial82 = _hidl_request.readInt32();
                    int type4 = _hidl_request.readInt32();
                    notifyVoWifiWhiteList(serial82, type4);
                    return;
                case 85:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial83 = _hidl_request.readInt32();
                    getImsStackVersion(serial83);
                    return;
                case 86:
                    _hidl_request.enforceInterface(vendor.sprd.hardware.radio.ims.V1_0.IImsRadio.kInterfaceName);
                    int serial84 = _hidl_request.readInt32();
                    getImsUserAgent(serial84);
                    return;
                case 87:
                    _hidl_request.enforceInterface(IImsRadio.kInterfaceName);
                    int serial85 = _hidl_request.readInt32();
                    String userAgentName = _hidl_request.readString();
                    setCarrierImsUserAgent(serial85, userAgentName);
                    return;
                case 88:
                    _hidl_request.enforceInterface(IImsRadio.kInterfaceName);
                    int serial86 = _hidl_request.readInt32();
                    int token = _hidl_request.readInt32();
                    int appType = _hidl_request.readInt32();
                    String nafUrl = _hidl_request.readString();
                    ArrayList<Byte> securityProtocol = _hidl_request.readInt8Vector();
                    boolean forceBootStrapping = _hidl_request.readBool();
                    bootstrapAuthentication(serial86, token, appType, nafUrl, securityProtocol, forceBootStrapping);
                    return;
                case 89:
                    _hidl_request.enforceInterface(IImsRadio.kInterfaceName);
                    int serial87 = _hidl_request.readInt32();
                    ArrayList<UceCapabilitiesInfo> capabilities = UceCapabilitiesInfo.readVectorFromParcel(_hidl_request);
                    setUceCapabilities(serial87, capabilities);
                    return;
                case 90:
                    _hidl_request.enforceInterface(IImsRadio.kInterfaceName);
                    int serial88 = _hidl_request.readInt32();
                    String pidfXml = _hidl_request.readString();
                    publishCapabilities(serial88, pidfXml);
                    return;
                case 91:
                    _hidl_request.enforceInterface(IImsRadio.kInterfaceName);
                    int serial89 = _hidl_request.readInt32();
                    ArrayList<String> uris = _hidl_request.readStringVector();
                    subscribeForCapabilities(serial89, uris);
                    return;
                case 92:
                    _hidl_request.enforceInterface(IImsRadio.kInterfaceName);
                    int serial90 = _hidl_request.readInt32();
                    String contactUri = _hidl_request.readString();
                    ArrayList<String> optionsCapabilities = _hidl_request.readStringVector();
                    sendOptionsCapabilityRequest(serial90, contactUri, optionsCapabilities);
                    return;
                case 93:
                    _hidl_request.enforceInterface(IImsRadio.kInterfaceName);
                    int serial91 = _hidl_request.readInt32();
                    RcsSipMessage message = new RcsSipMessage();
                    message.readFromParcel(_hidl_request);
                    sendSipMessage(serial91, message);
                    return;
                case 94:
                    _hidl_request.enforceInterface(IImsRadio.kInterfaceName);
                    int serial92 = _hidl_request.readInt32();
                    ArrayList<String> featureTagList = _hidl_request.readStringVector();
                    updateSipDelegateRegistration(serial92, featureTagList);
                    return;
                case 95:
                    _hidl_request.enforceInterface(IImsRadio.kInterfaceName);
                    int serial93 = _hidl_request.readInt32();
                    triggerSipDelegateDeregistration(serial93);
                    return;
                case 96:
                    _hidl_request.enforceInterface(IImsRadio.kInterfaceName);
                    int serial94 = _hidl_request.readInt32();
                    int sipCode = _hidl_request.readInt32();
                    String sipReason = _hidl_request.readString();
                    triggerFullNetworkRegistration(serial94, sipCode, sipReason);
                    return;
                case 97:
                    _hidl_request.enforceInterface(IImsRadio.kInterfaceName);
                    int serial95 = _hidl_request.readInt32();
                    String callId5 = _hidl_request.readString();
                    closeDialog(serial95, callId5);
                    return;
                case 98:
                    _hidl_request.enforceInterface(IImsRadio.kInterfaceName);
                    int serial96 = _hidl_request.readInt32();
                    int state2 = _hidl_request.readInt32();
                    setLocalTone(serial96, state2);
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
