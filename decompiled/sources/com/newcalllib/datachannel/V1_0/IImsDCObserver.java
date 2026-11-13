package com.newcalllib.datachannel.V1_0;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public interface IImsDCObserver extends IInterface {
    public static final String DESCRIPTOR = "com.newcalllib.datachannel.V1_0.IImsDCObserver";

    void onDataChannelStateChange(ImsDCStatus imsDCStatus, int i) throws RemoteException;

    void onMessage(byte[] bArr, int i) throws RemoteException;

    public static class Default implements IImsDCObserver {
        @Override // com.newcalllib.datachannel.V1_0.IImsDCObserver
        public void onDataChannelStateChange(ImsDCStatus status, int errCode) throws RemoteException {
        }

        @Override // com.newcalllib.datachannel.V1_0.IImsDCObserver
        public void onMessage(byte[] data, int length) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IImsDCObserver {
        static final int TRANSACTION_onDataChannelStateChange = 1;
        static final int TRANSACTION_onMessage = 2;

        public Stub() {
            attachInterface(this, IImsDCObserver.DESCRIPTOR);
        }

        public static IImsDCObserver asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IImsDCObserver.DESCRIPTOR);
            if (iin != null && (iin instanceof IImsDCObserver)) {
                return (IImsDCObserver) iin;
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
                data.enforceInterface(IImsDCObserver.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IImsDCObserver.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    ImsDCStatus _arg0 = (ImsDCStatus) data.readTypedObject(ImsDCStatus.CREATOR);
                    int _arg1 = data.readInt();
                    data.enforceNoDataAvail();
                    onDataChannelStateChange(_arg0, _arg1);
                    reply.writeNoException();
                    return true;
                case 2:
                    byte[] _arg2 = data.createByteArray();
                    int _arg3 = data.readInt();
                    data.enforceNoDataAvail();
                    onMessage(_arg2, _arg3);
                    reply.writeNoException();
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IImsDCObserver {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IImsDCObserver.DESCRIPTOR;
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsDCObserver
            public void onDataChannelStateChange(ImsDCStatus status, int errCode) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsDCObserver.DESCRIPTOR);
                    _data.writeTypedObject(status, 0);
                    _data.writeInt(errCode);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsDCObserver
            public void onMessage(byte[] data, int length) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsDCObserver.DESCRIPTOR);
                    _data.writeByteArray(data);
                    _data.writeInt(length);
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
