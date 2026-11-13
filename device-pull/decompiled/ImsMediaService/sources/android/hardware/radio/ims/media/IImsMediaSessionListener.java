package android.hardware.radio.ims.media;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public interface IImsMediaSessionListener extends IInterface {
    public static final String DESCRIPTOR = "android$hardware$radio$ims$media$IImsMediaSessionListener".replace('$', '.');

    String getInterfaceHash();

    int getInterfaceVersion();

    void notifyMediaQualityStatus(MediaQualityStatus mediaQualityStatus);

    void notifyRtpReceptionStats(RtpReceptionStats rtpReceptionStats);

    void onCallQualityChanged(CallQuality callQuality);

    void onDtmfReceived(char c, int i);

    void onFirstMediaPacketReceived(RtpConfig rtpConfig);

    void onHeaderExtensionReceived(List list);

    void onModifySessionResponse(RtpConfig rtpConfig, int i);

    void triggerAnbrQuery(RtpConfig rtpConfig);

    public abstract class Stub extends Binder implements IImsMediaSessionListener {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            markVintfStability();
            attachInterface(this, IImsMediaSessionListener.DESCRIPTOR);
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) {
            if (i >= 1 && i <= 16777215) {
                parcel.enforceInterface(IImsMediaSessionListener.DESCRIPTOR);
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
            switch (i) {
                case 1:
                    RtpConfig rtpConfig = (RtpConfig) parcel.readTypedObject(RtpConfig.CREATOR);
                    int i3 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    onModifySessionResponse(rtpConfig, i3);
                    return true;
                case 2:
                    RtpConfig rtpConfig2 = (RtpConfig) parcel.readTypedObject(RtpConfig.CREATOR);
                    parcel.enforceNoDataAvail();
                    onFirstMediaPacketReceived(rtpConfig2);
                    return true;
                case 3:
                    ArrayList arrayListCreateTypedArrayList = parcel.createTypedArrayList(RtpHeaderExtension.CREATOR);
                    parcel.enforceNoDataAvail();
                    onHeaderExtensionReceived(arrayListCreateTypedArrayList);
                    return true;
                case 4:
                    MediaQualityStatus mediaQualityStatus = (MediaQualityStatus) parcel.readTypedObject(MediaQualityStatus.CREATOR);
                    parcel.enforceNoDataAvail();
                    notifyMediaQualityStatus(mediaQualityStatus);
                    return true;
                case 5:
                    RtpConfig rtpConfig3 = (RtpConfig) parcel.readTypedObject(RtpConfig.CREATOR);
                    parcel.enforceNoDataAvail();
                    triggerAnbrQuery(rtpConfig3);
                    return true;
                case 6:
                    char c = (char) parcel.readInt();
                    int i4 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    onDtmfReceived(c, i4);
                    return true;
                case 7:
                    CallQuality callQuality = (CallQuality) parcel.readTypedObject(CallQuality.CREATOR);
                    parcel.enforceNoDataAvail();
                    onCallQualityChanged(callQuality);
                    return true;
                case 8:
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
