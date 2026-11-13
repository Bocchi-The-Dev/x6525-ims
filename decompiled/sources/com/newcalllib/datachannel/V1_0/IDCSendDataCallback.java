package com.newcalllib.datachannel.V1_0;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public interface IDCSendDataCallback extends IInterface {
    public static final String DESCRIPTOR = "com.newcalllib.datachannel.V1_0.IDCSendDataCallback";

    void onSendDataResult(int i) throws RemoteException;

    public static class Default implements IDCSendDataCallback {
        @Override // com.newcalllib.datachannel.V1_0.IDCSendDataCallback
        public void onSendDataResult(int status) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IDCSendDataCallback {
        static final int TRANSACTION_onSendDataResult = 1;

        public Stub() {
            attachInterface(this, IDCSendDataCallback.DESCRIPTOR);
        }

        public static IDCSendDataCallback asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IDCSendDataCallback.DESCRIPTOR);
            if (iin != null && (iin instanceof IDCSendDataCallback)) {
                return (IDCSendDataCallback) iin;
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
                data.enforceInterface(IDCSendDataCallback.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IDCSendDataCallback.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    data.enforceNoDataAvail();
                    onSendDataResult(_arg0);
                    reply.writeNoException();
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IDCSendDataCallback {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IDCSendDataCallback.DESCRIPTOR;
            }

            @Override // com.newcalllib.datachannel.V1_0.IDCSendDataCallback
            public void onSendDataResult(int status) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDCSendDataCallback.DESCRIPTOR);
                    _data.writeInt(status);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
