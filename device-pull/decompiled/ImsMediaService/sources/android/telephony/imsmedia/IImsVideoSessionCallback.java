package android.telephony.imsmedia;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public interface IImsVideoSessionCallback extends IInterface {
    void notifyBitrate(int i);

    void notifyMediaInactivity(int i);

    void notifyRtpReceptionStats(RtpReceptionStats rtpReceptionStats);

    void notifyVideoDataUsage(long j);

    void onFirstMediaPacketReceived(VideoConfig videoConfig);

    void onHeaderExtensionReceived(List list);

    void onModifySessionResponse(VideoConfig videoConfig, int i);

    void onOpenSessionFailure(int i);

    void onOpenSessionSuccess(IImsVideoSession iImsVideoSession);

    void onPeerDimensionChanged(int i, int i2);

    void onSessionClosed();

    public abstract class Stub extends Binder implements IImsVideoSessionCallback {
        public static IImsVideoSessionCallback asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface("android.telephony.imsmedia.IImsVideoSessionCallback");
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IImsVideoSessionCallback)) {
                return (IImsVideoSessionCallback) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        public class Proxy implements IImsVideoSessionCallback {
            protected IBinder mRemote;

            protected Proxy(IBinder iBinder) {
                this.mRemote = iBinder;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            @Override // android.telephony.imsmedia.IImsVideoSessionCallback
            public void onOpenSessionSuccess(IImsVideoSession iImsVideoSession) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsVideoSessionCallback");
                    parcelObtain.writeStrongInterface(iImsVideoSession);
                    this.mRemote.transact(1, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsVideoSessionCallback
            public void onOpenSessionFailure(int i) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsVideoSessionCallback");
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(2, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsVideoSessionCallback
            public void onSessionClosed() {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsVideoSessionCallback");
                    this.mRemote.transact(3, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsVideoSessionCallback
            public void onModifySessionResponse(VideoConfig videoConfig, int i) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsVideoSessionCallback");
                    parcelObtain.writeTypedObject(videoConfig, 0);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(4, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsVideoSessionCallback
            public void onFirstMediaPacketReceived(VideoConfig videoConfig) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsVideoSessionCallback");
                    parcelObtain.writeTypedObject(videoConfig, 0);
                    this.mRemote.transact(5, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsVideoSessionCallback
            public void onPeerDimensionChanged(int i, int i2) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsVideoSessionCallback");
                    parcelObtain.writeInt(i);
                    parcelObtain.writeInt(i2);
                    this.mRemote.transact(6, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsVideoSessionCallback
            public void onHeaderExtensionReceived(List list) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsVideoSessionCallback");
                    parcelObtain.writeTypedList(list, 0);
                    this.mRemote.transact(7, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsVideoSessionCallback
            public void notifyMediaInactivity(int i) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsVideoSessionCallback");
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(8, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsVideoSessionCallback
            public void notifyBitrate(int i) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsVideoSessionCallback");
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(9, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsVideoSessionCallback
            public void notifyVideoDataUsage(long j) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsVideoSessionCallback");
                    parcelObtain.writeLong(j);
                    this.mRemote.transact(10, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsVideoSessionCallback
            public void notifyRtpReceptionStats(RtpReceptionStats rtpReceptionStats) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsVideoSessionCallback");
                    parcelObtain.writeTypedObject(rtpReceptionStats, 0);
                    this.mRemote.transact(11, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }
        }
    }
}
