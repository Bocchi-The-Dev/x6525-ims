package android.hardware.radio.ims.media;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public interface IImsMediaSession extends IInterface {
    public static final String DESCRIPTOR = "android$hardware$radio$ims$media$IImsMediaSession".replace('$', '.');

    void modifySession(RtpConfig rtpConfig);

    void requestRtpReceptionStats(int i);

    void sendDtmf(char c, int i);

    void sendHeaderExtension(List list);

    void setListener(IImsMediaSessionListener iImsMediaSessionListener);

    void setMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold);

    void startDtmf(char c);

    void stopDtmf();

    public abstract class Stub extends Binder implements IImsMediaSession {
        public static IImsMediaSession asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(IImsMediaSession.DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IImsMediaSession)) {
                return (IImsMediaSession) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        public class Proxy implements IImsMediaSession {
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

            @Override // android.hardware.radio.ims.media.IImsMediaSession
            public void setListener(IImsMediaSessionListener iImsMediaSessionListener) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken(IImsMediaSession.DESCRIPTOR);
                    parcelObtain.writeStrongInterface(iImsMediaSessionListener);
                    if (!this.mRemote.transact(1, parcelObtain, null, 1)) {
                        throw new RemoteException("Unimplemented");
                    }
                    parcelObtain.recycle();
                } catch (Throwable th) {
                    parcelObtain.recycle();
                    throw th;
                }
            }

            @Override // android.hardware.radio.ims.media.IImsMediaSession
            public void modifySession(RtpConfig rtpConfig) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken(IImsMediaSession.DESCRIPTOR);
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

            @Override // android.hardware.radio.ims.media.IImsMediaSession
            public void sendDtmf(char c, int i) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken(IImsMediaSession.DESCRIPTOR);
                    parcelObtain.writeInt(c);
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

            @Override // android.hardware.radio.ims.media.IImsMediaSession
            public void startDtmf(char c) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken(IImsMediaSession.DESCRIPTOR);
                    parcelObtain.writeInt(c);
                    if (!this.mRemote.transact(4, parcelObtain, null, 1)) {
                        throw new RemoteException("Unimplemented");
                    }
                    parcelObtain.recycle();
                } catch (Throwable th) {
                    parcelObtain.recycle();
                    throw th;
                }
            }

            @Override // android.hardware.radio.ims.media.IImsMediaSession
            public void stopDtmf() {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken(IImsMediaSession.DESCRIPTOR);
                    if (!this.mRemote.transact(5, parcelObtain, null, 1)) {
                        throw new RemoteException("Unimplemented");
                    }
                    parcelObtain.recycle();
                } catch (Throwable th) {
                    parcelObtain.recycle();
                    throw th;
                }
            }

            @Override // android.hardware.radio.ims.media.IImsMediaSession
            public void sendHeaderExtension(List list) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken(IImsMediaSession.DESCRIPTOR);
                    parcelObtain.writeTypedList(list, 0);
                    if (!this.mRemote.transact(6, parcelObtain, null, 1)) {
                        throw new RemoteException("Unimplemented");
                    }
                    parcelObtain.recycle();
                } catch (Throwable th) {
                    parcelObtain.recycle();
                    throw th;
                }
            }

            @Override // android.hardware.radio.ims.media.IImsMediaSession
            public void setMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken(IImsMediaSession.DESCRIPTOR);
                    parcelObtain.writeTypedObject(mediaQualityThreshold, 0);
                    if (!this.mRemote.transact(7, parcelObtain, null, 1)) {
                        throw new RemoteException("Unimplemented");
                    }
                    parcelObtain.recycle();
                } catch (Throwable th) {
                    parcelObtain.recycle();
                    throw th;
                }
            }

            @Override // android.hardware.radio.ims.media.IImsMediaSession
            public void requestRtpReceptionStats(int i) {
                Parcel parcelObtain = Parcel.obtain(asBinder());
                try {
                    parcelObtain.writeInterfaceToken(IImsMediaSession.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (!this.mRemote.transact(8, parcelObtain, null, 1)) {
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
