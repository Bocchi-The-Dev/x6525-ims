package com.android.telephony.imsmedia;

import android.hardware.radio.ims.media.IImsMedia;
import android.hardware.radio.ims.media.IImsMediaListener;
import android.hardware.radio.ims.media.IImsMediaSession;
import android.hardware.radio.ims.media.LocalEndPoint;
import android.hardware.radio.ims.media.RtpConfig;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.telephony.imsmedia.AudioConfig;
import com.android.telephony.imsmedia.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class AudioOffloadService {
    private static AudioOffloadService sInstance;
    private ImsMediaListener listener = new ImsMediaListener();
    private IImsMedia mImsMedia;
    private ImsMediaController.OpenSessionCallback mMediaControllerCallback;

    private AudioOffloadService() {
        initMediaHal();
    }

    public static AudioOffloadService getInstance() {
        if (sInstance == null) {
            sInstance = new AudioOffloadService();
        }
        return sInstance;
    }

    private synchronized void initMediaHal() {
        Log.d("AudioOffloadService", "initMediaHal");
        try {
            IImsMedia iImsMediaAsInterface = IImsMedia.Stub.asInterface(ServiceManager.waitForDeclaredService(IImsMedia.DESCRIPTOR + "/default"));
            this.mImsMedia = iImsMediaAsInterface;
            iImsMediaAsInterface.setListener(this.listener);
        } catch (Exception e) {
            Log.e("AudioOffloadService", "initMediaHal: Exception: " + e);
        }
    }

    public IImsMedia getIImsMedia() {
        IImsMedia iImsMedia = this.mImsMedia;
        if (iImsMedia != null) {
            return iImsMedia;
        }
        initMediaHal();
        return this.mImsMedia;
    }

    public void openSession(int i, Utils.OpenSessionParams openSessionParams) {
        LocalEndPoint localEndPoint = new LocalEndPoint();
        RtpConfig rtpConfigConvertToRtpConfig = Utils.convertToRtpConfig((AudioConfig) openSessionParams.getRtpConfig());
        this.mMediaControllerCallback = openSessionParams.getCallback();
        localEndPoint.rtpFd = openSessionParams.getRtpFd();
        localEndPoint.rtcpFd = openSessionParams.getRtcpFd();
        localEndPoint.modemId = 1;
        try {
            getIImsMedia().openSession(i, localEndPoint, rtpConfigConvertToRtpConfig);
        } catch (RemoteException e) {
            Log.e("AudioOffloadService", "openSession: " + e);
        }
    }

    public void closeSession(int i) {
        try {
            getIImsMedia().closeSession(i);
        } catch (RemoteException e) {
            Log.e("AudioOffloadService", "closeSession: " + e);
        }
    }

    class ImsMediaListener extends IImsMediaListener.Stub {
        @Override // android.hardware.radio.ims.media.IImsMediaListener
        public int getInterfaceVersion() {
            return 2;
        }

        private ImsMediaListener() {
        }

        @Override // android.hardware.radio.ims.media.IImsMediaListener
        public String getInterfaceHash() {
            return "32f1efa112630eb17660b761f3350407239ee725";
        }

        @Override // android.hardware.radio.ims.media.IImsMediaListener
        public void onOpenSessionSuccess(int i, IImsMediaSession iImsMediaSession) {
            AudioOffloadService.this.mMediaControllerCallback.onOpenSessionSuccess(i, iImsMediaSession);
        }

        @Override // android.hardware.radio.ims.media.IImsMediaListener
        public void onOpenSessionFailure(int i, int i2) {
            AudioOffloadService.this.mMediaControllerCallback.onOpenSessionFailure(i, i2);
        }

        @Override // android.hardware.radio.ims.media.IImsMediaListener
        public void onSessionClosed(int i) {
            AudioOffloadService.this.mMediaControllerCallback.onSessionClosed(i);
        }
    }
}
