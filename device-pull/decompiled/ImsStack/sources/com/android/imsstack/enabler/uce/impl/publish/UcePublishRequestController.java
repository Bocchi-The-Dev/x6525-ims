package com.android.imsstack.enabler.uce.impl.publish;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Parcel;
import com.android.imsstack.enabler.uce.impl.define.UceResponseData;
import com.android.imsstack.enabler.uce.impl.define.UceServiceIds$ServiceIds;
import com.android.imsstack.enabler.uce.impl.jni.IUceJNIListener;
import com.android.imsstack.enabler.uce.impl.jni.UceJNI;
import com.android.imsstack.enabler.uce.impl.utils.UceUtils;
import com.android.imsstack.enabler.uce.interf.PublishResponse;
import com.android.imsstack.util.ImsLog;
import java.lang.ref.WeakReference;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class UcePublishRequestController implements IUceJNIListener {
    private long mActiveCapability;
    private UcePublishRequest mActiveRequest;
    private boolean mIsImsRegistered;
    public boolean mIsUseExpiedEtag;
    private long mPendingCapability;
    private UcePublishRequest mPendingRequest;
    private final int mSlotId;
    private UceJNI mUceJNI;
    private final UcePublishControllerHandler mUcePublishControllerHandler;

    private boolean isExtended(long j) {
        return ((j & 2) == 2 && (j & 4) == 4) || (j & 8) == 8 || (j & 16) == 16 || (j & 64) == 64;
    }

    public UcePublishRequestController(int i, Looper looper) {
        this(i, UceJNI.getInstance(), looper);
    }

    public UcePublishRequestController(int i, UceJNI uceJNI, Looper looper) {
        this.mSlotId = i;
        this.mUcePublishControllerHandler = new UcePublishControllerHandler(this, looper);
        this.mIsImsRegistered = false;
        this.mActiveRequest = null;
        this.mPendingRequest = null;
        this.mActiveCapability = 0L;
        this.mPendingCapability = 0L;
        this.mUceJNI = uceJNI;
        uceJNI.addListener(i, this, 3051);
        this.mUceJNI.addListener(i, this, 3054);
        this.mIsUseExpiedEtag = false;
    }

    public void setImsRegistrationStatus(boolean z) {
        if (this.mIsImsRegistered != z) {
            this.mIsImsRegistered = z;
            ImsLog.i(this.mSlotId, "IsImsRegistered:" + this.mIsImsRegistered);
        }
        if (this.mIsImsRegistered) {
            return;
        }
        this.mActiveCapability = 0L;
        this.mPendingCapability = 0L;
        this.mActiveRequest = null;
        this.mPendingRequest = null;
    }

    public void setUseExpiredEtag(boolean z) {
        this.mIsUseExpiedEtag = z;
        ImsLog.i(this.mSlotId, "mIsUseExpiedEtag:" + this.mIsUseExpiedEtag);
    }

    public void setCapability(long j) {
        ImsLog.i(this.mSlotId, "setCapability:" + j);
        this.mActiveCapability = j;
    }

    public void publishCapabilities(String str, PublishResponse publishResponse) {
        if (!this.mIsImsRegistered) {
            sendCommandError(publishResponse, 9);
            return;
        }
        long capability = getCapability(str);
        ImsLog.d(this.mSlotId, "publishCapabilities:mActiveCapability=" + this.mActiveCapability + ", newCapability=" + capability);
        if (this.mActiveCapability == capability) {
            sendCommandError(publishResponse, 10);
        } else {
            publishCapabilities(str, publishResponse, new UcePublishRequest(publishResponse, this.mSlotId, UceUtils.generateKey(), this.mIsUseExpiedEtag));
        }
    }

    public void publishCapabilities(String str, PublishResponse publishResponse, UcePublishRequest ucePublishRequest) {
        if (!this.mIsImsRegistered) {
            sendCommandError(publishResponse, 9);
            return;
        }
        long capability = getCapability(str);
        ImsLog.d(this.mSlotId, "publishCapabilities:mActiveCapability=" + this.mActiveCapability + ", newCapability=" + capability);
        if (this.mActiveCapability == capability) {
            sendCommandError(publishResponse, 10);
            return;
        }
        ucePublishRequest.setRequestInfo(str, isExtended(capability), capability);
        if (this.mActiveRequest == null) {
            this.mActiveRequest = ucePublishRequest;
            if (!ucePublishRequest.sendRequest()) {
                this.mActiveRequest = null;
                return;
            } else {
                this.mActiveCapability = capability;
                return;
            }
        }
        ImsLog.d(this.mSlotId, "publishCapabilities:set pending capability=" + capability);
        this.mPendingRequest = ucePublishRequest;
        this.mPendingCapability = capability;
    }

    public void deletePendingRequest() {
        UcePublishRequest ucePublishRequest = this.mPendingRequest;
        if (ucePublishRequest == null) {
            return;
        }
        ucePublishRequest.informCommandError(9);
        this.mPendingRequest = null;
        this.mPendingCapability = 0L;
    }

    public void handlePendingRequest() {
        UcePublishRequest ucePublishRequest = this.mPendingRequest;
        if (ucePublishRequest == null) {
            return;
        }
        if (ucePublishRequest.sendRequest()) {
            this.mActiveRequest = this.mPendingRequest;
            this.mActiveCapability = this.mPendingCapability;
        }
        this.mPendingRequest = null;
        this.mPendingCapability = 0L;
    }

    /* JADX WARN: Code duplicated, block: B:13:0x0062  */
    public long getCapability(String str) {
        long j;
        if (str.contains(UceServiceIds$ServiceIds.SERVICE_ID_PRESENCE.getId())) {
            ImsLog.d(this.mSlotId, "presence");
            j = 1;
        } else {
            j = 0;
        }
        UceServiceIds$ServiceIds uceServiceIds$ServiceIds = UceServiceIds$ServiceIds.SERVICE_ID_IPCALL;
        if (str.contains(uceServiceIds$ServiceIds.getId())) {
            long j2 = 2 | j;
            String strSubstring = str.substring(str.indexOf(uceServiceIds$ServiceIds.getId()));
            if (strSubstring.contains("<caps:video>")) {
                String strSubstring2 = strSubstring.substring(strSubstring.indexOf("<caps:video>"));
                if (strSubstring2.substring(12, strSubstring2.indexOf("</caps:video>")).equals("true")) {
                    j |= 6;
                    ImsLog.d(this.mSlotId, "ip vioeo call");
                } else {
                    j = j2;
                }
            } else {
                j = j2;
            }
        }
        long capabilitiesAssociatedWithMessage = j | getCapabilitiesAssociatedWithMessage(str) | getCapabilitiesAssociatedWithFT(str) | getCapabilitiesAssociatedWithChatbot(str) | getCapabilitiesAssociatedWithCallComposer(str);
        if (str.contains(UceServiceIds$ServiceIds.SERVICE_ID_GEOLOCATION_PUSH.getId())) {
            capabilitiesAssociatedWithMessage |= 2048;
            ImsLog.d(this.mSlotId, "geolocation push");
        }
        if (str.contains(UceServiceIds$ServiceIds.SERVICE_ID_SHARED_MAP.getId())) {
            capabilitiesAssociatedWithMessage |= 4096;
            ImsLog.d(this.mSlotId, "shared map");
        }
        if (str.contains(UceServiceIds$ServiceIds.SERVICE_ID_SHARED_SKETCH.getId())) {
            capabilitiesAssociatedWithMessage |= 8192;
            ImsLog.d(this.mSlotId, "shared sketch");
        }
        if (str.contains(UceServiceIds$ServiceIds.SERVICE_ID_POST_CALL.getId())) {
            capabilitiesAssociatedWithMessage |= 65536;
            ImsLog.d(this.mSlotId, "post call");
        }
        if (str.contains(UceServiceIds$ServiceIds.SERVICE_ID_GEOLOCATION_PUSH_VIA_SMS.getId())) {
            capabilitiesAssociatedWithMessage |= 1048576;
            ImsLog.d(this.mSlotId, "geolocation push via SMS");
        }
        if (str.contains(UceServiceIds$ServiceIds.SERVICE_ID_FILE_TRANSFER_VIA_SMS.getId())) {
            capabilitiesAssociatedWithMessage |= 2097152;
            ImsLog.d(this.mSlotId, "file transfer via SMS");
        }
        if (!str.contains(UceServiceIds$ServiceIds.SERVICE_ID_CANCEL_MESSAGE.getId())) {
            return capabilitiesAssociatedWithMessage;
        }
        long j3 = capabilitiesAssociatedWithMessage | 4194304;
        ImsLog.d(this.mSlotId, "cancel message");
        return j3;
    }

    public void setActiveRequest(UcePublishRequest ucePublishRequest) {
        this.mActiveRequest = ucePublishRequest;
    }

    public UcePublishRequest getActiveRequest() {
        return this.mActiveRequest;
    }

    public void setPendingRequest(UcePublishRequest ucePublishRequest) {
        this.mPendingRequest = ucePublishRequest;
    }

    public UcePublishRequest getPendingRequest() {
        return this.mPendingRequest;
    }

    public long getPendingCapability() {
        return this.mPendingCapability;
    }

    public Handler getHandler() {
        return this.mUcePublishControllerHandler;
    }

    private long getCapabilitiesAssociatedWithMessage(String str) {
        long j;
        if (str.contains(UceServiceIds$ServiceIds.SERVICE_ID_STANDALONE_MESSAGING.getId())) {
            ImsLog.d(this.mSlotId, "standalone message");
            j = 8;
        } else {
            j = 0;
        }
        if (str.contains(UceServiceIds$ServiceIds.SERVICE_ID_CHAT_SESSION.getId())) {
            j |= 16;
            ImsLog.d(this.mSlotId, "chat session");
        }
        if (str.contains(UceServiceIds$ServiceIds.SERVICE_ID_IM_SESSION.getId())) {
            j |= 32;
            ImsLog.d(this.mSlotId, "im session");
        }
        if (!str.contains(UceServiceIds$ServiceIds.SERVICE_ID_FULL_STORE_FORWARD_GROUP_CHAT.getId())) {
            return j;
        }
        long j2 = j | 256;
        ImsLog.d(this.mSlotId, "full store forward group chat");
        return j2;
    }

    private long getCapabilitiesAssociatedWithFT(String str) {
        long j = str.contains(UceServiceIds$ServiceIds.SERVICE_ID_FILE_TRANSFER_THUMBNAIL.getId()) ? 512L : 0L;
        if (str.contains(UceServiceIds$ServiceIds.SERVICE_ID_FILE_TRANSFER_HTTP.getId())) {
            j |= 1024;
            ImsLog.d(this.mSlotId, "file transfer HTTP");
        }
        UceServiceIds$ServiceIds uceServiceIds$ServiceIds = UceServiceIds$ServiceIds.SERVICE_ID_FILE_TRANSFER;
        if (!str.contains(uceServiceIds$ServiceIds.getId())) {
            return j;
        }
        String strSubstring = str.substring(str.indexOf(uceServiceIds$ServiceIds.getId()));
        if (!strSubstring.substring(0, strSubstring.indexOf("</op:service-id>")).equalsIgnoreCase(uceServiceIds$ServiceIds.getId())) {
            return j;
        }
        String strSubstring2 = strSubstring.substring(strSubstring.indexOf("<op:version>"));
        String strSubstring3 = strSubstring2.substring(12, strSubstring2.indexOf("</op:version>"));
        if (strSubstring3.equals(uceServiceIds$ServiceIds.getVersion())) {
            j |= 64;
            ImsLog.d(this.mSlotId, "file transfer");
        }
        if (!strSubstring3.equals(UceServiceIds$ServiceIds.SERVICE_ID_FT_STORE_FORWARD.getVersion())) {
            return j;
        }
        long j2 = j | 128;
        ImsLog.d(this.mSlotId, "file transfer store forward");
        return j2;
    }

    private long getCapabilitiesAssociatedWithChatbot(String str) {
        long j;
        if (str.contains(UceServiceIds$ServiceIds.SERVICE_ID_CHATBOT_COMMUNICATION_SESSION.getId())) {
            ImsLog.d(this.mSlotId, "chatbot communication session");
            j = 131072;
        } else {
            j = 0;
        }
        if (str.contains(UceServiceIds$ServiceIds.SERVICE_ID_CHATBOT_STADNALONE_MESSAGING.getId())) {
            j |= 262144;
            ImsLog.d(this.mSlotId, "chatbot standalone message");
        }
        if (!str.contains(UceServiceIds$ServiceIds.SERVICE_ID_CHATBOT_EXTEND_MESSAGE.getId())) {
            return j;
        }
        long j2 = j | 524288;
        ImsLog.d(this.mSlotId, "chatbot extend message");
        return j2;
    }

    private long getCapabilitiesAssociatedWithCallComposer(String str) {
        UceServiceIds$ServiceIds uceServiceIds$ServiceIds = UceServiceIds$ServiceIds.SERVICE_ID_CALL_COMPOSER_V1;
        long j = 0;
        if (str.contains(uceServiceIds$ServiceIds.getId())) {
            String strSubstring = str.substring(str.indexOf(uceServiceIds$ServiceIds.getId()));
            String strSubstring2 = strSubstring.substring(strSubstring.indexOf("<op:version>"));
            String strSubstring3 = strSubstring2.substring(12, strSubstring2.indexOf("</op:version>"));
            if (strSubstring3.equals(uceServiceIds$ServiceIds.getVersion())) {
                ImsLog.d(this.mSlotId, "call composer V1");
                j = 16384;
            }
            if (strSubstring3.equals(UceServiceIds$ServiceIds.SERVICE_ID_CALL_COMPOSER_V2.getVersion())) {
                long j2 = 32768 | j;
                ImsLog.d(this.mSlotId, "call composer V2");
                return j2;
            }
        }
        return j;
    }

    private void sendCommandError(PublishResponse publishResponse, int i) {
        ImsLog.d(this.mSlotId, "sendCommandError:" + i);
        try {
            publishResponse.onCommandError(i);
        } catch (Exception e) {
            ImsLog.e(this.mSlotId, "Exception:" + e.toString());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteActiveRequest() {
        this.mActiveRequest = null;
        this.mActiveCapability = 0L;
    }

    class UcePublishControllerHandler extends Handler {
        private UcePublishMessageHandler mCommandMsgHandler;
        private HashMap mMessageHandler;
        private UcePublishMessageHandler mResponseMsgHandler;
        private final WeakReference mUcePublishControllerRef;

        public UcePublishControllerHandler(UcePublishRequestController ucePublishRequestController, Looper looper) {
            super(looper);
            this.mMessageHandler = new HashMap();
            this.mResponseMsgHandler = new UcePublishMessageHandler() { // from class: com.android.imsstack.enabler.uce.impl.publish.UcePublishRequestController.UcePublishControllerHandler.1
                @Override // com.android.imsstack.enabler.uce.impl.publish.UcePublishMessageHandler
                public void onHandle(Message message, UcePublishRequestController ucePublishRequestController2) {
                    int i = message.arg1;
                    UcePublishRequest activeRequest = ucePublishRequestController2.getActiveRequest();
                    if (activeRequest == null || activeRequest.getKey() != i) {
                        ImsLog.e(UcePublishRequestController.this.mSlotId, "Do not find request for Key=" + i);
                        return;
                    }
                    UceResponseData uceResponseData = (UceResponseData) message.obj;
                    int responseCode = uceResponseData.getResponseCode();
                    String reason = uceResponseData.getReason();
                    int reasonHeaderCause = uceResponseData.getReasonHeaderCause();
                    String reasonHeaderText = uceResponseData.getReasonHeaderText();
                    String etag = uceResponseData.getEtag();
                    long capability = uceResponseData.getCapability();
                    activeRequest.informNetworkResponse(responseCode, reason, reasonHeaderCause, reasonHeaderText, etag);
                    ucePublishRequestController2.deleteActiveRequest();
                    ucePublishRequestController2.setCapability(capability);
                    ucePublishRequestController2.handlePendingRequest();
                }
            };
            this.mCommandMsgHandler = new UcePublishMessageHandler() { // from class: com.android.imsstack.enabler.uce.impl.publish.UcePublishRequestController.UcePublishControllerHandler.2
                @Override // com.android.imsstack.enabler.uce.impl.publish.UcePublishMessageHandler
                public void onHandle(Message message, UcePublishRequestController ucePublishRequestController2) {
                    int i = message.arg1;
                    UcePublishRequest activeRequest = ucePublishRequestController2.getActiveRequest();
                    if (activeRequest == null || activeRequest.getKey() != i) {
                        ImsLog.e(UcePublishRequestController.this.mSlotId, "Do not find request for Key=" + i);
                        return;
                    }
                    activeRequest.informCommandError(message.arg2);
                    ucePublishRequestController2.deleteActiveRequest();
                    ucePublishRequestController2.handlePendingRequest();
                }
            };
            this.mMessageHandler.put(505, this.mResponseMsgHandler);
            this.mMessageHandler.put(506, this.mCommandMsgHandler);
            this.mUcePublishControllerRef = new WeakReference(ucePublishRequestController);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message == null) {
                ImsLog.e(UcePublishRequestController.this.mSlotId, "Message is null");
                return;
            }
            UcePublishRequestController ucePublishRequestController = (UcePublishRequestController) this.mUcePublishControllerRef.get();
            if (ucePublishRequestController == null) {
                return;
            }
            UcePublishMessageHandler ucePublishMessageHandler = (UcePublishMessageHandler) this.mMessageHandler.get(Integer.valueOf(message.what));
            if (ucePublishMessageHandler == null) {
                ImsLog.e(UcePublishRequestController.this.mSlotId, "message can not be handled.");
            } else {
                ucePublishMessageHandler.onHandle(message, ucePublishRequestController);
            }
        }
    }

    @Override // com.android.imsstack.enabler.uce.impl.jni.IUceJNIListener
    public void onPublishResponseMessage(Parcel parcel) {
        ImsLog.d("");
        Message messageObtain = Message.obtain();
        if (parcel.readInt() == 3051) {
            messageObtain.what = 505;
            int i = parcel.readInt();
            long j = parcel.readLong();
            int i2 = parcel.readInt();
            String string = parcel.readString();
            int i3 = parcel.readInt();
            String string2 = parcel.readString();
            String string3 = parcel.readString();
            int i4 = parcel.readInt();
            ImsLog.d(this.mSlotId, "response:" + i2 + ", reason:" + string + ", reasonHeaderCause:" + i3 + ", reasonHeaderText:" + string2 + ", etag:" + string3 + ", needToRetry:" + i4);
            messageObtain.arg1 = i;
            UceResponseData uceResponseData = new UceResponseData(i2, string);
            uceResponseData.setReasonHeaderCause(i3);
            uceResponseData.setReasonHeaderText(string2);
            uceResponseData.setEtag(string3);
            uceResponseData.setCapability(j);
            uceResponseData.setNeedToRetry(i4);
            messageObtain.obj = uceResponseData;
        } else {
            messageObtain.what = 506;
            int i5 = parcel.readInt();
            int i6 = parcel.readInt();
            messageObtain.arg1 = i5;
            messageObtain.arg2 = i6;
        }
        this.mUcePublishControllerHandler.sendMessage(messageObtain);
    }
}
