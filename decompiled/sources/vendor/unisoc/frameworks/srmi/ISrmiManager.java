package vendor.unisoc.frameworks.srmi;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public interface ISrmiManager extends IInterface {
    public static final String DESCRIPTOR = "vendor$unisoc$frameworks$srmi$ISrmiManager".replace('$', '.');
    public static final String HASH = "151b4855369d15ef4d9be5bb9ec3c3559c87a191";
    public static final int VERSION = 1;

    int allocTxMessage(int i, String str, int i2) throws RemoteException;

    int createSrmiChannel(int i, String str) throws RemoteException;

    int createSrmiChannelWithCb(int i, String str, ISrmiCallback iSrmiCallback) throws RemoteException;

    void destroySrmiChannel(int i, String str) throws RemoteException;

    void freeRxMessage(int i, String str, int i2) throws RemoteException;

    void freeTxMessage(int i, String str, int i2) throws RemoteException;

    byte getByteExtra(int i, String str, int i2, int i3) throws RemoteException;

    int getIntExtra(int i, String str, int i2, int i3) throws RemoteException;

    String getInterfaceHash() throws RemoteException;

    int getInterfaceVersion() throws RemoteException;

    int getShortExtra(int i, String str, int i2, int i3) throws RemoteException;

    ISrmiChannel getSrmiChannel(int i, String str) throws RemoteException;

    String getStringExtra(int i, String str, int i2, int i3) throws RemoteException;

    String getTLV(int i, String str, int i2, int i3) throws RemoteException;

    int putByteExtra(int i, String str, int i2, int i3, byte b) throws RemoteException;

    int putIntExtra(int i, String str, int i2, int i3, int i4) throws RemoteException;

    int putShortExtra(int i, String str, int i2, int i3, int i4) throws RemoteException;

    int putStringExtra(int i, String str, int i2, int i3, String str2) throws RemoteException;

    int putTLV(int i, String str, int i2, int i3, String str2) throws RemoteException;

    int recvMessage(int i, String str) throws RemoteException;

    void registerCallback(int i, String str, ISrmiCallback iSrmiCallback) throws RemoteException;

    int sendByteMessage(int i, String str, int i2, int i3, byte b) throws RemoteException;

    int sendIntMessage(int i, String str, int i2, int i3, int i4, int i5) throws RemoteException;

    int sendMessage(int i, String str, int i2) throws RemoteException;

    int sendStringMessage(int i, String str, int i2, int i3, String str2) throws RemoteException;

    void unRegisterCallback(int i, String str, ISrmiCallback iSrmiCallback) throws RemoteException;

    public static class Default implements ISrmiManager {
        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public void registerCallback(int common, String name, ISrmiCallback callback) throws RemoteException {
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public void unRegisterCallback(int common, String name, ISrmiCallback callback) throws RemoteException {
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public int createSrmiChannel(int common, String name) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public int createSrmiChannelWithCb(int common, String name, ISrmiCallback callback) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public ISrmiChannel getSrmiChannel(int common, String name) throws RemoteException {
            return null;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public void destroySrmiChannel(int srmiCommType, String name) throws RemoteException {
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public int allocTxMessage(int srmiCommType, String name, int msgId) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public void freeTxMessage(int srmiCommType, String name, int msgId) throws RemoteException {
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public void freeRxMessage(int srmiCommType, String name, int msgId) throws RemoteException {
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public int sendMessage(int srmiCommType, String name, int msgId) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public int sendStringMessage(int srmiCommType, String name, int msgId, int attr, String msg) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public int sendIntMessage(int srmiCommType, String name, int msgId, int type, int attr, int msg) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public int sendByteMessage(int srmiCommType, String name, int msgId, int attr, byte msg) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public int recvMessage(int srmiCommType, String name) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public int putByteExtra(int srmiCommType, String name, int msgId, int attr, byte value) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public int putShortExtra(int srmiCommType, String name, int msgId, int attr, int value) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public int putIntExtra(int srmiCommType, String name, int msgId, int attr, int value) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public int putStringExtra(int srmiCommType, String name, int msgId, int attr, String value) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public byte getByteExtra(int srmiCommType, String name, int msgId, int attr) throws RemoteException {
            return (byte) 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public int getShortExtra(int srmiCommType, String name, int msgId, int attr) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public int getIntExtra(int srmiCommType, String name, int msgId, int attr) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public String getStringExtra(int srmiCommType, String name, int msgId, int attr) throws RemoteException {
            return null;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public String getTLV(int srmiCommType, String name, int msgId, int attr) throws RemoteException {
            return null;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public int putTLV(int srmiCommType, String name, int msgId, int attr, String value) throws RemoteException {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public int getInterfaceVersion() {
            return 0;
        }

        @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
        public String getInterfaceHash() {
            return "";
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements ISrmiManager {
        static final int TRANSACTION_allocTxMessage = 7;
        static final int TRANSACTION_createSrmiChannel = 3;
        static final int TRANSACTION_createSrmiChannelWithCb = 4;
        static final int TRANSACTION_destroySrmiChannel = 6;
        static final int TRANSACTION_freeRxMessage = 9;
        static final int TRANSACTION_freeTxMessage = 8;
        static final int TRANSACTION_getByteExtra = 19;
        static final int TRANSACTION_getIntExtra = 21;
        static final int TRANSACTION_getInterfaceHash = 16777214;
        static final int TRANSACTION_getInterfaceVersion = 16777215;
        static final int TRANSACTION_getShortExtra = 20;
        static final int TRANSACTION_getSrmiChannel = 5;
        static final int TRANSACTION_getStringExtra = 22;
        static final int TRANSACTION_getTLV = 23;
        static final int TRANSACTION_putByteExtra = 15;
        static final int TRANSACTION_putIntExtra = 17;
        static final int TRANSACTION_putShortExtra = 16;
        static final int TRANSACTION_putStringExtra = 18;
        static final int TRANSACTION_putTLV = 24;
        static final int TRANSACTION_recvMessage = 14;
        static final int TRANSACTION_registerCallback = 1;
        static final int TRANSACTION_sendByteMessage = 13;
        static final int TRANSACTION_sendIntMessage = 12;
        static final int TRANSACTION_sendMessage = 10;
        static final int TRANSACTION_sendStringMessage = 11;
        static final int TRANSACTION_unRegisterCallback = 2;

        public Stub() {
            markVintfStability();
            attachInterface(this, DESCRIPTOR);
        }

        public static ISrmiManager asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof ISrmiManager)) {
                return (ISrmiManager) iin;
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
                    return "createSrmiChannel";
                case 4:
                    return "createSrmiChannelWithCb";
                case 5:
                    return "getSrmiChannel";
                case 6:
                    return "destroySrmiChannel";
                case 7:
                    return "allocTxMessage";
                case 8:
                    return "freeTxMessage";
                case 9:
                    return "freeRxMessage";
                case 10:
                    return "sendMessage";
                case 11:
                    return "sendStringMessage";
                case 12:
                    return "sendIntMessage";
                case 13:
                    return "sendByteMessage";
                case 14:
                    return "recvMessage";
                case 15:
                    return "putByteExtra";
                case 16:
                    return "putShortExtra";
                case 17:
                    return "putIntExtra";
                case 18:
                    return "putStringExtra";
                case 19:
                    return "getByteExtra";
                case 20:
                    return "getShortExtra";
                case 21:
                    return "getIntExtra";
                case 22:
                    return "getStringExtra";
                case 23:
                    return "getTLV";
                case 24:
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
                    int _arg0 = data.readInt();
                    String _arg1 = data.readString();
                    ISrmiCallback _arg2 = ISrmiCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    registerCallback(_arg0, _arg1, _arg2);
                    reply.writeNoException();
                    return true;
                case 2:
                    int _arg3 = data.readInt();
                    String _arg4 = data.readString();
                    ISrmiCallback _arg5 = ISrmiCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    unRegisterCallback(_arg3, _arg4, _arg5);
                    reply.writeNoException();
                    return true;
                case 3:
                    int _arg6 = data.readInt();
                    String _arg7 = data.readString();
                    data.enforceNoDataAvail();
                    int _result = createSrmiChannel(_arg6, _arg7);
                    reply.writeNoException();
                    reply.writeInt(_result);
                    return true;
                case 4:
                    int _arg8 = data.readInt();
                    String _arg9 = data.readString();
                    ISrmiCallback _arg10 = ISrmiCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    int _result2 = createSrmiChannelWithCb(_arg8, _arg9, _arg10);
                    reply.writeNoException();
                    reply.writeInt(_result2);
                    return true;
                case 5:
                    int _arg11 = data.readInt();
                    String _arg12 = data.readString();
                    data.enforceNoDataAvail();
                    ISrmiChannel _result3 = getSrmiChannel(_arg11, _arg12);
                    reply.writeNoException();
                    reply.writeStrongInterface(_result3);
                    return true;
                case 6:
                    int _arg13 = data.readInt();
                    String _arg14 = data.readString();
                    data.enforceNoDataAvail();
                    destroySrmiChannel(_arg13, _arg14);
                    reply.writeNoException();
                    return true;
                case 7:
                    int _arg15 = data.readInt();
                    String _arg16 = data.readString();
                    int _arg17 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result4 = allocTxMessage(_arg15, _arg16, _arg17);
                    reply.writeNoException();
                    reply.writeInt(_result4);
                    return true;
                case 8:
                    int _arg18 = data.readInt();
                    String _arg19 = data.readString();
                    int _arg20 = data.readInt();
                    data.enforceNoDataAvail();
                    freeTxMessage(_arg18, _arg19, _arg20);
                    reply.writeNoException();
                    return true;
                case 9:
                    int _arg21 = data.readInt();
                    String _arg22 = data.readString();
                    int _arg23 = data.readInt();
                    data.enforceNoDataAvail();
                    freeRxMessage(_arg21, _arg22, _arg23);
                    reply.writeNoException();
                    return true;
                case 10:
                    int _arg24 = data.readInt();
                    String _arg25 = data.readString();
                    int _arg26 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result5 = sendMessage(_arg24, _arg25, _arg26);
                    reply.writeNoException();
                    reply.writeInt(_result5);
                    return true;
                case 11:
                    int _arg27 = data.readInt();
                    String _arg28 = data.readString();
                    int _arg29 = data.readInt();
                    int _arg30 = data.readInt();
                    String _arg31 = data.readString();
                    data.enforceNoDataAvail();
                    int _result6 = sendStringMessage(_arg27, _arg28, _arg29, _arg30, _arg31);
                    reply.writeNoException();
                    reply.writeInt(_result6);
                    return true;
                case 12:
                    int _arg32 = data.readInt();
                    String _arg33 = data.readString();
                    int _arg34 = data.readInt();
                    int _arg35 = data.readInt();
                    int _arg36 = data.readInt();
                    int _arg37 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result7 = sendIntMessage(_arg32, _arg33, _arg34, _arg35, _arg36, _arg37);
                    reply.writeNoException();
                    reply.writeInt(_result7);
                    return true;
                case 13:
                    int _arg38 = data.readInt();
                    String _arg39 = data.readString();
                    int _arg40 = data.readInt();
                    int _arg41 = data.readInt();
                    byte _arg42 = data.readByte();
                    data.enforceNoDataAvail();
                    int _result8 = sendByteMessage(_arg38, _arg39, _arg40, _arg41, _arg42);
                    reply.writeNoException();
                    reply.writeInt(_result8);
                    return true;
                case 14:
                    int _arg43 = data.readInt();
                    String _arg44 = data.readString();
                    data.enforceNoDataAvail();
                    int _result9 = recvMessage(_arg43, _arg44);
                    reply.writeNoException();
                    reply.writeInt(_result9);
                    return true;
                case 15:
                    int _arg45 = data.readInt();
                    String _arg46 = data.readString();
                    int _arg47 = data.readInt();
                    int _arg48 = data.readInt();
                    byte _arg49 = data.readByte();
                    data.enforceNoDataAvail();
                    int _result10 = putByteExtra(_arg45, _arg46, _arg47, _arg48, _arg49);
                    reply.writeNoException();
                    reply.writeInt(_result10);
                    return true;
                case 16:
                    int _arg50 = data.readInt();
                    String _arg51 = data.readString();
                    int _arg52 = data.readInt();
                    int _arg53 = data.readInt();
                    int _arg54 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result11 = putShortExtra(_arg50, _arg51, _arg52, _arg53, _arg54);
                    reply.writeNoException();
                    reply.writeInt(_result11);
                    return true;
                case 17:
                    int _arg55 = data.readInt();
                    String _arg56 = data.readString();
                    int _arg57 = data.readInt();
                    int _arg58 = data.readInt();
                    int _arg59 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result12 = putIntExtra(_arg55, _arg56, _arg57, _arg58, _arg59);
                    reply.writeNoException();
                    reply.writeInt(_result12);
                    return true;
                case 18:
                    int _arg60 = data.readInt();
                    String _arg61 = data.readString();
                    int _arg62 = data.readInt();
                    int _arg63 = data.readInt();
                    String _arg64 = data.readString();
                    data.enforceNoDataAvail();
                    int _result13 = putStringExtra(_arg60, _arg61, _arg62, _arg63, _arg64);
                    reply.writeNoException();
                    reply.writeInt(_result13);
                    return true;
                case 19:
                    int _arg65 = data.readInt();
                    String _arg66 = data.readString();
                    int _arg67 = data.readInt();
                    int _arg68 = data.readInt();
                    data.enforceNoDataAvail();
                    byte _result14 = getByteExtra(_arg65, _arg66, _arg67, _arg68);
                    reply.writeNoException();
                    reply.writeByte(_result14);
                    return true;
                case 20:
                    int _arg69 = data.readInt();
                    String _arg70 = data.readString();
                    int _arg71 = data.readInt();
                    int _arg72 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result15 = getShortExtra(_arg69, _arg70, _arg71, _arg72);
                    reply.writeNoException();
                    reply.writeInt(_result15);
                    return true;
                case 21:
                    int _arg73 = data.readInt();
                    String _arg74 = data.readString();
                    int _arg75 = data.readInt();
                    int _arg76 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result16 = getIntExtra(_arg73, _arg74, _arg75, _arg76);
                    reply.writeNoException();
                    reply.writeInt(_result16);
                    return true;
                case 22:
                    int _arg77 = data.readInt();
                    String _arg78 = data.readString();
                    int _arg79 = data.readInt();
                    int _arg80 = data.readInt();
                    data.enforceNoDataAvail();
                    String _result17 = getStringExtra(_arg77, _arg78, _arg79, _arg80);
                    reply.writeNoException();
                    reply.writeString(_result17);
                    return true;
                case 23:
                    int _arg81 = data.readInt();
                    String _arg82 = data.readString();
                    int _arg83 = data.readInt();
                    int _arg84 = data.readInt();
                    data.enforceNoDataAvail();
                    String _result18 = getTLV(_arg81, _arg82, _arg83, _arg84);
                    reply.writeNoException();
                    reply.writeString(_result18);
                    return true;
                case 24:
                    int _arg85 = data.readInt();
                    String _arg86 = data.readString();
                    int _arg87 = data.readInt();
                    int _arg88 = data.readInt();
                    String _arg89 = data.readString();
                    data.enforceNoDataAvail();
                    int _result19 = putTLV(_arg85, _arg86, _arg87, _arg88, _arg89);
                    reply.writeNoException();
                    reply.writeInt(_result19);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements ISrmiManager {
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public void registerCallback(int common, String name, ISrmiCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(common);
                    _data.writeString(name);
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public void unRegisterCallback(int common, String name, ISrmiCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(common);
                    _data.writeString(name);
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public int createSrmiChannel(int common, String name) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(common);
                    _data.writeString(name);
                    boolean _status = this.mRemote.transact(3, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method createSrmiChannel is unimplemented.");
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public int createSrmiChannelWithCb(int common, String name, ISrmiCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(common);
                    _data.writeString(name);
                    _data.writeStrongInterface(callback);
                    boolean _status = this.mRemote.transact(4, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method createSrmiChannelWithCb is unimplemented.");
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public ISrmiChannel getSrmiChannel(int common, String name) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(common);
                    _data.writeString(name);
                    boolean _status = this.mRemote.transact(5, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method getSrmiChannel is unimplemented.");
                    }
                    _reply.readException();
                    ISrmiChannel _result = ISrmiChannel.Stub.asInterface(_reply.readStrongBinder());
                    _reply.recycle();
                    _data.recycle();
                    return _result;
                } catch (Throwable th) {
                    _reply.recycle();
                    _data.recycle();
                    throw th;
                }
            }

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public void destroySrmiChannel(int srmiCommType, String name) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(srmiCommType);
                    _data.writeString(name);
                    boolean _status = this.mRemote.transact(6, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method destroySrmiChannel is unimplemented.");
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public int allocTxMessage(int srmiCommType, String name, int msgId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(srmiCommType);
                    _data.writeString(name);
                    _data.writeInt(msgId);
                    boolean _status = this.mRemote.transact(7, _data, _reply, 0);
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public void freeTxMessage(int srmiCommType, String name, int msgId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(srmiCommType);
                    _data.writeString(name);
                    _data.writeInt(msgId);
                    boolean _status = this.mRemote.transact(8, _data, _reply, 0);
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public void freeRxMessage(int srmiCommType, String name, int msgId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(srmiCommType);
                    _data.writeString(name);
                    _data.writeInt(msgId);
                    boolean _status = this.mRemote.transact(9, _data, _reply, 0);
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public int sendMessage(int srmiCommType, String name, int msgId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(srmiCommType);
                    _data.writeString(name);
                    _data.writeInt(msgId);
                    boolean _status = this.mRemote.transact(10, _data, _reply, 0);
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public int sendStringMessage(int srmiCommType, String name, int msgId, int attr, String msg) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(srmiCommType);
                    _data.writeString(name);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    _data.writeString(msg);
                    boolean _status = this.mRemote.transact(11, _data, _reply, 0);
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public int sendIntMessage(int srmiCommType, String name, int msgId, int type, int attr, int msg) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(srmiCommType);
                    _data.writeString(name);
                    _data.writeInt(msgId);
                    _data.writeInt(type);
                    _data.writeInt(attr);
                    _data.writeInt(msg);
                    boolean _status = this.mRemote.transact(12, _data, _reply, 0);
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public int sendByteMessage(int srmiCommType, String name, int msgId, int attr, byte msg) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(srmiCommType);
                    _data.writeString(name);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    _data.writeByte(msg);
                    boolean _status = this.mRemote.transact(13, _data, _reply, 0);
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public int recvMessage(int srmiCommType, String name) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(srmiCommType);
                    _data.writeString(name);
                    boolean _status = this.mRemote.transact(14, _data, _reply, 0);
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public int putByteExtra(int srmiCommType, String name, int msgId, int attr, byte value) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(srmiCommType);
                    _data.writeString(name);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    _data.writeByte(value);
                    boolean _status = this.mRemote.transact(15, _data, _reply, 0);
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public int putShortExtra(int srmiCommType, String name, int msgId, int attr, int value) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(srmiCommType);
                    _data.writeString(name);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    _data.writeInt(value);
                    boolean _status = this.mRemote.transact(16, _data, _reply, 0);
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public int putIntExtra(int srmiCommType, String name, int msgId, int attr, int value) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(srmiCommType);
                    _data.writeString(name);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    _data.writeInt(value);
                    boolean _status = this.mRemote.transact(17, _data, _reply, 0);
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public int putStringExtra(int srmiCommType, String name, int msgId, int attr, String value) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(srmiCommType);
                    _data.writeString(name);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    _data.writeString(value);
                    boolean _status = this.mRemote.transact(18, _data, _reply, 0);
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public byte getByteExtra(int srmiCommType, String name, int msgId, int attr) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(srmiCommType);
                    _data.writeString(name);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    boolean _status = this.mRemote.transact(19, _data, _reply, 0);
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public int getShortExtra(int srmiCommType, String name, int msgId, int attr) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(srmiCommType);
                    _data.writeString(name);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    boolean _status = this.mRemote.transact(20, _data, _reply, 0);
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public int getIntExtra(int srmiCommType, String name, int msgId, int attr) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(srmiCommType);
                    _data.writeString(name);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    boolean _status = this.mRemote.transact(21, _data, _reply, 0);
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public String getStringExtra(int srmiCommType, String name, int msgId, int attr) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(srmiCommType);
                    _data.writeString(name);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    boolean _status = this.mRemote.transact(22, _data, _reply, 0);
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public String getTLV(int srmiCommType, String name, int msgId, int attr) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(srmiCommType);
                    _data.writeString(name);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    boolean _status = this.mRemote.transact(23, _data, _reply, 0);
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
            public int putTLV(int srmiCommType, String name, int msgId, int attr, String value) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(srmiCommType);
                    _data.writeString(name);
                    _data.writeInt(msgId);
                    _data.writeInt(attr);
                    _data.writeString(value);
                    boolean _status = this.mRemote.transact(24, _data, _reply, 0);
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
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

            @Override // vendor.unisoc.frameworks.srmi.ISrmiManager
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
