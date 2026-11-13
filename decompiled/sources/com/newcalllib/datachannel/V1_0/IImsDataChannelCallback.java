package com.newcalllib.datachannel.V1_0;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public interface IImsDataChannelCallback extends IInterface {
    public static final String DESCRIPTOR = "com.newcalllib.datachannel.V1_0.IImsDataChannelCallback";

    void onApplicationDataChannelResponse(IImsDataChannel iImsDataChannel) throws RemoteException;

    void onBootstrapDataChannelResponse(IImsDataChannel iImsDataChannel) throws RemoteException;

    public static class Default implements IImsDataChannelCallback {
        @Override // com.newcalllib.datachannel.V1_0.IImsDataChannelCallback
        public void onBootstrapDataChannelResponse(IImsDataChannel dc) throws RemoteException {
        }

        @Override // com.newcalllib.datachannel.V1_0.IImsDataChannelCallback
        public void onApplicationDataChannelResponse(IImsDataChannel dc) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IImsDataChannelCallback {
        static final int TRANSACTION_onApplicationDataChannelResponse = 2;
        static final int TRANSACTION_onBootstrapDataChannelResponse = 1;

        public Stub() {
            attachInterface(this, IImsDataChannelCallback.DESCRIPTOR);
        }

        public static IImsDataChannelCallback asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IImsDataChannelCallback.DESCRIPTOR);
            if (iin != null && (iin instanceof IImsDataChannelCallback)) {
                return (IImsDataChannelCallback) iin;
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
                data.enforceInterface(IImsDataChannelCallback.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IImsDataChannelCallback.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    IImsDataChannel _arg0 = IImsDataChannel.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    onBootstrapDataChannelResponse(_arg0);
                    reply.writeNoException();
                    return true;
                case 2:
                    IImsDataChannel _arg1 = IImsDataChannel.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    onApplicationDataChannelResponse(_arg1);
                    reply.writeNoException();
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IImsDataChannelCallback {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IImsDataChannelCallback.DESCRIPTOR;
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsDataChannelCallback
            public void onBootstrapDataChannelResponse(IImsDataChannel dc) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsDataChannelCallback.DESCRIPTOR);
                    _data.writeStrongInterface(dc);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsDataChannelCallback
            public void onApplicationDataChannelResponse(IImsDataChannel dc) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsDataChannelCallback.DESCRIPTOR);
                    _data.writeStrongInterface(dc);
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
