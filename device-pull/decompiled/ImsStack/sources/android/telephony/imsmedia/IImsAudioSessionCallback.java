package android.telephony.imsmedia;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.telephony.CallQuality;
import android.telephony.ims.RtpHeaderExtension;
import com.android.imsstack.core.agents.SimAgent;
import java.util.ArrayList;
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
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, "android.telephony.imsmedia.IImsAudioSessionCallback");
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) {
            if (i >= 1 && i <= 16777215) {
                parcel.enforceInterface("android.telephony.imsmedia.IImsAudioSessionCallback");
            }
            switch (i) {
                case 1:
                    IImsAudioSession iImsAudioSessionAsInterface = IImsAudioSession.Stub.asInterface(parcel.readStrongBinder());
                    parcel.enforceNoDataAvail();
                    onOpenSessionSuccess(iImsAudioSessionAsInterface);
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
                    AudioConfig audioConfig = (AudioConfig) parcel.readTypedObject(AudioConfig.CREATOR);
                    int i4 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    onModifySessionResponse(audioConfig, i4);
                    return true;
                case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                    AudioConfig audioConfig2 = (AudioConfig) parcel.readTypedObject(AudioConfig.CREATOR);
                    int i5 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    onAddConfigResponse(audioConfig2, i5);
                    return true;
                case 6:
                    AudioConfig audioConfig3 = (AudioConfig) parcel.readTypedObject(AudioConfig.CREATOR);
                    int i6 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    onConfirmConfigResponse(audioConfig3, i6);
                    return true;
                case 7:
                    AudioConfig audioConfig4 = (AudioConfig) parcel.readTypedObject(AudioConfig.CREATOR);
                    parcel.enforceNoDataAvail();
                    onFirstMediaPacketReceived(audioConfig4);
                    return true;
                case 8:
                    ArrayList arrayListCreateTypedArrayList = parcel.createTypedArrayList(RtpHeaderExtension.CREATOR);
                    parcel.enforceNoDataAvail();
                    onHeaderExtensionReceived(arrayListCreateTypedArrayList);
                    return true;
                case 9:
                    MediaQualityStatus mediaQualityStatus = (MediaQualityStatus) parcel.readTypedObject(MediaQualityStatus.CREATOR);
                    parcel.enforceNoDataAvail();
                    notifyMediaQualityStatus(mediaQualityStatus);
                    return true;
                case 10:
                    CallQuality callQuality = (CallQuality) parcel.readTypedObject(CallQuality.CREATOR);
                    parcel.enforceNoDataAvail();
                    onCallQualityChanged(callQuality);
                    return true;
                case 11:
                    AudioConfig audioConfig5 = (AudioConfig) parcel.readTypedObject(AudioConfig.CREATOR);
                    parcel.enforceNoDataAvail();
                    triggerAnbrQuery(audioConfig5);
                    return true;
                case 12:
                    char c = (char) parcel.readInt();
                    int i7 = parcel.readInt();
                    parcel.enforceNoDataAvail();
                    onDtmfReceived(c, i7);
                    return true;
                case 13:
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
