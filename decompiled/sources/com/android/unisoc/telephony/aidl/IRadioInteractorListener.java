package com.android.unisoc.telephony.aidl;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: /tmp/imsx/classes2.dex */
public interface IRadioInteractorListener extends IInterface {
    public static final String DESCRIPTOR = "com.android.unisoc.telephony.aidl.IRadioInteractorListener";

    void onAbnormalPowerDetectionEvent(String str) throws RemoteException;

    void onAtCmdEvent(String str) throws RemoteException;

    void onEarlyMediaEvent(int i) throws RemoteException;

    void onExpireSimEvent(int i) throws RemoteException;

    void onHdStatusChangedEvent(int i) throws RemoteException;

    void onImsCsfbVendorCauseEvent(String str) throws RemoteException;

    void onMNOPResetModem() throws RemoteException;

    void onModemStateChangedEvent(int i, String str) throws RemoteException;

    void onNrCfgInfoEvent(int[] iArr) throws RemoteException;

    void onNsaConnStatusEvent(int i) throws RemoteException;

    void onPostUrspEvent(String str) throws RemoteException;

    void onPseudoStationInforReportEvent(String str) throws RemoteException;

    void onRachFailEvent() throws RemoteException;

    void onRadiointeractorEmbmsEvent() throws RemoteException;

    void onRadiointeractorEvent() throws RemoteException;

    void onRauSuccessEvent() throws RemoteException;

    void onRealSimStateChangedEvent() throws RemoteException;

    void onReasonsForRegRejectedEvent(String str) throws RemoteException;

    void onRiConnectedEvent() throws RemoteException;

    void onSib24StateChangedEvent(int i, int i2) throws RemoteException;

    void onSimRefreshEvent() throws RemoteException;

    void onSimmgrSimStateChangedEvent(int i) throws RemoteException;

    void onSmartNrChangedEvent() throws RemoteException;

    void onSubsidyLockEvent(int i) throws RemoteException;

    void onSuppServiceFailedEvent(int i) throws RemoteException;

    void onUnsolExceptionEvent(String str) throws RemoteException;

    public static class Default implements IRadioInteractorListener {
        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onRadiointeractorEvent() throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onRiConnectedEvent() throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onRadiointeractorEmbmsEvent() throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onSuppServiceFailedEvent(int service) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onRealSimStateChangedEvent() throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onExpireSimEvent(int info) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onEarlyMediaEvent(int earlyMedia) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onHdStatusChangedEvent(int info) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onSubsidyLockEvent(int subsidyLock) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onImsCsfbVendorCauseEvent(String causeCode) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onSimRefreshEvent() throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onModemStateChangedEvent(int status, String assertInfo) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onMNOPResetModem() throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onSmartNrChangedEvent() throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onNrCfgInfoEvent(int[] data) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onSimmgrSimStateChangedEvent(int data) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onUnsolExceptionEvent(String result) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onNsaConnStatusEvent(int nsaConnStatus) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onSib24StateChangedEvent(int type, int status) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onReasonsForRegRejectedEvent(String data) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onPseudoStationInforReportEvent(String information) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onRauSuccessEvent() throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onPostUrspEvent(String result) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onAbnormalPowerDetectionEvent(String data) throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onRachFailEvent() throws RemoteException {
        }

