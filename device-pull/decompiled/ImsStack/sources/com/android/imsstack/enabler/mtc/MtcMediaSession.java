package com.android.imsstack.enabler.mtc;

import android.os.Parcel;
import android.telephony.CallQuality;
import android.telephony.ims.MediaThreshold;
import android.telephony.ims.RtpHeaderExtension;
import android.telephony.imsmedia.MediaQualityStatus;
import android.telephony.imsmedia.RtpReceptionStats;
import android.view.Surface;
import com.android.imsstack.enabler.IBaseContext;
import com.android.imsstack.enabler.media.IMediaListener;
import com.android.imsstack.enabler.media.MediaFactory;
import com.android.imsstack.enabler.media.MediaSession;
import com.android.imsstack.internal.imsservice.MmTelMediaQualityReporter;
import com.android.imsstack.internal.imsservice.MmTelMediaRegistry;
import com.android.imsstack.util.ImsLog;
import java.util.Iterator;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class MtcMediaSession implements IMtcMediaVideoCallProvider, IMtcMediaInterface {
    private static Surface mDisplaySurface;
    private static Surface mPreviewSurface;
    private static final Object sSurfaceLock = new Object();
    private Call mCall;
    private boolean mIsAudioSessionOpened;
    private boolean mIsPendingSelectCamera;
    private boolean mIsVideoSessionOpened;
    private MediaSession mMediaSession;
    private MmTelMediaRegistry.Listener mMediaThresholdListener;
    private int mSlotId;
    private final Object mLock = new Object();
    private AudioListener mAudioListener = null;
    private VideoListener mVideoListener = null;
    private TextListener mTextListener = null;
    private IMediaListener mMediaListener = null;
    private MediaInfoEvent mMediaInfoEvent = null;
    public int mPrevOrientation = 0;
    private int mCamera = -1;
    private MmTelMediaQualityReporter mMediaQualityReporter = null;

    public abstract class AudioListener {
        public abstract void onAudioSessionClosed();

        public abstract void onAudioSessionOpened();

        public abstract void onCallQualityChanged(CallQuality callQuality);

        public abstract void onNotifyIncomingDtmfReceived(int i);

        public abstract void onRtpHeaderExtensionsReceived(Set set);

        public abstract void onTriggerAnbrQueryReceived(int i, int i2, int i3);
    }

    public abstract class TextListener {
        public abstract void onRttMessageReceived(MtcMediaSession mtcMediaSession, String str);
    }

    public abstract class VideoListener {
        public abstract void onMediaSessionDataUsageChanged(MtcMediaSession mtcMediaSession, long j);

        public abstract void onMediaSessionMediaInfoChanged(MtcMediaSession mtcMediaSession, int i, int i2, String str);

        public abstract void onMediaSessionPeerDimensionsChanged(MtcMediaSession mtcMediaSession, int i, int i2);
    }

    private int convertToMediaSessionType(int i) {
        return i != 2 ? 0 : 1;
    }

    private int convertToQualityStatusType(int i) {
        return i != 1 ? 1 : 2;
    }

    private int convertToTransportType(int i) {
        if (i != 3) {
            return i != 5 ? -1 : 2;
        }
        return 1;
    }

    public static boolean isMessageForMediaSession(int i) {
        return i > 1400 && i < 1600;
    }

    public class MediaInfoEvent {
        private int mIntParam;
        private String mStringParam;
        private int mType;

        public MediaInfoEvent(int i, int i2, String str) {
            this.mType = i;
            this.mIntParam = i2;
            this.mStringParam = str;
        }

        public String toString() {
            return "[ MediaInfoEvent: type=" + this.mType + ", intP=" + this.mIntParam + ", stringP=" + this.mStringParam + " ]";
        }

        public boolean isValidEvent() {
            return this.mType != 0;
        }

        public void setParams(int i, String str) {
            this.mIntParam = i;
            this.mStringParam = str;
        }
    }

    class MediaThresholdListener implements MmTelMediaRegistry.Listener {
        private MediaThresholdListener() {
        }

        @Override // com.android.imsstack.internal.imsservice.MmTelMediaRegistry.Listener
        public void onMediaThresholdChanged(int i, MediaThreshold mediaThreshold) {
            MtcMediaSession.this.notifyMediaThresholdChanged(i, mediaThreshold);
        }
    }

    public MtcMediaSession(IBaseContext iBaseContext, Call call) {
        this.mMediaSession = null;
        this.mIsVideoSessionOpened = false;
        this.mIsPendingSelectCamera = false;
        this.mIsAudioSessionOpened = false;
        this.mMediaThresholdListener = null;
        this.mSlotId = -1;
        this.mCall = call;
        this.mMediaSession = MediaFactory.createMediaSession(iBaseContext, this);
        this.mIsVideoSessionOpened = false;
        this.mIsPendingSelectCamera = false;
        this.mIsAudioSessionOpened = false;
        this.mMediaThresholdListener = new MediaThresholdListener();
        this.mSlotId = iBaseContext.getSlotId();
    }

    public void dispose() {
        if (isCallValid() && isMediaSessionValid()) {
            synchronized (this.mLock) {
                try {
                    this.mCall = null;
                    MediaSession mediaSession = this.mMediaSession;
                    if (mediaSession != null) {
                        mediaSession.dispose();
                    }
                    this.mMediaSession = null;
                    this.mAudioListener = null;
                    this.mVideoListener = null;
                    this.mTextListener = null;
                    this.mMediaListener = null;
                    this.mMediaInfoEvent = null;
                    MmTelMediaQualityReporter mmTelMediaQualityReporter = this.mMediaQualityReporter;
                    if (mmTelMediaQualityReporter != null && this.mIsAudioSessionOpened) {
                        mmTelMediaQualityReporter.getMediaRegistry().removeListener(this.mMediaThresholdListener);
                    }
                    this.mMediaQualityReporter = null;
                    this.mMediaThresholdListener = null;
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcMediaInterface
    public void setMediaListener(IMediaListener iMediaListener) {
        synchronized (this.mLock) {
            this.mMediaListener = iMediaListener;
        }
    }

    public void setAudioListener(AudioListener audioListener) {
        synchronized (this.mLock) {
            log("setAudioListener :: listener=" + audioListener);
            this.mAudioListener = audioListener;
        }
    }

    public void setVideoListener(VideoListener videoListener) {
        synchronized (this.mLock) {
            log("setVideoListener :: listener=" + videoListener);
            this.mVideoListener = videoListener;
        }
    }

    public void setTextListener(TextListener textListener) {
        synchronized (this.mLock) {
            log("setTextListener :: listener=" + textListener);
            this.mTextListener = textListener;
        }
    }

    public long getCallId() {
        if (isCallValid()) {
            return this.mCall.getNativeCallId();
        }
        return 0L;
    }

    public void sendDtmf(char c) {
        log("sendDtmf :: code=" + c);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1519);
        parcelObtain.writeByte((byte) c);
        sendRequest(parcelObtain);
    }

    public void setPreviewSurface(Surface surface) {
        log("setPreviewSurface :: surface=" + surface);
        Parcel parcelObtain = Parcel.obtain();
        synchronized (sSurfaceLock) {
            mPreviewSurface = surface;
        }
        parcelObtain.writeInt(1551);
        parcelObtain.writeInt(2);
        if (surface != null) {
            sendRequest(parcelObtain);
        }
    }

    public void setDisplaySurface(Surface surface) {
        log("setDisplaySurface :: surface=" + surface);
        Parcel parcelObtain = Parcel.obtain();
        synchronized (sSurfaceLock) {
            mDisplaySurface = surface;
        }
        parcelObtain.writeInt(1551);
        parcelObtain.writeInt(1);
        if (surface != null) {
            sendRequest(parcelObtain);
        }
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcMediaVideoCallProvider
    public Surface getPreviewSurface() {
        Surface surface;
        synchronized (sSurfaceLock) {
            surface = mPreviewSurface;
        }
        return surface;
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcMediaVideoCallProvider
    public Surface getDisplaySurface() {
        Surface surface;
        synchronized (sSurfaceLock) {
            surface = mDisplaySurface;
        }
        return surface;
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcMediaVideoCallProvider
    public void peerDimensionChanged(int i, int i2) {
        log("peerDimensionChanged width[" + i + "] height[" + i2 + "]");
        VideoListener videoListener = this.mVideoListener;
        if (videoListener != null) {
            videoListener.onMediaSessionPeerDimensionsChanged(this, i, i2);
        }
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcMediaVideoCallProvider
    public void onNotifyVideoDataUsage(long j) {
        log("onNotifyVideoDataUsage bytes=" + j);
        VideoListener videoListener = this.mVideoListener;
        if (videoListener != null) {
            videoListener.onMediaSessionDataUsageChanged(this, j);
        }
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcMediaInterface
    public void rttMessageReceived(String str) {
        log("rttMessageReceived");
        TextListener textListener = this.mTextListener;
        if (textListener != null) {
            textListener.onRttMessageReceived(this, str);
        }
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcMediaInterface
    public void audioSessionOpened() {
        log("audioSessionOpened");
        this.mIsAudioSessionOpened = true;
        MmTelMediaQualityReporter mmTelMediaQualityReporter = this.mMediaQualityReporter;
        if (mmTelMediaQualityReporter != null) {
            mmTelMediaQualityReporter.getMediaRegistry().addListener(this.mMediaThresholdListener);
        }
        AudioListener audioListener = this.mAudioListener;
        if (audioListener != null) {
            audioListener.onAudioSessionOpened();
        }
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcMediaInterface
    public void audioSessionClosed() {
        log("audioSessionClosed");
        this.mIsAudioSessionOpened = false;
        MmTelMediaQualityReporter mmTelMediaQualityReporter = this.mMediaQualityReporter;
        if (mmTelMediaQualityReporter != null) {
            mmTelMediaQualityReporter.getMediaRegistry().removeListener(this.mMediaThresholdListener);
        }
        AudioListener audioListener = this.mAudioListener;
        if (audioListener != null) {
            audioListener.onAudioSessionClosed();
        }
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcMediaInterface
    public void callQualityChanged(CallQuality callQuality) {
        AudioListener audioListener = this.mAudioListener;
        if (audioListener != null) {
            audioListener.onCallQualityChanged(callQuality);
        }
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcMediaInterface
    public void rtpHeaderExtensionsReceived(Set set) {
        log("rtpHeaderExtensionsReceived");
        AudioListener audioListener = this.mAudioListener;
        if (audioListener != null) {
            audioListener.onRtpHeaderExtensionsReceived(set);
        }
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcMediaInterface
    public void onNotifyIncomingDtmfReceived(int i, int i2) {
        log("onNotifyIncomingDtmfReceived");
        AudioListener audioListener = this.mAudioListener;
        if (audioListener != null) {
            audioListener.onNotifyIncomingDtmfReceived(i);
        }
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcMediaInterface
    public void videoSessionOpened() {
        log("videoSessionOpened");
        this.mIsVideoSessionOpened = true;
        if (this.mIsPendingSelectCamera) {
            Parcel parcelObtain = Parcel.obtain();
            parcelObtain.writeInt(1552);
            parcelObtain.writeInt(this.mCamera);
            sendRequest(parcelObtain);
            this.mIsPendingSelectCamera = false;
        }
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcMediaInterface
    public void onNotifyRtpReceptionStats(int i, RtpReceptionStats rtpReceptionStats) {
        log("onNotifyRtpReceptionStats, type=" + i + ", stats=" + rtpReceptionStats);
        MediaSession mediaSession = this.mMediaSession;
        if (mediaSession != null) {
            mediaSession.notifyRtpReceptionStats(i, rtpReceptionStats);
        }
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcMediaInterface
    public MediaThreshold getMediaThreshold(int i) {
        MmTelMediaQualityReporter mmTelMediaQualityReporter = this.mMediaQualityReporter;
        if (mmTelMediaQualityReporter != null) {
            return mmTelMediaQualityReporter.getMediaRegistry().getMediaThreshold(convertToQualityStatusType(i));
        }
        return null;
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcMediaInterface
    public void mediaQualityStatusChanged(int i, int i2, MediaQualityStatus mediaQualityStatus) {
        if (mediaQualityStatus == null || this.mMediaQualityReporter == null) {
            log("mediaQualityStatusChanged: skipped notification due to null status or reporter");
            return;
        }
        log("mediaQualityStatusChanged: " + mediaQualityStatus.toString());
        this.mMediaQualityReporter.notifyMediaQualityStatusChanged(convertToQualityStatusType(i), convertToTransportType(i2), mediaQualityStatus.getRtpPacketLossRate(), mediaQualityStatus.getRtpJitterMillis(), (long) mediaQualityStatus.getRtpInactivityTimeMillis());
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcMediaInterface
    public void triggerAnbrQuery(int i, int i2, int i3) {
        log("triggerAnbrQuery");
        AudioListener audioListener = this.mAudioListener;
        if (audioListener != null) {
            audioListener.onTriggerAnbrQueryReceived(i, i2, i3);
        }
    }

    public void selectCamera(int i) {
        log("selectCamera :: camera=" + i);
        if (!this.mIsVideoSessionOpened) {
            this.mCamera = i;
            this.mIsPendingSelectCamera = true;
        } else {
            Parcel parcelObtain = Parcel.obtain();
            parcelObtain.writeInt(1552);
            parcelObtain.writeInt(i);
            sendRequest(parcelObtain);
        }
    }

    public void setCameraZoom(int i) {
        log("setCameraZoom :: zoom=" + i);
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1553);
        parcelObtain.writeInt(i);
        sendRequest(parcelObtain);
    }

    public void setDeviceOrientation(int i) {
        log("setDeviceOrientation :: orientation=" + i);
        this.mPrevOrientation = i;
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1555);
        parcelObtain.writeInt(i);
        sendRequest(parcelObtain);
    }

    public void requestCallDataUsage() {
        log("requestCallDataUsage");
        MediaSession mediaSession = this.mMediaSession;
        if (mediaSession != null) {
            mediaSession.requestCallDataUsage();
        }
    }

    public void notifyMediaInfoChanged(int i, int i2, String str) {
        VideoListener videoListener;
        synchronized (this.mLock) {
            videoListener = this.mVideoListener;
        }
        if (videoListener != null) {
            videoListener.onMediaSessionMediaInfoChanged(this, i, i2, str);
        }
        synchronized (this.mLock) {
            try {
                Call call = this.mCall;
                if (call != null && call.isConference() && i == 112) {
                    MediaInfoEvent mediaInfoEvent = this.mMediaInfoEvent;
                    if (mediaInfoEvent == null) {
                        log("CVO-Cap :: cache media-info event");
                        this.mMediaInfoEvent = new MediaInfoEvent(i, i2, str);
                    } else if (mediaInfoEvent.isValidEvent()) {
                        log("CVO-Cap :: cache media-info event parameters");
                        this.mMediaInfoEvent.setParams(i2, str);
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public void onMessage(Parcel parcel) {
        IMediaListener iMediaListener;
        synchronized (this.mLock) {
            iMediaListener = this.mMediaListener;
        }
        if (iMediaListener == null) {
            log("No listener: " + this);
            return;
        }
        iMediaListener.onMediaMessage(parcel);
    }

    private boolean isCallValid() {
        boolean z;
        synchronized (this.mLock) {
            z = this.mCall != null;
        }
        return z;
    }

    private boolean isMediaSessionValid() {
        boolean z;
        synchronized (this.mLock) {
            z = this.mMediaSession != null;
        }
        return z;
    }

    public void sendRttMessage(String str) {
        log("sendRttMessage");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1481);
        parcelObtain.writeInt(2);
        parcelObtain.writeString(str);
        parcelObtain.setDataPosition(0);
        onMessage(parcelObtain);
    }

    public void sendRtpHeaderExtensions(Set set) {
        log("sendRtpHeaderExtensions");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1409);
        parcelObtain.writeInt(0);
        parcelObtain.writeInt(set.size());
        Iterator it = set.iterator();
        while (it.hasNext()) {
            ((RtpHeaderExtension) it.next()).writeToParcel(parcelObtain, 1);
        }
        parcelObtain.setDataPosition(0);
        onMessage(parcelObtain);
    }

    public void notifyAnbr(int i, int i2, int i3) {
        log("notifyAnbr");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1521);
        parcelObtain.writeInt(0);
        parcelObtain.writeInt(i);
        parcelObtain.writeInt(i2);
        parcelObtain.writeInt(i3);
        parcelObtain.setDataPosition(0);
        onMessage(parcelObtain);
    }

    @Override // com.android.imsstack.enabler.mtc.IMtcMediaInterface
    public void sendRequest(Parcel parcel) {
        long callId;
        synchronized (this.mLock) {
            callId = getCallId();
        }
        if (callId == 0) {
            parcel.recycle();
            ImsLog.e("[ISIL] Media session is already closed");
        } else {
            MtcJniProxy.getInstance().sendDataToNative(callId, parcel);
        }
    }

    public void setMediaQualityReporter(MmTelMediaQualityReporter mmTelMediaQualityReporter) {
        synchronized (this.mLock) {
            log("setMediaQualityReporter");
            this.mMediaQualityReporter = mmTelMediaQualityReporter;
        }
    }

    void notifyMediaThresholdChanged(int i, MediaThreshold mediaThreshold) {
        log("notifyMediaThresholdChanged");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1411);
        parcelObtain.writeInt(convertToMediaSessionType(i));
        if (mediaThreshold != null) {
            mediaThreshold.writeToParcel(parcelObtain, 0);
        }
        parcelObtain.setDataPosition(0);
        onMessage(parcelObtain);
    }

    private static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    void setMediaSession(MediaSession mediaSession) {
        this.mMediaSession = mediaSession;
    }
}
