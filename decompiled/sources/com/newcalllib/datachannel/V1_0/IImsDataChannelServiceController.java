package com.newcalllib.datachannel.V1_0;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public interface IImsDataChannelServiceController extends IInterface {
    public static final String DESCRIPTOR = "com.newcalllib.datachannel.V1_0.IImsDataChannelServiceController";

    void createImsDataChannel(String[] strArr, String str, int i, String str2, String str3) throws RemoteException;

    void setImsDataChannelCallback(IImsDataChannelCallback iImsDataChannelCallback, int i, String str) throws RemoteException;

    public static class Default implements IImsDataChannelServiceController {
        @Override // com.newcalllib.datachannel.V1_0.IImsDataChannelServiceController
        public void createImsDataChannel(String[] dcLabels, String appInfoXml, int slotId, String telecomCallId, String phoneNumber) throws RemoteException {
        }

        @Override // com.newcalllib.datachannel.V1_0.IImsDataChannelServiceController
        public void setImsDataChannelCallback(IImsDataChannelCallback l, int slotId, String telecomCallId) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IImsDataChannelServiceController {
        static final int TRANSACTION_createImsDataChannel = 1;
        static final int TRANSACTION_setImsDataChannelCallback = 2;

        public Stub() {
            attachInterface(this, IImsDataChannelServiceController.DESCRIPTOR);
        }

        public static IImsDataChannelServiceController asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IImsDataChannelServiceController.DESCRIPTOR);
            if (iin != null && (iin instanceof IImsDataChannelServiceController)) {
                return (IImsDataChannelServiceController) iin;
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
                data.enforceInterface(IImsDataChannelServiceController.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IImsDataChannelServiceController.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    String[] _arg0 = data.createStringArray();
                    String _arg1 = data.readString();
                    int _arg2 = data.readInt();
                    String _arg3 = data.readString();
                    String _arg4 = data.readString();
                    data.enforceNoDataAvail();
                    createImsDataChannel(_arg0, _arg1, _arg2, _arg3, _arg4);
                    reply.writeNoException();
                    return true;
                case 2:
                    IImsDataChannelCallback _arg5 = IImsDataChannelCallback.Stub.asInterface(data.readStrongBinder());
                    int _arg6 = data.readInt();
                    String _arg7 = data.readString();
                    data.enforceNoDataAvail();
                    setImsDataChannelCallback(_arg5, _arg6, _arg7);
                    reply.writeNoException();
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IImsDataChannelServiceController {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IImsDataChannelServiceController.DESCRIPTOR;
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsDataChannelServiceController
            public void createImsDataChannel(String[] dcLabels, String appInfoXml, int slotId, String telecomCallId, String phoneNumber) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsDataChannelServiceController.DESCRIPTOR);
                    _data.writeStringArray(dcLabels);
                    _data.writeString(appInfoXml);
                    _data.writeInt(slotId);
                    _data.writeString(telecomCallId);
                    _data.writeString(phoneNumber);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsDataChannelServiceController
            public void setImsDataChannelCallback(IImsDataChannelCallback l, int slotId, String telecomCallId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsDataChannelServiceController.DESCRIPTOR);
                    _data.writeStrongInterface(l);
                    _data.writeInt(slotId);
                    _data.writeString(telecomCallId);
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