        @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
        public void onAtCmdEvent(String data) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IRadioInteractorListener {
        static final int TRANSACTION_onAbnormalPowerDetectionEvent = 24;
        static final int TRANSACTION_onAtCmdEvent = 26;
        static final int TRANSACTION_onEarlyMediaEvent = 7;
        static final int TRANSACTION_onExpireSimEvent = 6;
        static final int TRANSACTION_onHdStatusChangedEvent = 8;
        static final int TRANSACTION_onImsCsfbVendorCauseEvent = 10;
        static final int TRANSACTION_onMNOPResetModem = 13;
        static final int TRANSACTION_onModemStateChangedEvent = 12;
        static final int TRANSACTION_onNrCfgInfoEvent = 15;
        static final int TRANSACTION_onNsaConnStatusEvent = 18;
        static final int TRANSACTION_onPostUrspEvent = 23;
        static final int TRANSACTION_onPseudoStationInforReportEvent = 21;
        static final int TRANSACTION_onRachFailEvent = 25;
        static final int TRANSACTION_onRadiointeractorEmbmsEvent = 3;
        static final int TRANSACTION_onRadiointeractorEvent = 1;
        static final int TRANSACTION_onRauSuccessEvent = 22;
        static final int TRANSACTION_onRealSimStateChangedEvent = 5;
        static final int TRANSACTION_onReasonsForRegRejectedEvent = 20;
        static final int TRANSACTION_onRiConnectedEvent = 2;
        static final int TRANSACTION_onSib24StateChangedEvent = 19;
        static final int TRANSACTION_onSimRefreshEvent = 11;
        static final int TRANSACTION_onSimmgrSimStateChangedEvent = 16;
        static final int TRANSACTION_onSmartNrChangedEvent = 14;
        static final int TRANSACTION_onSubsidyLockEvent = 9;
        static final int TRANSACTION_onSuppServiceFailedEvent = 4;
        static final int TRANSACTION_onUnsolExceptionEvent = 17;

        public Stub() {
            attachInterface(this, IRadioInteractorListener.DESCRIPTOR);
        }

        public static IRadioInteractorListener asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IRadioInteractorListener.DESCRIPTOR);
            if (iin != null && (iin instanceof IRadioInteractorListener)) {
                return (IRadioInteractorListener) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            int[] _arg0;
            if (code >= 1 && code <= 16777215) {
                data.enforceInterface(IRadioInteractorListener.DESCRIPTOR);
            }
            switch (code) {
                case 1598968902:
                    reply.writeString(IRadioInteractorListener.DESCRIPTOR);
                    return true;
                default:
                    switch (code) {
                        case 1:
                            onRadiointeractorEvent();
                            reply.writeNoException();
                            return true;
                        case 2:
                            onRiConnectedEvent();
                            reply.writeNoException();
                            return true;
                        case 3:
                            onRadiointeractorEmbmsEvent();
                            reply.writeNoException();
                            return true;
                        case 4:
                            int _arg1 = data.readInt();
                            data.enforceNoDataAvail();
                            onSuppServiceFailedEvent(_arg1);
                            reply.writeNoException();
                            return true;
                        case 5:
                            onRealSimStateChangedEvent();
                            reply.writeNoException();
                            return true;
                        case 6:
                            int _arg2 = data.readInt();
                            data.enforceNoDataAvail();
                            onExpireSimEvent(_arg2);
                            reply.writeNoException();
                            return true;
                        case 7:
                            int _arg3 = data.readInt();
                            data.enforceNoDataAvail();
                            onEarlyMediaEvent(_arg3);
                            reply.writeNoException();
                            return true;
                        case 8:
                            int _arg4 = data.readInt();
                            data.enforceNoDataAvail();
                            onHdStatusChangedEvent(_arg4);
                            reply.writeNoException();
                            return true;
                        case 9:
                            int _arg5 = data.readInt();
                            data.enforceNoDataAvail();
                            onSubsidyLockEvent(_arg5);
                            reply.writeNoException();
                            return true;
                        case 10:
                            String _arg6 = data.readString();
                            data.enforceNoDataAvail();
                            onImsCsfbVendorCauseEvent(_arg6);
                            reply.writeNoException();
                            return true;
                        case 11:
                            onSimRefreshEvent();
                            reply.writeNoException();
                            return true;
                        case 12:
                            int _arg7 = data.readInt();
                            String _arg8 = data.readString();
                            data.enforceNoDataAvail();
                            onModemStateChangedEvent(_arg7, _arg8);
                            reply.writeNoException();
                            return true;
                        case 13:
                            onMNOPResetModem();
                            reply.writeNoException();
                            return true;
                        case 14:
                            onSmartNrChangedEvent();
                            reply.writeNoException();
                            return true;
                        case 15:
                            int _arg0_length = data.readInt();
                            if (_arg0_length < 0) {
                                _arg0 = null;
                            } else {
                                _arg0 = new int[_arg0_length];
                            }
                            data.enforceNoDataAvail();
                            onNrCfgInfoEvent(_arg0);
                            reply.writeNoException();
                            reply.writeIntArray(_arg0);
                            return true;
                        case 16:
                            int _arg9 = data.readInt();
                            data.enforceNoDataAvail();
                            onSimmgrSimStateChangedEvent(_arg9);
                            reply.writeNoException();
                            return true;
                        case 17:
                            String _arg10 = data.readString();
                            data.enforceNoDataAvail();
                            onUnsolExceptionEvent(_arg10);
                            reply.writeNoException();
                            return true;
                        case 18:
                            int _arg11 = data.readInt();
                            data.enforceNoDataAvail();
                            onNsaConnStatusEvent(_arg11);
                            reply.writeNoException();
                            return true;
                        case 19:
                            int _arg12 = data.readInt();
                            int _arg13 = data.readInt();
                            data.enforceNoDataAvail();
                            onSib24StateChangedEvent(_arg12, _arg13);
                            reply.writeNoException();
                            return true;
                        case 20:
                            String _arg14 = data.readString();
                            data.enforceNoDataAvail();
                            onReasonsForRegRejectedEvent(_arg14);
                            reply.writeNoException();
                            return true;
                        case 21:
                            String _arg15 = data.readString();
                            data.enforceNoDataAvail();
                            onPseudoStationInforReportEvent(_arg15);
                            reply.writeNoException();
                            return true;
                        case 22:
                            onRauSuccessEvent();
                            reply.writeNoException();
                            return true;
                        case 23:
                            String _arg16 = data.readString();
                            data.enforceNoDataAvail();
                            onPostUrspEvent(_arg16);
                            reply.writeNoException();
                            return true;
                        case 24:
                            String _arg17 = data.readString();
                            data.enforceNoDataAvail();
                            onAbnormalPowerDetectionEvent(_arg17);
                            reply.writeNoException();
                            return true;
                        case 25:
                            onRachFailEvent();
                            reply.writeNoException();
                            return true;
                        case 26:
                            String _arg18 = data.readString();
                            data.enforceNoDataAvail();
                            onAtCmdEvent(_arg18);
                            reply.writeNoException();
                            return true;
                        default:
                            return super.onTransact(code, data, reply, flags);
                    }
            }
        }

