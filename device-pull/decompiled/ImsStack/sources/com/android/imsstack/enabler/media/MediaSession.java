package com.android.imsstack.enabler.media;

import android.os.Parcel;
import android.telephony.imsmedia.ImsMediaManager;
import android.telephony.imsmedia.RtpReceptionStats;
import com.android.imsstack.enabler.IBaseContext;
import com.android.imsstack.enabler.mtc.IMtcMediaInterface;
import com.android.imsstack.enabler.mtc.MtcMediaSession;
import com.android.imsstack.util.ImsLog;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class MediaSession implements IMediaConnectionObserver {
    private AudioSessionHandler mAudioSessionHandler;
    private AudioVideoSync mAvSync;
    private final IBaseContext mContext;
    private final MediaListener mMediaListener;
    private final MediaManagerHelper mMediaManager;
    private MtcMediaSession mMtcMediaSession;
    private TextSessionHandler mTextSessionHandler;
    private VideoSessionHandler mVideoSessionHandler;

    @Override // com.android.imsstack.enabler.media.IMediaConnectionObserver
    public void onMediaConnected() {
        ImsLog.d("handle ImsMedia Connected");
    }

    @Override // com.android.imsstack.enabler.media.IMediaConnectionObserver
    public void onMediaDisconnected() {
        ImsLog.d("Handle ImsMedia disconnection");
        AudioSessionHandler audioSessionHandler = this.mAudioSessionHandler;
        if (audioSessionHandler != null) {
            audioSessionHandler.onImsMediaAudioMessage(1517, null);
        }
        VideoSessionHandler videoSessionHandler = this.mVideoSessionHandler;
        if (videoSessionHandler != null) {
            videoSessionHandler.onImsMediaVideoMessage(1517, null);
        }
        TextSessionHandler textSessionHandler = this.mTextSessionHandler;
        if (textSessionHandler != null) {
            textSessionHandler.onImsMediaTextMessage(1517, null);
        }
    }

    public void dispose() {
        ImsLog.d("MediaSession dispose");
        this.mMediaManager.removeObserver(this);
    }

    public MediaSession(IBaseContext iBaseContext, MtcMediaSession mtcMediaSession) {
        ImsLog.d("MediaSession created");
        this.mContext = iBaseContext;
        this.mMtcMediaSession = mtcMediaSession;
        this.mMediaManager = new MediaManagerHelper(this);
        createAudioSession();
        this.mMediaListener = new MediaListener();
        setMtcMediaListener(mtcMediaSession);
        this.mAvSync = null;
    }

    public void notifyRtpReceptionStats(int i, RtpReceptionStats rtpReceptionStats) {
        AudioVideoSync audioVideoSync = this.mAvSync;
        if (audioVideoSync != null) {
            if (i == 0) {
                audioVideoSync.setAudioClockRate(this.mAudioSessionHandler.getSamplingRateKHz());
                this.mAvSync.setAudioStats(rtpReceptionStats);
            } else {
                if (i != 1) {
                    return;
                }
                audioVideoSync.setVideoClockRate(this.mVideoSessionHandler.getSamplingRateKHz());
                this.mAvSync.setVideoStats(rtpReceptionStats);
                adjustDelay(1, this.mAvSync.getVideoDelay());
            }
        }
    }

    public void requestCallDataUsage() {
        ImsLog.v("requestCallDataUsage");
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1453);
        parcelObtain.writeInt(1);
        parcelObtain.setDataPosition(0);
        this.mMediaListener.onMediaMessage(parcelObtain);
    }

    public MediaSession(IBaseContext iBaseContext, MtcMediaSession mtcMediaSession, ImsMediaManager imsMediaManager, Executor executor) {
        this.mContext = iBaseContext;
        this.mMtcMediaSession = mtcMediaSession;
        this.mMediaManager = new MediaManagerHelper(iBaseContext.getContext(), this, imsMediaManager, executor);
        this.mMediaListener = new MediaListener();
        setMtcMediaListener(mtcMediaSession);
        ImsLog.d("MediaSession created");
    }

    MediaManagerHelper getMediaManager() {
        return this.mMediaManager;
    }

    IMediaListener getMediaListenerProxy() {
        return this.mMediaListener;
    }

    void setAudioSessionHandler(AudioSessionHandler audioSessionHandler) {
        this.mAudioSessionHandler = audioSessionHandler;
    }

    AudioSessionHandler getAudioSessionHandler() {
        return this.mAudioSessionHandler;
    }

    void setVideoSessionHandler(VideoSessionHandler videoSessionHandler) {
        this.mVideoSessionHandler = videoSessionHandler;
    }

    VideoSessionHandler getVideoSessionHandler() {
        return this.mVideoSessionHandler;
    }

    void setTextSessionHandler(TextSessionHandler textSessionHandler) {
        this.mTextSessionHandler = textSessionHandler;
    }

    TextSessionHandler getTextSessionHandler() {
        return this.mTextSessionHandler;
    }

    void setAvSync(AudioVideoSync audioVideoSync) {
        this.mAvSync = audioVideoSync;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void createAudioSession() {
        if (this.mAudioSessionHandler == null) {
            this.mAudioSessionHandler = new AudioSessionHandler(this.mContext, this.mMediaManager, this.mMtcMediaSession);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void createVideoSession() {
        if (this.mVideoSessionHandler == null) {
            IBaseContext iBaseContext = this.mContext;
            MediaManagerHelper mediaManagerHelper = this.mMediaManager;
            MtcMediaSession mtcMediaSession = this.mMtcMediaSession;
            this.mVideoSessionHandler = new VideoSessionHandler(iBaseContext, mediaManagerHelper, mtcMediaSession, mtcMediaSession);
        }
        if (this.mAvSync == null) {
            this.mAvSync = new AudioVideoSync();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void createTextSession() {
        if (this.mTextSessionHandler == null) {
            this.mTextSessionHandler = new TextSessionHandler(this.mContext, this.mMediaManager, this.mMtcMediaSession);
        }
    }

    private void setMtcMediaListener(IMtcMediaInterface iMtcMediaInterface) {
        if (iMtcMediaInterface != null) {
            iMtcMediaInterface.setMediaListener(this.mMediaListener);
        }
    }

    private void adjustDelay(int i, int i2) {
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(1454);
        parcelObtain.writeInt(i);
        parcelObtain.writeInt(i2);
        parcelObtain.setDataPosition(0);
        this.mMediaListener.onMediaMessage(parcelObtain);
    }

    class MediaListener implements IMediaListener {
        private MediaListener() {
        }

        @Override // com.android.imsstack.enabler.media.IMediaListener
        public void onMediaMessage(Parcel parcel) {
            int i = parcel.readInt();
            int i2 = parcel.readInt();
            ImsLog.d("requestType=" + i + ", sessionType=" + i2);
            if (i2 == 0) {
                MediaSession.this.createAudioSession();
                if (MediaSession.this.mAudioSessionHandler == null || !MediaSession.this.mAudioSessionHandler.isValidRequest(i)) {
                    return;
                }
                MediaSession.this.mAudioSessionHandler.onImsMediaAudioMessage(i, parcel);
                return;
            }
            if (i2 == 1) {
                if (i == 1401) {
                    MediaSession.this.createVideoSession();
                }
                if (MediaSession.this.mVideoSessionHandler == null || !MediaSession.this.mVideoSessionHandler.isValidRequest(i)) {
                    return;
                }
                MediaSession.this.mVideoSessionHandler.onImsMediaVideoMessage(i, parcel);
                return;
            }
            if (i2 == 2) {
                if (i == 1401) {
                    MediaSession.this.createTextSession();
                }
                if (MediaSession.this.mTextSessionHandler == null || !MediaSession.this.mTextSessionHandler.isValidRequest(i)) {
                    return;
                }
                MediaSession.this.mTextSessionHandler.onImsMediaTextMessage(i, parcel);
                return;
            }
            parcel.recycle();
            ImsLog.e("Invalid SessionType");
        }
    }
}
