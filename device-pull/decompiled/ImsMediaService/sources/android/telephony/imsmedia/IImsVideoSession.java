package android.telephony.imsmedia;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.telephony.ims.RtpHeaderExtension;
import android.view.Surface;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public interface IImsVideoSession extends IInterface {
    void adjustDelay(int i);

    int getSessionId();

    void modifySession(VideoConfig videoConfig);

    void requestRtpReceptionStats(int i);

    void requestVideoDataUsage();

    void sendHeaderExtension(List list);

    void setDisplaySurface(Surface surface);

    void setMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold);

    void setPreviewSurface(Surface surface);

    public abstract class Stub extends Binder implements IImsVideoSession {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, "android.telephony.imsmedia.IImsVideoSession");
        }

        public static IImsVideoSession asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface("android.telephony.imsmedia.IImsVideoSession");
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IImsVideoSession)) {
                return (IImsVideoSession) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) {
            if (i >= 1 && i <= 16777215) {
                parcel.enforceInterface("android.telephony.imsmedia.IImsVideoSession");
            }
            switch (i) {
                case 1:
                    int sessionId = getSessionId();
                    parcel2.writeNoException();
                    parcel2.writeInt(sessionId);
                    return true;
                case 2:
                    VideoConfig videoConfig = (VideoConfig) parcel.readTypedObject(VideoConfig.CREATOR);
                    parcel.enforceNoDataAvail();
                    modifySession(videoConfig);
                    return true;
                case 3:
                    Surface surface = (Surface) parcel.readTypedObject(Surface.CREATOR);
                    parcel.enforceNoDataAvail();
                    setPreviewSurface(surface);
                    return true;
                case 4:
                    Surface surface2 = (Surface) parcel.readTypedObject(Surface.CREATOR);
                    parcel.enforceNoDataAvail();
                    setDisplaySurface(surface2);
                    return true;
                case 5:
                    ArrayList arrayListCreateTypedArrayList = parcel.createTypedArrayList(RtpHeaderExtension.CREATOR);
                    parcel.enforceNoDataAvail();
                    sendHeaderExtension(arrayListCreateTypedArrayList);
                    return true;
                case 6:
                    MediaQualityThreshold mediaQualityThreshold = (MediaQualityThreshold) parcel.readTypedObject(MediaQualityThreshold.CREATOR);
                    parcel.enforceNoDataAvail();
                    setMediaQualityThreshold(mediaQualityThreshold);
                    return true;
                case 7:
                    requestVideoDataUsage();
                    return true;
                case 8:
                    int i3 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    requestRtpReceptionStats(i3);
                    return true;
                case 9:
                    int i4 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    adjustDelay(i4);
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }

        public class Proxy implements IImsVideoSession {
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
