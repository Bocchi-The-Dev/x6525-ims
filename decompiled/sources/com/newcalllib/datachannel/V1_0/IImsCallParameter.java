package com.newcalllib.datachannel.V1_0;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public interface IImsCallParameter extends IInterface {
    public static final String DESCRIPTOR = "com.newcalllib.datachannel.V1_0.IImsCallParameter";

    void setImsVideoCallParameterCallback(IImsVideoCallParameterCallback iImsVideoCallParameterCallback, int i, String str) throws RemoteException;

    public static class Default implements IImsCallParameter {
        @Override // com.newcalllib.datachannel.V1_0.IImsCallParameter
        public void setImsVideoCallParameterCallback(IImsVideoCallParameterCallback callBack, int slotId, String callId) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IImsCallParameter {
        static final int TRANSACTION_setImsVideoCallParameterCallback = 1;

        public Stub() {
            attachInterface(this, IImsCallParameter.DESCRIPTOR);
        }

        public static IImsCallParameter asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IImsCallParameter.DESCRIPTOR);
            if (iin != null && (iin instanceof IImsCallParameter)) {
                return (IImsCallParameter) iin;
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
                data.enforceInterface(IImsCallParameter.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IImsCallParameter.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    IImsVideoCallParameterCallback _arg0 = IImsVideoCallParameterCallback.Stub.asInterface(data.readStrongBinder());
                    int _arg1 = data.readInt();
                    String _arg2 = data.readString();
                    data.enforceNoDataAvail();
                    setImsVideoCallParameterCallback(_arg0, _arg1, _arg2);
                    reply.writeNoException();
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IImsCallParameter {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IImsCallParameter.DESCRIPTOR;
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsCallParameter
            public void setImsVideoCallParameterCallback(IImsVideoCallParameterCallback callBack, int slotId, String callId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsCallParameter.DESCRIPTOR);
                    _data.writeStrongInterface(callBack);
                    _data.writeInt(slotId);
                    _data.writeString(callId);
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
