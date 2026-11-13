package com.newcalllib.datachannel.V1_0;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public interface IImsVideoCallParameterCallback extends IInterface {
    public static final String DESCRIPTOR = "com.newcalllib.datachannel.V1_0.IImsVideoCallParameterCallback";

    void onAudioCallParameterResponse(IAudioCallParameter iAudioCallParameter, int i, String str) throws RemoteException;

    void onVideoCallParameterResponse(IVideoCallParameter iVideoCallParameter, int i, String str) throws RemoteException;

    public static class Default implements IImsVideoCallParameterCallback {
        @Override // com.newcalllib.datachannel.V1_0.IImsVideoCallParameterCallback
        public void onVideoCallParameterResponse(IVideoCallParameter param, int slotId, String callId) throws RemoteException {
        }

        @Override // com.newcalllib.datachannel.V1_0.IImsVideoCallParameterCallback
        public void onAudioCallParameterResponse(IAudioCallParameter param, int slotId, String callId) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IImsVideoCallParameterCallback {
        static final int TRANSACTION_onAudioCallParameterResponse = 2;
        static final int TRANSACTION_onVideoCallParameterResponse = 1;

        public Stub() {
            attachInterface(this, IImsVideoCallParameterCallback.DESCRIPTOR);
        }

        public static IImsVideoCallParameterCallback asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IImsVideoCallParameterCallback.DESCRIPTOR);
            if (iin != null && (iin instanceof IImsVideoCallParameterCallback)) {
                return (IImsVideoCallParameterCallback) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code >= 1 && code <= 16777215) {
                data.enforceInterface(IImsVideoCallParameterCallback.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IImsVideoCallParameterCallback.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    IVideoCallParameter _arg0 = (IVideoCallParameter) data.readTypedObject(IVideoCallParameter.CREATOR);
                    int _arg1 = data.readInt();
                    String _arg2 = data.readString();
                    data.enforceNoDataAvail();
                    onVideoCallParameterResponse(_arg0, _arg1, _arg2);
                    reply.writeNoException();
                    return true;
                case 2:
                    IAudioCallParameter _arg3 = (IAudioCallParameter) data.readTypedObject(IAudioCallParameter.CREATOR);
                    int _arg4 = data.readInt();
                    String _arg5 = data.readString();
                    data.enforceNoDataAvail();
                    onAudioCallParameterResponse(_arg3, _arg4, _arg5);
                    reply.writeNoException();
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IImsVideoCallParameterCallback {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IImsVideoCallParameterCallback.DESCRIPTOR;
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsVideoCallParameterCallback
            public void onVideoCallParameterResponse(IVideoCallParameter param, int slotId, String callId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsVideoCallParameterCallback.DESCRIPTOR);
                    _data.writeTypedObject(param, 0);
                    _data.writeInt(slotId);
                    _data.writeString(callId);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsVideoCallParameterCallback
            public void onAudioCallParameterResponse(IAudioCallParameter param, int slotId, String callId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsVideoCallParameterCallback.DESCRIPTOR);
                    _data.writeTypedObject(param, 0);
                    _data.writeInt(slotId);
                    _data.writeString(callId);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
