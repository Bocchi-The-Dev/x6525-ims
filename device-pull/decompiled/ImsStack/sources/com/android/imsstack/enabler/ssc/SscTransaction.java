package com.android.imsstack.enabler.ssc;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.text.TextUtils;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.GbaInterface;
import com.android.imsstack.core.agents.ImsRadioInterface;
import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.enabler.ssc.data.CbServiceUpdateData;
import com.android.imsstack.enabler.ssc.data.CfServiceUpdateData;
import com.android.imsstack.enabler.ssc.data.SscData;
import com.android.imsstack.enabler.ssc.data.SscRequestResult;
import com.android.imsstack.enabler.ssc.data.SscServiceData;
import com.android.imsstack.enabler.ssc.data.SscServiceQueryData;
import com.android.imsstack.util.ImsLog;
import org.w3c.dom.Document;

/* JADX INFO: loaded from: classes.dex */
public class SscTransaction {
    private final ImsRadioInterface mImsRadio;
    private final int mSlotId;
    private Handler mSscServiceImplHandler;
    private int mEventNumber = 0;
    private int mTransactionId = 0;
    private long mTransactionExpiryTime = 0;
    private boolean mXcapTrafficNotified = false;
    private boolean mXcapTrafficStarted = false;
    private Handler mTransactionHandler = null;
    private Thread mSscTransactionThread = null;
    private HttpTransaction mTransaction = null;
    private final ImsRadioInterface.ConnectionListener mConnectionListener = new ImsRadioInterface.ConnectionListener() { // from class: com.android.imsstack.enabler.ssc.SscTransaction.1
        @Override // com.android.imsstack.core.agents.ImsRadioInterface.ConnectionListener
        public void onConnectionFailed(int i, int i2, int i3) {
            ImsLog.e(SscTransaction.this.mSlotId, "starting XCAP traffic failed. failureReason = " + i + ", causeCode = " + i2);
            SscTransaction sscTransaction = SscTransaction.this;
            sscTransaction.sendFailMessageToServiceImpl(sscTransaction.mEventNumber, SscTransaction.this.mTransactionId);
        }

        @Override // com.android.imsstack.core.agents.ImsRadioInterface.ConnectionListener
        public void onConnectionSetupPrepared() {
            if (SscTransaction.this.mXcapTrafficStarted || SscTransaction.this.mTransactionHandler == null) {
                return;
            }
            SscTransaction.this.mXcapTrafficStarted = true;
            SscTransaction.this.mTransactionHandler.sendEmptyMessage(1001);
        }
    };
    private final SscXmlGov mXmlGov = getSscXmlGov();

    public SscTransaction(int i, Handler handler) {
        this.mSscServiceImplHandler = null;
        this.mSlotId = i;
        this.mImsRadio = (ImsRadioInterface) AgentFactory.getInstance().getAgent(ImsRadioInterface.class, i);
        this.mSscServiceImplHandler = handler;
    }

    public synchronized void close() {
        try {
            ImsLog.d(this.mSlotId, "");
            Handler handler = this.mTransactionHandler;
            if (handler != null) {
                handler.removeCallbacksAndMessages(null);
                this.mTransactionHandler.getLooper().quit();
                this.mTransactionHandler = null;
            }
            ImsRadioInterface imsRadioInterface = this.mImsRadio;
            if (imsRadioInterface != null && this.mXcapTrafficNotified) {
                imsRadioInterface.stopImsTraffic(this.mConnectionListener);
                this.mXcapTrafficNotified = false;
            }
            SscNetConnectionGov.getInstance().setCallbackHandler(this.mSlotId, null);
        } catch (Throwable th) {
            throw th;
        }
    }

    public void startGetTransaction(SscServiceQueryData sscServiceQueryData) {
        this.mSscTransactionThread = new SscTransactionThread();
        this.mTransaction = new GetTransaction(sscServiceQueryData);
        this.mEventNumber = sscServiceQueryData.getEventNumber();
        this.mTransactionId = sscServiceQueryData.getTransactionId();
        setTransactionExpiryTime();
        this.mSscTransactionThread.start();
    }

