package android.telephony.imsmedia;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public interface IImsAudioSession extends IInterface {
    void addConfig(AudioConfig audioConfig);

    void confirmConfig(AudioConfig audioConfig);

    void deleteConfig(AudioConfig audioConfig);

    int getSessionId();

    void modifySession(AudioConfig audioConfig);

    void requestRtpReceptionStats(int i);

    void sendDtmf(char c, int i);

    void sendHeaderExtension(List list);

    void setMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold);

    public abstract class Stub extends Binder implements IImsAudioSession {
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

        public class Proxy implements IImsAudioSession {
            protected IBinder mRemote;

            protected Proxy(IBinder iBinder) {
                this.mRemote = iBinder;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            @Override // android.telephony.imsmedia.IImsAudioSession
            public int getSessionId() {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSession");
                    this.mRemote.transact(1, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsAudioSession
            public void modifySession(AudioConfig audioConfig) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSession");
                    parcelObtain.writeTypedObject(audioConfig, 0);
                    this.mRemote.transact(2, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsAudioSession
            public void addConfig(AudioConfig audioConfig) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSession");
                    parcelObtain.writeTypedObject(audioConfig, 0);
                    this.mRemote.transact(3, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsAudioSession
            public void deleteConfig(AudioConfig audioConfig) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSession");
                    parcelObtain.writeTypedObject(audioConfig, 0);
                    this.mRemote.transact(4, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsAudioSession
            public void confirmConfig(AudioConfig audioConfig) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSession");
                    parcelObtain.writeTypedObject(audioConfig, 0);
                    this.mRemote.transact(5, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsAudioSession
            public void sendDtmf(char c, int i) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSession");
                    parcelObtain.writeInt(c);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(6, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsAudioSession
            public void sendHeaderExtension(List list) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSession");
                    parcelObtain.writeTypedList(list, 0);
                    this.mRemote.transact(9, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsAudioSession
            public void setMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSession");
                    parcelObtain.writeTypedObject(mediaQualityThreshold, 0);
                    this.mRemote.transact(10, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsAudioSession
            public void requestRtpReceptionStats(int i) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSession");
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(11, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }
        }
    }
}