        private static class Proxy implements IRadioInteractorListener {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IRadioInteractorListener.DESCRIPTOR;
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onRadiointeractorEvent() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onRiConnectedEvent() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onRadiointeractorEmbmsEvent() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onSuppServiceFailedEvent(int service) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    _data.writeInt(service);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onRealSimStateChangedEvent() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onExpireSimEvent(int info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    _data.writeInt(info);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onEarlyMediaEvent(int earlyMedia) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    _data.writeInt(earlyMedia);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onHdStatusChangedEvent(int info) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    _data.writeInt(info);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onSubsidyLockEvent(int subsidyLock) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    _data.writeInt(subsidyLock);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onImsCsfbVendorCauseEvent(String causeCode) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    _data.writeString(causeCode);
                    this.mRemote.transact(10, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onSimRefreshEvent() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    this.mRemote.transact(11, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onModemStateChangedEvent(int status, String assertInfo) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    _data.writeInt(status);
                    _data.writeString(assertInfo);
                    this.mRemote.transact(12, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onMNOPResetModem() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    this.mRemote.transact(13, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onSmartNrChangedEvent() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    this.mRemote.transact(14, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onNrCfgInfoEvent(int[] data) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    _data.writeInt(data.length);
                    this.mRemote.transact(15, _data, _reply, 0);
                    _reply.readException();
                    _reply.readIntArray(data);
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onSimmgrSimStateChangedEvent(int data) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    _data.writeInt(data);
                    this.mRemote.transact(16, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onUnsolExceptionEvent(String result) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    _data.writeString(result);
                    this.mRemote.transact(17, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onNsaConnStatusEvent(int nsaConnStatus) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    _data.writeInt(nsaConnStatus);
                    this.mRemote.transact(18, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onSib24StateChangedEvent(int type, int status) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(status);
                    this.mRemote.transact(19, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onReasonsForRegRejectedEvent(String data) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    _data.writeString(data);
                    this.mRemote.transact(20, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onPseudoStationInforReportEvent(String information) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    _data.writeString(information);
                    this.mRemote.transact(21, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onRauSuccessEvent() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    this.mRemote.transact(22, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onPostUrspEvent(String result) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    _data.writeString(result);
                    this.mRemote.transact(23, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onAbnormalPowerDetectionEvent(String data) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    _data.writeString(data);
                    this.mRemote.transact(24, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onRachFailEvent() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    this.mRemote.transact(25, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.android.unisoc.telephony.aidl.IRadioInteractorListener
            public void onAtCmdEvent(String data) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRadioInteractorListener.DESCRIPTOR);
                    _data.writeString(data);
                    this.mRemote.transact(26, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