    public void startPutTransaction(SscServiceData sscServiceData) {
        this.mSscTransactionThread = new SscTransactionThread();
        this.mTransaction = new PutTransaction(sscServiceData);
        this.mEventNumber = sscServiceData.getEventNumber();
        this.mTransactionId = sscServiceData.getTransactionId();
        setTransactionExpiryTime();
        this.mSscTransactionThread.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendMessageToServiceImpl(int i, int i2, int i3, int i4, SscServiceData sscServiceData) {
        ImsLog.d("");
        Message messageObtain = Message.obtain();
        messageObtain.what = i;
        SscRequestResult sscRequestResult = new SscRequestResult(this.mSlotId, i2, i3, i4, -1);
        if (sscServiceData != null) {
            sscRequestResult.setSscServiceData(sscServiceData);
        }
        messageObtain.obj = sscRequestResult;
        this.mSscServiceImplHandler.sendMessage(messageObtain);
        close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendFailMessageToServiceImpl(int i, int i2) {
        ImsLog.d("");
        Message messageObtain = Message.obtain();
        messageObtain.what = i;
        messageObtain.obj = new SscRequestResult(this.mSlotId, i2, 0, 0, -1);
        this.mSscServiceImplHandler.sendMessage(messageObtain);
        close();
    }

    abstract class HttpTransaction {
        protected abstract String getPassword();

        protected abstract int getRequestType();

        protected abstract String getRequestUri(String str);

        protected abstract String getXmlBody();

        protected abstract void processResponse(ISscHttpConnectionGov iSscHttpConnectionGov, int i);

        private HttpTransaction() {
        }

        public void startTransaction() {
            ImsLog.d(SscTransaction.this.mSlotId, "");
            ISscNetConnectionGov sscNetConnectionGov = SscNetConnectionGov.getInstance();
            boolean zIsConnected = sscNetConnectionGov.isConnected(SscTransaction.this.mSlotId);
            SscTransaction sscTransaction = SscTransaction.this;
            if (zIsConnected) {
                sscNetConnectionGov.refreshConnectionTimer(sscTransaction.mSlotId);
                if (SscTransaction.this.mImsRadio == null) {
                    ImsLog.e(SscTransaction.this.mSlotId, "Can't start the XCAP traffic");
                    SscTransaction sscTransaction2 = SscTransaction.this;
                    sscTransaction2.sendFailMessageToServiceImpl(sscTransaction2.mEventNumber, SscTransaction.this.mTransactionId);
                    return;
                } else {
                    if (SscNetConnectionGov.getInstance().getNetworkType(SscTransaction.this.mSlotId) != 18 && !SscTransaction.this.mImsRadio.isImsTrafficAllowed(7)) {
                        ImsLog.e(SscTransaction.this.mSlotId, "XCAP traffic not allowed");
                        SscTransaction sscTransaction3 = SscTransaction.this;
                        sscTransaction3.sendFailMessageToServiceImpl(sscTransaction3.mEventNumber, SscTransaction.this.mTransactionId);
                        return;
                    }
                    SscTransaction.this.stratXcapTraffic();
                    return;
                }
            }
            ImsLog.i(sscTransaction.mSlotId, "PDN is not connected. Trying to Connect");
            long transactionTimeLeftMs = SscTransaction.this.getTransactionTimeLeftMs();
            SscTransaction sscTransaction4 = SscTransaction.this;
            if (transactionTimeLeftMs == 0) {
                ImsLog.d(sscTransaction4.mSlotId, "Transaction Timer Expired");
                SscTransaction sscTransaction5 = SscTransaction.this;
                sscTransaction5.sendFailMessageToServiceImpl(sscTransaction5.mEventNumber, SscTransaction.this.mTransactionId);
            } else {
                if (sscNetConnectionGov.connect(sscTransaction4.mSlotId, transactionTimeLeftMs)) {
                    return;
                }
                ImsLog.e(SscTransaction.this.mSlotId, "PDN connection fail");
                SscTransaction sscTransaction6 = SscTransaction.this;
                sscTransaction6.sendFailMessageToServiceImpl(sscTransaction6.mEventNumber, SscTransaction.this.mTransactionId);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void sendRequest() {
            String xui = SscTransaction.this.getSscXui().getXui(SscTransaction.this.mSlotId, getPassword());
            if (TextUtils.isEmpty(xui)) {
                ImsLog.e(SscTransaction.this.mSlotId, "Invalid XUI");
                SscTransaction sscTransaction = SscTransaction.this;
                sscTransaction.sendFailMessageToServiceImpl(sscTransaction.mEventNumber, SscTransaction.this.mTransactionId);
                return;
            }
            String xmlBody = getXmlBody();
            if (xmlBody == null) {
                ImsLog.e(SscTransaction.this.mSlotId, "Invalid body");
                SscTransaction sscTransaction2 = SscTransaction.this;
                sscTransaction2.sendFailMessageToServiceImpl(sscTransaction2.mEventNumber, SscTransaction.this.mTransactionId);
                return;
            }
            String requestUri = getRequestUri(xui);
            boolean zIsEmpty = TextUtils.isEmpty(requestUri);
            SscTransaction sscTransaction3 = SscTransaction.this;
            if (zIsEmpty) {
                ImsLog.e(sscTransaction3.mSlotId, "Invalid requestUri");
                SscTransaction sscTransaction4 = SscTransaction.this;
                sscTransaction4.sendFailMessageToServiceImpl(sscTransaction4.mEventNumber, SscTransaction.this.mTransactionId);
                return;
            }
            boolean zIsGbaSupported = SscConfig.isGbaSupported(sscTransaction3.mSlotId);
            if (zIsGbaSupported) {
                SscTransaction.this.getGbaKey(false);
            }
            ISscHttpConnectionGov sscHttpConnectionGov = SscTransaction.this.getSscHttpConnectionGov();
            int transactionTimeLeftMs = SscTransaction.this.getTransactionTimeLeftMs();
            SscTransaction sscTransaction5 = SscTransaction.this;
            if (transactionTimeLeftMs == 0) {
                ImsLog.d(sscTransaction5.mSlotId, "Transaction Timer Expired");
                SscTransaction sscTransaction6 = SscTransaction.this;
                sscTransaction6.sendFailMessageToServiceImpl(sscTransaction6.mEventNumber, SscTransaction.this.mTransactionId);
                return;
            }
            int iSendRequest = sscHttpConnectionGov.sendRequest(sscTransaction5.mSlotId, getRequestType(), requestUri, xui, xmlBody, transactionTimeLeftMs);
            ImsLog.i(SscTransaction.this.mSlotId, "response Code : " + iSendRequest);
            if (iSendRequest == 401 && zIsGbaSupported) {
                boolean gbaKey = SscTransaction.this.getGbaKey(true);
                SscTransaction sscTransaction7 = SscTransaction.this;
                if (!gbaKey) {
                    sscTransaction7.getSscServiceStateAgent().setGbaRequestFailed(SscTransaction.this.mSlotId, true);
                    SscTransaction sscTransaction8 = SscTransaction.this;
                    sscTransaction8.sendFailMessageToServiceImpl(sscTransaction8.mEventNumber, SscTransaction.this.mTransactionId);
                    return;
                }
                int transactionTimeLeftMs2 = sscTransaction7.getTransactionTimeLeftMs();
                SscTransaction sscTransaction9 = SscTransaction.this;
                if (transactionTimeLeftMs2 == 0) {
                    ImsLog.d(sscTransaction9.mSlotId, "Transaction Timer Expired");
                    SscTransaction sscTransaction10 = SscTransaction.this;
                    sscTransaction10.sendFailMessageToServiceImpl(sscTransaction10.mEventNumber, SscTransaction.this.mTransactionId);
                    return;
                }
                iSendRequest = sscHttpConnectionGov.sendRequest(sscTransaction9.mSlotId, getRequestType(), requestUri, xui, xmlBody, transactionTimeLeftMs2);
            }
            if (iSendRequest < 8) {
                if (iSendRequest == 7) {
                    ImsLog.e(SscTransaction.this.mSlotId, "DNS failed");
                    SscTransaction.this.getSscServiceStateAgent().setDnsQueryFailed(SscTransaction.this.mSlotId, true);
                } else if (iSendRequest == 6) {
                    ImsLog.e(SscTransaction.this.mSlotId, "Connection failed");
                    SscTransaction.this.getSscServiceStateAgent().setSocketConnectionExpired(SscTransaction.this.mSlotId, true);
                }
                SscTransaction sscTransaction11 = SscTransaction.this;
                sscTransaction11.sendFailMessageToServiceImpl(sscTransaction11.mEventNumber, SscTransaction.this.mTransactionId);
                return;
            }
            if (iSendRequest == 401 || iSendRequest == 403) {
                SscTransaction.this.getSscAuthAgent().setIsCredentialInfoUpdated(false);
            } else if (iSendRequest == 412) {
                SscTransaction.this.getSscAuthAgent().setETag("");
            }
            processResponse(sscHttpConnectionGov, iSendRequest);
        }
    }

    final class GetTransaction extends HttpTransaction {
        SscServiceQueryData mData;

        @Override // com.android.imsstack.enabler.ssc.SscTransaction.HttpTransaction
        protected String getPassword() {
            return null;
        }

        @Override // com.android.imsstack.enabler.ssc.SscTransaction.HttpTransaction
        protected int getRequestType() {
            return 10000;
        }

        public GetTransaction(SscServiceQueryData sscServiceQueryData) {
            super();
            this.mData = sscServiceQueryData;
        }

        @Override // com.android.imsstack.enabler.ssc.SscTransaction.HttpTransaction
        protected String getRequestUri(String str) {
            return SscTransaction.this.getSscUrl().getQueryUri(this.mData, str);
        }

        @Override // com.android.imsstack.enabler.ssc.SscTransaction.HttpTransaction
        protected String getXmlBody() {
            return "";
        }

        @Override // com.android.imsstack.enabler.ssc.SscTransaction.HttpTransaction
        protected void processResponse(ISscHttpConnectionGov iSscHttpConnectionGov, int i) {
            int i2;
            int i3;
            this.mData.setResponseCode(i);
            if (i < 200 || i >= 300) {
                ImsLog.d(SscTransaction.this.mSlotId, "not received 200 OK");
                SscTransaction.this.getSscServiceStateAgent().setErrorResponseCode(SscTransaction.this.mSlotId, i);
                i2 = 0;
            } else {
                i2 = 1;
            }
            Document inputStream = iSscHttpConnectionGov.getInputStream(SscTransaction.this.mSlotId);
            SscServiceData xmlStream = inputStream != null ? SscTransaction.this.mXmlGov.parseXmlStream(this.mData, inputStream) : null;
            if (xmlStream == null) {
                ImsLog.e(SscTransaction.this.mSlotId, "dataFromServer is null");
                i3 = 0;
            } else {
                i3 = i2;
            }
            SscTransaction sscTransaction = SscTransaction.this;
            sscTransaction.sendMessageToServiceImpl(sscTransaction.mEventNumber, SscTransaction.this.mTransactionId, i3, i, xmlStream);
        }
    }

    final class PutTransaction extends HttpTransaction {
        SscServiceData mData;

        @Override // com.android.imsstack.enabler.ssc.SscTransaction.HttpTransaction
        protected int getRequestType() {
            return 10001;
        }

        PutTransaction(SscData sscData) {
            super();
            this.mData = null;
            this.mData = (SscServiceData) sscData;
        }

        @Override // com.android.imsstack.enabler.ssc.SscTransaction.HttpTransaction
        protected String getRequestUri(String str) {
            return SscTransaction.this.getSscUrl().getUpdateUri(this.mData, str);
        }

        @Override // com.android.imsstack.enabler.ssc.SscTransaction.HttpTransaction
        protected String getXmlBody() {
            return SscTransaction.this.mXmlGov.createXmlStream(this.mData);
        }

        @Override // com.android.imsstack.enabler.ssc.SscTransaction.HttpTransaction
        protected String getPassword() {
            SscServiceData sscServiceData = this.mData;
            if (sscServiceData instanceof CbServiceUpdateData) {
                return ((CbServiceUpdateData) sscServiceData).getPassword();
            }
            return null;
        }

        @Override // com.android.imsstack.enabler.ssc.SscTransaction.HttpTransaction
        protected void processResponse(ISscHttpConnectionGov iSscHttpConnectionGov, int i) {
            int i2;
            SscServiceData xmlStream;
            this.mData.setResponseCode(i);
            if (i < 200 || i >= 300) {
                ImsLog.d(SscTransaction.this.mSlotId, "not received 200 OK");
                SscTransaction.this.getSscServiceStateAgent().setErrorResponseCode(SscTransaction.this.mSlotId, i);
                i2 = 0;
            } else {
                i2 = 1;
            }
            Document inputStream = iSscHttpConnectionGov.getInputStream(SscTransaction.this.mSlotId);
            SscTransaction.this.mXmlGov.syncCachedDataWithUpdatedData(i);
            if (i2 != 0 || inputStream == null) {
                xmlStream = null;
            } else {
                xmlStream = SscTransaction.this.mXmlGov.parseXmlStream(this.mData, inputStream);
                if (xmlStream == null) {
                    ImsLog.e(SscTransaction.this.mSlotId, "dataFromServer is null");
                }
            }
            SscServiceData sscServiceData = xmlStream;
            if (i2 == 1) {
                SscServiceData sscServiceData2 = this.mData;
                if ((sscServiceData2 instanceof CfServiceUpdateData) && sscServiceData2.getCondition() == 10 && SscXmlFormat.getIsNoReplyTimerOmitted(SscTransaction.this.mSlotId)) {
                    SscXmlFormat.setIsNoReplyTimerOmitted(SscTransaction.this.mSlotId, false);
                }
                if (this.mData.getEventNumber() == 13221 || this.mData.getEventNumber() == 13222) {
                    SscTransaction.this.mXmlGov.updateTagsAndRules();
                }
            }
            SscTransaction sscTransaction = SscTransaction.this;
            sscTransaction.sendMessageToServiceImpl(sscTransaction.mEventNumber, SscTransaction.this.mTransactionId, i2, i, sscServiceData);
        }
    }

    protected long getTransactionExpiryTime() {
        return this.mTransactionExpiryTime;
    }

    protected Handler getTransactionHandler() {
        return this.mTransactionHandler;
    }

    protected Thread getTransactionThread() {
        return this.mSscTransactionThread;
    }

    protected SscXmlGov getSscXmlGov() {
        return SscXmlGov.getInstance(this.mSlotId);
    }

    protected SscXui getSscXui() {
        return SscXui.getInstance();
    }

    protected SscUrl getSscUrl() {
        return SscUrl.getInstance();
    }

    protected SscServiceStateAgent getSscServiceStateAgent() {
        return SscServiceStateAgent.getInstance();
    }

    protected SscUtils getSscUtils() {
        return SscUtils.getInstance();
    }

    protected ISscHttpConnectionGov getSscHttpConnectionGov() {
        return SscHttpConnectionGov.getInstance();
    }

    protected ISscAuthAgent getSscAuthAgent() {
        return SscAuthAgent.getInstance(this.mSlotId);
    }

    protected GbaInterface getGbaAgent() {
        return (GbaInterface) AgentFactory.getInstance().getAgent(GbaInterface.class, this.mSlotId);
    }

    protected boolean getGbaKey(boolean z) {
        GbaInterface.GbaCredentials gbaKey;
        int transactionTimeLeftMs;
        GbaInterface gbaAgent = getGbaAgent();
        if (gbaAgent == null) {
            return false;
        }
        ISscAuthAgent sscAuthAgent = getSscAuthAgent();
        if (!sscAuthAgent.isCredentialInfoUpdated()) {
            return false;
        }
        int transactionTimeLeftMs2 = getTransactionTimeLeftMs() / SimAgent.IsimLoadedState.MAX_DELAY_MS;
        if (transactionTimeLeftMs2 == 0) {
            ImsLog.d(this.mSlotId, "Transaction Timer Expired");
            sscAuthAgent.setIsCredentialInfoUpdated(false);
            return false;
        }
        int telephonySimType = getSscUtils().getTelephonySimType(this.mSlotId);
        boolean zIsTls = SscConfig.isTls(this.mSlotId);
        String nafFqdnFromRealm = sscAuthAgent.getNafFqdnFromRealm();
        String cipherSuite = sscAuthAgent.getCipherSuite();
        int lastSuccessfulGbaMode = sscAuthAgent.getLastSuccessfulGbaMode();
        if (lastSuccessfulGbaMode != 0) {
            gbaKey = gbaAgent.getGbaKey(telephonySimType, sscAuthAgent.getLastSuccessfulGbaMode(), zIsTls, nafFqdnFromRealm, cipherSuite, z, transactionTimeLeftMs2);
        } else {
            int gbaMode = sscAuthAgent.getGbaMode(telephonySimType);
            gbaKey = gbaAgent.getGbaKey(telephonySimType, gbaMode, zIsTls, nafFqdnFromRealm, cipherSuite, z, transactionTimeLeftMs2);
            if (gbaKey.getResult() == 1 && gbaMode == 2 && gbaKey.getReason() == 0 && (transactionTimeLeftMs = getTransactionTimeLeftMs() / SimAgent.IsimLoadedState.MAX_DELAY_MS) > 0) {
                gbaMode = 1;
                gbaKey = gbaAgent.getGbaKey(telephonySimType, 1, zIsTls, nafFqdnFromRealm, cipherSuite, z, transactionTimeLeftMs);
            }
            lastSuccessfulGbaMode = gbaMode;
        }
        if (gbaKey.getResult() == 1) {
            ImsLog.e(this.mSlotId, "Getting gba key failure");
            sscAuthAgent.setIsCredentialInfoUpdated(false);
            return false;
        }
        sscAuthAgent.setGbaKeys(gbaKey.getTransactionId(), gbaKey.getKey());
        sscAuthAgent.setLastSuccessfulGbaMode(lastSuccessfulGbaMode);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stratXcapTraffic() {
        if (this.mImsRadio != null) {
            int networkType = SscNetConnectionGov.getInstance().getNetworkType(this.mSlotId);
            getSscUtils();
            int iConvertToImsRadioNetworkType = SscUtils.convertToImsRadioNetworkType(networkType);
            ImsLog.d(this.mSlotId, "access network type is : " + iConvertToImsRadioNetworkType);
            this.mImsRadio.startImsTraffic(7, iConvertToImsRadioNetworkType, 0, this.mConnectionListener);
            this.mXcapTrafficNotified = true;
        }
    }

    protected long getCurrentTime() {
        return getSscUtils().getCurrentUtcTimeEpochMs();
    }

    private void setTransactionExpiryTime() {
        int utTransactionTimer = SscConfig.getUtTransactionTimer(this.mSlotId);
        if (utTransactionTimer > 0) {
            this.mTransactionExpiryTime = getCurrentTime() + (((long) utTransactionTimer) * 1000);
            ImsLog.d(this.mSlotId, "utTransactionTimer = " + utTransactionTimer);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getTransactionTimeLeftMs() {
        long j = this.mTransactionExpiryTime;
        if (j <= 0) {
            return 30000;
        }
        int currentTime = (int) (j - getCurrentTime());
        if (currentTime > 1000) {
            return currentTime;
        }
        return 0;
    }

    final class SscTransactionThread extends Thread {
        SscTransactionThread() {
            super("SscTransactionThread");
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            Looper.prepare();
            SscTransaction.this.mTransactionHandler = SscTransaction.this.new TransactionHandler(Looper.myLooper());
            SscNetConnectionGov.getInstance().setCallbackHandler(SscTransaction.this.mSlotId, SscTransaction.this.mTransactionHandler);
            SscTransaction.this.mTransaction.startTransaction();
            Looper.loop();
        }
    }

    class TransactionHandler extends Handler {
        TransactionHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            ImsLog.d("SscTransactionHandler - what=" + message.what);
            int i = message.what;
            switch (i) {
                case 1001:
                    ImsLog.d("sendRequest");
                    SscTransaction.this.mTransaction.sendRequest();
                    break;
                case 1002:
                    ImsLog.d("Connection Timeout");
                    SscTransaction sscTransaction = SscTransaction.this;
                    sscTransaction.sendFailMessageToServiceImpl(sscTransaction.mEventNumber, SscTransaction.this.mTransactionId);
                    break;
                case 1003:
                    ImsLog.d("Connection Failed");
                    SscTransaction sscTransaction2 = SscTransaction.this;
                    sscTransaction2.sendFailMessageToServiceImpl(sscTransaction2.mEventNumber, SscTransaction.this.mTransactionId);
                    break;
                default:
                    switch (i) {
                        case 2001:
                            ImsLog.d("PDN Connected");
                            SscTransaction.this.mTransaction.startTransaction();
                            break;
                        case 2002:
                            ImsLog.d("PDN Disconnected");
                            SscTransaction sscTransaction3 = SscTransaction.this;
                            sscTransaction3.sendFailMessageToServiceImpl(sscTransaction3.mEventNumber, SscTransaction.this.mTransactionId);
                            break;
                        case 2003:
                            ImsLog.d("PDN IPCAN Changed");
                            if (SscTransaction.this.mXcapTrafficNotified) {
                                SscTransaction.this.stratXcapTraffic();
                            }
                            break;
                    }
                    break;
            }
        }
    }
}
