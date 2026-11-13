package com.spreadtrum.ims;

import android.content.Context;
import android.hardware.radio.network.RegStateResult;
import android.net.Uri;
import android.os.AsyncResult;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.telephony.ServiceState;
import android.telephony.ims.ImsException;
import android.telephony.ims.RcsContactUceCapability;
import android.telephony.ims.stub.CapabilityExchangeEventListener;
import android.telephony.ims.stub.RcsCapabilityExchangeImplBase;
import android.text.TextUtils;
import android.util.Log;
import android.util.Pair;
import com.android.internal.telephony.Phone;
import com.android.internal.telephony.PhoneFactory;
import com.spreadtrum.ims.srmi.rcs.ImsSRMIInterface;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class RcsCapabilityExchangeImpl extends RcsCapabilityExchangeImplBase {
    private static final int EVENT_CAPABILITIES_CHANGED = 5;
    private static final int EVENT_DATA_REG_CHANGED = 8;
    private static final int EVENT_IMS_REG_CHANGED = 9;
    private static final int EVENT_OPTIONS_CAPABILITIES = 3;
    private static final int EVENT_PUBLISH_CAPABILITIES = 1;
    private static final int EVENT_PUBLISH_UPDATE_CHANGED = 10;
    private static final int EVENT_REMOTE_CAPABILITIES_REQUEST = 4;
    private static final int EVENT_RESOURCE_TERMINATED = 6;
    private static final int EVENT_SUBSCRIBE_CAPABILITIES = 2;
    private static final int EVENT_TERMINATED = 7;
    private static final int EVENT_UNPUBLISH = 11;
    private static final String LOG_TAG = RcsCapabilityExchangeImpl.class.getSimpleName();
    private static final int NETWORK_REGISTRATION_STATE_CHANGED = 12;
    private Context mContext;
    private ImsRadioInterface mImsRi;
    private ImsSRMIInterface mImsSRMIInterface;
    private CapabilityExchangeEventListener mListener;
    private int mPhoneId;
    private RcsCapabilityExchangeHandler mRcsCapabilityExchangeHandler;
    private int mServiceId;
    private int mTriggerType;
    public int mVolteRegState;

    public RcsCapabilityExchangeImpl(int phoneId, Context context, ImsRadioInterface radioInterface, CapabilityExchangeEventListener listener) {
        this.mPhoneId = phoneId;
        this.mContext = context;
        this.mImsRi = radioInterface;
        this.mListener = listener;
        this.mServiceId = this.mPhoneId + 1;
        this.mRcsCapabilityExchangeHandler = new RcsCapabilityExchangeHandler(this.mContext.getMainLooper());
        this.mImsSRMIInterface = ImsSRMIInterface.getInstance(this.mContext);
        registerRemoteCapabilitiesRequest();
        registerForRegChanged();
        registerPublishEvent();
    }

    public void publishCapabilities(String pidfXml, RcsCapabilityExchangeImplBase.PublishResponseCallback cb) {
        log("publishCapabilities pidfXml = " + pidfXml);
        this.mImsSRMIInterface.publishCapabilities(this.mPhoneId, pidfXml, this.mRcsCapabilityExchangeHandler.obtainMessage(1, cb));
    }

    public void subscribeForCapabilities(Collection<Uri> uris, RcsCapabilityExchangeImplBase.SubscribeResponseCallback cb) {
        log("subscribeForCapabilities ");
        this.mImsSRMIInterface.subscribeForCapabilities(this.mPhoneId, uris, this.mRcsCapabilityExchangeHandler.obtainMessage(2, cb));
        registerCapabilitiesChanged(cb);
        registerResourceTerminated(cb);
        registerTerminated(cb);
    }

    public void sendOptionsCapabilityRequest(Uri contactUri, Set<String> myCapabilities, RcsCapabilityExchangeImplBase.OptionsResponseCallback callback) {
        log("sendOptionsCapabilityRequest");
        this.mImsSRMIInterface.sendOptionsCapabilityRequest(this.mPhoneId, contactUri, myCapabilities, this.mRcsCapabilityExchangeHandler.obtainMessage(3, callback));
    }

    private void registerRemoteCapabilitiesRequest() {
        this.mImsSRMIInterface.registerRemoteCapabilitiesRequest(this.mPhoneId, this.mRcsCapabilityExchangeHandler, 4, null);
    }

    private void registerCapabilitiesChanged(RcsCapabilityExchangeImplBase.SubscribeResponseCallback cb) {
        this.mImsSRMIInterface.registerCapabilitiesChanged(this.mPhoneId, this.mRcsCapabilityExchangeHandler, 5, cb);
    }

    private void registerResourceTerminated(RcsCapabilityExchangeImplBase.SubscribeResponseCallback cb) {
        this.mImsSRMIInterface.registerResourceTerminated(this.mPhoneId, this.mRcsCapabilityExchangeHandler, 6, cb);
    }

    private void registerTerminated(RcsCapabilityExchangeImplBase.SubscribeResponseCallback cb) {
        this.mImsSRMIInterface.registerTerminated(this.mPhoneId, this.mRcsCapabilityExchangeHandler, 7, cb);
    }

    private void registerForRegChanged() {
        Phone phone = PhoneFactory.getPhone(this.mPhoneId);
        if (phone != null) {
            phone.mCi.registerForNetworkStateChanged(this.mRcsCapabilityExchangeHandler, 12, (Object) null);
        } else {
            log("Failed to registerForNetworkStateChanged, mPhoneId:" + this.mPhoneId + " phone is null!");
        }
        this.mImsRi.registerForImsNetworkStateChanged(this.mRcsCapabilityExchangeHandler, 9, null);
        this.mImsRi.getImsRegistrationState(this.mRcsCapabilityExchangeHandler.obtainMessage(9));
    }

    private void registerPublishEvent() {
        this.mImsSRMIInterface.registerPublishUpdateChanged(this.mPhoneId, this.mRcsCapabilityExchangeHandler, 10, null);
        this.mImsSRMIInterface.registerUnpublish(this.mPhoneId, this.mRcsCapabilityExchangeHandler, 11, null);
    }

    private int getTriggerType(int rat) {
        switch (rat) {
            case 1:
            case 2:
            case 4:
            case 7:
            case 16:
                return 7;
            case 3:
            case 5:
            case 6:
            case 8:
            case 9:
            case 10:
            case 12:
            case 17:
                return 6;
            case 11:
            default:
                return 0;
            case 13:
                if (this.mVolteRegState == 1) {
                    return 3;
                }
                return 2;
            case 14:
                return 4;
            case 15:
                return 5;
            case 18:
                return 9;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDataRegStateChanged(AsyncResult ar) {
        Object result = ar.result;
        int regState = 0;
        int networkType = 0;
        if (result instanceof RegStateResult) {
            RegStateResult regResult = (RegStateResult) result;
            regState = getRegStateFromHalRegState(regResult.regState);
            networkType = ServiceState.rilRadioTechnologyToNetworkType(regResult.rat);
        }
        if (regState == 1) {
            if (this.mTriggerType != getTriggerType(networkType)) {
                this.mTriggerType = getTriggerType(networkType);
                try {
                    this.mListener.onRequestPublishCapabilities(this.mTriggerType);
                    return;
                } catch (ImsException e) {
                    log("request publish capabilities exception: " + e);
                    return;
                }
            }
            return;
        }
        this.mTriggerType = 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleImsRegStateChanged(AsyncResult ar) {
        if (ar.exception == null && ar.result != null) {
            Integer responseState = -1;
            if (ar.result instanceof Integer) {
                responseState = (Integer) ar.result;
            } else if ((ar.result instanceof int[]) && ((int[]) ar.result).length > 0) {
                int[] connArray = (int[]) ar.result;
                responseState = Integer.valueOf(connArray[0]);
            }
            this.mVolteRegState = responseState.intValue();
            log("EVENT_IMS_REG_CHANGED-> recv state:" + this.mVolteRegState);
            if (this.mVolteRegState == 1 && this.mTriggerType != 3) {
                this.mTriggerType = 3;
                try {
                    this.mListener.onRequestPublishCapabilities(this.mTriggerType);
                } catch (ImsException e) {
                    log("request publish capabilities exception: " + e);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePublishCapabilities(AsyncResult ar) {
        if (ar.exception == null && ar.result != null) {
            PublishAndSubscribeResult ret = (PublishAndSubscribeResult) ar.result;
            if (ret != null) {
                RcsCapabilityExchangeImplBase.PublishResponseCallback callback = (RcsCapabilityExchangeImplBase.PublishResponseCallback) ar.userObj;
                try {
                    if (ret.getErrorCode() != -1) {
                        callback.onCommandError(ret.getErrorCode());
                    } else if (ret.getReasonHeaderCause() != -1 || !TextUtils.isEmpty(ret.getReasonHeaderText())) {
                        callback.onNetworkResponse(ret.getSipCode(), ret.getReason(), ret.getReasonHeaderCause(), ret.getReasonHeaderText());
                    } else {
                        callback.onNetworkResponse(ret.getSipCode(), ret.getReason());
                    }
                    return;
                } catch (ImsException e) {
                    e.printStackTrace();
                    return;
                }
            }
            log("PublishCapabilities: ret is null");
            return;
        }
        log("PublishCapabilities " + ar.exception);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSubscribeCapabilities(AsyncResult ar) {
        if (ar.exception == null && ar.result != null) {
            PublishAndSubscribeResult ret = (PublishAndSubscribeResult) ar.result;
            if (ret != null) {
                RcsCapabilityExchangeImplBase.SubscribeResponseCallback callback = (RcsCapabilityExchangeImplBase.SubscribeResponseCallback) ar.userObj;
                try {
                    if (ret.getErrorCode() != -1) {
                        callback.onCommandError(ret.getErrorCode());
                    } else if (ret.getReasonHeaderCause() != -1 || !TextUtils.isEmpty(ret.getReasonHeaderText())) {
                        callback.onNetworkResponse(ret.getSipCode(), ret.getReason(), ret.getReasonHeaderCause(), ret.getReasonHeaderText());
                    } else {
                        callback.onNetworkResponse(ret.getSipCode(), ret.getReason());
                    }
                    return;
                } catch (ImsException e) {
                    e.printStackTrace();
                    return;
                }
            }
            log("SubscribeCapabilities: ret is null");
            return;
        }
        log("SubscribeCapabilities " + ar.exception);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleOptionsCapabilities(AsyncResult ar) {
        if (ar.exception == null && ar.result != null) {
            OptionsResult ret = (OptionsResult) ar.result;
            if (ret != null) {
                RcsCapabilityExchangeImplBase.OptionsResponseCallback callback = (RcsCapabilityExchangeImplBase.OptionsResponseCallback) ar.userObj;
                try {
                    if (ret.getErrorCode() != -1) {
                        callback.onCommandError(ret.getErrorCode());
                    } else {
                        callback.onNetworkResponse(ret.getSipCode(), ret.getReason(), ret.getTheirCaps());
                    }
                    return;
                } catch (ImsException e) {
                    e.printStackTrace();
                    return;
                }
            }
            log("handleOptionsCapabilities: ret is null");
            return;
        }
        log("handleOptionsCapabilities " + ar.exception);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRemoteCapabilities(AsyncResult ar) {
        if (ar.exception == null && ar.result != null) {
            Object[] ret = (Object[]) ar.result;
            if (ret != null) {
                Uri contactUri = Uri.parse(ret[0].toString());
                Set<String> remoteCapabilities = (Set) ret[1];
                CapabilityExchangeEventListener.OptionsRequestCallback optionsRequestCallback = new CapabilityExchangeEventListener.OptionsRequestCallback() { // from class: com.spreadtrum.ims.RcsCapabilityExchangeImpl.1
                    public void onRespondToCapabilityRequest(RcsContactUceCapability capabilities, boolean isBlocked) {
                        RcsCapabilityExchangeImpl.this.mImsSRMIInterface.sendRespondForCapabilityRequest(RcsCapabilityExchangeImpl.this.mPhoneId, capabilities, isBlocked, null);
                    }

                    public void onRespondToCapabilityRequestWithError(int sipCode, String reason) {
                        RcsCapabilityExchangeImpl.this.mImsSRMIInterface.sendRespondForCapabilityRequestWithError(RcsCapabilityExchangeImpl.this.mPhoneId, sipCode, reason, null);
                    }
                };
                try {
                    this.mListener.onRemoteCapabilityRequest(contactUri, remoteCapabilities, optionsRequestCallback);
                    return;
                } catch (ImsException e) {
                    e.printStackTrace();
                    return;
                }
            }
            log("handleRemoteCapabilities: ret is null");
            return;
        }
        log("handleRemoteCapabilities " + ar.exception);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleCapabilitiesChanged(AsyncResult ar) {
        if (ar.exception == null && ar.result != null) {
            ArrayList<String> ret = (ArrayList) ar.result;
            if (ret != null) {
                RcsCapabilityExchangeImplBase.SubscribeResponseCallback callback = (RcsCapabilityExchangeImplBase.SubscribeResponseCallback) ar.userObj;
                try {
                    callback.onNotifyCapabilitiesUpdate(ret);
                    return;
                } catch (ImsException e) {
                    e.printStackTrace();
                    return;
                }
            }
            log("handleCapabilitiesChanged: ret is null");
            return;
        }
        log("handleCapabilitiesChanged " + ar.exception);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleResourceTerminated(AsyncResult ar) {
        if (ar.exception == null && ar.result != null) {
            ArrayList<TerminatedReasonResult> ret = (ArrayList) ar.result;
            if (ret != null) {
                List<Pair<Uri, String>> terminatedReason = new ArrayList<>();
                RcsCapabilityExchangeImplBase.SubscribeResponseCallback callback = (RcsCapabilityExchangeImplBase.SubscribeResponseCallback) ar.userObj;
                for (int i = 1; i < ret.size(); i++) {
                    Pair<Uri, String> pair = Pair.create(ret.get(i).getUri(), ret.get(i).getReason());
                    terminatedReason.add(pair);
                    try {
                        callback.onResourceTerminated(terminatedReason);
                    } catch (ImsException e) {
                        e.printStackTrace();
                    }
                }
                return;
            }
            log("handleResourceTerminated: ret is null");
            return;
        }
        log("handleResourceTerminated " + ar.exception);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTerminated(AsyncResult ar) {
        if (ar.exception == null && ar.result != null) {
            Object[] ret = (Object[]) ar.result;
            if (ret != null && ret.length >= 2) {
                RcsCapabilityExchangeImplBase.SubscribeResponseCallback callback = (RcsCapabilityExchangeImplBase.SubscribeResponseCallback) ar.userObj;
                try {
                    callback.onTerminated(ret[0].toString(), Long.valueOf(String.valueOf(ret[1])).longValue());
                    return;
                } catch (ImsException e) {
                    e.printStackTrace();
                    return;
                }
            }
            log("handleTerminated: ret is null or ret.length < 2");
            return;
        }
        log("handleTerminated " + ar.exception);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePublishUpdateChanged(AsyncResult ar) {
        if (ar.exception == null && ar.result != null) {
            String[] ret = (String[]) ar.result;
            if (ret != null && ret.length >= 4) {
                try {
                    this.mListener.onPublishUpdated(Integer.parseInt(ret[0]), ret[1], Integer.parseInt(ret[2]), ret[3]);
                    return;
                } catch (ImsException e) {
                    e.printStackTrace();
                    return;
                }
            }
            log("handlePublishUpdateChanged: ret is null or ret.length < 4");
            return;
        }
        log("handlePublishUpdateChanged " + ar.exception);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNetworkRegistrationStateChanged() {
        Phone phone = PhoneFactory.getPhone(this.mPhoneId);
        if (phone == null) {
            log("Failed to getDataRegistrationState, mPhoneId:" + this.mPhoneId + " phone is null!");
        } else {
            phone.mCi.getDataRegistrationState(this.mRcsCapabilityExchangeHandler.obtainMessage(8));
        }
    }

    public class RcsCapabilityExchangeHandler extends Handler {
        public RcsCapabilityExchangeHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            RcsCapabilityExchangeImpl.this.log("handleMessage msg=" + msg);
            AsyncResult ar = (AsyncResult) msg.obj;
            switch (msg.what) {
                case 1:
                    RcsCapabilityExchangeImpl.this.handlePublishCapabilities(ar);
                    break;
                case 2:
                    RcsCapabilityExchangeImpl.this.handleSubscribeCapabilities(ar);
                    break;
                case 3:
                    RcsCapabilityExchangeImpl.this.handleOptionsCapabilities(ar);
                    break;
                case 4:
                    RcsCapabilityExchangeImpl.this.handleRemoteCapabilities(ar);
                    break;
                case 5:
                    RcsCapabilityExchangeImpl.this.handleCapabilitiesChanged(ar);
                    break;
                case 6:
                    RcsCapabilityExchangeImpl.this.handleResourceTerminated(ar);
                    break;
                case 7:
                    RcsCapabilityExchangeImpl.this.handleTerminated(ar);
                    break;
                case 8:
                    RcsCapabilityExchangeImpl.this.handleDataRegStateChanged(ar);
                    break;
                case 9:
                    RcsCapabilityExchangeImpl.this.handleImsRegStateChanged(ar);
                    break;
                case 10:
                    RcsCapabilityExchangeImpl.this.handlePublishUpdateChanged(ar);
                    break;
                case 11:
                    try {
                        RcsCapabilityExchangeImpl.this.mListener.onUnpublish();
                    } catch (ImsException e) {
                        e.printStackTrace();
                        return;
                    }
                    break;
                case 12:
                    RcsCapabilityExchangeImpl.this.handleNetworkRegistrationStateChanged();
                    break;
            }
        }
    }

    private int getRegStateFromHalRegState(int halRegState) {
        switch (halRegState) {
            case 0:
            case 10:
                return 0;
            case 1:
                return 1;
            case 2:
            case 12:
                return 2;
            case 3:
            case 13:
                return 3;
            case 4:
            case 14:
                return 4;
            case 5:
                return 5;
            case 6:
            case 7:
            case 8:
            case 9:
            case 11:
            default:
                return 0;
        }
    }

    public void log(String info) {
        Log.i(LOG_TAG, "[" + this.mServiceId + "]:" + info);
    }
}
