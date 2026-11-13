package com.android.ims.internal;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: /tmp/imsx/classes2.dex */
public interface IImsServiceListenerEx extends IInterface {
    public static final String DESCRIPTOR = "com.android.ims.internal.IImsServiceListenerEx";

    void imsCallEnd(int i) throws RemoteException;

    void imsPdnStateChange(int i) throws RemoteException;

    void onDPDDisconnected() throws RemoteException;

    void onMediaQualityChanged(boolean z, int i, int i2, int i3) throws RemoteException;

    void onNoRtpReceived(boolean z) throws RemoteException;

    void onRtpReceived(boolean z) throws RemoteException;

    void onSetVowifiRegister(int i) throws RemoteException;

    void onSrvccFaild() throws RemoteException;

    void onVideoStateChanged(int i) throws RemoteException;

    void onVoWiFiError(int i) throws RemoteException;

    void operationFailed(int i, String str, int i2) throws RemoteException;

    void operationSuccessed(int i, int i2) throws RemoteException;

    public static class Default implements IImsServiceListenerEx {
        @Override // com.android.ims.internal.IImsServiceListenerEx
        public void operationSuccessed(int id, int type) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceListenerEx
        public void operationFailed(int id, String reason, int type) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceListenerEx
        public void imsCallEnd(int type) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceListenerEx
        public void imsPdnStateChange(int state) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceListenerEx
        public void onDPDDisconnected() throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceListenerEx
        public void onNoRtpReceived(boolean isVideo) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceListenerEx
        public void onVoWiFiError(int statusCode) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceListenerEx
        public void onRtpReceived(boolean isVideo) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceListenerEx
        public void onMediaQualityChanged(boolean isVideo, int lose, int jitter, int rtt) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceListenerEx
        public void onSrvccFaild() throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceListenerEx
        public void onVideoStateChanged(int videoState) throws RemoteException {
        }

        @Override // com.android.ims.internal.IImsServiceListenerEx
        public void onSetVowifiRegister(int action) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IImsServiceListenerEx {
        static final int TRANSACTION_imsCallEnd = 3;
        static final int TRANSACTION_imsPdnStateChange = 4;
        static final int TRANSACTION_onDPDDisconnected = 5;
        static final int TRANSACTION_onMediaQualityChanged = 9;
        static final int TRANSACTION_onNoRtpReceived = 6;
        static final int TRANSACTION_onRtpReceived = 8;
        static final int TRANSACTION_onSetVowifiRegister = 12;
        static final int TRANSACTION_onSrvccFaild = 10;
        static final int TRANSACTION_onVideoStateChanged = 11;
        static final int TRANSACTION_onVoWiFiError = 7;
        static final int TRANSACTION_operationFailed = 2;
        static final int TRANSACTION_operationSuccessed = 1;

        public Stub() {
            attachInterface(this, IImsServiceListenerEx.DESCRIPTOR);
        }

        public static IImsServiceListenerEx asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IImsServiceListenerEx.DESCRIPTOR);
            if (iin != null && (iin instanceof IImsServiceListenerEx)) {
                return (IImsServiceListenerEx) iin;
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
                data.enforceInterface(IImsServiceListenerEx.DESCRIPTOR);
            }
            switch (code) {
                case 1598968902:
                    reply.writeString(IImsServiceListenerEx.DESCRIPTOR);
                    return true;
                default:
                    switch (code) {
                        case 1:
                            int _arg0 = data.readInt();
                            int _arg1 = data.readInt();
                            data.enforceNoDataAvail();
                            operationSuccessed(_arg0, _arg1);
                            reply.writeNoException();
                            return true;
                        case 2:
                            int _arg2 = data.readInt();
                            String _arg3 = data.readString();
                            int _arg4 = data.readInt();
                            data.enforceNoDataAvail();
                            operationFailed(_arg2, _arg3, _arg4);
                            reply.writeNoException();
                            return true;
                        case 3:
                            int _arg5 = data.readInt();
                            data.enforceNoDataAvail();
                            imsCallEnd(_arg5);
                            reply.writeNoException();
                            return true;
                        case 4:
                            int _arg6 = data.readInt();
                            data.enforceNoDataAvail();
                            imsPdnStateChange(_arg6);
                            reply.writeNoException();
                            return true;
                        case 5:
                            onDPDDisconnected();
                            reply.writeNoException();
                            return true;
                        case 6:
                            boolean _arg7 = data.readBoolean();
                            data.enforceNoDataAvail();
                            onNoRtpReceived(_arg7);
                            reply.writeNoException();
                            return true;
                        case 7:
                            int _arg8 = data.readInt();
                            data.enforceNoDataAvail();
                            onVoWiFiError(_arg8);
                            reply.writeNoException();
                            return true;
                        case 8:
                            boolean _arg9 = data.readBoolean();
                            data.enforceNoDataAvail();
                            onRtpReceived(_arg9);
                            reply.writeNoException();
                            return true;
                        case 9:
                            boolean _arg10 = data.readBoolean();
                            int _arg11 = data.readInt();
                            int _arg12 = data.readInt();
                            int _arg13 = data.readInt();
                            data.enforceNoDataAvail();
                            onMediaQualityChanged(_arg10, _arg11, _arg12, _arg13);
                            reply.writeNoException();
                            return true;
                        case 10:
                            onSrvccFaild();
                            reply.writeNoException();
                            return true;
                        case 11:
                            int _arg14 = data.readInt();
                            data.enforceNoDataAvail();
                            onVideoStateChanged(_arg14);
                            reply.writeNoException();
                            return true;
                        case 12:
                            int _arg15 = data.readInt();
                            data.enforceNoDataAvail();
                            onSetVowifiRegister(_arg15);
                            reply.writeNoException();
                            return true;
                        default:
                            return super.onTransact(code, data, reply, flags);
                    }
            }
        }

