package vendor.unisoc.frameworks.srmi;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public interface ISrmiChannel extends IInterface {
    public static final String DESCRIPTOR = "vendor$unisoc$frameworks$srmi$ISrmiChannel".replace('$', '.');
    public static final String HASH = "151b4855369d15ef4d9be5bb9ec3c3559c87a191";
    public static final int VERSION = 1;

    int allocTxMessage(int i) throws RemoteException;

    void freeRxMessage(int i) throws RemoteException;

    void freeTxMessage(int i) throws RemoteException;

    byte getByteExtra(int i, int i2) throws RemoteException;

    int getIntExtra(int i, int i2) throws RemoteException;

    String getInterfaceHash() throws RemoteException;

    int getInterfaceVersion() throws RemoteException;

    int getShortExtra(int i, int i2) throws RemoteException;

    String getStringExtra(int i, int i2) throws RemoteException;

    String getTLV(int i, int i2) throws RemoteException;

    int putByteExtra(int i, int i2, byte b) throws RemoteException;

    int putIntExtra(int i, int i2, int i3) throws RemoteException;

    int putShortExtra(int i, int i2, int i3) throws RemoteException;

    int putStringExtra(int i, int i2, String str) throws RemoteException;

    int putTLV(int i, int i2, String str) throws RemoteException;

    int recvMessage() throws RemoteException;

    void registerCallback(ISrmiCallback iSrmiCallback) throws RemoteException;

    int sendByteMessage(int i, int i2, byte b) throws RemoteException;

    int sendIntMessage(int i, int i2, int i3, int i4) throws RemoteException;

    int sendMessage(int i) throws RemoteException;

    int sendStringMessage(int i, int i2, String str) throws RemoteException;

    void unRegisterCallback(ISrmiCallback iSrmiCallback) throws RemoteException;

    public static class Default implements ISrmiChannel {
        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public void registerCallback(ISrmiCallback callback) throws RemoteException {
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public void unRegisterCallback(ISrmiCallback callback) throws RemoteException {
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public int allocTxMessage(int msgId) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public void freeTxMessage(int msgId) throws RemoteException {
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public void freeRxMessage(int msgId) throws RemoteException {
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public int sendMessage(int msgId) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public int sendStringMessage(int msgId, int attr, String msg) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public int sendIntMessage(int msgId, int type, int attr, int msg) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public int sendByteMessage(int msgId, int attr, byte msg) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public int recvMessage() throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public int putByteExtra(int msgId, int attr, byte value) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public int putShortExtra(int msgId, int attr, int value) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public int putIntExtra(int msgId, int attr, int value) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public int putStringExtra(int msgId, int attr, String value) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public byte getByteExtra(int msgId, int attr) throws RemoteException {
            return (byte) 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public int getShortExtra(int msgId, int attr) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public int getIntExtra(int msgId, int attr) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public String getStringExtra(int msgId, int attr) throws RemoteException {
            return null;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public String getTLV(int msgId, int attr) throws RemoteException {
            return null;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public int putTLV(int msgId, int attr, String value) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public int getInterfaceVersion() {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
        public String getInterfaceHash() {
            return "";
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements ISrmiChannel {
        static final int TRANSACTION_allocTxMessage = 3;
        static final int TRANSACTION_freeRxMessage = 5;
        static final int TRANSACTION_freeTxMessage = 4;
        static final int TRANSACTION_getByteExtra = 15;
        static final int TRANSACTION_getIntExtra = 17;
        static final int TRANSACTION_getInterfaceHash = 16777214;
        static final int TRANSACTION_getInterfaceVersion = 16777215;
        static final int TRANSACTION_getShortExtra = 16;
        static final int TRANSACTION_getStringExtra = 18;
        static final int TRANSACTION_getTLV = 19;
        static final int TRANSACTION_putByteExtra = 11;
        static final int TRANSACTION_putIntExtra = 13;
        static final int TRANSACTION_putShortExtra = 12;
        static final int TRANSACTION_putStringExtra = 14;
        static final int TRANSACTION_putTLV = 20;
        static final int TRANSACTION_recvMessage = 10;
        static final int TRANSACTION_registerCallback = 1;
        static final int TRANSACTION_sendByteMessage = 9;
        static final int TRANSACTION_sendIntMessage = 8;
        static final int TRANSACTION_sendMessage = 6;
        static final int TRANSACTION_sendStringMessage = 7;
        static final int TRANSACTION_unRegisterCallback = 2;

        public Stub() {
            markVintfStability();
            attachInterface(this, DESCRIPTOR);
        }

        public static ISrmiChannel asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof ISrmiChannel)) {
                return (ISrmiChannel) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public static String getDefaultTransactionName(int transactionCode) {
            switch (transactionCode) {
                case 1:
                    return "registerCallback";
                case 2:
                    return "unRegisterCallback";
                case 3:
                    return "allocTxMessage";
                case 4:
                    return "freeTxMessage";
                case 5:
                    return "freeRxMessage";
                case 6:
                    return "sendMessage";
                case 7:
                    return "sendStringMessage";
                case 8:
                    return "sendIntMessage";
                case 9:
                    return "sendByteMessage";
                case 10:
                    return "recvMessage";
                case 11:
                    return "putByteExtra";
                case 12:
                    return "putShortExtra";
                case 13:
                    return "putIntExtra";
                case 14:
                    return "putStringExtra";
                case 15:
                    return "getByteExtra";
                case 16:
                    return "getShortExtra";
                case 17:
                    return "getIntExtra";
                case 18:
                    return "getStringExtra";
                case 19:
                    return "getTLV";
                case 20:
                    return "putTLV";
                case TRANSACTION_getInterfaceHash /* 16777214 */:
                    return "getInterfaceHash";
                case TRANSACTION_getInterfaceVersion /* 16777215 */:
                    return "getInterfaceVersion";
                default:
                    return null;
            }
        }

        public String getTransactionName(int transactionCode) {
            return getDefaultTransactionName(transactionCode);
        }

        @Override // android.os.Binder
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            String descriptor = DESCRIPTOR;
            if (code >= 1 && code <= TRANSACTION_getInterfaceVersion) {
                data.enforceInterface(descriptor);
            }
            if (code == 1598968902) {
                reply.writeString(descriptor);
                return true;
            }
            if (code == TRANSACTION_getInterfaceVersion) {
                reply.writeNoException();
                reply.writeInt(getInterfaceVersion());
                return true;
            }
            if (code == TRANSACTION_getInterfaceHash) {
                reply.writeNoException();
                reply.writeString(getInterfaceHash());
                return true;
            }
            switch (code) {
                case 1:
                    ISrmiCallback _arg0 = ISrmiCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    registerCallback(_arg0);
                    reply.writeNoException();
                    return true;
                case 2:
                    ISrmiCallback _arg1 = ISrmiCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    unRegisterCallback(_arg1);
                    reply.writeNoException();
                    return true;
                case 3:
                    int _arg2 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result = allocTxMessage(_arg2);
                    reply.writeNoException();
                    reply.writeInt(_result);
                    return true;
                case 4:
                    int _arg3 = data.readInt();
                    data.enforceNoDataAvail();
                    freeTxMessage(_arg3);
                    reply.writeNoException();
                    return true;
                case 5:
                    int _arg4 = data.readInt();
                    data.enforceNoDataAvail();
                    freeRxMessage(_arg4);
                    reply.writeNoException();
                    return true;
                case 6:
                    int _arg5 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result2 = sendMessage(_arg5);
                    reply.writeNoException();
                    reply.writeInt(_result2);
                    return true;
                case 7:
                    int _arg6 = data.readInt();
                    int _arg7 = data.readInt();
                    String _arg8 = data.readString();
                    data.enforceNoDataAvail();
                    int _result3 = sendStringMessage(_arg6, _arg7, _arg8);
                    reply.writeNoException();
                    reply.writeInt(_result3);
                    return true;
                case 8:
                    int _arg9 = data.readInt();
                    int _arg10 = data.readInt();
                    int _arg11 = data.readInt();
                    int _arg12 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result4 = sendIntMessage(_arg9, _arg10, _arg11, _arg12);
                    reply.writeNoException();
                    reply.writeInt(_result4);
                    return true;
                case 9:
                    int _arg13 = data.readInt();
                    int _arg14 = data.readInt();
                    byte _arg15 = data.readByte();
                    data.enforceNoDataAvail();
                    int _result5 = sendByteMessage(_arg13, _arg14, _arg15);
                    reply.writeNoException();
                    reply.writeInt(_result5);
                    return true;
                case 10:
                    int _result6 = recvMessage();
                    reply.writeNoException();
                    reply.writeInt(_result6);
                    return true;
                case 11:
                    int _arg16 = data.readInt();
                    int _arg17 = data.readInt();
                    byte _arg18 = data.readByte();
                    data.enforceNoDataAvail();
                    int _result7 = putByteExtra(_arg16, _arg17, _arg18);
                    reply.writeNoException();
                    reply.writeInt(_result7);
                    return true;
                case 12:
                    int _arg19 = data.readInt();
                    int _arg20 = data.readInt();
                    int _arg21 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result8 = putShortExtra(_arg19, _arg20, _arg21);
                    reply.writeNoException();
                    reply.writeInt(_result8);
                    return true;
                case 13:
                    int _arg22 = data.readInt();
                    int _arg23 = data.readInt();
                    int _arg24 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result9 = putIntExtra(_arg22, _arg23, _arg24);
                    reply.writeNoException();
                    reply.writeInt(_result9);
                    return true;
                case 14:
                    int _arg25 = data.readInt();
                    int _arg26 = data.readInt();
                    String _arg27 = data.readString();
                    data.enforceNoDataAvail();
                    int _result10 = putStringExtra(_arg25, _arg26, _arg27);
                    reply.writeNoException();
                    reply.writeInt(_result10);
                    return true;
                case 15:
                    int _arg28 = data.readInt();
                    int _arg29 = data.readInt();
                    data.enforceNoDataAvail();
                    byte _result11 = getByteExtra(_arg28, _arg29);
                    reply.writeNoException();
                    reply.writeByte(_result11);
                    return true;
                case 16:
                    int _arg30 = data.readInt();
                    int _arg31 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result12 = getShortExtra(_arg30, _arg31);
                    reply.writeNoException();
                    reply.writeInt(_result12);
                    return true;
                case 17:
                    int _arg32 = data.readInt();
                    int _arg33 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result13 = getIntExtra(_arg32, _arg33);
                    reply.writeNoException();
                    reply.writeInt(_result13);
                    return true;
                case 18:
                    int _arg34 = data.readInt();
                    int _arg35 = data.readInt();
                    data.enforceNoDataAvail();
                    String _result14 = getStringExtra(_arg34, _arg35);
                    reply.writeNoException();
                    reply.writeString(_result14);
                    return true;
                case 19:
                    int _arg36 = data.readInt();
                    int _arg37 = data.readInt();
                    data.enforceNoDataAvail();
                    String _result15 = getTLV(_arg36, _arg37);
                    reply.writeNoException();
                    reply.writeString(_result15);
                    return true;
                case 20:
                    int _arg38 = data.readInt();
                    int _arg39 = data.readInt();
                    String _arg40 = data.readString();
                    data.enforceNoDataAvail();
                    int _result16 = putTLV(_arg38, _arg39, _arg40);
                    reply.writeNoException();
                    reply.writeInt(_result16);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements ISrmiChannel {
            private IBinder mRemote;
            private int mCachedVersion = -1;
            private String mCachedHash = "-1";

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return DESCRIPTOR;
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public void registerCallback(ISrmiCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeStrongInterface(callback);
                    boolean _status = this.mRemote.transact(1, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method registerCallback is unimplemented.");
                    }
                    _reply.readException();
                    _reply.recycle();
                    _data.recycle();
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public void unRegisterCallback(ISrmiCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeStrongInterface(callback);
                    boolean _status = this.mRemote.transact(2, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method unRegisterCallback is unimplemented.");
                    }
                    _reply.readException();
                    _reply.recycle();
                    _data.recycle();
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public int allocTxMessage(int msgId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(msgId);
                    boolean _status = this.mRemote.transact(3, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method allocTxMessage is unimplemented.");
                    }
                    _reply.readException();
                    int _result = _reply.readInt();
                    _reply.recycle();
                    _data.recycle();
                    return _result;
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public void freeTxMessage(int msgId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(msgId);
                    boolean _status = this.mRemote.transact(4, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method freeTxMessage is unimplemented.");
                    }
                    _reply.readException();
                    _reply.recycle();
                    _data.recycle();
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public void freeRxMessage(int msgId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(msgId);
                    boolean _status = this.mRemote.transact(5, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method freeRxMessage is unimplemented.");
                    }
                    _reply.readException();
                    _reply.recycle();
                    _data.recycle();
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public int sendMessage(int msgId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(msgId);
                    boolean _status = this.mRemote.transact(6, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method sendMessage is unimplemented.");
                    }
                    _reply.readException();
                    int _result = _reply.readInt();
                    _reply.recycle();
                    _data.recycle();
                    return _result;
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public int sendStringMessage(int msgId, int attr, String msg) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    _data.writeString(msg);
                    boolean _status = this.mRemote.transact(7, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method sendStringMessage is unimplemented.");
                    }
                    _reply.readException();
                    int _result = _reply.readInt();
                    _reply.recycle();
                    _data.recycle();
                    return _result;
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public int sendIntMessage(int msgId, int type, int attr, int msg) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(msgId);
                    _data.writeInt(type);
                    _data.writeInt(attr);
                    _data.writeInt(msg);
                    boolean _status = this.mRemote.transact(8, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method sendIntMessage is unimplemented.");
                    }
                    _reply.readException();
                    int _result = _reply.readInt();
                    _reply.recycle();
                    _data.recycle();
                    return _result;
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public int sendByteMessage(int msgId, int attr, byte msg) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    _data.writeByte(msg);
                    boolean _status = this.mRemote.transact(9, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method sendByteMessage is unimplemented.");
                    }
                    _reply.readException();
                    int _result = _reply.readInt();
                    _reply.recycle();
                    _data.recycle();
                    return _result;
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public int recvMessage() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    boolean _status = this.mRemote.transact(10, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method recvMessage is unimplemented.");
                    }
                    _reply.readException();
                    int _result = _reply.readInt();
                    _reply.recycle();
                    _data.recycle();
                    return _result;
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public int putByteExtra(int msgId, int attr, byte value) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    _data.writeByte(value);
                    boolean _status = this.mRemote.transact(11, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method putByteExtra is unimplemented.");
                    }
                    _reply.readException();
                    int _result = _reply.readInt();
                    _reply.recycle();
                    _data.recycle();
                    return _result;
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public int putShortExtra(int msgId, int attr, int value) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    _data.writeInt(value);
                    boolean _status = this.mRemote.transact(12, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method putShortExtra is unimplemented.");
                    }
                    _reply.readException();
                    int _result = _reply.readInt();
                    _reply.recycle();
                    _data.recycle();
                    return _result;
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public int putIntExtra(int msgId, int attr, int value) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    _data.writeInt(value);
                    boolean _status = this.mRemote.transact(13, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method putIntExtra is unimplemented.");
                    }
                    _reply.readException();
                    int _result = _reply.readInt();
                    _reply.recycle();
                    _data.recycle();
                    return _result;
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public int putStringExtra(int msgId, int attr, String value) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    _data.writeString(value);
                    boolean _status = this.mRemote.transact(14, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method putStringExtra is unimplemented.");
                    }
                    _reply.readException();
                    int _result = _reply.readInt();
                    _reply.recycle();
                    _data.recycle();
                    return _result;
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public byte getByteExtra(int msgId, int attr) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    boolean _status = this.mRemote.transact(15, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method getByteExtra is unimplemented.");
                    }
                    _reply.readException();
                    byte _result = _reply.readByte();
                    _reply.recycle();
                    _data.recycle();
                    return _result;
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public int getShortExtra(int msgId, int attr) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    boolean _status = this.mRemote.transact(16, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method getShortExtra is unimplemented.");
                    }
                    _reply.readException();
                    int _result = _reply.readInt();
                    _reply.recycle();
                    _data.recycle();
                    return _result;
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public int getIntExtra(int msgId, int attr) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    boolean _status = this.mRemote.transact(17, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method getIntExtra is unimplemented.");
                    }
                    _reply.readException();
                    int _result = _reply.readInt();
                    _reply.recycle();
                    _data.recycle();
                    return _result;
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public String getStringExtra(int msgId, int attr) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    boolean _status = this.mRemote.transact(18, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method getStringExtra is unimplemented.");
                    }
                    _reply.readException();
                    String _result = _reply.readString();
                    _reply.recycle();
                    _data.recycle();
                    return _result;
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public String getTLV(int msgId, int attr) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    boolean _status = this.mRemote.transact(19, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method getTLV is unimplemented.");
                    }
                    _reply.readException();
                    String _result = _reply.readString();
                    _reply.recycle();
                    _data.recycle();
                    return _result;
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public int putTLV(int msgId, int attr, String value) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    _data.writeString(value);
                    boolean _status = this.mRemote.transact(20, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method putTLV is unimplemented.");
                    }
                    _reply.readException();
                    int _result = _reply.readInt();
                    _reply.recycle();
                    _data.recycle();
                    return _result;
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public int getInterfaceVersion() throws RemoteException {
                if (this.mCachedVersion == -1) {
                    Parcel data = Parcel.obtain(asBinder());
                    Parcel reply = Parcel.obtain();
                    try {
                        data.writeInterfaceToken(DESCRIPTOR);
                        this.mRemote.transact(Stub.TRANSACTION_getInterfaceVersion, data, reply, 0);
                        reply.readException();
                        this.mCachedVersion = reply.readInt();
                    } finally {
                        reply.recycle();
                        data.recycle();
                    }
                }
                return this.mCachedVersion;
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiChannel
            public synchronized String getInterfaceHash() throws RemoteException {
                if ("-1".equals(this.mCachedHash)) {
                    Parcel data = Parcel.obtain(asBinder());
                    Parcel reply = Parcel.obtain();
                    try {
                        data.writeInterfaceToken(DESCRIPTOR);
                        this.mRemote.transact(Stub.TRANSACTION_getInterfaceHash, data, reply, 0);
                        reply.readException();
                        this.mCachedHash = reply.readString();
                        reply.recycle();
                        data.recycle();
                    } catch (Throwable th) {
                        reply.recycle();
                        data.recycle();
                        throw th;
                    }
                }
                return this.mCachedHash;
            }
        }

        public int getMaxTransactionId() {
            return TRANSACTION_getInterfaceHash;
        }
    }
}
