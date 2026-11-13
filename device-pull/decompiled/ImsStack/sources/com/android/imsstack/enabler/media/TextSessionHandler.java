package com.android.imsstack.enabler.media;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Parcel;
import android.telephony.imsmedia.ImsMediaSession;
import android.telephony.imsmedia.ImsTextSession;
import android.telephony.imsmedia.MediaQualityThreshold;
import android.telephony.imsmedia.TextConfig;
import android.telephony.imsmedia.TextSessionCallback;
import android.util.Pair;
import com.android.imsstack.core.agents.QosAgent;
import com.android.imsstack.enabler.IBaseContext;
import com.android.imsstack.enabler.mtc.IMtcMediaInterface;
import com.android.imsstack.util.ImsLog;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;

/* JADX INFO: loaded from: classes.dex */
public class TextSessionHandler extends MediaState {
    private final IBaseContext mContext;
    private final Object mLock;
    private final MediaManagerHelper mMediaManager;
    private Pair mRtpSocket;
    private TextImsQosCallback mTextImsQosCallback;
    private final TextMessageHandler mTextMessageHandler;
    private QosAgent mTextQosAgent;
    private ImsTextSession mTextSession;
    private final TextSessionCallbackProxy mTextSessionCallback;
    private final TextSessionCallbackHandler mTextSessionCallbackHandler;
    private int mTextSessionId;

    public TextSessionHandler(IBaseContext iBaseContext, MediaManagerHelper mediaManagerHelper, IMtcMediaInterface iMtcMediaInterface) {
        super(2);
        this.mLock = new Object();
        this.mContext = iBaseContext;
        this.mMediaManager = mediaManagerHelper;
        this.mTextSessionCallbackHandler = new TextSessionCallbackHandler(iMtcMediaInterface);
        this.mTextSessionCallback = new TextSessionCallbackProxy();
        this.mTextMessageHandler = new TextMessageHandler(mediaManagerHelper.getMediaLooper());
        createQosAgent(iBaseContext.getSlotId());
        ImsLog.d("TextSessionHandler created");
    }

    public TextSessionHandler(IBaseContext iBaseContext, MediaManagerHelper mediaManagerHelper, TextSessionCallbackHandler textSessionCallbackHandler, ImsTextSession imsTextSession, Looper looper) {
        super(2);
        this.mLock = new Object();
        this.mContext = iBaseContext;
        this.mMediaManager = mediaManagerHelper;
        this.mTextSessionCallbackHandler = textSessionCallbackHandler;
        this.mTextSession = imsTextSession;
        this.mTextSessionCallback = new TextSessionCallbackProxy();
        this.mTextMessageHandler = new TextMessageHandler(looper);
        ImsLog.d("TextSessionHandler created");
    }

    void setTextSession(ImsTextSession imsTextSession) {
        this.mTextSession = imsTextSession;
    }

    void setTextQosAgent(QosAgent qosAgent) {
        this.mTextQosAgent = qosAgent;
    }

    void setRtpSocket(Pair pair) {
        this.mRtpSocket = pair;
    }

    TextSessionCallback getTextSessionCallback() {
        return this.mTextSessionCallback;
    }

    int getTextSessionId() {
        return this.mTextSessionId;
    }

    TextMessageHandler getTextMessageHandler() {
        return this.mTextMessageHandler;
    }

