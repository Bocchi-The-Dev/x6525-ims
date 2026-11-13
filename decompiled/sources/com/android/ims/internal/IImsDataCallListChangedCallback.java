package com.android.ims.internal;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import java.util.List;

/* JADX INFO: loaded from: /tmp/imsx/classes2.dex */
public interface IImsDataCallListChangedCallback extends IInterface {
    public static final String DESCRIPTOR = "com.android.ims.internal.IImsDataCallListChangedCallback";

    void onImsDataCallListChanged(int i, List<DataCallResponse> list) throws RemoteException;

    public static class Default implements IImsDataCallListChangedCallback {
        @Override // com.android.ims.internal.IImsDataCallListChangedCallback
        public void onImsDataCallListChanged(int slotId, List<DataCallResponse> dcList) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IImsDataCallListChangedCallback {
        static final int TRANSACTION_onImsDataCallListChanged = 1;

        public Stub() {
            attachInterface(this, IImsDataCallListChangedCallback.DESCRIPTOR);
        }

        public static IImsDataCallListChangedCallback asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IImsDataCallListChangedCallback.DESCRIPTOR);
            if (iin != null && (iin instanceof IImsDataCallListChangedCallback)) {
                return (IImsDataCallListChangedCallback) iin;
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
                data.enforceInterface(IImsDataCallListChangedCallback.DESCRIPTOR);
            }
            switch (code) {
                case 1598968902:
                    reply.writeString(IImsDataCallListChangedCallback.DESCRIPTOR);
                    return true;
                default:
                    switch (code) {
                        case 1:
                            int _arg0 = data.readInt();
                            List<DataCallResponse> _arg1 = data.createTypedArrayList(DataCallResponse.CREATOR);
                            data.enforceNoDataAvail();
                            onImsDataCallListChanged(_arg0, _arg1);
                            reply.writeNoException();
                            return true;
                        default:
                            return super.onTransact(code, data, reply, flags);
                    }
            }
        }

        private static class Proxy implements IImsDataCallListChangedCallback {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IImsDataCallListChangedCallback.DESCRIPTOR;
            }

            @Override // com.android.ims.internal.IImsDataCallListChangedCallback
            public void onImsDataCallListChanged(int slotId, List<DataCallResponse> dcList) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsDataCallListChangedCallback.DESCRIPTOR);
                    _data.writeInt(slotId);
                    _data.writeTypedList(dcList, 0);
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
