package android.telephony.imsmedia;

import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import android.view.Surface;

/* JADX INFO: loaded from: classes.dex */
public class ImsVideoSession implements ImsMediaSession {
    private final IImsVideoSession mSession;

    public ImsVideoSession(IImsVideoSession iImsVideoSession) {
        this.mSession = iImsVideoSession;
    }

    @Override // android.telephony.imsmedia.ImsMediaSession
    public IBinder getBinder() {
        return this.mSession.asBinder();
    }

    public int getSessionId() {
        try {
            return this.mSession.getSessionId();
        } catch (RemoteException e) {
            Log.e("ImsVideoSession", "Failed to get session ID", e);
            return -1;
        }
    }

    public void modifySession(RtpConfig rtpConfig) {
        try {
            this.mSession.modifySession((VideoConfig) rtpConfig);
        } catch (RemoteException e) {
            Log.e("ImsVideoSession", "Failed to modify session", e);
        }
    }

    public void setPreviewSurface(Surface surface) {
        try {
            this.mSession.setPreviewSurface(surface);
        } catch (RemoteException e) {
            Log.e("ImsVideoSession", "Failed to set preview surface", e);
        }
    }

    public void setDisplaySurface(Surface surface) {
        try {
            this.mSession.setDisplaySurface(surface);
        } catch (RemoteException e) {
            Log.e("ImsVideoSession", "Failed to set display surface", e);
        }
    }

    public void setMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold) {
        try {
            this.mSession.setMediaQualityThreshold(mediaQualityThreshold);
        } catch (RemoteException e) {
            Log.e("ImsVideoSession", "Failed to set media quality threshold", e);
        }
    }

    public void requestVideoDataUsage() {
        try {
            this.mSession.requestVideoDataUsage();
        } catch (RemoteException e) {
            Log.e("ImsVideoSession", "Failed to request video data usage", e);
        }
    }

    public void requestRtpReceptionStats(int i) {
        try {
            this.mSession.requestRtpReceptionStats(i);
        } catch (RemoteException e) {
            Log.e("ImsVideoSession", "Failed to query rtp reception statistics", e);
        }
    }

    public void adjustDelay(int i) {
        try {
            this.mSession.adjustDelay(i);
        } catch (RemoteException e) {
            Log.e("ImsVideoSession", "Failed to apply delay to the session de-jitter buffer", e);
        }
    }
}
