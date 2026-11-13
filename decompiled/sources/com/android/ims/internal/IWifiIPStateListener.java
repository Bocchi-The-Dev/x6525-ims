package com.android.ims.internal;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: /tmp/imsx/classes2.dex */
public interface IWifiIPStateListener extends IInterface {
    public static final String DESCRIPTOR = "com.android.ims.internal.IWifiIPStateListener";

    void onWifiIPStateChange(boolean z, boolean z2) throws RemoteException;

    public static class Default implements IWifiIPStateListener {
        @Override // com.android.ims.internal.IWifiIPStateListener
        public void onWifiIPStateChange(boolean isWifiConnected, boolean isWifiIPAvailable) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IWifiIPStateListener {
        static final int TRANSACTION_onWifiIPStateChange = 1;

        public Stub() {
            attachInterface(this, IWifiIPStateListener.DESCRIPTOR);
        }

        public static IWifiIPStateListener asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IWifiIPStateListener.DESCRIPTOR);
            if (iin != null && (iin instanceof IWifiIPStateListener)) {
                return (IWifiIPStateListener) iin;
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
                data.enforceInterface(IWifiIPStateListener.DESCRIPTOR);
            }
            switch (code) {
                case 1598968902:
                    reply.writeString(IWifiIPStateListener.DESCRIPTOR);
                    return true;
                default:
                    switch (code) {
                        case 1:
                            boolean _arg0 = data.readBoolean();
                            boolean _arg1 = data.readBoolean();
                            data.enforceNoDataAvail();
                            onWifiIPStateChange(_arg0, _arg1);
                            reply.writeNoException();
                            return true;
                        default:
                            return super.onTransact(code, data, reply, flags);
                    }
            }
        }

        private static class Proxy implements IWifiIPStateListener {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IWifiIPStateListener.DESCRIPTOR;
            }

            @Override // com.android.ims.internal.IWifiIPStateListener
            public void onWifiIPStateChange(boolean isWifiConnected, boolean isWifiIPAvailable) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IWifiIPStateListener.DESCRIPTOR);
                    _data.writeBoolean(isWifiConnected);
                    _data.writeBoolean(isWifiIPAvailable);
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
