package com.android.imsstack.enabler.ssc;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.telephony.ims.ImsCallForwardInfo;
import android.telephony.ims.ImsReasonInfo;
import android.telephony.ims.ImsSsInfo;
import android.text.TextUtils;
import com.android.imsstack.base.ImsPrivateProperties;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.PhoneStateInterface;
import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.core.agents.dcmif.EApnType;
import com.android.imsstack.enabler.ssc.data.CbServiceData;
import com.android.imsstack.enabler.ssc.data.CbServiceQueryData;
import com.android.imsstack.enabler.ssc.data.CbServiceUpdateData;
import com.android.imsstack.enabler.ssc.data.CfServiceData;
import com.android.imsstack.enabler.ssc.data.CfServiceQueryData;
import com.android.imsstack.enabler.ssc.data.CfServiceUpdateData;
import com.android.imsstack.enabler.ssc.data.CwServiceData;
import com.android.imsstack.enabler.ssc.data.ErrorResponseData;
import com.android.imsstack.enabler.ssc.data.OipServiceData;
import com.android.imsstack.enabler.ssc.data.OirServiceData;
import com.android.imsstack.enabler.ssc.data.SscData;
import com.android.imsstack.enabler.ssc.data.SscRequestData;
import com.android.imsstack.enabler.ssc.data.SscRequestResult;
import com.android.imsstack.enabler.ssc.data.SscRuleData;
import com.android.imsstack.enabler.ssc.data.SscServiceData;
import com.android.imsstack.enabler.ssc.data.SscServiceQueryData;
import com.android.imsstack.enabler.ssc.data.TipServiceData;
import com.android.imsstack.enabler.ssc.data.TirServiceData;
import com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface;
import com.android.imsstack.imsservice.mmtel.ut.base.IUtListener;
import com.android.imsstack.imsservice.mmtel.ut.base.IUtServiceStateListener;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.MessageExecutor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.CopyOnWriteArraySet;

/* JADX INFO: loaded from: classes.dex */
public class SscServiceImpl implements IUtInterface {
    private final int mSlotId;
    private static final List TERMINAL_BASED_SERVICE_LIST = List.of(14, 15, 16, 18, 19, 20, 8, 10, 9, 11);
    private static final List SERVICE_CLASS_LIST = List.of(1, 80);
    private Context mContext = null;
    private IUtListener mUtListener = null;
    private IUtServiceStateListener mUtServiceStateListener = null;
    private SscPreferenceHelper mSscPreferenceHelper = null;
    private SscTransactionFactory mSscTransactionFactory = null;
    private SscTransaction mSscTransaction = null;
    private HandlerThread mSscServiceThread = null;
    private SscRequestHandler mSscRequestHandler = null;
    private SscCallbackHandler mSscCallbackHandler = null;
    final Set mTbSscChangeListeners = new CopyOnWriteArraySet();
    private final ConcurrentLinkedDeque mSscRequestQueue = new ConcurrentLinkedDeque();

