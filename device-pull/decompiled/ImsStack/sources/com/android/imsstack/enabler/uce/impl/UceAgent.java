package com.android.imsstack.enabler.uce.impl;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Parcel;
import android.text.TextUtils;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.NativeStateInterface;
import com.android.imsstack.core.agents.PreferenceInterface;
import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.enabler.uce.impl.configuration.UceConfiguration;
import com.android.imsstack.enabler.uce.impl.define.UceOptionsReceivedData;
import com.android.imsstack.enabler.uce.impl.define.UceResponseData;
import com.android.imsstack.enabler.uce.impl.jni.IUceJNIListener;
import com.android.imsstack.enabler.uce.impl.jni.UceJNI;
import com.android.imsstack.enabler.uce.impl.options.UceOptionsResponseCallback;
import com.android.imsstack.enabler.uce.impl.publish.UcePublishRequestController;
import com.android.imsstack.enabler.uce.impl.subscribe.UceSubscribeRequestController;
import com.android.imsstack.enabler.uce.impl.utils.UceUtils;
import com.android.imsstack.enabler.uce.interf.OptionsResponse;
import com.android.imsstack.enabler.uce.interf.PublishResponse;
import com.android.imsstack.enabler.uce.interf.SubscribeResponse;
import com.android.imsstack.enabler.uce.interf.UceEventListener;
import com.android.imsstack.util.ImsLog;
import java.util.Collection;
import java.util.HashMap;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class UceAgent extends Thread implements IUceJNIListener {
    private long mConnectedServices;
    private boolean mImsRegistered;
    Looper mLoop;
    private final HashMap mMessageHandler;
    final NativeStateInterface.Listener mNativeStateListener;
    private PreferenceInterface mPf;
    private int mRegistrationTech;
    private final int mSlotId;
    private UceAgentHandler mUceAgentHandler;
    private UceConfiguration mUceConfiguration;
    private UceEventListener mUceEventListener;
    private UceJNI mUceJNI;
    private UcePublishRequestController mUcePublishRequestController;
    private UceSubscribeRequestController mUceSubscribeRequestController;

    public int getCapabilityUpdateTriggerType(int i) {
        switch (i) {
            case 0:
                return 7;
            case 1:
            case 2:
                return 6;
            case 3:
                return 4;
            case 4:
                return 3;
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                return 2;
            case 6:
                return 9;
            case 7:
                return 11;
            case 8:
                return 10;
            default:
                return 0;
        }
    }

    public void sendOptionsCapabilityRequest(Uri uri, Set set, OptionsResponse optionsResponse) {
    }

    public UceAgent(String str, int i) {
        this(str, i, UceJNI.getInstance());
    }

    public UceAgent(String str, int i, UceJNI uceJNI) {
        super(str);
        this.mMessageHandler = new HashMap();
        this.mUceAgentHandler = null;
        this.mRegistrationTech = -1;
        this.mLoop = null;
        this.mNativeStateListener = new NativeStateInterface.Listener() { // from class: com.android.imsstack.enabler.uce.impl.UceAgent.1
            @Override // com.android.imsstack.core.agents.NativeStateInterface.Listener
            public void onNativeServiceReady() {
                ImsLog.i(UceAgent.this.mSlotId, "NativeService is ready.");
                UceAgent.this.imsRegistrationStatusCheck();
            }
        };
        this.mSlotId = i;
        this.mUceEventListener = null;
        this.mUceJNI = uceJNI;
        uceJNI.init(i);
    }

    @Override // java.lang.Thread, java.lang.Runnable
    public void run() {
        ImsLog.i(this.mSlotId, "run()");
        Looper.prepare();
        this.mLoop = Looper.myLooper();
        this.mUceAgentHandler = new UceAgentHandler(this.mLoop);
        initialize();
        Looper.loop();
        deInitialize();
    }

    public void setListener(UceEventListener uceEventListener) {
        this.mUceEventListener = uceEventListener;
        if (!this.mImsRegistered || uceEventListener == null) {
            return;
        }
        int capabilityUpdateTriggerType = getCapabilityUpdateTriggerType(this.mRegistrationTech);
        try {
            ImsLog.d(this.mSlotId, "call onRequestPublishCapabilities() with " + capabilityUpdateTriggerType);
            this.mUceEventListener.onRequestPublishCapabilities(capabilityUpdateTriggerType);
        } catch (Exception e) {
            ImsLog.e(this.mSlotId, "Exception:" + e.toString());
        }
    }

    public void publishCapabilities(String str, PublishResponse publishResponse) {
        UcePublishRequestController ucePublishRequestController = this.mUcePublishRequestController;
        if (ucePublishRequestController == null) {
            ImsLog.d(this.mSlotId, "mUcePublishRequestController is null");
            try {
                publishResponse.onCommandError(0);
                return;
            } catch (Exception e) {
                ImsLog.e(this.mSlotId, "Exception:" + e.toString());
                return;
            }
        }
        ucePublishRequestController.publishCapabilities(str, publishResponse);
    }

    public void subscribeCapabilities(Collection collection, SubscribeResponse subscribeResponse) {
        UceSubscribeRequestController uceSubscribeRequestController = this.mUceSubscribeRequestController;
        if (uceSubscribeRequestController == null) {
            ImsLog.i(this.mSlotId, "mUceSubscribeRequestController is null");
            try {
                subscribeResponse.onCommandError(0);
                return;
            } catch (Exception e) {
                ImsLog.e(this.mSlotId, "Exception:" + e.toString());
                return;
            }
        }
        uceSubscribeRequestController.subscribeCapabilities(collection, subscribeResponse);
    }

    public void setImsRegistered(boolean z) {
        this.mImsRegistered = z;
    }

    public void setPublishController(UcePublishRequestController ucePublishRequestController) {
        this.mUcePublishRequestController = ucePublishRequestController;
    }

    public void setSubscribeController(UceSubscribeRequestController uceSubscribeRequestController) {
        this.mUceSubscribeRequestController = uceSubscribeRequestController;
    }

    public Handler getHandler() {
        return this.mUceAgentHandler;
    }

    void initialize() {
        ImsLog.d(this.mSlotId, "initialize");
        this.mUcePublishRequestController = new UcePublishRequestController(this.mSlotId, this.mLoop);
        this.mUceSubscribeRequestController = new UceSubscribeRequestController(this.mSlotId, this.mLoop);
        this.mUceJNI.addListener(this.mSlotId, this, 3080);
        this.mUceJNI.addListener(this.mSlotId, this, 3081);
        this.mUceJNI.addListener(this.mSlotId, this, 3082);
        this.mUceJNI.addListener(this.mSlotId, this, 3083);
        this.mUceJNI.addListener(this.mSlotId, this, 3053);
        this.mUceJNI.addListener(this.mSlotId, this, 3052);
        this.mUceJNI.addListener(this.mSlotId, this, 3072);
        this.mRegistrationTech = -1;
        this.mImsRegistered = false;
        this.mConnectedServices = 0L;
        this.mPf = (PreferenceInterface) AgentFactory.getInstance().getAgent(PreferenceInterface.class);
        UceConfiguration uceConfiguration = new UceConfiguration(this.mSlotId);
        this.mUceConfiguration = uceConfiguration;
        uceConfiguration.init();
        NativeStateInterface nativeStateInterface = (NativeStateInterface) AgentFactory.getInstance().getAgent(NativeStateInterface.class, this.mSlotId);
        if (nativeStateInterface != null) {
            nativeStateInterface.addListener(this.mNativeStateListener);
        }
    }

    void deInitialize() {
        ImsLog.d(this.mSlotId, "deInitialize");
        NativeStateInterface nativeStateInterface = (NativeStateInterface) AgentFactory.getInstance().getAgent(NativeStateInterface.class, this.mSlotId);
        if (nativeStateInterface != null) {
            nativeStateInterface.removeListener(this.mNativeStateListener);
        }
        this.mUceConfiguration = null;
        this.mUcePublishRequestController = null;
        this.mUceSubscribeRequestController = null;
        this.mImsRegistered = false;
        this.mConnectedServices = 0L;
        this.mUceJNI.release(this.mSlotId);
    }

    class UceAgentHandler extends Handler {
        private UceAgentMessageHandler mUceAgentMsgHandler;
        private UceAgentMessageHandler mUceConnetivityMsgHandler;
        private UceAgentMessageHandler mUceOptionsReceivedMsgHandler;
        private UceAgentMessageHandler mUcePublishChangedMsgHandler;

        UceAgentHandler(Looper looper) {
            super(looper);
            this.mUceAgentMsgHandler = new UceAgentMessageHandler() { // from class: com.android.imsstack.enabler.uce.impl.UceAgent.UceAgentHandler.1
                @Override // com.android.imsstack.enabler.uce.impl.UceAgentMessageHandler
                public void onHandle(Message message) {
                    int i = message.what;
                    if (i == 501) {
                        ImsLog.d(UceAgent.this.mSlotId, "handle : UCE_MSG_IMS_AGENT_CONNECTED");
                        UceAgent.this.imsRegistered(message.arg1, ((Long) message.obj).longValue());
                    } else {
                        if (i != 502) {
                            return;
                        }
                        ImsLog.d(UceAgent.this.mSlotId, "handle : UCE_MSG_IMS_AGENT_DISCONNECTED");
                        UceAgent.this.imsDeregistered();
                    }
                }
            };
            this.mUceConnetivityMsgHandler = new UceAgentMessageHandler() { // from class: com.android.imsstack.enabler.uce.impl.UceAgent.UceAgentHandler.2
                @Override // com.android.imsstack.enabler.uce.impl.UceAgentMessageHandler
                public void onHandle(Message message) {
                    if (!UceAgent.this.mImsRegistered) {
                        ImsLog.i(UceAgent.this.mSlotId, "network changed but ims did not registered.");
                        return;
                    }
                    int i = message.arg1;
                    if (UceAgent.this.mRegistrationTech == i || UceAgent.this.mUceEventListener == null) {
                        ImsLog.i(UceAgent.this.mSlotId, "network type didn`t changed or listener is null");
                        return;
                    }
                    ImsLog.d(UceAgent.this.mSlotId, "handle : UCE_MSG_NETWORK_CHANGED");
                    int capabilityUpdateTriggerType = UceAgent.this.getCapabilityUpdateTriggerType(i);
                    try {
                        ImsLog.d(UceAgent.this.mSlotId, "call onRequestPublishCapabilities() with " + capabilityUpdateTriggerType);
                        UceAgent.this.mUceEventListener.onRequestPublishCapabilities(capabilityUpdateTriggerType);
                    } catch (Exception e) {
                        ImsLog.e(UceAgent.this.mSlotId, "Exception:" + e.toString());
                    }
                }
            };
            this.mUcePublishChangedMsgHandler = new UceAgentMessageHandler() { // from class: com.android.imsstack.enabler.uce.impl.UceAgent.UceAgentHandler.3
                @Override // com.android.imsstack.enabler.uce.impl.UceAgentMessageHandler
                public void onHandle(Message message) {
                    if (UceAgent.this.mUceEventListener == null) {
                        ImsLog.i(UceAgent.this.mSlotId, "mUceEventListener is null");
                        return;
                    }
                    int i = message.what;
                    UceAgentHandler uceAgentHandler = UceAgentHandler.this;
                    if (i == 508) {
                        ImsLog.d(UceAgent.this.mSlotId, "handle : UCE_MSG_PUBLISH_UPDATED");
                        UceResponseData uceResponseData = (UceResponseData) message.obj;
                        int responseCode = uceResponseData.getResponseCode();
                        String reason = uceResponseData.getReason();
                        int reasonHeaderCause = uceResponseData.getReasonHeaderCause();
                        String reasonHeaderText = uceResponseData.getReasonHeaderText();
                        String etag = uceResponseData.getEtag();
                        if (uceResponseData.getNeedToRetry() == 0) {
                            UceAgent.this.mUcePublishRequestController.setCapability(uceResponseData.getCapability());
                            UceAgent.this.mUcePublishRequestController.handlePendingRequest();
                        }
                        ImsLog.d(UceAgent.this.mSlotId, "responseCode:" + responseCode + ", reason:" + reason + "reasonHeaderCause" + reasonHeaderCause + "reasonHeaderText:" + reasonHeaderText);
                        try {
                            ImsLog.d(UceAgent.this.mSlotId, "call onPublishUpdated() with " + responseCode);
                            UceAgent.this.mUceEventListener.onPublishUpdated(responseCode, reason, reasonHeaderCause, reasonHeaderText);
                        } catch (Exception e) {
                            ImsLog.e(UceAgent.this.mSlotId, "Exception:" + e.toString());
                        }
                        if (TextUtils.isEmpty(etag) || UceAgent.this.mPf == null) {
                            return;
                        }
                        UceAgent.this.mPf.putString("publish_etag", etag, UceAgent.this.mSlotId);
                        return;
                    }
                    ImsLog.d(UceAgent.this.mSlotId, "handle : UCE_UNPUBLISHED_IND");
                    UceAgent.this.mUcePublishRequestController.deletePendingRequest();
                    try {
                        ImsLog.d(UceAgent.this.mSlotId, "call onUnPublish()");
                        UceAgent.this.mUceEventListener.onUnPublish();
                    } catch (Exception e2) {
                        ImsLog.e(UceAgent.this.mSlotId, "Exception:" + e2.toString());
                    }
                    if (UceAgent.this.mPf != null) {
                        UceAgent.this.mPf.putString("publish_etag", "", UceAgent.this.mSlotId);
                    }
                }
            };
            this.mUceOptionsReceivedMsgHandler = new UceAgentMessageHandler() { // from class: com.android.imsstack.enabler.uce.impl.UceAgent.UceAgentHandler.4
                @Override // com.android.imsstack.enabler.uce.impl.UceAgentMessageHandler
                public void onHandle(Message message) {
                    UceEventListener uceEventListener = UceAgent.this.mUceEventListener;
                    UceAgentHandler uceAgentHandler = UceAgentHandler.this;
                    if (uceEventListener == null) {
                        ImsLog.i(UceAgent.this.mSlotId, "mUceEventListener is null");
                        return;
                    }
                    ImsLog.d(UceAgent.this.mSlotId, "handle : UCE_MSG_OPTIONS_RECEIVED");
                    int i = message.arg1;
                    UceOptionsReceivedData uceOptionsReceivedData = (UceOptionsReceivedData) message.obj;
                    Uri uri = Uri.parse(uceOptionsReceivedData.getRemoteUri());
                    Set featureTags = UceUtils.getFeatureTags(uceOptionsReceivedData.getRemoteCaps());
                    UceOptionsResponseCallback uceOptionsResponseCallback = new UceOptionsResponseCallback(i, UceAgent.this.mSlotId);
                    try {
                        ImsLog.d(UceAgent.this.mSlotId, "call onRemoteCapabilityRequest()");
                        UceAgent.this.mUceEventListener.onRemoteCapabilityRequest(uri, featureTags, uceOptionsResponseCallback);
                    } catch (Exception e) {
                        ImsLog.e(UceAgent.this.mSlotId, "Exception:" + e.toString());
                    }
                }
            };
            UceAgent.this.mMessageHandler.put(501, this.mUceAgentMsgHandler);
            UceAgent.this.mMessageHandler.put(502, this.mUceAgentMsgHandler);
            UceAgent.this.mMessageHandler.put(503, this.mUceAgentMsgHandler);
            UceAgent.this.mMessageHandler.put(504, this.mUceConnetivityMsgHandler);
            UceAgent.this.mMessageHandler.put(507, this.mUcePublishChangedMsgHandler);
            UceAgent.this.mMessageHandler.put(508, this.mUcePublishChangedMsgHandler);
            UceAgent.this.mMessageHandler.put(516, this.mUceOptionsReceivedMsgHandler);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            UceAgent uceAgent = UceAgent.this;
            if (message == null) {
                ImsLog.e(uceAgent.mSlotId, "Message is null");
                return;
            }
            ImsLog.d(uceAgent.mSlotId, "slot id:" + UceAgent.this.mSlotId);
            UceAgentMessageHandler uceAgentMessageHandler = (UceAgentMessageHandler) UceAgent.this.mMessageHandler.get(Integer.valueOf(message.what));
            if (uceAgentMessageHandler == null) {
                ImsLog.e(UceAgent.this.mSlotId, "message can not be handled.");
            } else {
                uceAgentMessageHandler.onHandle(message);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void imsRegistered(int i, long j) {
        this.mUcePublishRequestController.setImsRegistrationStatus(true);
        this.mUcePublishRequestController.setUseExpiredEtag(this.mUceConfiguration.isUseExpiredEtag());
        this.mUceSubscribeRequestController.setImsRegistrationStatus(true);
        if (i == this.mRegistrationTech && this.mConnectedServices == j) {
            return;
        }
        int capabilityUpdateTriggerType = getCapabilityUpdateTriggerType(i);
        this.mRegistrationTech = i;
        this.mConnectedServices = j;
        if (this.mUceEventListener != null) {
            try {
                ImsLog.d(this.mSlotId, "call onRequestPublishCapabilities() with " + capabilityUpdateTriggerType);
                this.mUceEventListener.onRequestPublishCapabilities(capabilityUpdateTriggerType);
            } catch (Exception e) {
                ImsLog.e(this.mSlotId, "Exception:" + e.toString());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void imsDeregistered() {
        this.mRegistrationTech = -1;
        this.mConnectedServices = 0L;
        this.mUcePublishRequestController.setImsRegistrationStatus(false);
        this.mUceSubscribeRequestController.setImsRegistrationStatus(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void imsRegistrationStatusCheck() {
        ImsLog.d(this.mSlotId, "imsRegistrationStatusCheck");
        if (this.mImsRegistered) {
            return;
        }
        Parcel parcelObtain = Parcel.obtain();
        parcelObtain.writeInt(3006);
        this.mUceJNI.sendMessage(this.mSlotId, parcelObtain);
    }

    @Override // com.android.imsstack.enabler.uce.impl.jni.IUceJNIListener
    public void onServiceStatusMessage(Parcel parcel) {
        Message messageObtain = Message.obtain();
        int i = parcel.readInt();
        ImsLog.d(this.mSlotId, "messageType:" + i);
        if (i == 3080) {
            this.mImsRegistered = true;
            messageObtain.what = 501;
        } else if (i == 3081) {
            this.mImsRegistered = false;
            messageObtain.what = 502;
        }
        ImsLog.i(this.mSlotId, "Registration Status : " + this.mImsRegistered);
        if (this.mImsRegistered) {
            int i2 = parcel.readInt();
            ImsLog.d(this.mSlotId, "IMS registered");
            messageObtain.arg1 = i2;
            messageObtain.obj = Long.valueOf(parcel.readLong());
        } else {
            ImsLog.d(this.mSlotId, "IMS de-registered");
        }
        this.mUceAgentHandler.sendMessage(messageObtain);
    }

    @Override // com.android.imsstack.enabler.uce.impl.jni.IUceJNIListener
    public void onNetworkStatusMessage(Parcel parcel) {
        ImsLog.d(this.mSlotId, "");
        int i = parcel.readInt();
        int i2 = parcel.readInt();
        if (i == 3083) {
            ImsLog.i(this.mSlotId, "network type:" + i2);
            Message messageObtain = Message.obtain();
            messageObtain.what = 504;
            messageObtain.arg1 = i2;
            this.mUceAgentHandler.sendMessage(messageObtain);
        }
    }

    @Override // com.android.imsstack.enabler.uce.impl.jni.IUceJNIListener
    public void onReceivedRemoteOptionsMessage(Parcel parcel) {
        if (parcel.readInt() == 3072) {
            Message messageObtain = Message.obtain();
            messageObtain.what = 516;
            int i = parcel.readInt();
            UceOptionsReceivedData uceOptionsReceivedData = new UceOptionsReceivedData(parcel.readString(), parcel.readLong());
            messageObtain.arg1 = i;
            messageObtain.obj = uceOptionsReceivedData;
            this.mUceAgentHandler.sendMessage(messageObtain);
        }
    }

    @Override // com.android.imsstack.enabler.uce.impl.jni.IUceJNIListener
    public void onPublishStatusMessage(Parcel parcel) {
        Message messageObtain = Message.obtain();
        int i = parcel.readInt();
        int i2 = this.mSlotId;
        if (i == 3052) {
            ImsLog.d(i2, "Publish updated");
            messageObtain.what = 508;
            long j = parcel.readLong();
            int i3 = parcel.readInt();
            String string = parcel.readString();
            int i4 = parcel.readInt();
            String string2 = parcel.readString();
            String string3 = parcel.readString();
            int i5 = parcel.readInt();
            ImsLog.d(this.mSlotId, "responseCode:" + i3 + ", reason:" + string + ", reasonHeaderCause" + i4 + ", reasonHeaderText:" + string2 + ", capability:" + j + ", needToRetry:" + i5);
            UceResponseData uceResponseData = new UceResponseData(i3, string);
            uceResponseData.setReasonHeaderCause(i4);
            uceResponseData.setReasonHeaderText(string2);
            uceResponseData.setEtag(string3);
            uceResponseData.setCapability(j);
            uceResponseData.setNeedToRetry(i5);
            messageObtain.obj = uceResponseData;
        } else {
            ImsLog.d(i2, "un-published");
            messageObtain.what = 507;
        }
        this.mUceAgentHandler.sendMessage(messageObtain);
    }
}
