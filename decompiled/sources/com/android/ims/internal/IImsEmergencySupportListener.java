package com.android.ims.internal;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: /tmp/imsx/classes2.dex */
public interface IImsEmergencySupportListener extends IInterface {
    public static final String DESCRIPTOR = "com.android.ims.internal.IImsEmergencySupportListener";

    void onImsEmergencySupport(int i, int i2) throws RemoteException;

    public static class Default implements IImsEmergencySupportListener {
        @Override // com.android.ims.internal.IImsEmergencySupportListener
        public void onImsEmergencySupport(int slotId, int support) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IImsEmergencySupportListener {
        static final int TRANSACTION_onImsEmergencySupport = 1;

        public Stub() {
            attachInterface(this, IImsEmergencySupportListener.DESCRIPTOR);
        }

        public static IImsEmergencySupportListener asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IImsEmergencySupportListener.DESCRIPTOR);
            if (iin != null && (iin instanceof IImsEmergencySupportListener)) {
                return (IImsEmergencySupportListener) iin;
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
                data.enforceInterface(IImsEmergencySupportListener.DESCRIPTOR);
            }
            switch (code) {
                case 1598968902:
                    reply.writeString(IImsEmergencySupportListener.DESCRIPTOR);
                    return true;
                default:
                    switch (code) {
                        case 1:
                            int _arg0 = data.readInt();
                            int _arg1 = data.readInt();
                            data.enforceNoDataAvail();
                            onImsEmergencySupport(_arg0, _arg1);
                            reply.writeNoException();
                            return true;
                        default:
                            return super.onTransact(code, data, reply, flags);
                    }
            }
        }

        private static class Proxy implements IImsEmergencySupportListener {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IImsEmergencySupportListener.DESCRIPTOR;
            }

            @Override // com.android.ims.internal.IImsEmergencySupportListener
            public void onImsEmergencySupport(int slotId, int support) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsEmergencySupportListener.DESCRIPTOR);
                    _data.writeInt(slotId);
                    _data.writeInt(support);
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