        private static class Proxy implements IImsServiceListenerEx {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IImsServiceListenerEx.DESCRIPTOR;
            }

            @Override // com.android.ims.internal.IImsServiceListenerEx
            public void operationSuccessed(int id, int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceListenerEx.DESCRIPTOR);
                    _data.writeInt(id);
                    _data.writeInt(type);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceListenerEx
            public void operationFailed(int id, String reason, int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceListenerEx.DESCRIPTOR);
                    _data.writeInt(id);
                    _data.writeString(reason);
                    _data.writeInt(type);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceListenerEx
            public void imsCallEnd(int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceListenerEx.DESCRIPTOR);
                    _data.writeInt(type);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceListenerEx
            public void imsPdnStateChange(int state) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceListenerEx.DESCRIPTOR);
                    _data.writeInt(state);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceListenerEx
            public void onDPDDisconnected() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceListenerEx.DESCRIPTOR);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceListenerEx
            public void onNoRtpReceived(boolean isVideo) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceListenerEx.DESCRIPTOR);
                    _data.writeBoolean(isVideo);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceListenerEx
            public void onVoWiFiError(int statusCode) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceListenerEx.DESCRIPTOR);
                    _data.writeInt(statusCode);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceListenerEx
            public void onRtpReceived(boolean isVideo) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceListenerEx.DESCRIPTOR);
                    _data.writeBoolean(isVideo);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceListenerEx
            public void onMediaQualityChanged(boolean isVideo, int lose, int jitter, int rtt) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceListenerEx.DESCRIPTOR);
                    _data.writeBoolean(isVideo);
                    _data.writeInt(lose);
                    _data.writeInt(jitter);
                    _data.writeInt(rtt);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceListenerEx
            public void onSrvccFaild() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceListenerEx.DESCRIPTOR);
                    this.mRemote.transact(10, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceListenerEx
            public void onVideoStateChanged(int videoState) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceListenerEx.DESCRIPTOR);
                    _data.writeInt(videoState);
                    this.mRemote.transact(11, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.ims.internal.IImsServiceListenerEx
            public void onSetVowifiRegister(int action) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IImsServiceListenerEx.DESCRIPTOR);
                    _data.writeInt(action);
                    this.mRemote.transact(12, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
