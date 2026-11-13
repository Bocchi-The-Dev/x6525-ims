package android.hardware.radio.ims.media;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;

/* JADX INFO: loaded from: classes.dex */
public interface IImsMediaListener extends IInterface {
    public static final String DESCRIPTOR = "android$hardware$radio$ims$media$IImsMediaListener".replace('$', '.');

    String getInterfaceHash();

    int getInterfaceVersion();

    void onOpenSessionFailure(int i, int i2);

    void onOpenSessionSuccess(int i, IImsMediaSession iImsMediaSession);

    void onSessionClosed(int i);

    public abstract class Stub extends Binder implements IImsMediaListener {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            markVintfStability();
            attachInterface(this, IImsMediaListener.DESCRIPTOR);
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) {
            if (i >= 1 && i <= 16777215) {
                parcel.enforceInterface(IImsMediaListener.DESCRIPTOR);
            }
            if (i == 16777215) {
                parcel2.writeNoException();
                parcel2.writeInt(getInterfaceVersion());
                return true;
            }
            if (i == 16777214) {
                parcel2.writeNoException();
                parcel2.writeString(getInterfaceHash());
                return true;
            }
            if (i == 1) {
                int i3 = parcel.readInt();
                IImsMediaSession iImsMediaSessionAsInterface = IImsMediaSession.Stub.asInterface(parcel.readStrongBinder());
                parcel.enforceNoDataAvail();
                onOpenSessionSuccess(i3, iImsMediaSessionAsInterface);
            } else if (i == 2) {
                int i4 = parcel.readInt();
                int i5 = parcel.readInt();
                parcel.enforceNoDataAvail();
                onOpenSessionFailure(i4, i5);
            } else if (i == 3) {
                int i6 = parcel.readInt();
                parcel.enforceNoDataAvail();
                onSessionClosed(i6);
            } else {
                return super.onTransact(i, parcel, parcel2, i2);
            }
            return true;
        }
    }
}
