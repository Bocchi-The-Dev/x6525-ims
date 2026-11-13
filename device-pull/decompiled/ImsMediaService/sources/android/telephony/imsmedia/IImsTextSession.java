package android.telephony.imsmedia;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;

/* JADX INFO: loaded from: classes.dex */
public interface IImsTextSession extends IInterface {
    int getSessionId();

    void modifySession(TextConfig textConfig);

    void sendRtt(String str);

    void setMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold);

    public abstract class Stub extends Binder implements IImsTextSession {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, "android.telephony.imsmedia.IImsTextSession");
        }

        public static IImsTextSession asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface("android.telephony.imsmedia.IImsTextSession");
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IImsTextSession)) {
                return (IImsTextSession) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) {
            if (i >= 1 && i <= 16777215) {
                parcel.enforceInterface("android.telephony.imsmedia.IImsTextSession");
            }
            if (i == 1) {
                int sessionId = getSessionId();
                parcel2.writeNoException();
                parcel2.writeInt(sessionId);
            } else if (i == 2) {
                TextConfig textConfig = (TextConfig) parcel.readTypedObject(TextConfig.CREATOR);
                parcel.enforceNoDataAvail();
                modifySession(textConfig);
            } else if (i == 3) {
                MediaQualityThreshold mediaQualityThreshold = (MediaQualityThreshold) parcel.readTypedObject(MediaQualityThreshold.CREATOR);
                parcel.enforceNoDataAvail();
                setMediaQualityThreshold(mediaQualityThreshold);
            } else if (i == 4) {
                String string = parcel.readString();
                parcel.enforceNoDataAvail();
                sendRtt(string);
            } else {
                return super.onTransact(i, parcel, parcel2, i2);
            }
            return true;
        }

        public class Proxy implements IImsTextSession {
            protected IBinder mRemote;

            protected Proxy(IBinder iBinder) {
                this.mRemote = iBinder;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }
        }
    }
}
