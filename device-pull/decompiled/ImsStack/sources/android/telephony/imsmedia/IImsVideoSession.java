package android.telephony.imsmedia;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.view.Surface;

/* JADX INFO: loaded from: classes.dex */
public interface IImsVideoSession extends IInterface {
    void adjustDelay(int i);

    int getSessionId();

    void modifySession(VideoConfig videoConfig);

    void requestRtpReceptionStats(int i);

    void requestVideoDataUsage();

    void setDisplaySurface(Surface surface);

    void setMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold);

    void setPreviewSurface(Surface surface);

    public abstract class Stub extends Binder implements IImsVideoSession {
        public static IImsVideoSession asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface("android.telephony.imsmedia.IImsVideoSession");
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IImsVideoSession)) {
                return (IImsVideoSession) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        public class Proxy implements IImsVideoSession {
            protected IBinder mRemote;

            protected Proxy(IBinder iBinder) {
                this.mRemote = iBinder;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            @Override // android.telephony.imsmedia.IImsVideoSession
            public int getSessionId() {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsVideoSession");
                    this.mRemote.transact(1, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsVideoSession
            public void modifySession(VideoConfig videoConfig) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsVideoSession");
                    parcelObtain.writeTypedObject(videoConfig, 0);
                    this.mRemote.transact(2, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsVideoSession
            public void setPreviewSurface(Surface surface) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsVideoSession");
                    parcelObtain.writeTypedObject(surface, 0);
                    this.mRemote.transact(3, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsVideoSession
            public void setDisplaySurface(Surface surface) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsVideoSession");
                    parcelObtain.writeTypedObject(surface, 0);
                    this.mRemote.transact(4, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsVideoSession
            public void setMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsVideoSession");
                    parcelObtain.writeTypedObject(mediaQualityThreshold, 0);
                    this.mRemote.transact(6, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsVideoSession
            public void requestVideoDataUsage() {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsVideoSession");
                    this.mRemote.transact(7, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsVideoSession
            public void requestRtpReceptionStats(int i) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsVideoSession");
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(8, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsVideoSession
            public void adjustDelay(int i) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsVideoSession");
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(9, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }
        }
    }
}
