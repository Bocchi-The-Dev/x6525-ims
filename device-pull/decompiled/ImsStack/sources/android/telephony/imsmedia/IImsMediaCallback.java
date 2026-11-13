package android.telephony.imsmedia;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;

/* JADX INFO: loaded from: classes.dex */
public interface IImsMediaCallback extends IInterface {
    void onVideoSpropResponse(String[] strArr);

    public abstract class Stub extends Binder implements IImsMediaCallback {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, "android.telephony.imsmedia.IImsMediaCallback");
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) {
            if (i >= 1 && i <= 16777215) {
                parcel.enforceInterface("android.telephony.imsmedia.IImsMediaCallback");
            }
            if (i == 1) {
                String[] strArrCreateStringArray = parcel.createStringArray();
                parcel.enforceNoDataAvail();
                onVideoSpropResponse(strArrCreateStringArray);
                parcel2.writeNoException();
                return true;
            }
            return super.onTransact(i, parcel, parcel2, i2);
        }
    }
}
