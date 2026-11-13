package android.hardware.radio.ims.media;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: classes.dex */
public interface IImsMedia extends IInterface {
    public static final String DESCRIPTOR = "android$hardware$radio$ims$media$IImsMedia".replace('$', '.');

    void closeSession(int i);

    void openSession(int i, LocalEndPoint localEndPoint, RtpConfig rtpConfig);

    void setListener(IImsMediaListener iImsMediaListener);

    public abstract class Stub extends Binder implements IImsMedia {
        public static IImsMedia asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(IImsMedia.DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IImsMedia)) {
                return (IImsMedia) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        public class Proxy implements IImsMedia {
            protected IBinder mRemote;
            private int mCachedVersion = -1;
            private String mCachedHash = "-1";

            protected Proxy(IBinder iBinder) {
                this.mRemote = iBinder;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            @Override // android.hardware.radio.ims.media.IImsMedia
            public void setListener(IImsMediaListener iImsMediaListener) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken(IImsMedia.DESCRIPTOR);
                    parcelObtain.writeStrongInterface(iImsMediaListener);
                    if (!this.mRemote.transact(1, parcelObtain, null, 1)) {
                        throw new RemoteException("Unimplemented");
                    }
                    parcelObtain.recycle();
                } catch (Throwable th) {
                    parcelObtain.recycle();
                    throw th;
                }
            }

            @Override // android.hardware.radio.ims.media.IImsMedia
            public void openSession(int i, LocalEndPoint localEndPoint, RtpConfig rtpConfig) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken(IImsMedia.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeTypedObject(localEndPoint, 0);
                    parcelObtain.writeTypedObject(rtpConfig, 0);
                    if (!this.mRemote.transact(2, parcelObtain, null, 1)) {
                        throw new RemoteException("Unimplemented");
                    }
                    parcelObtain.recycle();
                } catch (Throwable th) {
                    parcelObtain.recycle();
                    throw th;
                }
            }

            @Override // android.hardware.radio.ims.media.IImsMedia
            public void closeSession(int i) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken(IImsMedia.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (!this.mRemote.transact(3, parcelObtain, null, 1)) {
                        throw new RemoteException("Unimplemented");
                    }
                    parcelObtain.recycle();
                } catch (Throwable th) {
                    parcelObtain.recycle();
                    throw th;
                }
            }
        }
    }
}
