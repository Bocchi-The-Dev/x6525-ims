package android.telephony.imsmedia;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.telephony.ims.RtpHeaderExtension;
import com.android.imsstack.core.agents.SimAgent;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public interface IImsVideoSessionCallback extends IInterface {
    void notifyBitrate(int i);

    void notifyMediaInactivity(int i);

    void notifyRtpReceptionStats(RtpReceptionStats rtpReceptionStats);

    void notifyVideoDataUsage(long j);

    void onFirstMediaPacketReceived(VideoConfig videoConfig);

    void onHeaderExtensionReceived(List list);

    void onModifySessionResponse(VideoConfig videoConfig, int i);

    void onOpenSessionFailure(int i);

    void onOpenSessionSuccess(IImsVideoSession iImsVideoSession);

    void onPeerDimensionChanged(int i, int i2);

    void onSessionClosed();

    public abstract class Stub extends Binder implements IImsVideoSessionCallback {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, "android.telephony.imsmedia.IImsVideoSessionCallback");
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) {
            if (i >= 1 && i <= 16777215) {
                parcel.enforceInterface("android.telephony.imsmedia.IImsVideoSessionCallback");
            }
            switch (i) {
                case 1:
                    IImsVideoSession iImsVideoSessionAsInterface = IImsVideoSession.Stub.asInterface(parcel.readStrongBinder());
                    parcel.enforceNoDataAvail();
                    onOpenSessionSuccess(iImsVideoSessionAsInterface);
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
                    VideoConfig videoConfig = (VideoConfig) parcel.readTypedObject(VideoConfig.CREATOR);
                    int i4 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    onModifySessionResponse(videoConfig, i4);
                    return true;
                case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                    VideoConfig videoConfig2 = (VideoConfig) parcel.readTypedObject(VideoConfig.CREATOR);
                    parcel.enforceNoDataAvail();
                    onFirstMediaPacketReceived(videoConfig2);
                    return true;
                case 6:
                    int i5 = parcel.readInt();
                    int i6 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    onPeerDimensionChanged(i5, i6);
                    return true;
                case 7:
                    ArrayList arrayListCreateTypedArrayList = parcel.createTypedArrayList(RtpHeaderExtension.CREATOR);
                    parcel.enforceNoDataAvail();
                    onHeaderExtensionReceived(arrayListCreateTypedArrayList);
                    return true;
                case 8:
                    int i7 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    notifyMediaInactivity(i7);
                    return true;
                case 9:
                    int i8 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    notifyBitrate(i8);
                    return true;
                case 10:
                    long j = parcel.readLong();
                    parcel.enforceNoDataAvail();
                    notifyVideoDataUsage(j);
                    return true;
                case 11:
                    RtpReceptionStats rtpReceptionStats = (RtpReceptionStats) parcel.readTypedObject(RtpReceptionStats.CREATOR);
                    parcel.enforceNoDataAvail();
                    notifyRtpReceptionStats(rtpReceptionStats);
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }
    }
}
