package com.spreadtrum.ims.sip;

import android.content.Context;
import android.os.AsyncResult;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.telephony.SubscriptionManager;
import android.telephony.ims.DelegateMessageCallback;
import android.telephony.ims.DelegateRegistrationState;
import android.telephony.ims.DelegateRequest;
import android.telephony.ims.DelegateStateCallback;
import android.telephony.ims.FeatureTagState;
import android.telephony.ims.SipDelegateConfiguration;
import android.telephony.ims.SipMessage;
import android.telephony.ims.stub.SipDelegate;
import android.util.ArraySet;
import android.util.Log;
import com.android.ims.internal.IImsServiceEx;
import com.android.internal.telephony.SipMessageParsingUtils;
import com.spreadtrum.ims.ImsRadioInterface;
import com.spreadtrum.ims.ImsServiceImpl;
import com.spreadtrum.ims.srmi.rcs.ImsSRMIInterface;
import java.util.ArrayList;
import java.util.Set;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class SipDelegateImpl implements SipDelegate {
    private static final int CALL_ID_LIST_LENGTH = 10;
    private static final int EVENT_FEATURE_REGISTRATION_CHANGED = 100;
    private static final int EVENT_IMS_BEARER_ESTABLISTED = 104;
    private static final int EVENT_IMS_CONFIGURATION_CHANGED = 101;
    private static final int EVENT_SIP_MESSAGE_RECEIVED = 103;
    private static final int EVENT_SIP_MESSAGE_SENT_RESULT = 102;
    private static final String TAG = SipDelegateImpl.class.getSimpleName();
    private static final int VIA_BRANCH_LIST_LENGTH = 10;
    private SipDelegateConfiguration mConfig;
    private Context mContext;
    private int mDelegateId;
    private DelegateRegistrationState mDelegateRegistrationState;
    private final DelegateRequest mDelegateRequest;
    private SipDelegateHandler mHandler;
    private IImsServiceEx mIImsServiceEx;
    private ImsRadioInterface mImsRadioInterface;
    private ImsSRMIInterface mImsSRMIInterface;
    private ImsServiceImpl mImsServiceImpl;
    private boolean mIsImsListenerRegistered;
    private final DelegateMessageCallback mMessageCallback;
    private int mPhoneId;
    private final DelegateStateCallback mStateCallback;
    private int mSubId;
    private ArrayList<String> mCallIds = new ArrayList<>();
    private ArrayList<String> mViaBranchs = new ArrayList<>();

    public SipDelegateImpl(Context context, ImsServiceImpl imsServiceImpl, int sub, DelegateRequest request, DelegateStateCallback cb, DelegateMessageCallback mc) {
        this.mSubId = sub;
        this.mPhoneId = SubscriptionManager.getPhoneId(sub);
        this.mContext = context;
        this.mImsServiceImpl = imsServiceImpl;
        this.mDelegateRequest = request;
        this.mStateCallback = cb;
        this.mMessageCallback = mc;
        this.mImsRadioInterface = imsServiceImpl.getImsRadioInterface();
        this.mHandler = new SipDelegateHandler(this.mContext.getMainLooper());
        this.mImsSRMIInterface = ImsSRMIInterface.getInstance(this.mContext);
        this.mStateCallback.onCreated(this, new ArraySet());
        updateDelegateRegistrationState(2);
        registerForAllEvents();
    }

    private void registerForAllEvents() {
        this.mImsSRMIInterface.registerForFeatureTagRegistrationChanged(this.mPhoneId, this.mHandler, 100, null);
        this.mImsSRMIInterface.registerForImsConfigurationChanged(this.mPhoneId, this.mHandler, 101, null);
        this.mImsSRMIInterface.registerForSendSipMessageResult(this.mPhoneId, this.mHandler, 102, null);
        this.mImsSRMIInterface.registerForReceiveSipMessage(this.mPhoneId, this.mHandler, 103, null);
    }

    private void unregisterForAllEvents() {
        this.mImsSRMIInterface.unregisterForFeatureTagRegistrationChanged(this.mPhoneId, this.mHandler);
        this.mImsSRMIInterface.unregisterForImsConfigurationChanged(this.mPhoneId, this.mHandler);
        this.mImsSRMIInterface.unregisterForSendSipMessageResult(this.mPhoneId, this.mHandler);
        this.mImsSRMIInterface.unregisterForReceiveSipMessage(this.mPhoneId, this.mHandler);
    }

    public void setId(int delegateId) {
        this.mDelegateId = delegateId;
    }

    public ArrayList<String> getFeatureTags() {
        return new ArrayList<>(this.mDelegateRequest.getFeatureTags());
    }

    public void destroyDelegate(int reason) {
        this.mDelegateId = -1;
        unregisterForAllEvents();
        this.mStateCallback.onDestroyed(2);
    }

    public void sendMessage(SipMessage message, long configVersion) {
        if (!this.mImsServiceImpl.isImsRegistered()) {
            this.mMessageCallback.onMessageSendFailure(message.getViaBranchParameter(), 9);
            return;
        }
        if (configVersion != this.mConfig.getVersion()) {
            this.mMessageCallback.onMessageSendFailure(message.getViaBranchParameter(), 10);
            return;
        }
        if (this.mViaBranchs.size() == 10) {
            this.mViaBranchs.remove(0);
        }
        this.mViaBranchs.add(message.getViaBranchParameter());
        if (needSaveCallId(message.getStartLine())) {
            if (this.mCallIds.size() == 10) {
                this.mCallIds.remove(0);
            }
            this.mCallIds.add(message.getCallIdParameter());
        }
        this.mImsSRMIInterface.sendSipMessage(this.mPhoneId, this.mDelegateId, message, null);
    }

    public void cleanupSession(String callId) {
        log("cleanupSession  callId: " + callId);
        this.mCallIds.remove(callId);
    }

    public void notifyMessageReceived(String viaTransactionId) {
        log("notifyMessageReceived  viaTransactionId: " + viaTransactionId);
    }

    public void notifyMessageReceiveError(String viaTransactionId, int reason) {
        log("notifyMessageReceiveError  viaTransactionId: " + viaTransactionId + " reason: " + reason);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDelegateRegistrationState(int reason) {
        DelegateRegistrationState.Builder builer = new DelegateRegistrationState.Builder();
        for (String feature : this.mDelegateRequest.getFeatureTags()) {
            buildDelegateRegistrationState(feature, reason, builer);
        }
        this.mDelegateRegistrationState = builer.build();
        log("mDelegateRegistrationStat: " + this.mDelegateRegistrationState.toString());
        this.mStateCallback.onFeatureTagRegistrationChanged(this.mDelegateRegistrationState);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onFeatureRegistrationChanged(ArrayList<FeatureTagState> states) {
        DelegateRegistrationState.Builder builer = new DelegateRegistrationState.Builder();
        for (FeatureTagState featureState : states) {
            if (this.mDelegateRequest.getFeatureTags().contains(featureState.getFeatureTag())) {
                buildDelegateRegistrationState(featureState.getFeatureTag(), featureState.getState(), builer);
            }
        }
        this.mDelegateRegistrationState = builer.build();
        log("mDelegateRegistrationStat: " + this.mDelegateRegistrationState.toString());
        this.mStateCallback.onFeatureTagRegistrationChanged(this.mDelegateRegistrationState);
    }

    private void buildDelegateRegistrationState(String feature, int reason, DelegateRegistrationState.Builder builer) {
        ArraySet<String> registeringFeatureTags = new ArraySet<>();
        if (reason < 0) {
            if (reason == -2) {
                registeringFeatureTags.add(feature);
            } else if (reason == -1) {
                builer.addRegisteredFeatureTag(feature);
            }
        } else if (reason < 3) {
            builer.addDeregisteredFeatureTag(feature, reason);
        } else if (reason <= 6) {
            builer.addDeregisteringFeatureTag(feature, reason);
        }
        if (registeringFeatureTags.size() > 0) {
            builer.addRegisteringFeatureTags(registeringFeatureTags);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onConfigurationChanged(SipDelegateConfiguration config) {
        this.mConfig = config;
        this.mStateCallback.onConfigurationChanged(config);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSendSipMessageResult(int delegateId, String viaTransactionId, int failCause) {
        log("onSendSipMessageResult  delegateId: " + delegateId + " viaTransactionId: " + viaTransactionId + " failCause: " + failCause);
        if (delegateId != this.mDelegateId) {
            return;
        }
        if (failCause < 0) {
            this.mMessageCallback.onMessageSent(viaTransactionId);
        } else {
            this.mMessageCallback.onMessageSendFailure(viaTransactionId, failCause);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onMessageReceived(SipMessage msg) {
        if (!this.mCallIds.contains(msg.getCallIdParameter())) {
            if (SipMessageParsingUtils.isSipRequest(msg.getStartLine())) {
                Set<String> featureTags = SipMessageParsingUtils.getAcceptContactFeatureTags(msg.getHeaderSection());
                for (String featureTag : featureTags) {
                    if (!this.mDelegateRequest.getFeatureTags().contains(featureTag)) {
                        return;
                    }
                }
            } else if (!this.mViaBranchs.contains(msg.getViaBranchParameter())) {
                return;
            }
        }
        this.mMessageCallback.onMessageReceived(msg);
    }

    public class SipDelegateHandler extends Handler {
        public SipDelegateHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            SipDelegateImpl.this.log("handleMessage msg=" + msg);
            AsyncResult ar = (AsyncResult) msg.obj;
            switch (msg.what) {
                case 100:
                    ArrayList<FeatureTagState> states = (ArrayList) ar.result;
                    SipDelegateImpl.this.onFeatureRegistrationChanged(states);
                    break;
                case 101:
                    SipDelegateConfiguration config = (SipDelegateConfiguration) ar.result;
                    SipDelegateImpl.this.onConfigurationChanged(config);
                    break;
                case 102:
                    String[] sendResult = (String[]) ar.result;
                    try {
                        SipDelegateImpl.this.onSendSipMessageResult(Integer.parseInt(sendResult[0]), sendResult[1], Integer.parseInt(sendResult[2]));
                    } catch (NumberFormatException e) {
                        SipDelegateImpl.this.log("error parsing sendResult");
                        return;
                    }
                    break;
                case 103:
                    SipMessage sipMsg = (SipMessage) ar.result;
                    SipDelegateImpl.this.onMessageReceived(sipMsg);
                    break;
                case 104:
                    if (ar == null || ar.exception != null || ar.result == null) {
                        SipDelegateImpl.this.log("EVENT_IMS_BEARER_ESTABLISTED: ar == null");
                    } else if (ar.result instanceof Integer) {
                        Integer isEstablisted = (Integer) ar.result;
                        SipDelegateImpl.this.log("EVENT_IMS_BEARER_ESTABLISTED : isEstablisted = " + isEstablisted);
                        if (isEstablisted.intValue() == 0) {
                            SipDelegateImpl.this.updateDelegateRegistrationState(7);
                        }
                    }
                    break;
            }
        }
    }

    private boolean needSaveCallId(String startLine) {
        if (SipMessageParsingUtils.isSipRequest(startLine)) {
            return startLine.contains("INVITE") || startLine.contains("SUBSCRIBE");
        }
        return false;
    }

    public void setConfig(SipDelegateConfiguration config) {
        this.mConfig = config;
    }

    public Handler getHandler() {
        return this.mHandler;
    }

    public void log(String info) {
        Log.i(TAG, "[" + this.mSubId + "]:" + info);
    }
}
