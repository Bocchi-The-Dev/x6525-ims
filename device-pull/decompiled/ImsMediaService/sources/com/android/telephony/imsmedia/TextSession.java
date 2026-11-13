package com.android.telephony.imsmedia;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.telephony.imsmedia.IImsTextSession;
import android.telephony.imsmedia.IImsTextSessionCallback;
import android.telephony.imsmedia.MediaQualityThreshold;
import android.telephony.imsmedia.RtpConfig;
import android.telephony.imsmedia.TextConfig;
import com.android.telephony.imsmedia.util.Log;

/* JADX INFO: loaded from: classes.dex */
public final class TextSession extends IImsTextSession.Stub implements IMediaSession {
    private IImsTextSessionCallback mCallback;
    private TextSessionHandler mHandler;
    private TextLocalSession mLocalSession;
    private int mSessionId;
    private TextListener mTextListener;
    private TextService mTextService;

    TextSession(int i, IImsTextSessionCallback iImsTextSessionCallback) {
        this.mSessionId = i;
        this.mCallback = iImsTextSessionCallback;
        this.mHandler = new TextSessionHandler(Looper.getMainLooper());
        Log.d("TextSession", "Initialize local text service");
        this.mTextService = new TextService();
        TextListener textListener = new TextListener(this.mHandler);
        this.mTextListener = textListener;
        this.mTextService.setListener(textListener);
        this.mTextListener.setNativeObject(this.mTextService.getNativeObject());
    }

    TextSession(int i, IImsTextSessionCallback iImsTextSessionCallback, TextService textService, TextLocalSession textLocalSession, Looper looper) {
        this.mSessionId = i;
        this.mCallback = iImsTextSessionCallback;
        TextSessionHandler textSessionHandler = new TextSessionHandler(looper);
        this.mHandler = textSessionHandler;
        this.mTextService = textService;
        this.mLocalSession = textLocalSession;
        this.mTextListener = new TextListener(textSessionHandler);
    }

    TextSessionHandler getTextSessionHandler() {
        return this.mHandler;
    }

    TextListener getTextListener() {
        return this.mTextListener;
    }

    @Override // com.android.telephony.imsmedia.IMediaSession
    public void openSession(Utils.OpenSessionParams openSessionParams) {
        Utils.sendMessage(this.mHandler, 101, openSessionParams);
        RtpConfig rtpConfig = openSessionParams.getRtpConfig();
        if (rtpConfig != null) {
            WakeLockManager.getInstance().manageWakeLockOnMediaDirectionUpdate(this.mSessionId, rtpConfig.getMediaDirection());
        }
    }

    public void closeSession() {
        Utils.sendMessage(this.mHandler, 102);
        WakeLockManager.getInstance().manageWakeLockOnMediaDirectionUpdate(this.mSessionId, 0);
    }

    @Override // android.telephony.imsmedia.IImsTextSession
    public int getSessionId() {
        return this.mSessionId;
    }

    @Override // android.telephony.imsmedia.IImsTextSession
    public void modifySession(TextConfig textConfig) {
        Log.d("TextSession", "modifySession: " + Log.hidePii(String.valueOf(textConfig)));
        Utils.sendMessage(this.mHandler, 103, textConfig);
        WakeLockManager.getInstance().manageWakeLockOnMediaDirectionUpdate(this.mSessionId, textConfig.getMediaDirection());
    }