    public SscServiceImpl(int i) {
        this.mSlotId = i;
        setSscPreferenceHelper(new SscPreferenceHelper(i));
        setSscTransactionFactory(new SscTransactionFactory());
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public boolean isUtAvailable() {
        if (SscConfig.isUtSupported(this.mSlotId) && (isTbSsEnabled() || !SscConfig.isCsfbSupported(this.mSlotId))) {
            ImsLog.d(this.mSlotId, "Always available");
            return true;
        }
        return SscServiceStateAgent.getInstance().isUtAvailable(this.mSlotId);
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void changeCapabilities(List list, List list2) {
        SscServiceStateAgent.getInstance().changeCapabilities(this.mSlotId, list, list2);
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void start(Context context) {
        ImsLog.d(this.mSlotId, "");
        this.mContext = context;
        if (context == null) {
            ImsLog.e("Context is null");
            return;
        }
        SscConfig.init(this.mSlotId);
        SscXmlGov.getInstance(this.mSlotId).init();
        initConnections();
        HandlerThread handlerThread = new HandlerThread("SscServiceImplThread");
        this.mSscServiceThread = handlerThread;
        handlerThread.start();
        this.mSscRequestHandler = new SscRequestHandler(this.mSscServiceThread.getLooper());
        this.mSscCallbackHandler = new SscCallbackHandler(this.mSscServiceThread.getLooper());
        SscServiceStateAgent.getInstance().init(this.mSlotId, this.mSscServiceThread.getLooper());
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void setListener(IUtListener iUtListener) {
        this.mUtListener = iUtListener;
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void setServiceStateListener(IUtServiceStateListener iUtServiceStateListener) {
        this.mUtServiceStateListener = iUtServiceStateListener;
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void onServiceStateChanged() {
        IUtServiceStateListener iUtServiceStateListener = this.mUtServiceStateListener;
        if (iUtServiceStateListener != null) {
            iUtServiceStateListener.onServiceStateChanged();
        }
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void close() {
        ImsLog.d(this.mSlotId, "");
        clearConnections();
        SscConfig.clear(this.mSlotId);
        SscXmlGov.getInstance(this.mSlotId).clear();
        SscServiceStateAgent.getInstance().deInit(this.mSlotId);
        SscTransaction sscTransaction = this.mSscTransaction;
        if (sscTransaction != null) {
            sscTransaction.close();
            this.mSscTransaction = null;
        }
        HandlerThread handlerThread = this.mSscServiceThread;
        if (handlerThread != null) {
            handlerThread.quit();
            this.mSscServiceThread = null;
        }
        this.mSscRequestQueue.clear();
    }

    private void initConnections() {
        ISscNetConnectionGov sscNetConnectionGov = SscNetConnectionGov.getInstance();
        ISscHttpConnectionGov sscHttpConnectionGov = SscHttpConnectionGov.getInstance();
        EApnType eApnType = EApnType.XCAP;
        if (ImsPrivateProperties.Persistent.getInt("wifi_test", this.mSlotId) == 1) {
            eApnType = EApnType.WIFI;
        }
        sscNetConnectionGov.init(this.mSlotId, eApnType);
        sscHttpConnectionGov.open(this.mSlotId, eApnType);
    }

    private void clearConnections() {
        SscNetConnectionGov.getInstance().cleanup(this.mSlotId);
        SscHttpConnectionGov.getInstance().close(this.mSlotId);
    }

    private void handleInvalidRequest(int i, int i2) {
        sendErrorResponse(i, i2, 803);
    }

    private void sendErrorResponse(final int i, int i2, int i3) {
        if (this.mUtListener != null) {
            final ImsReasonInfo imsReasonInfo = new ImsReasonInfo(i3, 0, null);
            if (i2 == 0) {
                postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.ssc.SscServiceImpl$$ExternalSyntheticLambda7
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$sendErrorResponse$0(i, imsReasonInfo);
                    }
                });
            } else if (i2 == 1) {
                postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.ssc.SscServiceImpl$$ExternalSyntheticLambda8
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$sendErrorResponse$1(i, imsReasonInfo);
                    }
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$sendErrorResponse$0(int i, ImsReasonInfo imsReasonInfo) {
        this.mUtListener.utConfigurationQueryFailed(i, imsReasonInfo);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$sendErrorResponse$1(int i, ImsReasonInfo imsReasonInfo) {
        this.mUtListener.utConfigurationUpdateFailed(i, imsReasonInfo);
    }

    private void postAndRunTask(Runnable runnable) {
        if (this.mSscCallbackHandler != null) {
            new MessageExecutor(this.mSscCallbackHandler.getLooper()).execute(runnable);
        }
    }

    protected void setSscPreferenceHelper(SscPreferenceHelper sscPreferenceHelper) {
        this.mSscPreferenceHelper = sscPreferenceHelper;
    }

    protected void setSscTransactionFactory(SscTransactionFactory sscTransactionFactory) {
        this.mSscTransactionFactory = sscTransactionFactory;
    }

    protected HandlerThread getServiceHandlerThread() {
        return this.mSscServiceThread;
    }

    protected SscCallbackHandler getCallBackHandler() {
        return this.mSscCallbackHandler;
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void queryCallBarringForServiceClass(int i, int i2, int i3) {
        ESsType eSsType;
        if (i2 == 2 || i2 == 3 || i2 == 4) {
            eSsType = ESsType.OCB;
        } else {
            eSsType = ESsType.ICB;
        }
        ESsType eSsType2 = eSsType;
        int i4 = i3 == 0 ? 1 : i3;
        if (isTerminalBasedService(eSsType2, i2)) {
            ImsLog.d(this.mSlotId, "TB request");
            handleQueryCallBarringTb(i, i2, i4);
            return;
        }
        if (!isServerBasedService(eSsType2, i2)) {
            ImsLog.e(this.mSlotId, "Invalid service request, condition : " + i2);
            handleInvalidRequest(i, 0);
            return;
        }
        SscRequestData sscRequestData = new SscRequestData(i);
        if (!SscXmlGov.getInstance(this.mSlotId).isXmlDataPresent()) {
            sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, ESsType.NONE, 13201, i, 0));
        }
        sscRequestData.offerSscData(new CbServiceQueryData(this.mSlotId, eSsType2, 13202, i, i2, i4));
        addRequestToQueue(sscRequestData);
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void queryCallForward(int i, int i2, String str) {
        queryCallForwardForServiceClass(i, i2, str, 1);
    }

    private void queryCallForwardForServiceClass(int i, int i2, String str, int i3) {
        ESsType eSsType = ESsType.CF;
        if (!isServerBasedService(eSsType, i2)) {
            ImsLog.e(this.mSlotId, "Invalid service request, condition : " + i2);
            handleInvalidRequest(i, 0);
            return;
        }
        if ((i2 == 4 || i2 == 5) && !SscConfig.isCfQueryAllAndCfAllConditionalSupported(this.mSlotId)) {
            ImsLog.d(this.mSlotId, "isCfQueryAllAndCfAllConditionalSupported is false");
            handleInvalidRequest(i, 0);
            return;
        }
        SscRequestData sscRequestData = new SscRequestData(i);
        if (!SscXmlGov.getInstance(this.mSlotId).isXmlDataPresent()) {
            sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, ESsType.NONE, 13201, i, 0));
        }
        sscRequestData.offerSscData(new CfServiceQueryData(this.mSlotId, eSsType, 13203, i, i2, str, i3));
        addRequestToQueue(sscRequestData);
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void queryCallWaiting(int i) {
        int i2;
        ESsType eSsType = ESsType.CW;
        if (!isServerBasedService(eSsType, -1)) {
            ImsLog.e(this.mSlotId, "Invalid service request");
            handleInvalidRequest(i, 0);
            return;
        }
        SscRequestData sscRequestData = new SscRequestData(i);
        if (SscXmlGov.getInstance(this.mSlotId).isXmlDataPresent()) {
            i2 = i;
        } else {
            i2 = i;
            sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, ESsType.NONE, 13201, i, 0));
        }
        sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, eSsType, 13204, i2, -1));
        addRequestToQueue(sscRequestData);
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void queryCLIR(int i) {
        int i2;
        ESsType eSsType = ESsType.OIR;
        if (isTerminalBasedService(eSsType, -1)) {
            ImsLog.d(this.mSlotId, "TB request");
            handleQueryClirTb(i);
            return;
        }
        if (!isServerBasedService(eSsType, -1)) {
            ImsLog.e(this.mSlotId, "Invalid service request");
            handleInvalidRequest(i, 0);
            return;
        }
        SscRequestData sscRequestData = new SscRequestData(i);
        if (SscXmlGov.getInstance(this.mSlotId).isXmlDataPresent()) {
            i2 = i;
        } else {
            i2 = i;
            sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, ESsType.NONE, 13201, i, 0));
        }
        sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, eSsType, 13205, i2, -1));
        addRequestToQueue(sscRequestData);
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void queryCLIP(int i) {
        int i2;
        ESsType eSsType = ESsType.OIP;
        if (isTerminalBasedService(eSsType, -1)) {
            ImsLog.d(this.mSlotId, "TB request");
            handleQueryClipTb(i);
            return;
        }
        if (!isServerBasedService(eSsType, -1)) {
            ImsLog.e(this.mSlotId, "Invalid service request");
            handleInvalidRequest(i, 0);
            return;
        }
        SscRequestData sscRequestData = new SscRequestData(i);
        if (SscXmlGov.getInstance(this.mSlotId).isXmlDataPresent()) {
            i2 = i;
        } else {
            i2 = i;
            sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, ESsType.NONE, 13201, i, 0));
        }
        sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, eSsType, 13206, i2, -1));
        addRequestToQueue(sscRequestData);
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void queryCOLR(int i) {
        int i2;
        ESsType eSsType = ESsType.TIR;
        if (isTerminalBasedService(eSsType, -1)) {
            ImsLog.d(this.mSlotId, "TB request");
            handleQueryColrTb(i);
            return;
        }
        if (!isServerBasedService(eSsType, -1)) {
            ImsLog.e(this.mSlotId, "Invalid service request");
            handleInvalidRequest(i, 0);
            return;
        }
        SscRequestData sscRequestData = new SscRequestData(i);
        if (SscXmlGov.getInstance(this.mSlotId).isXmlDataPresent()) {
            i2 = i;
        } else {
            i2 = i;
            sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, ESsType.NONE, 13201, i, 0));
        }
        sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, eSsType, 13207, i2, -1));
        addRequestToQueue(sscRequestData);
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void queryCOLP(int i) {
        int i2;
        ESsType eSsType = ESsType.TIP;
        if (isTerminalBasedService(eSsType, -1)) {
            ImsLog.d(this.mSlotId, "TB request");
            handleQueryColpTb(i);
            return;
        }
        if (!isServerBasedService(eSsType, -1)) {
            ImsLog.e(this.mSlotId, "Invalid service request");
            handleInvalidRequest(i, 0);
            return;
        }
        SscRequestData sscRequestData = new SscRequestData(i);
        if (SscXmlGov.getInstance(this.mSlotId).isXmlDataPresent()) {
            i2 = i;
        } else {
            i2 = i;
            sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, ESsType.NONE, 13201, i, 0));
        }
        sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, eSsType, 13208, i2, -1));
        addRequestToQueue(sscRequestData);
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void updateCallBarringWithPassword(int i, int i2, int i3, String[] strArr, int i4, String str) {
        ESsType eSsType;
        if (i2 == 2 || i2 == 3 || i2 == 4) {
            eSsType = ESsType.OCB;
        } else {
            eSsType = ESsType.ICB;
        }
        ESsType eSsType2 = eSsType;
        int i5 = i4 == 0 ? 1 : i4;
        if (isTerminalBasedService(eSsType2, i2)) {
            ImsLog.d(this.mSlotId, "TB request");
            handleUpdateCallBarringTb(i, i2, i5, i3);
            return;
        }
        if (!isServerBasedService(eSsType2, i2)) {
            ImsLog.e(this.mSlotId, "Invalid service request, condition : " + i2);
            handleInvalidRequest(i, 1);
            return;
        }
        if (i3 != 1 && i3 != 0) {
            ImsLog.e(this.mSlotId, "Invalid action : " + i3);
            handleInvalidRequest(i, 1);
            return;
        }
        SscRequestData sscRequestData = new SscRequestData(i);
        if (!SscXmlGov.getInstance(this.mSlotId).isXmlDataPresent()) {
            sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, ESsType.NONE, 13201, i, 0));
        }
        sscRequestData.offerSscData(new CbServiceUpdateData(this.mSlotId, eSsType2, 13211, i, i3, i2, strArr, i5, str));
        addRequestToQueue(sscRequestData);
    }

    /* JADX WARN: Code duplicated, block: B:34:0x008f  */
    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void updateCallForward(int i, int i2, int i3, String str, int i4, int i5) {
        int i6;
        int i7;
        int i8;
        ESsType eSsType = ESsType.CF;
        if (!isServerBasedService(eSsType, i3)) {
            ImsLog.e(this.mSlotId, "Invalid service request, condition : " + i3);
            handleInvalidRequest(i, 1);
            return;
        }
        int i9 = i2;
        if (i9 == 4 && !SscConfig.isCfActionErasureSupported(this.mSlotId)) {
            ImsLog.d(this.mSlotId, "isCfActionErasureSupported is false");
            i9 = 0;
        }
        if (i9 == 0) {
            i6 = i9;
            i7 = 0;
        } else if (i9 != 1 && i9 != 3) {
            if (i9 != 4) {
                ImsLog.e(this.mSlotId, "Invalid action");
                handleInvalidRequest(i, 1);
                return;
            }
            i6 = i9;
            i7 = 0;
        } else if (TextUtils.isEmpty(str)) {
            i7 = i5;
            i6 = 1;
        } else {
            i7 = i5;
            i6 = 3;
        }
        if (i7 <= 0) {
            i8 = i7;
        } else {
            if (i7 < 5 || i7 > 180) {
                ImsLog.e(this.mSlotId, "Invalid timer : " + i7);
                handleInvalidRequest(i, 1);
                return;
            }
            if (SscConfig.getCfnrTimerUpdateMethod(this.mSlotId) == 0) {
                ImsLog.d(this.mSlotId, "CFNR Timer is not supported");
                i8 = 0;
            } else {
                i8 = i7;
            }
        }
        SscRequestData sscRequestData = new SscRequestData(i);
        if (!SscXmlGov.getInstance(this.mSlotId).isXmlDataPresent()) {
            sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, ESsType.NONE, 13201, i, 0));
        }
        if (i3 == 0 || i3 == 1 || i3 == 2 || i3 == 3 || i3 == 6) {
            sscRequestData.offerSscData(new CfServiceUpdateData(this.mSlotId, eSsType, 13212, i, i6, i3, str, i8, i4));
        } else {
            int i10 = 3;
            while (i10 > 0) {
                int i11 = i6;
                sscRequestData.offerSscData(new CfServiceUpdateData(this.mSlotId, ESsType.CF, 13212, i, i11, i10, str, i8, i4));
                i10--;
                i6 = i11;
            }
            int i12 = i6;
            int i13 = i8;
            if (i3 == 4) {
                sscRequestData.offerSscData(new CfServiceUpdateData(this.mSlotId, ESsType.CF, 13212, i, i12, 0, str, i13, i4));
            }
        }
        addRequestToQueue(sscRequestData);
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void updateCallWaiting(int i, boolean z, int i2) {
        int i3;
        ESsType eSsType = ESsType.CW;
        if (!isServerBasedService(eSsType, -1)) {
            handleInvalidRequest(i, 1);
            return;
        }
        SscRequestData sscRequestData = new SscRequestData(i);
        if (SscXmlGov.getInstance(this.mSlotId).isXmlDataPresent()) {
            i3 = i;
        } else {
            i3 = i;
            sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, ESsType.NONE, 13201, i, 0));
        }
        sscRequestData.offerSscData(new CwServiceData(this.mSlotId, eSsType, 13213, i3, z ? 1 : 0));
        addRequestToQueue(sscRequestData);
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void updateCLIR(int i, int i2) {
        ESsType eSsType = ESsType.OIR;
        if (isTerminalBasedService(eSsType, -1)) {
            ImsLog.d(this.mSlotId, "TB request");
            handleUpdateClirTb(i, i2);
            return;
        }
        if (!isServerBasedService(eSsType, -1)) {
            ImsLog.e(this.mSlotId, "Invalid service request");
            handleInvalidRequest(i, 1);
        } else {
            if (i2 == 0 && SscConfig.isLocalUpdateRequiredForOir(this.mSlotId)) {
                ImsLog.d(this.mSlotId, "update Network Default OIR, but no request to network");
                handleUpdateClirTb(i, i2);
                return;
            }
            SscRequestData sscRequestData = new SscRequestData(i);
            if (!SscXmlGov.getInstance(this.mSlotId).isXmlDataPresent()) {
                sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, ESsType.NONE, 13201, i, 0));
            }
            sscRequestData.offerSscData(new OirServiceData(this.mSlotId, eSsType, 13214, i, i2, 0, 0));
            addRequestToQueue(sscRequestData);
        }
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void updateCLIP(int i, boolean z) {
        int i2;
        ESsType eSsType = ESsType.OIP;
        if (isTerminalBasedService(eSsType, -1)) {
            ImsLog.d(this.mSlotId, "TB request");
            handleUpdateClipTb(i, z);
            return;
        }
        if (!isServerBasedService(eSsType, -1)) {
            ImsLog.e(this.mSlotId, "Invalid service request");
            handleInvalidRequest(i, 1);
            return;
        }
        SscRequestData sscRequestData = new SscRequestData(i);
        if (SscXmlGov.getInstance(this.mSlotId).isXmlDataPresent()) {
            i2 = i;
        } else {
            i2 = i;
            sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, ESsType.NONE, 13201, i, 0));
        }
        sscRequestData.offerSscData(new OipServiceData(this.mSlotId, eSsType, 13215, i2, z ? 1 : 0));
        addRequestToQueue(sscRequestData);
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void updateCOLR(int i, int i2) {
        ESsType eSsType = ESsType.TIR;
        if (isTerminalBasedService(eSsType, -1)) {
            ImsLog.d(this.mSlotId, "TB request");
            handleUpdateColrTb(i, i2);
        } else {
            if (!isServerBasedService(eSsType, -1)) {
                ImsLog.e(this.mSlotId, "Invalid service request");
                handleInvalidRequest(i, 1);
                return;
            }
            SscRequestData sscRequestData = new SscRequestData(i);
            if (!SscXmlGov.getInstance(this.mSlotId).isXmlDataPresent()) {
                sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, ESsType.NONE, 13201, i, 0));
            }
            sscRequestData.offerSscData(new TirServiceData(this.mSlotId, eSsType, 13216, i, i2, 0));
            addRequestToQueue(sscRequestData);
        }
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void updateCOLP(int i, boolean z) {
        int i2;
        ESsType eSsType = ESsType.TIP;
        if (isTerminalBasedService(eSsType, -1)) {
            ImsLog.d(this.mSlotId, "TB request");
            handleUpdateColpTb(i, z);
            return;
        }
        if (!isServerBasedService(eSsType, -1)) {
            ImsLog.e(this.mSlotId, "Invalid service request");
            handleInvalidRequest(i, 1);
            return;
        }
        SscRequestData sscRequestData = new SscRequestData(i);
        if (SscXmlGov.getInstance(this.mSlotId).isXmlDataPresent()) {
            i2 = i;
        } else {
            i2 = i;
            sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, ESsType.NONE, 13201, i, 0));
        }
        sscRequestData.offerSscData(new TipServiceData(this.mSlotId, eSsType, 13217, i2, z ? 1 : 0));
        addRequestToQueue(sscRequestData);
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void addTbSscChangeListener(final IUtInterface.TerminalBasedSupplementaryServiceConfigurationChangeListener terminalBasedSupplementaryServiceConfigurationChangeListener) {
        this.mTbSscChangeListeners.add(terminalBasedSupplementaryServiceConfigurationChangeListener);
        postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.ssc.SscServiceImpl$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$addTbSscChangeListener$2(terminalBasedSupplementaryServiceConfigurationChangeListener);
            }
        });
    }

    @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface
    public void removeTbSscChangeListener(IUtInterface.TerminalBasedSupplementaryServiceConfigurationChangeListener terminalBasedSupplementaryServiceConfigurationChangeListener) {
        this.mTbSscChangeListeners.remove(terminalBasedSupplementaryServiceConfigurationChangeListener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: notifyTbSscStatus, reason: merged with bridge method [inline-methods] */
    public void lambda$addTbSscChangeListener$2(IUtInterface.TerminalBasedSupplementaryServiceConfigurationChangeListener terminalBasedSupplementaryServiceConfigurationChangeListener) {
        ArrayList arrayList = new ArrayList();
        Iterator it = TERMINAL_BASED_SERVICE_LIST.iterator();
        while (it.hasNext()) {
            int iIntValue = ((Integer) it.next()).intValue();
            if (SscConfig.isTerminalBasedService(this.mSlotId, iIntValue)) {
                switch (iIntValue) {
                    case 8:
                        int iQueryOip = this.mSscPreferenceHelper.queryOip();
                        if (iQueryOip != -1) {
                            arrayList.add(new IUtInterface.OipData(iQueryOip));
                        }
                        break;
                    case 9:
                        int iQueryTip = this.mSscPreferenceHelper.queryTip();
                        if (iQueryTip != -1) {
                            arrayList.add(new IUtInterface.TipData(iQueryTip));
                        }
                        break;
                    case 10:
                        int iQueryOir = this.mSscPreferenceHelper.queryOir();
                        if (iQueryOir != -1) {
                            arrayList.add(new IUtInterface.OirData(iQueryOir == 1 ? 1 : 0));
                        }
                        break;
                    case 11:
                        int iQueryTir = this.mSscPreferenceHelper.queryTir();
                        if (iQueryTir != -1) {
                            arrayList.add(new IUtInterface.TirData(iQueryTir == 1 ? 1 : 0));
                        }
                        break;
                    case 12:
                    case 13:
                    case 17:
                    default:
                        ImsLog.e(this.mSlotId, "Invalid service type : " + iIntValue);
                        break;
                    case 14:
                    case 15:
                    case 16:
                    case 18:
                    case 19:
                    case 20:
                        int conditionFromSsType = SscUtils.getConditionFromSsType(iIntValue);
                        Iterator it2 = SERVICE_CLASS_LIST.iterator();
                        while (it2.hasNext()) {
                            int iIntValue2 = ((Integer) it2.next()).intValue();
                            int iQueryCb = this.mSscPreferenceHelper.queryCb(conditionFromSsType, iIntValue2);
                            if (iQueryCb != -1) {
                                arrayList.add(new IUtInterface.CbData(conditionFromSsType, iIntValue2, iQueryCb));
                            }
                        }
                        break;
                }
            }
        }
        if (arrayList.isEmpty()) {
            return;
        }
        terminalBasedSupplementaryServiceConfigurationChangeListener.onSupplementaryServiceConfigurationChanged(arrayList);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startTransaction(SscData sscData) {
        if (sscData instanceof SscServiceQueryData) {
            SscTransaction sscTransaction = this.mSscTransactionFactory.getSscTransaction(sscData.getSlotId(), this.mSscCallbackHandler);
            this.mSscTransaction = sscTransaction;
            sscTransaction.startGetTransaction((SscServiceQueryData) sscData);
        } else if (sscData instanceof SscServiceData) {
            SscTransaction sscTransaction2 = this.mSscTransactionFactory.getSscTransaction(sscData.getSlotId(), this.mSscCallbackHandler);
            this.mSscTransaction = sscTransaction2;
            sscTransaction2.startPutTransaction((SscServiceData) sscData);
        } else {
            ImsLog.e(this.mSlotId, "Invalid Request Type");
            postFailResponseMessage(sscData);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processQueueData() {
        SscRequestData sscRequestData = (SscRequestData) this.mSscRequestQueue.peekFirst();
        if (sscRequestData == null) {
            return;
        }
        SscData sscDataPeakSscData = sscRequestData.peakSscData();
        if (sscDataPeakSscData == null) {
            this.mSscRequestQueue.pollFirst();
            processQueueData();
            return;
        }
        if (!SscServiceStateAgent.getInstance().isUtAvailable(this.mSlotId)) {
            ImsLog.w(this.mSlotId, "Clear pending data due to Ut is not available");
            postFailResponseMessage(sscDataPeakSscData);
        } else if (sscDataPeakSscData.getSsType() != ESsType.NONE && !SscXmlGov.getInstance(this.mSlotId).isXmlDataPresent()) {
            ImsLog.w(this.mSlotId, "Clear pending data due to entire query failed");
            postFailResponseMessage(sscDataPeakSscData);
        } else {
            adjustEvent(sscDataPeakSscData);
            this.mSscRequestHandler.sendMessage(Message.obtain(this.mSscRequestHandler, 1001, sscDataPeakSscData));
        }
    }

    private void addRequestToQueue(SscRequestData sscRequestData) {
        this.mSscRequestQueue.offerLast(sscRequestData);
        if (this.mSscRequestQueue.size() > 1) {
            ImsLog.d(this.mSlotId, "Queueing...");
        } else {
            processQueueData();
        }
    }

    private void postFailResponseMessage(SscData sscData) {
        this.mSscCallbackHandler.sendMessage(Message.obtain(this.mSscCallbackHandler, sscData.getEventNumber(), new SscRequestResult(sscData.getSlotId(), sscData.getTransactionId(), 0, 0, -1)));
    }

    private void adjustEvent(SscData sscData) {
        if (SscConfig.insertNewRule(sscData.getSlotId())) {
            if (sscData.getEventNumber() == 13211 || sscData.getEventNumber() == 13212) {
                SscServiceData sscServiceData = (SscServiceData) sscData;
                if (sscData.getEventNumber() == 13212 && sscServiceData.getCondition() == 10) {
                    return;
                }
                if (SscXmlFormat.getRuleId(sscServiceData.getSlotId(), sscServiceData.getServiceClass() == 80 ? 1 : 0, sscServiceData.getSsType().getSsName(), sscServiceData.getCondition()) != null) {
                    return;
                }
                if (sscData.getEventNumber() == 13211) {
                    ImsLog.w(this.mSlotId, "Need to insert new rule ID for CB");
                    sscData.setEventNumber(13221);
                } else if (sscData.getEventNumber() == 13212) {
                    ImsLog.w(this.mSlotId, "Need to insert new rule ID for CF");
                    sscData.setEventNumber(13222);
                }
            }
        }
    }

    private void handleQueryCallBarringTb(final int i, int i2, int i3) {
        if (this.mUtListener == null) {
            return;
        }
        int iQueryCb = this.mSscPreferenceHelper.queryCb(i2, i3);
        if (iQueryCb == -1) {
            iQueryCb = 0;
        }
        final ImsSsInfo[] imsSsInfoArr = {new ImsSsInfo.Builder(iQueryCb).build()};
        postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.ssc.SscServiceImpl$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$handleQueryCallBarringTb$3(i, imsSsInfoArr);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleQueryCallBarringTb$3(int i, ImsSsInfo[] imsSsInfoArr) {
        this.mUtListener.utConfigurationCallBarringQueried(i, imsSsInfoArr);
    }

    private void handleQueryClirTb(final int i) {
        int i2;
        if (this.mUtListener == null) {
            return;
        }
        int iQueryOir = this.mSscPreferenceHelper.queryOir();
        final int i3 = iQueryOir == -1 ? 0 : iQueryOir;
        if (i3 == 0 && SscConfig.isNetworkQueryForTbOirNetworkDefault(this.mSlotId)) {
            SscRequestData sscRequestData = new SscRequestData(i);
            if (SscXmlGov.getInstance(this.mSlotId).isXmlDataPresent()) {
                i2 = i;
            } else {
                i2 = i;
                sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, ESsType.NONE, 13201, i, 0));
            }
            sscRequestData.offerSscData(new SscServiceQueryData(this.mSlotId, ESsType.OIR, 13223, i2, -1));
            addRequestToQueue(sscRequestData);
            return;
        }
        final int i4 = (i3 == 0 || i3 != 1) ? 4 : 3;
        final int i5 = i4 == 3 ? 1 : 0;
        postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.ssc.SscServiceImpl$$ExternalSyntheticLambda10
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$handleQueryClirTb$4(i, i5, i4, i3);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleQueryClirTb$4(int i, int i2, int i3, int i4) {
        this.mUtListener.lineIdentificationSupplementaryServiceResponse(i, new ImsSsInfo.Builder(i2).setClirInterrogationStatus(i3).setClirOutgoingState(i4).build());
    }

    private void handleQueryClipTb(final int i) {
        if (this.mUtListener == null) {
            return;
        }
        final int iQueryOip = this.mSscPreferenceHelper.queryOip();
        if (iQueryOip == -1) {
            iQueryOip = 0;
        }
        postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.ssc.SscServiceImpl$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$handleQueryClipTb$5(i, iQueryOip);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleQueryClipTb$5(int i, int i2) {
        this.mUtListener.lineIdentificationSupplementaryServiceResponse(i, new ImsSsInfo.Builder(i2).build());
    }

    private void handleQueryColrTb(final int i) {
        if (this.mUtListener == null) {
            return;
        }
        final int iQueryTir = this.mSscPreferenceHelper.queryTir();
        if (iQueryTir == -1) {
            iQueryTir = 0;
        }
        final int i2 = iQueryTir == 1 ? 1 : 0;
        postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.ssc.SscServiceImpl$$ExternalSyntheticLambda15
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$handleQueryColrTb$6(i, i2, iQueryTir);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleQueryColrTb$6(int i, int i2, int i3) {
        this.mUtListener.lineIdentificationSupplementaryServiceResponse(i, new ImsSsInfo.Builder(i2).setProvisionStatus(i3).build());
    }

    private void handleQueryColpTb(final int i) {
        if (this.mUtListener == null) {
            return;
        }
        final int iQueryTip = this.mSscPreferenceHelper.queryTip();
        if (iQueryTip == -1) {
            iQueryTip = 0;
        }
        postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.ssc.SscServiceImpl$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$handleQueryColpTb$7(i, iQueryTip);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleQueryColpTb$7(int i, int i2) {
        this.mUtListener.lineIdentificationSupplementaryServiceResponse(i, new ImsSsInfo.Builder(i2).build());
    }

    private void handleUpdateCallBarringTb(final int i, final int i2, final int i3, int i4) {
        if (this.mUtListener == null) {
            return;
        }
        final int i5 = (i4 == 1 || i4 == 3) ? 1 : 0;
        if (this.mSscPreferenceHelper.updateCb(i2, i3, i5)) {
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.ssc.SscServiceImpl$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$handleUpdateCallBarringTb$8(i, i2, i3, i5);
                }
            });
        } else {
            ImsLog.w(this.mSlotId, "ImsReasonInfo.CODE_LOCAL_INTERNAL_ERROR");
            sendErrorResponse(i, 1, 103);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleUpdateCallBarringTb$8(int i, int i2, int i3, int i4) {
        this.mUtListener.utConfigurationUpdated(i);
        notifyTbSscChanged(Collections.singletonList(new IUtInterface.CbData(i2, i3, i4)));
    }

    private void handleUpdateClirTb(final int i, int i2) {
        if (this.mUtListener == null) {
            return;
        }
        boolean zUpdateOir = this.mSscPreferenceHelper.updateOir(i2);
        int i3 = this.mSlotId;
        if (zUpdateOir) {
            if (SscConfig.isSyncWithCsForTbSs(i3)) {
                if (isCsVoiceNetworkRegistered()) {
                    ImsLog.d(this.mSlotId, "Sync CLIR");
                    final ImsReasonInfo imsReasonInfo = new ImsReasonInfo(146, 0, null);
                    postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.ssc.SscServiceImpl$$ExternalSyntheticLambda11
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$handleUpdateClirTb$9(i, imsReasonInfo);
                        }
                    });
                } else {
                    postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.ssc.SscServiceImpl$$ExternalSyntheticLambda12
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$handleUpdateClirTb$10(i);
                        }
                    });
                }
            } else {
                postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.ssc.SscServiceImpl$$ExternalSyntheticLambda13
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$handleUpdateClirTb$11(i);
                    }
                });
            }
            final int i4 = i2 != 1 ? 0 : 1;
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.ssc.SscServiceImpl$$ExternalSyntheticLambda14
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$handleUpdateClirTb$12(i4);
                }
            });
            return;
        }
        ImsLog.w(i3, "ImsReasonInfo.CODE_LOCAL_INTERNAL_ERROR");
        sendErrorResponse(i, 1, 103);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleUpdateClirTb$9(int i, ImsReasonInfo imsReasonInfo) {
        this.mUtListener.utConfigurationUpdateFailed(i, imsReasonInfo);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleUpdateClirTb$10(int i) {
        this.mUtListener.utConfigurationUpdated(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleUpdateClirTb$11(int i) {
        this.mUtListener.utConfigurationUpdated(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleUpdateClirTb$12(int i) {
        notifyTbSscChanged(Collections.singletonList(new IUtInterface.OirData(i)));
    }

    private void handleUpdateClipTb(final int i, boolean z) {
        if (this.mUtListener == null) {
            return;
        }
        if (this.mSscPreferenceHelper.updateOip(z ? 1 : 0)) {
            final int i2 = z ? 1 : 0;
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.ssc.SscServiceImpl$$ExternalSyntheticLambda9
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$handleUpdateClipTb$13(i, i2);
                }
            });
        } else {
            ImsLog.w(this.mSlotId, "ImsReasonInfo.CODE_LOCAL_INTERNAL_ERROR");
            sendErrorResponse(i, 1, 103);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleUpdateClipTb$13(int i, int i2) {
        this.mUtListener.utConfigurationUpdated(i);
        notifyTbSscChanged(Collections.singletonList(new IUtInterface.OipData(i2)));
    }

    private void handleUpdateColrTb(final int i, int i2) {
        if (this.mUtListener == null) {
            return;
        }
        if (this.mSscPreferenceHelper.updateTir(i2)) {
            final int i3 = i2 != 1 ? 0 : 1;
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.ssc.SscServiceImpl$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$handleUpdateColrTb$14(i, i3);
                }
            });
        } else {
            ImsLog.w(this.mSlotId, "ImsReasonInfo.CODE_LOCAL_INTERNAL_ERROR");
            sendErrorResponse(i, 1, 103);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleUpdateColrTb$14(int i, int i2) {
        this.mUtListener.utConfigurationUpdated(i);
        notifyTbSscChanged(Collections.singletonList(new IUtInterface.TirData(i2)));
    }

    private void handleUpdateColpTb(final int i, boolean z) {
        if (this.mUtListener == null) {
            return;
        }
        if (this.mSscPreferenceHelper.updateTip(z ? 1 : 0)) {
            final int i2 = z ? 1 : 0;
            postAndRunTask(new Runnable() { // from class: com.android.imsstack.enabler.ssc.SscServiceImpl$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$handleUpdateColpTb$15(i, i2);
                }
            });
        } else {
            ImsLog.w(this.mSlotId, "ImsReasonInfo.CODE_LOCAL_INTERNAL_ERROR");
            sendErrorResponse(i, 1, 103);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleUpdateColpTb$15(int i, int i2) {
        this.mUtListener.utConfigurationUpdated(i);
        notifyTbSscChanged(Collections.singletonList(new IUtInterface.TipData(i2)));
    }

    private void notifyTbSscChanged(List list) {
        Iterator it = this.mTbSscChangeListeners.iterator();
        while (it.hasNext()) {
            ((IUtInterface.TerminalBasedSupplementaryServiceConfigurationChangeListener) it.next()).onSupplementaryServiceConfigurationChanged(list);
        }
    }

    private boolean isServerBasedService(ESsType eSsType, int i) {
        int supplementaryServiceTypeForCarrierConfig = SscUtils.getSupplementaryServiceTypeForCarrierConfig(eSsType, i);
        if (supplementaryServiceTypeForCarrierConfig == -1) {
            return false;
        }
        return SscConfig.isServerBasedService(this.mSlotId, supplementaryServiceTypeForCarrierConfig);
    }

    private boolean isTerminalBasedService(ESsType eSsType, int i) {
        int supplementaryServiceTypeForCarrierConfig = SscUtils.getSupplementaryServiceTypeForCarrierConfig(eSsType, i);
        if (supplementaryServiceTypeForCarrierConfig == -1) {
            return false;
        }
        return SscConfig.isTerminalBasedService(this.mSlotId, supplementaryServiceTypeForCarrierConfig);
    }

    private boolean isTbSsEnabled() {
        int[] terminalBasedServices = SscConfig.getTerminalBasedServices(this.mSlotId);
        if (terminalBasedServices == null) {
            return false;
        }
        return !Collections.disjoint(Arrays.stream(terminalBasedServices).boxed().toList(), TERMINAL_BASED_SERVICE_LIST);
    }

    private boolean isCsVoiceNetworkRegistered() {
        PhoneStateInterface phoneStateInterface = (PhoneStateInterface) AgentFactory.getInstance().getAgent(PhoneStateInterface.class, this.mSlotId);
        if (phoneStateInterface == null) {
            return false;
        }
        int csNetworkRegistrationState = phoneStateInterface.getCsNetworkRegistrationState();
        return csNetworkRegistrationState == 5 || csNetworkRegistrationState == 1;
    }

    final class SscRequestHandler extends Handler {
        private SscRequestHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            SscServiceImpl sscServiceImpl = SscServiceImpl.this;
            if (message == null) {
                ImsLog.e(sscServiceImpl.mSlotId, "Message is null");
                return;
            }
            ImsLog.d(sscServiceImpl.mSlotId, "Message : " + message.what);
            if (message.what == 1001) {
                SscData sscData = (SscData) message.obj;
                if (sscData != null) {
                    SscServiceImpl.this.startTransaction(sscData);
                    return;
                }
                return;
            }
            ImsLog.w(SscServiceImpl.this.mSlotId, "Invalid Message");
        }
    }

    final class SscCallbackHandler extends Handler {
        private SscCallbackHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            SscServiceImpl sscServiceImpl = SscServiceImpl.this;
            if (message == null) {
                ImsLog.e(sscServiceImpl.mSlotId, "Message is null");
                return;
            }
            ImsLog.d(sscServiceImpl.mSlotId, "Message : " + message.what);
            SscRequestResult sscRequestResult = (SscRequestResult) message.obj;
            SscServiceImpl sscServiceImpl2 = SscServiceImpl.this;
            if (sscRequestResult == null) {
                ImsLog.e(sscServiceImpl2.mSlotId, "SscRequestResult is null");
                return;
            }
            SscRequestData sscRequestData = (SscRequestData) sscServiceImpl2.mSscRequestQueue.peekFirst();
            if (sscRequestData == null) {
                ImsLog.e(SscServiceImpl.this.mSlotId, "no request in queue");
                return;
            }
            if (sscRequestData.getTransactionId() != sscRequestResult.getTransactionId()) {
                ImsLog.e(SscServiceImpl.this.mSlotId, "invalid transaction : " + sscRequestResult.getTransactionId());
                return;
            }
            int resultState = sscRequestResult.getResultState();
            if (resultState == 0) {
                if (sscRequestResult.getCode() == 412 && handlePreconditionFailure(sscRequestData)) {
                    ImsLog.d(SscServiceImpl.this.mSlotId, "handlePreconditionFailure");
                    return;
                } else if (handleRetryWhenFailure(sscRequestData)) {
                    ImsLog.d(SscServiceImpl.this.mSlotId, "Need to retry. retryCount = " + sscRequestData.getRetryCount());
                    return;
                }
            }
            int eventNumber = message.what;
            if (resultState == 1) {
                if (eventNumber == 13214 && SscConfig.isLocalUpdateRequiredForOir(SscServiceImpl.this.mSlotId)) {
                    if (!SscServiceImpl.this.mSscPreferenceHelper.updateOir(((OirServiceData) sscRequestData.peakSscData()).getState())) {
                        ImsLog.e(SscServiceImpl.this.mSlotId, "local update error");
                    }
                }
                if (handleAdditionalRequestWhenSuccess(sscRequestData)) {
                    ImsLog.d(SscServiceImpl.this.mSlotId, "Need to send additional request");
                    return;
                }
            }
            if (eventNumber == 13201 && resultState == 0) {
                sscRequestData.pollSscData();
                SscData sscDataPeakSscData = sscRequestData.peakSscData();
                if (sscDataPeakSscData != null) {
                    eventNumber = sscDataPeakSscData.getEventNumber();
                }
            }
            notifyRequestResult(eventNumber, sscRequestResult.getTransactionId(), resultState, sscRequestResult.getSscServiceData());
            if (SscServiceImpl.this.mSscTransaction != null) {
                SscServiceImpl.this.mSscTransaction.close();
                SscServiceImpl.this.mSscTransaction = null;
            }
            SscServiceImpl.this.mSscRequestQueue.pollFirst();
            SscServiceImpl.this.processQueueData();
        }

        private boolean handlePreconditionFailure(SscRequestData sscRequestData) {
            SscXmlGov.getInstance(SscServiceImpl.this.mSlotId).clear();
            SscXmlGov.getInstance(SscServiceImpl.this.mSlotId).init();
            if (sscRequestData.getPreconditionFailedCount() > 0) {
                return false;
            }
            sscRequestData.increasePreconditionFailedCount();
            sscRequestData.offerSscDataFirst(new SscServiceQueryData(SscServiceImpl.this.mSlotId, ESsType.NONE, 13201, sscRequestData.getTransactionId(), 0));
            SscServiceImpl.this.processQueueData();
            return true;
        }

        private boolean handleRetryWhenFailure(SscRequestData sscRequestData) {
            if (sscRequestData.getRetryCount() >= SscConfig.getMaxRetryCount(SscServiceImpl.this.mSlotId)) {
                return false;
            }
            sscRequestData.increaseRetryCount();
            SscServiceImpl.this.processQueueData();
            return true;
        }

        private boolean handleAdditionalRequestWhenSuccess(SscRequestData sscRequestData) {
            SscData sscDataPollSscData = sscRequestData.pollSscData();
            if (sscDataPollSscData instanceof CfServiceUpdateData) {
                CfServiceUpdateData cfServiceUpdateData = (CfServiceUpdateData) sscDataPollSscData;
                if (cfServiceUpdateData.getCondition() == 3) {
                    if (SscXmlFormat.getCfnlExist(SscServiceImpl.this.mSlotId)) {
                        sscRequestData.offerSscDataFirst(new CfServiceUpdateData(SscServiceImpl.this.mSlotId, ESsType.CF, 13212, cfServiceUpdateData.getTransactionId(), cfServiceUpdateData.getState(), 6, cfServiceUpdateData.getForwardToNumber(), cfServiceUpdateData.getReplyTimer(), cfServiceUpdateData.getServiceClass()));
                    }
                } else if (cfServiceUpdateData.getCondition() == 2 && !SscXmlFormat.getIsNoReplyTimerInRule(SscServiceImpl.this.mSlotId) && cfServiceUpdateData.getReplyTimer() > 0) {
                    sscRequestData.offerSscDataFirst(new CfServiceUpdateData(SscServiceImpl.this.mSlotId, ESsType.CF, 13212, cfServiceUpdateData.getTransactionId(), cfServiceUpdateData.getState(), 10, cfServiceUpdateData.getForwardToNumber(), cfServiceUpdateData.getReplyTimer(), cfServiceUpdateData.getServiceClass()));
                }
            }
            if (sscRequestData.peakSscData() == null) {
                return false;
            }
            if (SscUtils.isHttpPutEvent(sscDataPollSscData.getEventNumber())) {
                sscRequestData.resetPreconditionFailedCount();
            }
            SscServiceImpl.this.processQueueData();
            return true;
        }

        private void notifyRequestResult(int i, int i2, int i3, SscServiceData sscServiceData) {
            ImsLog.d(SscServiceImpl.this.mSlotId, "eventNum : " + i + ", tId : " + i2);
            try {
                switch (i) {
                    case 13201:
                        break;
                    case 13202:
                    case 13203:
                    case 13204:
                    case 13205:
                    case 13206:
                    case 13207:
                    case 13208:
                    case 13223:
                        if (i3 == 0) {
                            onConfigurationQueryFailed(i2, sscServiceData);
                        } else if (i3 == 1) {
                            onConfigurationQueried(i2, sscServiceData);
                        }
                        break;
                    case 13209:
                    case 13210:
                    case 13218:
                    case 13219:
                    case 13220:
                    default:
                        ImsLog.e(SscServiceImpl.this.mSlotId, "Invalid Message");
                        break;
                    case 13211:
                    case 13212:
                    case 13213:
                    case 13214:
                    case 13215:
                    case 13216:
                    case 13217:
                    case 13221:
                    case 13222:
                        if (i3 == 0) {
                            onConfigurationUpdateFailed(i2, sscServiceData);
                        } else if (i3 == 1) {
                            onConfigurationUpdated(i2);
                        }
                        break;
                }
            } catch (Exception e) {
                ImsLog.e(e.toString());
                e.printStackTrace();
            }
        }

        private void onConfigurationUpdated(int i) {
            IUtListener iUtListener = SscServiceImpl.this.mUtListener;
            SscServiceImpl sscServiceImpl = SscServiceImpl.this;
            if (iUtListener == null) {
                ImsLog.d(sscServiceImpl.mSlotId, "IUtListener is null");
            } else {
                sscServiceImpl.mUtListener.utConfigurationUpdated(i);
            }
        }

        private void onConfigurationUpdateFailed(int i, SscServiceData sscServiceData) {
            if (SscServiceImpl.this.mUtListener == null) {
                ImsLog.d(SscServiceImpl.this.mSlotId, "IUtListener is null");
            } else {
                SscServiceImpl.this.mUtListener.utConfigurationUpdateFailed(i, createImsReasonInfo(sscServiceData));
            }
        }

        private void onConfigurationQueried(int i, SscServiceData sscServiceData) {
            if (SscServiceImpl.this.mUtListener == null) {
                ImsLog.d(SscServiceImpl.this.mSlotId, "IUtListener is null");
            }
            if (sscServiceData == null) {
                ImsLog.e(SscServiceImpl.this.mSlotId, "SscServiceData is null");
                return;
            }
            switch (AnonymousClass1.$SwitchMap$com$android$imsstack$enabler$ssc$ESsType[sscServiceData.getSsType().ordinal()]) {
                case 1:
                case 2:
                    ImsSsInfo[] imsSsInfoArrCreateCallBarringInfo = createCallBarringInfo(sscServiceData);
                    if (imsSsInfoArrCreateCallBarringInfo == null) {
                        SscServiceImpl.this.mUtListener.utConfigurationQueryFailed(i, new ImsReasonInfo(803, 0, null));
                    } else {
                        SscServiceImpl.this.mUtListener.utConfigurationCallBarringQueried(i, imsSsInfoArrCreateCallBarringInfo);
                    }
                    break;
                case 3:
                    SscServiceImpl.this.mUtListener.utConfigurationCallForwardQueried(i, createCallForwardInfo(sscServiceData));
                    break;
                case 4:
                    SscServiceImpl.this.mUtListener.utConfigurationCallWaitingQueried(i, createCallWaitingInfo(sscServiceData));
                    break;
                case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                case 6:
                case 7:
                case 8:
                    SscServiceImpl.this.mUtListener.lineIdentificationSupplementaryServiceResponse(i, createLineIdentificationInfo(sscServiceData));
                    break;
                default:
                    ImsLog.e(SscServiceImpl.this.mSlotId, "Invalid SscServiceData");
                    break;
            }
        }

        private void onConfigurationQueryFailed(int i, SscServiceData sscServiceData) {
            if (SscServiceImpl.this.mUtListener == null) {
                ImsLog.d(SscServiceImpl.this.mSlotId, "IUtListener is null");
            } else {
                SscServiceImpl.this.mUtListener.utConfigurationQueryFailed(i, createImsReasonInfo(sscServiceData));
            }
        }

        private ImsSsInfo[] createCallBarringInfo(SscServiceData sscServiceData) {
            ImsLog.d(SscServiceImpl.this.mSlotId, "");
            if (sscServiceData == null) {
                ImsLog.e(SscServiceImpl.this.mSlotId, "SscServiceData is null");
                return null;
            }
            if (sscServiceData.getSsType() != ESsType.OCB && sscServiceData.getSsType() != ESsType.ICB) {
                ImsLog.e(SscServiceImpl.this.mSlotId, "Invalid SsType");
                return null;
            }
            CbServiceData cbServiceData = (CbServiceData) sscServiceData;
            if (cbServiceData.getRuleSet() == null || cbServiceData.getRuleSet().size() <= 0) {
                ImsLog.e(SscServiceImpl.this.mSlotId, "CB ruleset is null or empty");
                if (SscConfig.insertNewRule(SscServiceImpl.this.mSlotId)) {
                    return new ImsSsInfo[]{new ImsSsInfo.Builder(0).build()};
                }
                return null;
            }
            int size = cbServiceData.getRuleSet().size();
            ImsSsInfo[] imsSsInfoArr = new ImsSsInfo[size];
            for (int i = 0; i < size; i++) {
                ImsSsInfo imsSsInfoBuild = new ImsSsInfo.Builder(((SscRuleData) cbServiceData.getRuleSet().get(i)).getState()).build();
                imsSsInfoArr[i] = imsSsInfoBuild;
                ImsLog.d(imsSsInfoBuild.toString());
            }
            return imsSsInfoArr;
        }

        private ImsCallForwardInfo[] createCallForwardInfo(SscServiceData sscServiceData) {
            String str;
            int i;
            ImsLog.d(SscServiceImpl.this.mSlotId, "");
            if (sscServiceData.getSsType() != ESsType.CF) {
                ImsLog.e(SscServiceImpl.this.mSlotId, "Invalid SStype");
                return null;
            }
            CfServiceData cfServiceData = (CfServiceData) sscServiceData;
            if (cfServiceData.getRuleSet() == null || cfServiceData.getRuleSet().size() <= 0) {
                ImsLog.e(SscServiceImpl.this.mSlotId, "CF ruleset is null or empty");
                return new ImsCallForwardInfo[]{new ImsCallForwardInfo(cfServiceData.getCondition(), 0, 129, 0, "", 0)};
            }
            int size = cfServiceData.getRuleSet().size();
            ImsCallForwardInfo[] imsCallForwardInfoArr = new ImsCallForwardInfo[size];
            for (int i2 = 0; i2 < size; i2++) {
                SscRuleData sscRuleData = (SscRuleData) cfServiceData.getRuleSet().get(i2);
                int ssCondition = sscRuleData.getSsCondition();
                int state = sscRuleData.getState();
                int serviceClass = sscRuleData.getServiceClass();
                String forwardToNumber = sscRuleData.getForwardToNumber();
                if (TextUtils.isEmpty(forwardToNumber)) {
                    str = "";
                    i = 0;
                } else {
                    str = forwardToNumber;
                    i = state;
                }
                ImsCallForwardInfo imsCallForwardInfo = new ImsCallForwardInfo(ssCondition, i, str.startsWith("+") ? 145 : 129, serviceClass, str, sscRuleData.getSsCondition() == 2 ? cfServiceData.getNoReplyTimer() : -1);
                imsCallForwardInfoArr[i2] = imsCallForwardInfo;
                ImsLog.d(imsCallForwardInfo.toString());
            }
            return imsCallForwardInfoArr;
        }

        private ImsSsInfo[] createCallWaitingInfo(SscServiceData sscServiceData) {
            if (sscServiceData.getSsType() != ESsType.CW) {
                ImsLog.e(SscServiceImpl.this.mSlotId, "Invalid SStype");
                return null;
            }
            return new ImsSsInfo[]{new ImsSsInfo.Builder(sscServiceData.getState()).build()};
        }

        private ImsSsInfo createLineIdentificationInfo(SscServiceData sscServiceData) {
            if (sscServiceData.getSsType() == ESsType.OIR) {
                OirServiceData oirServiceData = (OirServiceData) sscServiceData;
                if (sscServiceData.getEventNumber() == 13223) {
                    return new ImsSsInfo.Builder(oirServiceData.getState()).setClirInterrogationStatus(oirServiceData.getProvisionStatus()).setClirOutgoingState(0).build();
                }
                if (SscConfig.isLocalUpdateRequiredForOir(SscServiceImpl.this.mSlotId)) {
                    int iQueryOir = SscServiceImpl.this.mSscPreferenceHelper.queryOir();
                    if (iQueryOir != 0) {
                        iQueryOir = oirServiceData.getOutgoingState();
                    }
                    return new ImsSsInfo.Builder(oirServiceData.getState()).setClirInterrogationStatus(oirServiceData.getProvisionStatus()).setClirOutgoingState(iQueryOir).build();
                }
                return new ImsSsInfo.Builder(oirServiceData.getState()).setClirInterrogationStatus(oirServiceData.getProvisionStatus()).setClirOutgoingState(oirServiceData.getOutgoingState()).build();
            }
            if (sscServiceData.getSsType() == ESsType.TIR) {
                TirServiceData tirServiceData = (TirServiceData) sscServiceData;
                return new ImsSsInfo.Builder(tirServiceData.getState()).setProvisionStatus(tirServiceData.getProvisionStatus()).build();
            }
            return new ImsSsInfo.Builder(sscServiceData.getState()).build();
        }

        /* JADX WARN: Code duplicated, block: B:12:0x002e  */
        private ImsReasonInfo createImsReasonInfo(SscServiceData sscServiceData) {
            String errorPhrase;
            int i = SscConfig.isCsfbSupported(SscServiceImpl.this.mSlotId) ? 146 : 804;
            if (!SscConfig.isErrorPhraseDisplayedWith409(SscServiceImpl.this.mSlotId) || sscServiceData == null) {
                errorPhrase = null;
            } else {
                ErrorResponseData errorResponseData = (ErrorResponseData) sscServiceData;
                if (errorResponseData.getErrorCode() == 409) {
                    errorPhrase = errorResponseData.getErrorPhrase();
                } else {
                    errorPhrase = null;
                }
            }
            ImsLog.d(SscServiceImpl.this.mSlotId, "reasonCode = " + i + ", errorPhrase = " + errorPhrase);
            return new ImsReasonInfo(i, 0, errorPhrase);
        }
    }

    /* JADX INFO: renamed from: com.android.imsstack.enabler.ssc.SscServiceImpl$1, reason: invalid class name */
    abstract /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$android$imsstack$enabler$ssc$ESsType;

        static {
            int[] iArr = new int[ESsType.values().length];
            $SwitchMap$com$android$imsstack$enabler$ssc$ESsType = iArr;
            try {
                iArr[ESsType.OCB.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.ICB.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.CF.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.CW.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.OIR.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.OIP.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.TIR.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.TIP.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
        }
    }
}
