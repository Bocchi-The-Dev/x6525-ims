package android.telephony.imsmedia;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.ParcelFileDescriptor;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes.dex */
public interface IImsMedia extends IInterface {
    void closeSession(IBinder iBinder);

    void generateVideoSprop(VideoConfig[] videoConfigArr, IBinder iBinder);

    void openSession(ParcelFileDescriptor parcelFileDescriptor, ParcelFileDescriptor parcelFileDescriptor2, int i, RtpConfig rtpConfig, IBinder iBinder);

    void setTestMode(int i);

    public abstract class Stub extends Binder implements IImsMedia {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, "android.telephony.imsmedia.IImsMedia");
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) {
            if (i >= 1 && i <= 16777215) {
                parcel.enforceInterface("android.telephony.imsmedia.IImsMedia");
            }
            if (i == 1) {
                Parcelable.Creator creator = ParcelFileDescriptor.CREATOR;
                ParcelFileDescriptor parcelFileDescriptor = (ParcelFileDescriptor) parcel.readTypedObject(creator);
                ParcelFileDescriptor parcelFileDescriptor2 = (ParcelFileDescriptor) parcel.readTypedObject(creator);
                int i3 = parcel.readInt();
                RtpConfig rtpConfig = (RtpConfig) parcel.readTypedObject(RtpConfig.CREATOR);
                IBinder strongBinder = parcel.readStrongBinder();
                parcel.enforceNoDataAvail();
                openSession(parcelFileDescriptor, parcelFileDescriptor2, i3, rtpConfig, strongBinder);
            } else if (i == 2) {
                IBinder strongBinder2 = parcel.readStrongBinder();
                parcel.enforceNoDataAvail();
                closeSession(strongBinder2);
            } else if (i == 3) {
                VideoConfig[] videoConfigArr = (VideoConfig[]) parcel.createTypedArray(VideoConfig.CREATOR);
                IBinder strongBinder3 = parcel.readStrongBinder();
                parcel.enforceNoDataAvail();
                generateVideoSprop(videoConfigArr, strongBinder3);
            } else if (i == 4) {
                int i4 = parcel.readInt();
                parcel.enforceNoDataAvail();
                setTestMode(i4);
            } else {
                return super.onTransact(i, parcel, parcel2, i2);
            }
            return true;
        }
    }
}
