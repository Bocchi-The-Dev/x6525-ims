package android.telephony.imsmedia;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.ParcelFileDescriptor;

/* JADX INFO: loaded from: classes.dex */
public interface IImsMedia extends IInterface {
    void closeSession(IBinder iBinder);

    void generateVideoSprop(VideoConfig[] videoConfigArr, IBinder iBinder);

    void openSession(ParcelFileDescriptor parcelFileDescriptor, ParcelFileDescriptor parcelFileDescriptor2, int i, RtpConfig rtpConfig, IBinder iBinder);

    public abstract class Stub extends Binder implements IImsMedia {
        public static IImsMedia asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface("android.telephony.imsmedia.IImsMedia");
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IImsMedia)) {
                return (IImsMedia) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        public class Proxy implements IImsMedia {
            protected IBinder mRemote;

            protected Proxy(IBinder iBinder) {
                this.mRemote = iBinder;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            @Override // android.telephony.imsmedia.IImsMedia
            public void openSession(ParcelFileDescriptor parcelFileDescriptor, ParcelFileDescriptor parcelFileDescriptor2, int i, RtpConfig rtpConfig, IBinder iBinder) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsMedia");
                    parcelObtain.writeTypedObject(parcelFileDescriptor, 0);
                    parcelObtain.writeTypedObject(parcelFileDescriptor2, 0);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeTypedObject(rtpConfig, 0);
                    parcelObtain.writeStrongBinder(iBinder);
                    this.mRemote.transact(1, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsMedia
            public void closeSession(IBinder iBinder) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsMedia");
                    parcelObtain.writeStrongBinder(iBinder);
                    this.mRemote.transact(2, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsMedia
            public void generateVideoSprop(VideoConfig[] videoConfigArr, IBinder iBinder) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsMedia");
                    parcelObtain.writeTypedArray(videoConfigArr, 0);
                    parcelObtain.writeStrongBinder(iBinder);
                    this.mRemote.transact(3, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }
        }
    }
}