    @Override // android.telephony.imsmedia.IImsTextSession
    public void setMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold) {
        Log.d("TextSession", "setMediaQualityThreshold: " + Log.hidePii(String.valueOf(mediaQualityThreshold)));
        Utils.sendMessage(this.mHandler, 104, mediaQualityThreshold);
    }

    @Override // android.telephony.imsmedia.IImsTextSession
    public void sendRtt(String str) {
        Log.dc("TextSession", "sendRtt: ");
        Utils.sendMessage(this.mHandler, 105, str);
    }

    @Override // com.android.telephony.imsmedia.IMediaSession
    public void onOpenSessionSuccess(Object obj) {
        Utils.sendMessage(this.mHandler, 201, obj);
    }

    @Override // com.android.telephony.imsmedia.IMediaSession
    public void onOpenSessionFailure(int i) {
        Utils.sendMessage(this.mHandler, 202, Integer.valueOf(i));
    }

    @Override // com.android.telephony.imsmedia.IMediaSession
    public void onSessionClosed() {
        Utils.sendMessage(this.mHandler, 206);
    }

    class TextSessionHandler extends Handler {
        TextSessionHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            Log.dc("TextSession", "handleMessage() -" + this + ", " + message.what);
            int i = message.what;
            switch (i) {
                case 101:
                    TextSession.this.handleOpenSession((Utils.OpenSessionParams) message.obj);
                    break;
                case 102:
                    TextSession.this.handleCloseSession();
                    break;
                case 103:
                    TextSession.this.handleModifySession((TextConfig) message.obj);
                    break;
                case 104:
                    TextSession.this.handleSetMediaQualityThreshold((MediaQualityThreshold) message.obj);
                    break;
                case 105:
                    TextSession.this.handleSendRtt((String) message.obj);
                    break;
                default:
                    switch (i) {
                        case 201:
                            TextSession.this.handleOpenSuccess(message.obj);
                            break;
                        case 202:
                            TextSession.this.handleOpenFailure(((Integer) message.obj).intValue());
                            break;
                        case 203:
                            TextSession.this.handleModifySessionResponse((TextConfig) message.obj, message.arg1);
                            break;
                        case 204:
                            TextSession.this.handleNotifyMediaInactivityInd(message.arg1);
                            break;
                        case 205:
                            TextSession.this.handleRttReceived((String) message.obj);
                            break;
                        case 206:
                            TextSession.this.handleSessionClosed();
                            break;
                    }
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleOpenSession(Utils.OpenSessionParams openSessionParams) {
        this.mTextListener.setMediaCallback(openSessionParams.getCallback());
        Log.d("TextSession", "handleOpenSession");
        int iOpenSession = this.mTextService.openSession(this.mSessionId, openSessionParams);
        if (iOpenSession != 0) {
            handleOpenFailure(iOpenSession);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleCloseSession() {
        this.mTextService.closeSession(this.mSessionId);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleModifySession(TextConfig textConfig) {
        this.mLocalSession.modifySession(textConfig);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSetMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold) {
        this.mLocalSession.setMediaQualityThreshold(mediaQualityThreshold);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSendRtt(String str) {
        this.mLocalSession.sendRtt(str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleOpenSuccess(Object obj) {
        this.mLocalSession = (TextLocalSession) obj;
        try {
            this.mCallback.onOpenSessionSuccess(this);
        } catch (RemoteException e) {
            Log.e("TextSession", "Failed to notify openSuccess: ", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r3v3, types: [int] */
    public void handleOpenFailure(int i) {
        try {
            try {
                this.mCallback.onOpenSessionFailure(i);
            } catch (RemoteException e) {
                Log.e("TextSession", "Failed to notify openFailure: ", e);
            }
        } finally {
            WakeLockManager.getInstance().manageWakeLockOnMediaDirectionUpdate(this.mSessionId, 0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSessionClosed() {
        try {
            this.mCallback.onSessionClosed();
        } catch (RemoteException e) {
            Log.e("TextSession", "Failed to notify SessionClosed: ", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleModifySessionResponse(TextConfig textConfig, int i) {
        if (i != 0) {
            try {
                Log.e("TextSession", "modifySession failed with error: " + i);
            } catch (RemoteException e) {
                Log.e("TextSession", "Failed to notify modifySessionResponse: ", e);
                return;
            }
        }
        this.mCallback.onModifySessionResponse(textConfig, i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNotifyMediaInactivityInd(int i) {
        try {
            this.mCallback.notifyMediaInactivity(i);
        } catch (RemoteException e) {
            Log.e("TextSession", "Failed to notify media timeout: ", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRttReceived(String str) {
        try {
            Log.dc("TextSession", "handleRttReceived: ");
            this.mCallback.onRttReceived(str);
        } catch (RemoteException e) {
            Log.e("TextSession", "Failed to notify rtt received: ", e);
        }
    }
}
