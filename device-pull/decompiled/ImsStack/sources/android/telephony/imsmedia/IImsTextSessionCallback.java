package android.telephony.imsmedia;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import com.android.imsstack.core.agents.SimAgent;

/* JADX INFO: loaded from: classes.dex */
public interface IImsTextSessionCallback extends IInterface {
    void notifyMediaInactivity(int i);

    void onModifySessionResponse(TextConfig textConfig, int i);

    void onOpenSessionFailure(int i);

    void onOpenSessionSuccess(IImsTextSession iImsTextSession);

    void onRttReceived(String str);

    void onSessionClosed();

    public abstract class Stub extends Binder implements IImsTextSessionCallback {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, "android.telephony.imsmedia.IImsTextSessionCallback");
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) {
            if (i >= 1 && i <= 16777215) {
                parcel.enforceInterface("android.telephony.imsmedia.IImsTextSessionCallback");
            }
            switch (i) {
                case 1:
                    IImsTextSession iImsTextSessionAsInterface = IImsTextSession.Stub.asInterface(parcel.readStrongBinder());
                    parcel.enforceNoDataAvail();
                    onOpenSessionSuccess(iImsTextSessionAsInterface);
                    return true;
                case 2:
                    int i3 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    onOpenSessionFailure(i3);
                    return true;
                case 3:
                    onSessionClosed();
                    return true;
                case 4:
                    TextConfig textConfig = (TextConfig) parcel.readTypedObject(TextConfig.CREATOR);
                    int i4 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    onModifySessionResponse(textConfig, i4);
                    return true;
                case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                    String string = parcel.readString();
                    parcel.enforceNoDataAvail();
                    onRttReceived(string);
                    return true;
                case 6:
                    int i5 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    notifyMediaInactivity(i5);
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }
    }
}
