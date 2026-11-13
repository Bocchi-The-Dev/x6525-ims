package android.telephony.imsmedia;

import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class ImsAudioSession implements ImsMediaSession {
    private final IImsAudioSession miSession;

    public ImsAudioSession(IImsAudioSession iImsAudioSession) {
        this.miSession = iImsAudioSession;
    }

    @Override // android.telephony.imsmedia.ImsMediaSession
    public IBinder getBinder() {
        return this.miSession.asBinder();
    }

    public int getSessionId() {
        try {
            return this.miSession.getSessionId();
        } catch (RemoteException e) {
            Log.e("ImsAudioSession", "Failed to get session ID", e);
            return -1;
        }
    }

    public void modifySession(RtpConfig rtpConfig) {
        try {
            this.miSession.modifySession((AudioConfig) rtpConfig);
        } catch (RemoteException e) {
            Log.e("ImsAudioSession", "Failed to modify session", e);
        }
    }

    public void setMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold) {
        try {
            this.miSession.setMediaQualityThreshold(mediaQualityThreshold);
        } catch (RemoteException e) {
            Log.e("ImsAudioSession", "Failed to modify session", e);
        }
    }

    public void addConfig(AudioConfig audioConfig) {
        try {
            this.miSession.addConfig(audioConfig);
        } catch (RemoteException e) {
            Log.e("ImsAudioSession", "Failed to add config", e);
        }
    }

    public void deleteConfig(AudioConfig audioConfig) {
        try {
            this.miSession.deleteConfig(audioConfig);
        } catch (RemoteException e) {
            Log.e("ImsAudioSession", "Failed to delete config", e);
        }
    }

    public void confirmConfig(AudioConfig audioConfig) {
        try {
            this.miSession.confirmConfig(audioConfig);
        } catch (RemoteException e) {
            Log.e("ImsAudioSession", "Failed to confirm config", e);
        }
    }

    public void sendDtmf(char c, int i) {
        try {
            this.miSession.sendDtmf(c, i);
        } catch (RemoteException e) {
            Log.e("ImsAudioSession", "Failed to send DTMF", e);
        }
    }

    public void sendHeaderExtension(List list) {
        try {
            this.miSession.sendHeaderExtension(list);
        } catch (RemoteException e) {
            Log.e("ImsAudioSession", "Failed to send RTP header extension", e);
        }
    }

    public void requestRtpReceptionStats(int i) {
        try {
            this.miSession.requestRtpReceptionStats(i);
        } catch (RemoteException e) {
            Log.e("ImsAudioSession", "Failed to query rtp reception statistics", e);
        }
    }
}
