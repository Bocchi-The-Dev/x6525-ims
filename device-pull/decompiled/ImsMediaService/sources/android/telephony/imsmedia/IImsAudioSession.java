package android.telephony.imsmedia;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.telephony.ims.RtpHeaderExtension;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public interface IImsAudioSession extends IInterface {
    void addConfig(AudioConfig audioConfig);

    void adjustDelay(int i);

    void confirmConfig(AudioConfig audioConfig);

    void deleteConfig(AudioConfig audioConfig);

    int getSessionId();

    void modifySession(AudioConfig audioConfig);

    void requestRtpReceptionStats(int i);

    void sendDtmf(char c, int i);

    void sendHeaderExtension(List list);

    void setMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold);

    void startDtmf(char c);

    void stopDtmf();

    public abstract class Stub extends Binder implements IImsAudioSession {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, "android.telephony.imsmedia.IImsAudioSession");
        }

        public static IImsAudioSession asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface("android.telephony.imsmedia.IImsAudioSession");
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IImsAudioSession)) {
                return (IImsAudioSession) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) {
            if (i >= 1 && i <= 16777215) {
                parcel.enforceInterface("android.telephony.imsmedia.IImsAudioSession");
            }
            switch (i) {
                case 1:
                    int sessionId = getSessionId();
                    parcel2.writeNoException();
                    parcel2.writeInt(sessionId);
                    return true;
                case 2:
                    AudioConfig audioConfig = (AudioConfig) parcel.readTypedObject(AudioConfig.CREATOR);
                    parcel.enforceNoDataAvail();
                    modifySession(audioConfig);
                    return true;
                case 3:
                    AudioConfig audioConfig2 = (AudioConfig) parcel.readTypedObject(AudioConfig.CREATOR);
                    parcel.enforceNoDataAvail();
                    addConfig(audioConfig2);
                    return true;
                case 4:
                    AudioConfig audioConfig3 = (AudioConfig) parcel.readTypedObject(AudioConfig.CREATOR);
                    parcel.enforceNoDataAvail();
                    deleteConfig(audioConfig3);
                    return true;
                case 5:
                    AudioConfig audioConfig4 = (AudioConfig) parcel.readTypedObject(AudioConfig.CREATOR);
                    parcel.enforceNoDataAvail();
                    confirmConfig(audioConfig4);
                    return true;
                case 6:
                    char c = (char) parcel.readInt();
                    int i3 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    sendDtmf(c, i3);
                    return true;
                case 7:
                    char c2 = (char) parcel.readInt();
                    parcel.enforceNoDataAvail();
                    startDtmf(c2);
                    return true;
                case 8:
                    stopDtmf();
                    return true;
                case 9:
                    ArrayList arrayListCreateTypedArrayList = parcel.createTypedArrayList(RtpHeaderExtension.CREATOR);
                    parcel.enforceNoDataAvail();
                    sendHeaderExtension(arrayListCreateTypedArrayList);
                    return true;
                case 10:
                    MediaQualityThreshold mediaQualityThreshold = (MediaQualityThreshold) parcel.readTypedObject(MediaQualityThreshold.CREATOR);
                    parcel.enforceNoDataAvail();
                    setMediaQualityThreshold(mediaQualityThreshold);
                    return true;
                case 11:
                    int i4 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    requestRtpReceptionStats(i4);
                    return true;
                case 12:
                    int i5 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    adjustDelay(i5);
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }

        public class Proxy implements IImsAudioSession {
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
