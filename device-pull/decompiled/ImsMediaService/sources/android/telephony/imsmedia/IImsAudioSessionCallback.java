package android.telephony.imsmedia;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.telephony.CallQuality;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public interface IImsAudioSessionCallback extends IInterface {
    void notifyMediaQualityStatus(MediaQualityStatus mediaQualityStatus);

    void notifyRtpReceptionStats(RtpReceptionStats rtpReceptionStats);

    void onAddConfigResponse(AudioConfig audioConfig, int i);

    void onCallQualityChanged(CallQuality callQuality);

    void onConfirmConfigResponse(AudioConfig audioConfig, int i);

    void onDtmfReceived(char c, int i);

    void onFirstMediaPacketReceived(AudioConfig audioConfig);

    void onHeaderExtensionReceived(List list);

    void onModifySessionResponse(AudioConfig audioConfig, int i);

    void onOpenSessionFailure(int i);

    void onOpenSessionSuccess(IImsAudioSession iImsAudioSession);

    void onSessionClosed();

    void triggerAnbrQuery(AudioConfig audioConfig);

    public abstract class Stub extends Binder implements IImsAudioSessionCallback {
        public static IImsAudioSessionCallback asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface("android.telephony.imsmedia.IImsAudioSessionCallback");
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IImsAudioSessionCallback)) {
                return (IImsAudioSessionCallback) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        public class Proxy implements IImsAudioSessionCallback {
            protected IBinder mRemote;

            protected Proxy(IBinder iBinder) {
                this.mRemote = iBinder;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            @Override // android.telephony.imsmedia.IImsAudioSessionCallback
            public void onOpenSessionSuccess(IImsAudioSession iImsAudioSession) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSessionCallback");
                    parcelObtain.writeStrongInterface(iImsAudioSession);
                    this.mRemote.transact(1, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsAudioSessionCallback
            public void onOpenSessionFailure(int i) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSessionCallback");
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(2, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsAudioSessionCallback
            public void onSessionClosed() {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSessionCallback");
                    this.mRemote.transact(3, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsAudioSessionCallback
            public void onModifySessionResponse(AudioConfig audioConfig, int i) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSessionCallback");
                    parcelObtain.writeTypedObject(audioConfig, 0);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(4, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsAudioSessionCallback
            public void onAddConfigResponse(AudioConfig audioConfig, int i) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSessionCallback");
                    parcelObtain.writeTypedObject(audioConfig, 0);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(5, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsAudioSessionCallback
            public void onConfirmConfigResponse(AudioConfig audioConfig, int i) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSessionCallback");
                    parcelObtain.writeTypedObject(audioConfig, 0);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(6, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsAudioSessionCallback
            public void onFirstMediaPacketReceived(AudioConfig audioConfig) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSessionCallback");
                    parcelObtain.writeTypedObject(audioConfig, 0);
                    this.mRemote.transact(7, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsAudioSessionCallback
            public void onHeaderExtensionReceived(List list) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSessionCallback");
                    parcelObtain.writeTypedList(list, 0);
                    this.mRemote.transact(8, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsAudioSessionCallback
            public void notifyMediaQualityStatus(MediaQualityStatus mediaQualityStatus) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSessionCallback");
                    parcelObtain.writeTypedObject(mediaQualityStatus, 0);
                    this.mRemote.transact(9, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsAudioSessionCallback
            public void onCallQualityChanged(CallQuality callQuality) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSessionCallback");
                    parcelObtain.writeTypedObject(callQuality, 0);
                    this.mRemote.transact(10, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsAudioSessionCallback
            public void triggerAnbrQuery(AudioConfig audioConfig) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSessionCallback");
                    parcelObtain.writeTypedObject(audioConfig, 0);
                    this.mRemote.transact(11, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsAudioSessionCallback
            public void onDtmfReceived(char c, int i) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSessionCallback");
                    parcelObtain.writeInt(c);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(12, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.telephony.imsmedia.IImsAudioSessionCallback
            public void notifyRtpReceptionStats(RtpReceptionStats rtpReceptionStats) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken("android.telephony.imsmedia.IImsAudioSessionCallback");
                    parcelObtain.writeTypedObject(rtpReceptionStats, 0);
                    this.mRemote.transact(13, parcelObtain, null, 1);
                } finally {
                    parcelObtain.recycle();
                }
            }
        }
    }
}