    class TextMessageHandler extends Handler {
        TextMessageHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            ImsLog.d("messageType = " + message.what);
            if (TextSessionHandler.this.isClosed() && MediaSessionUtils.isDiscardRequired(message.what)) {
                ImsLog.w("Session=" + TextSessionHandler.this.getTextSessionId() + " is closing, discard request: " + message.what);
                return;
            }
            try {
                synchronized (TextSessionHandler.this.mLock) {
                    try {
                        if (TextSessionHandler.this.mTextSession == null && MediaSessionUtils.isWaitRequired(message.what)) {
                            ImsLog.d(Thread.currentThread().getName() + " is waiting for Text openSession response");
                            TextSessionHandler.this.mLock.wait(2500L);
                            if (TextSessionHandler.this.mTextSession == null) {
                                ImsLog.e("Text openSession response timeout");
                                TextSessionHandler.this.handleOpenSessionResponse(null, 2);
                                return;
                            } else {
                                ImsLog.d(Thread.currentThread().getName() + " received Text openSession response");
                            }
                        }
                        int i = message.what;
                        if (i == 1408) {
                            TextSessionHandler.this.handleTextSetMediaQualityThreshold((MediaQualityThreshold) message.obj);
                            return;
                        }
                        if (i == 1410) {
                            TextSessionHandler.this.handleTextQos((String) message.obj, message.arg1);
                            return;
                        }
                        if (i == 1481) {
                            TextSessionHandler.this.handleSendRtt((String) message.obj);
                            return;
                        }
                        if (i == 1513) {
                            TextSessionHandler.this.handleMediaInactivityNotification(message.arg1);
                            return;
                        }
                        if (i == 1517) {
                            TextSessionHandler.this.handleTextSessionClosed();
                            return;
                        }
                        if (i == 1581) {
                            TextSessionHandler.this.handleRttReceived((String) message.obj);
                            return;
                        }
                        if (i == 1501) {
                            TextSessionHandler.this.handleOpenSessionResponse((ImsMediaSession) message.obj, message.arg1);
                            return;
                        }
                        if (i == 1502) {
                            TextSessionHandler.this.handleModifySessionResponse((TextConfig) message.obj, message.arg1);
                            return;
                        }
                        if (i == 1505) {
                            TextSessionHandler.this.mTextMessageHandler.removeMessages(1506);
                            TextSessionHandler.this.handleTextSessionClosed();
                            return;
                        }
                        if (i != 1506) {
                            switch (i) {
                                case 1401:
                                    TextSessionHandler.this.handleTextOpenSession((String) message.obj, message.arg1);
                                    return;
                                case 1402:
                                    TextSessionHandler.this.handleTextCloseSession();
                                    return;
                                case 1403:
                                    TextSessionHandler.this.handleTextModifySession((TextConfig) message.obj);
                                    return;
                                default:
                                    ImsLog.e("Invalid RequestType");
                                    return;
                            }
                        }
                        ImsLog.e("onSessionClosed is not received within 2500ms for SessionId[" + TextSessionHandler.this.getTextSessionId() + "]. Forcing cleanup.");
                        TextSessionHandler.this.handleTextSessionClosed();
                    } catch (Throwable th) {
                        throw th;
                    }
                }
            } catch (InterruptedException e) {
                ImsLog.e("unexpectedly interrupted while waiting" + e.getMessage());
            }
        }
    }

    class TextSessionCallbackProxy extends TextSessionCallback {
        private TextSessionCallbackProxy() {
        }

        @Override // android.telephony.imsmedia.ImsMediaManager.SessionCallback
        public void onOpenSessionSuccess(ImsMediaSession imsMediaSession) {
            synchronized (TextSessionHandler.this.mLock) {
                TextSessionHandler.this.mTextSession = (ImsTextSession) imsMediaSession;
                TextSessionHandler.this.mLock.notifyAll();
            }
            Message.obtain(TextSessionHandler.this.mTextMessageHandler, 1501, 0, -1, imsMediaSession).sendToTarget();
        }

        @Override // android.telephony.imsmedia.ImsMediaManager.SessionCallback
        public void onOpenSessionFailure(int i) {
            ImsLog.d("error=" + i);
            synchronized (TextSessionHandler.this.mLock) {
                TextSessionHandler.this.mLock.notifyAll();
            }
            Message.obtain(TextSessionHandler.this.mTextMessageHandler, 1501, i, -1, null).sendToTarget();
        }

        @Override // android.telephony.imsmedia.ImsMediaManager.SessionCallback
        public void onSessionClosed() {
            ImsLog.d("onSessionClosed for SessionId[" + TextSessionHandler.this.getTextSessionId() + "]");
            Message.obtain(TextSessionHandler.this.mTextMessageHandler, 1505).sendToTarget();
        }

        @Override // android.telephony.imsmedia.TextSessionCallback
        public void onModifySessionResponse(TextConfig textConfig, int i) {
            ImsLog.d("result=" + i);
            Message.obtain(TextSessionHandler.this.mTextMessageHandler, 1502, i, -1, textConfig).sendToTarget();
        }

        @Override // android.telephony.imsmedia.TextSessionCallback
        public void onRttReceived(String str) {
            ImsLog.d("onRttReceived for SessionId[" + TextSessionHandler.this.getTextSessionId() + "]");
            Message.obtain(TextSessionHandler.this.mTextMessageHandler, 1581, str).sendToTarget();
        }

        @Override // android.telephony.imsmedia.TextSessionCallback
        public void notifyMediaInactivity(int i) {
            ImsLog.d("packetType=" + i);
            Message.obtain(TextSessionHandler.this.mTextMessageHandler, 1513, i, -1).sendToTarget();
        }
    }

    class TextImsQosCallback implements QosAgent.ImsQosCallback {
        private TextImsQosCallback() {
        }

        @Override // com.android.imsstack.core.agents.QosAgent.ImsQosCallback
        public void onNotifyQosConnectionAvailable(InetSocketAddress inetSocketAddress) {
            ImsLog.i("ImsQosCallback - connected");
            if (TextSessionHandler.this.mTextSessionCallbackHandler != null) {
                TextSessionHandler.this.mTextSessionCallbackHandler.onNotifyQosInfo(inetSocketAddress.getAddress().getHostAddress(), inetSocketAddress.getPort(), true);
            }
        }

        @Override // com.android.imsstack.core.agents.QosAgent.ImsQosCallback
        public void onNotifyQosConnectionLost(InetSocketAddress inetSocketAddress) {
            ImsLog.i("ImsQosCallback - disconnected");
            if (TextSessionHandler.this.mTextSessionCallbackHandler != null) {
                TextSessionHandler.this.mTextSessionCallbackHandler.onNotifyQosInfo(inetSocketAddress.getAddress().getHostAddress(), inetSocketAddress.getPort(), false);
            }
        }
    }

    public void onImsMediaTextMessage(int i, Parcel parcel) {
        ImsLog.d("requestType= " + i);
        if (i == 1408) {
            MediaQualityThreshold mediaQualityThreshold = (MediaQualityThreshold) MediaQualityThreshold.CREATOR.createFromParcel(parcel);
            ImsLog.d("onTextSetMediaQualityThreshold: " + mediaQualityThreshold.toString());
            Message.obtain(this.mTextMessageHandler, i, mediaQualityThreshold).sendToTarget();
            return;
        }
        if (i == 1410) {
            String string = parcel.readString();
            int i2 = parcel.readInt();
            ImsLog.d("remoteIpAddress= " + string + " remotePortNumber= " + i2);
            Message.obtain(this.mTextMessageHandler, i, i2, -1, string).sendToTarget();
            return;
        }
        if (i != 1481) {
            if (i != 1517) {
                switch (i) {
                    case 1401:
                        setMediaState(1);
                        String string2 = parcel.readString();
                        int i3 = parcel.readInt();
                        ImsLog.d("localIpAddress= " + string2 + " localPortNumber= " + i3);
                        Message.obtain(this.mTextMessageHandler, i, i3, -1, string2).sendToTarget();
                        break;
                    case 1402:
                        break;
                    case 1403:
                        Message.obtain(this.mTextMessageHandler, i, (TextConfig) TextConfig.CREATOR.createFromParcel(parcel)).sendToTarget();
                        break;
                    default:
                        parcel.recycle();
                        ImsLog.e("Invalid RequestType");
                        break;
                }
                return;
            }
            Message.obtain(this.mTextMessageHandler, i).sendToTarget();
            return;
        }
        String string3 = parcel.readString();
        ImsLog.d("rtt message");
        Message.obtain(this.mTextMessageHandler, i, string3).sendToTarget();
    }

    public boolean isValidRequest(int i) {
        if (isIdle() && i == 1401) {
            return true;
        }
        return (isIdle() || i == 1401 || isClosed()) ? false : true;
    }

    private void createQosAgent(int i) {
        if (this.mTextQosAgent == null) {
            this.mTextQosAgent = new QosAgent(i);
        }
        if (this.mTextImsQosCallback == null) {
            this.mTextImsQosCallback = new TextImsQosCallback();
        }
        this.mTextQosAgent.setCallback(this.mTextImsQosCallback);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTextOpenSession(String str, int i) {
        Object obj;
        if (this.mTextSession == null) {
            if (!MediaManagerHelper.isImsMediaConnected()) {
                ImsLog.d("ImsMediaManager is not ready, waiting...");
                this.mMediaManager.waitForConnection(1000L);
            }
            if (MediaManagerHelper.isImsMediaConnected()) {
                Pair pairCreateQosConnection = this.mTextQosAgent.createQosConnection(str, i);
                this.mRtpSocket = pairCreateQosConnection;
                if (pairCreateQosConnection == null) {
                    ImsLog.e("rtp socket creation failed");
                    TextSessionCallbackHandler textSessionCallbackHandler = this.mTextSessionCallbackHandler;
                    if (textSessionCallbackHandler != null) {
                        textSessionCallbackHandler.openSessionResponse(5);
                    }
                    setMediaState(0);
                    return;
                }
                Object obj2 = pairCreateQosConnection.first;
                if (obj2 == null || (obj = pairCreateQosConnection.second) == null) {
                    ImsLog.e("rtp socket creation failed");
                    closeSockets();
                    TextSessionCallbackHandler textSessionCallbackHandler2 = this.mTextSessionCallbackHandler;
                    if (textSessionCallbackHandler2 != null) {
                        textSessionCallbackHandler2.openSessionResponse(5);
                    }
                    setMediaState(0);
                    return;
                }
                this.mMediaManager.openSession((DatagramSocket) obj2, (DatagramSocket) obj, 2, null, this.mTextSessionCallback);
                setMediaState(1);
                return;
            }
            ImsLog.d("ImsMediaManager is not ready");
            TextSessionCallbackHandler textSessionCallbackHandler3 = this.mTextSessionCallbackHandler;
            if (textSessionCallbackHandler3 != null) {
                textSessionCallbackHandler3.openSessionResponse(2);
            }
            setMediaState(0);
            return;
        }
        ImsLog.w("Text Session is already created: SessionId=" + this.mTextSession.getSessionId());
        TextSessionCallbackHandler textSessionCallbackHandler4 = this.mTextSessionCallbackHandler;
        if (textSessionCallbackHandler4 != null) {
            textSessionCallbackHandler4.openSessionResponse(6);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTextCloseSession() {
        ImsTextSession imsTextSession = this.mTextSession;
        if (imsTextSession != null) {
            this.mMediaManager.closeSession(imsTextSession);
            setMediaState(3);
            this.mTextMessageHandler.sendEmptyMessageDelayed(1506, 2500L);
        }
    }

    private void closeSockets() {
        Pair pair = this.mRtpSocket;
        if (pair != null) {
            this.mTextQosAgent.destroyQosConnection((DatagramSocket) pair.first, (DatagramSocket) pair.second);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTextModifySession(TextConfig textConfig) {
        ImsTextSession imsTextSession = this.mTextSession;
        if (imsTextSession != null) {
            imsTextSession.modifySession(textConfig);
        } else {
            handleModifySessionResponse(textConfig, 2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTextQos(String str, int i) {
        if (str == null || i == 0 || !isNewRemoteAddress(str, i)) {
            return;
        }
        QosAgent qosAgent = this.mTextQosAgent;
        Pair pair = this.mRtpSocket;
        qosAgent.updateQosConnection((DatagramSocket) pair.first, (DatagramSocket) pair.second, str, i, false);
        ImsLog.d("Updated QoS Connection for remoteIpAddress= " + str + " remotePortNumber= " + i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSendRtt(String str) {
        ImsTextSession imsTextSession = this.mTextSession;
        if (imsTextSession != null) {
            imsTextSession.sendRtt(str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTextSetMediaQualityThreshold(MediaQualityThreshold mediaQualityThreshold) {
        ImsTextSession imsTextSession = this.mTextSession;
        if (imsTextSession != null) {
            imsTextSession.setMediaQualityThreshold(mediaQualityThreshold);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleOpenSessionResponse(ImsMediaSession imsMediaSession, int i) {
        if (i != 0) {
            setMediaState(0);
        } else {
            if (imsMediaSession == null) {
                ImsLog.e("Text Session is not created");
                TextSessionCallbackHandler textSessionCallbackHandler = this.mTextSessionCallbackHandler;
                if (textSessionCallbackHandler != null) {
                    textSessionCallbackHandler.openSessionResponse(3);
                }
                setMediaState(0);
                return;
            }
            this.mTextSessionId = this.mTextSession.getSessionId();
            setMediaState(2);
            ImsLog.d("Text Session created: SessionId=" + this.mTextSessionId);
        }
        TextSessionCallbackHandler textSessionCallbackHandler2 = this.mTextSessionCallbackHandler;
        if (textSessionCallbackHandler2 != null) {
            textSessionCallbackHandler2.openSessionResponse(i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTextSessionClosed() {
        closeSockets();
        setMediaState(0);
        this.mTextSession = null;
        this.mTextSessionId = 0;
        this.mTextMessageHandler.removeCallbacksAndMessages(null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleModifySessionResponse(TextConfig textConfig, int i) {
        TextSessionCallbackHandler textSessionCallbackHandler = this.mTextSessionCallbackHandler;
        if (textSessionCallbackHandler == null || this.mTextSession == null) {
            return;
        }
        textSessionCallbackHandler.modifySessionResponse(textConfig, i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRttReceived(String str) {
        TextSessionCallbackHandler textSessionCallbackHandler = this.mTextSessionCallbackHandler;
        if (textSessionCallbackHandler == null || this.mTextSession == null) {
            return;
        }
        textSessionCallbackHandler.onRttReceived(str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleMediaInactivityNotification(int i) {
        TextSessionCallbackHandler textSessionCallbackHandler = this.mTextSessionCallbackHandler;
        if (textSessionCallbackHandler == null || this.mTextSession == null) {
            return;
        }
        textSessionCallbackHandler.onNotifyMediaInactivity(i);
    }

    private boolean isNewRemoteAddress(String str, int i) {
        InetSocketAddress inetSocketAddress;
        InetAddress address;
        return str == null || (inetSocketAddress = (InetSocketAddress) ((DatagramSocket) this.mRtpSocket.first).getRemoteSocketAddress()) == null || (address = inetSocketAddress.getAddress()) == null || !str.equals(address.getHostAddress()) || i != inetSocketAddress.getPort();
    }
}
