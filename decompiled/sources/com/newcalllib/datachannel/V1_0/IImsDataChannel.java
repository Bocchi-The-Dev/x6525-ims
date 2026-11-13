package com.newcalllib.datachannel.V1_0;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public interface IImsDataChannel extends IInterface {
    public static final String DESCRIPTOR = "com.newcalllib.datachannel.V1_0.IImsDataChannel";

    long bufferedAmount() throws RemoteException;

    void close() throws RemoteException;

    int getDCType() throws RemoteException;

    String getDcLabel() throws RemoteException;

    String getPhoneNumber() throws RemoteException;

    ImsDCStatus getState() throws RemoteException;

    String getStreamId() throws RemoteException;

    String getSubProtocol() throws RemoteException;

    String getTelecomCallId() throws RemoteException;

    void registerObserver(IImsDCObserver iImsDCObserver) throws RemoteException;

    boolean send(byte[] bArr, int i, IDCSendDataCallback iDCSendDataCallback) throws RemoteException;

    void unregisterObserver() throws RemoteException;

    public static class Default implements IImsDataChannel {
        @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
        public void registerObserver(IImsDCObserver l) throws RemoteException {
        }

        @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
        public void unregisterObserver() throws RemoteException {
        }

        @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
        public boolean send(byte[] data, int length, IDCSendDataCallback l) throws RemoteException {
            return false;
        }

        @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
        public void close() throws RemoteException {
        }

        @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
        public String getDcLabel() throws RemoteException {
            return null;
        }

        @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
        public String getSubProtocol() throws RemoteException {
            return null;
        }

        @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
        public long bufferedAmount() throws RemoteException {
            return 0L;
        }

        @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
        public int getDCType() throws RemoteException {
            return 0;
        }

        @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
        public ImsDCStatus getState() throws RemoteException {
            return null;
        }

        @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
        public String getTelecomCallId() throws RemoteException {
            return null;
        }

        @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
        public String getStreamId() throws RemoteException {
            return null;
        }

        @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
        public String getPhoneNumber() throws RemoteException {
            return null;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IImsDataChannel {
        static final int TRANSACTION_bufferedAmount = 7;
        static final int TRANSACTION_close = 4;
        static final int TRANSACTION_getDCType = 8;
        static final int TRANSACTION_getDcLabel = 5;
        static final int TRANSACTION_getPhoneNumber = 12;
        static final int TRANSACTION_getState = 9;
        static final int TRANSACTION_getStreamId = 11;
        static final int TRANSACTION_getSubProtocol = 6;
        static final int TRANSACTION_getTelecomCallId = 10;
        static final int TRANSACTION_registerObserver = 1;
        static final int TRANSACTION_send = 3;
        static final int TRANSACTION_unregisterObserver = 2;

        public Stub() {
            attachInterface(this, IImsDataChannel.DESCRIPTOR);
        }

        public static IImsDataChannel asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IImsDataChannel.DESCRIPTOR);
            if (iin != null && (iin instanceof IImsDataChannel)) {
                return (IImsDataChannel) iin;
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
                data.enforceInterface(IImsDataChannel.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IImsDataChannel.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    IImsDCObserver _arg0 = IImsDCObserver.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    registerObserver(_arg0);
                    reply.writeNoException();
                    return true;
                case 2:
                    unregisterObserver();
                    reply.writeNoException();
                    return true;
                case 3:
                    byte[] _arg1 = data.createByteArray();
                    int _arg2 = data.readInt();
                    IDCSendDataCallback _arg3 = IDCSendDataCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    boolean _result = send(_arg1, _arg2, _arg3);
                    reply.writeNoException();
                    reply.writeBoolean(_result);
                    return true;
                case 4:
                    close();
                    reply.writeNoException();
                    return true;
                case 5:
                    String _result2 = getDcLabel();
                    reply.writeNoException();
                    reply.writeString(_result2);
                    return true;
                case 6:
                    String _result3 = getSubProtocol();
                    reply.writeNoException();
                    reply.writeString(_result3);
                    return true;
                case 7:
                    long _result4 = bufferedAmount();
                    reply.writeNoException();
                    reply.writeLong(_result4);
                    return true;
                case 8:
                    int _result5 = getDCType();
                    reply.writeNoException();
                    reply.writeInt(_result5);
                    return true;
                case 9:
                    ImsDCStatus _result6 = getState();
                    reply.writeNoException();
                    reply.writeTypedObject(_result6, 1);
                    return true;
                case 10:
                    String _result7 = getTelecomCallId();
                    reply.writeNoException();
                    reply.writeString(_result7);
                    return true;
                case 11:
                    String _result8 = getStreamId();
                    reply.writeNoException();
                    reply.writeString(_result8);
                    return true;
                case 12:
                    String _result9 = getPhoneNumber();
                    reply.writeNoException();
                    reply.writeString(_result9);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IImsDataChannel {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IImsDataChannel.DESCRIPTOR;
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
            public void registerObserver(IImsDCObserver l) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsDataChannel.DESCRIPTOR);
                    _data.writeStrongInterface(l);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
            public void unregisterObserver() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsDataChannel.DESCRIPTOR);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
            public boolean send(byte[] data, int length, IDCSendDataCallback l) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsDataChannel.DESCRIPTOR);
                    _data.writeByteArray(data);
                    _data.writeInt(length);
                    _data.writeStrongInterface(l);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
            public void close() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsDataChannel.DESCRIPTOR);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
            public String getDcLabel() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsDataChannel.DESCRIPTOR);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
            public String getSubProtocol() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsDataChannel.DESCRIPTOR);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
            public long bufferedAmount() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsDataChannel.DESCRIPTOR);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                    long _result = _reply.readLong();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
            public int getDCType() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsDataChannel.DESCRIPTOR);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
            public ImsDCStatus getState() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsDataChannel.DESCRIPTOR);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                    ImsDCStatus _result = (ImsDCStatus) _reply.readTypedObject(ImsDCStatus.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
            public String getTelecomCallId() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsDataChannel.DESCRIPTOR);
                    this.mRemote.transact(10, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
            public String getStreamId() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsDataChannel.DESCRIPTOR);
                    this.mRemote.transact(11, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.newcalllib.datachannel.V1_0.IImsDataChannel
            public String getPhoneNumber() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsDataChannel.DESCRIPTOR);
                    this.mRemote.transact(12, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
