package com.android.imsstack.enabler.uce.impl.subscribe;

import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Parcel;
import android.text.TextUtils;
import com.android.imsstack.enabler.uce.impl.define.UceResponseData;
import com.android.imsstack.enabler.uce.impl.jni.IUceJNIListener;
import com.android.imsstack.enabler.uce.impl.jni.UceJNI;
import com.android.imsstack.enabler.uce.impl.utils.UceUtils;
import com.android.imsstack.enabler.uce.interf.SubscribeResponse;
import com.android.imsstack.util.ImsLog;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes.dex */
public class UceSubscribeRequestController implements IUceJNIListener {
    private boolean mIsImsRegistered;
    private HashMap mMessageHandler;
    private final int mSlotId;
    private UceJNI mUceJNI;
    private final UceSubscribeControllerHandler mUceSubscribeControllerHandler;
    private final Map mUceSubscribeRequestMap;

    public UceSubscribeRequestController(int i, Looper looper) {
        this(i, UceJNI.getInstance(), looper);
    }

    public UceSubscribeRequestController(int i, UceJNI uceJNI, Looper looper) {
        this.mUceSubscribeRequestMap = new HashMap();
        this.mMessageHandler = new HashMap();
        this.mSlotId = i;
        this.mIsImsRegistered = false;
        this.mUceSubscribeControllerHandler = new UceSubscribeControllerHandler(looper);
        this.mUceJNI = uceJNI;
        uceJNI.addListener(i, this, 3060);
        this.mUceJNI.addListener(i, this, 3061);
        this.mUceJNI.addListener(i, this, 3062);
        this.mUceJNI.addListener(i, this, 3063);
        this.mUceJNI.addListener(i, this, 3064);
    }

    public void setImsRegistrationStatus(boolean z) {
        if (this.mIsImsRegistered != z) {
            this.mIsImsRegistered = z;
            ImsLog.i(this.mSlotId, "IsImsRegistered:" + this.mIsImsRegistered);
        }
    }

    public void subscribeCapabilities(Collection collection, SubscribeResponse subscribeResponse) {
        if (!this.mIsImsRegistered) {
            sendCommandError(subscribeResponse, 9);
        } else if (collection.isEmpty()) {
            sendCommandError(subscribeResponse, 2);
        } else {
            int iGenerateKey = UceUtils.generateKey();
            subscribeCapabilities(iGenerateKey, collection, subscribeResponse, new UceSubscribeRequest(subscribeResponse, this.mSlotId, iGenerateKey));
        }
    }

    public void subscribeCapabilities(int i, Collection collection, SubscribeResponse subscribeResponse, UceSubscribeRequest uceSubscribeRequest) {
        if (!this.mIsImsRegistered) {
            sendCommandError(subscribeResponse, 9);
            return;
        }
        if (collection.isEmpty()) {
            sendCommandError(subscribeResponse, 2);
            return;
        }
        final ArrayList arrayList = new ArrayList();
        collection.forEach(new Consumer() { // from class: com.android.imsstack.enabler.uce.impl.subscribe.UceSubscribeRequestController$$ExternalSyntheticLambda0
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                arrayList.add(((Uri) obj).toString());
            }
        });
        if (uceSubscribeRequest.sendRequest(arrayList)) {
            this.mUceSubscribeRequestMap.put(Integer.valueOf(i), uceSubscribeRequest);
            ImsLog.d(this.mSlotId, "add key:" + i);
        }
    }

    public Handler getHandler() {
        return this.mUceSubscribeControllerHandler;
    }

    public void setRequestWithKey(int i, UceSubscribeRequest uceSubscribeRequest) {
        this.mUceSubscribeRequestMap.put(Integer.valueOf(i), uceSubscribeRequest);
    }

    public UceSubscribeRequest getRequestWithKey(int i) {
        return (UceSubscribeRequest) this.mUceSubscribeRequestMap.get(Integer.valueOf(i));
    }

    class UceSubscribeControllerHandler extends Handler {
        private UceSubscribeMessageHandler mCommandMsgHandler;
        private UceSubscribeMessageHandler mNotifyMsgHandler;
        private UceSubscribeMessageHandler mResourceTerminatedMsgHandler;
        private UceSubscribeMessageHandler mResponseMsgHandler;
        private UceSubscribeMessageHandler mTerminatedMsgHandler;

        public UceSubscribeControllerHandler(Looper looper) {
            super(looper);
            this.mResponseMsgHandler = new UceSubscribeMessageHandler() { // from class: com.android.imsstack.enabler.uce.impl.subscribe.UceSubscribeRequestController.UceSubscribeControllerHandler.1
                @Override // com.android.imsstack.enabler.uce.impl.subscribe.UceSubscribeMessageHandler
                public void onHandle(Message message) {
                    int i = message.arg1;
                    UceSubscribeRequest subscribeRequest = UceSubscribeRequestController.this.getSubscribeRequest(i);
                    if (subscribeRequest == null) {
                        ImsLog.e(UceSubscribeRequestController.this.mSlotId, "Do not find request for Key=" + i);
                        return;
                    }
                    UceResponseData uceResponseData = (UceResponseData) message.obj;
                    int responseCode = uceResponseData.getResponseCode();
                    subscribeRequest.informNetworkResponse(responseCode, uceResponseData.getReason(), uceResponseData.getReasonHeaderCause(), uceResponseData.getReasonHeaderText());
                    if (responseCode == 200 || responseCode == 202) {
                        return;
                    }
                    UceSubscribeRequestController.this.removeSubscribeRequest(i);
                }
            };
            this.mNotifyMsgHandler = new UceSubscribeMessageHandler() { // from class: com.android.imsstack.enabler.uce.impl.subscribe.UceSubscribeRequestController.UceSubscribeControllerHandler.2
                @Override // com.android.imsstack.enabler.uce.impl.subscribe.UceSubscribeMessageHandler
                public void onHandle(Message message) {
                    int i = message.arg1;
                    UceSubscribeRequest subscribeRequest = UceSubscribeRequestController.this.getSubscribeRequest(i);
                    if (subscribeRequest == null) {
                        ImsLog.e(UceSubscribeRequestController.this.mSlotId, "Do not find request for Key=" + i);
                        return;
                    }
                    subscribeRequest.informCapabilitiesUpdate((List) message.obj);
                }
            };
            this.mCommandMsgHandler = new UceSubscribeMessageHandler() { // from class: com.android.imsstack.enabler.uce.impl.subscribe.UceSubscribeRequestController.UceSubscribeControllerHandler.3
                @Override // com.android.imsstack.enabler.uce.impl.subscribe.UceSubscribeMessageHandler
                public void onHandle(Message message) {
                    int i = message.arg1;
                    UceSubscribeRequest subscribeRequest = UceSubscribeRequestController.this.getSubscribeRequest(i);
                    if (subscribeRequest == null) {
                        ImsLog.e(UceSubscribeRequestController.this.mSlotId, "Do not find request for Key=" + i);
                        return;
                    }
                    subscribeRequest.informCommandError(message.arg2);
                    UceSubscribeRequestController.this.removeSubscribeRequest(i);
                }
            };
            this.mTerminatedMsgHandler = new UceSubscribeMessageHandler() { // from class: com.android.imsstack.enabler.uce.impl.subscribe.UceSubscribeRequestController.UceSubscribeControllerHandler.4
                @Override // com.android.imsstack.enabler.uce.impl.subscribe.UceSubscribeMessageHandler
                public void onHandle(Message message) {
                    int i = message.arg1;
                    UceSubscribeRequest subscribeRequest = UceSubscribeRequestController.this.getSubscribeRequest(i);
                    if (subscribeRequest == null) {
                        ImsLog.e(UceSubscribeRequestController.this.mSlotId, "Do not find request for Key=" + i);
                        return;
                    }
                    subscribeRequest.informTerminate(message.getData().getString("reason"), message.arg2);
                    UceSubscribeRequestController.this.removeSubscribeRequest(i);
                }
            };
            this.mResourceTerminatedMsgHandler = new UceSubscribeMessageHandler() { // from class: com.android.imsstack.enabler.uce.impl.subscribe.UceSubscribeRequestController.UceSubscribeControllerHandler.5
                @Override // com.android.imsstack.enabler.uce.impl.subscribe.UceSubscribeMessageHandler
                public void onHandle(Message message) {
                    int i = message.arg1;
                    UceSubscribeRequest subscribeRequest = UceSubscribeRequestController.this.getSubscribeRequest(i);
                    if (subscribeRequest == null) {
                        ImsLog.e(UceSubscribeRequestController.this.mSlotId, "Do not find request for Key=" + i);
                        return;
                    }
                    subscribeRequest.informResourceTerminate((ArrayList) message.obj);
                }
            };
            UceSubscribeRequestController.this.mMessageHandler.put(509, this.mResponseMsgHandler);
            UceSubscribeRequestController.this.mMessageHandler.put(510, this.mNotifyMsgHandler);
            UceSubscribeRequestController.this.mMessageHandler.put(511, this.mCommandMsgHandler);
            UceSubscribeRequestController.this.mMessageHandler.put(512, this.mTerminatedMsgHandler);
            UceSubscribeRequestController.this.mMessageHandler.put(513, this.mResourceTerminatedMsgHandler);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            UceSubscribeRequestController uceSubscribeRequestController = UceSubscribeRequestController.this;
            if (message == null) {
                ImsLog.e(uceSubscribeRequestController.mSlotId, "Message is null");
                return;
            }
            UceSubscribeMessageHandler uceSubscribeMessageHandler = (UceSubscribeMessageHandler) uceSubscribeRequestController.mMessageHandler.get(Integer.valueOf(message.what));
            if (uceSubscribeMessageHandler == null) {
                ImsLog.e(UceSubscribeRequestController.this.mSlotId, "message can not be handled.");
            } else {
                uceSubscribeMessageHandler.onHandle(message);
            }
        }
    }

    private void sendCommandError(SubscribeResponse subscribeResponse, int i) {
        ImsLog.d(this.mSlotId, "sendCommandError:" + i);
        try {
            subscribeResponse.onCommandError(i);
        } catch (Exception e) {
            ImsLog.e(this.mSlotId, "Exception:" + e.toString());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public UceSubscribeRequest getSubscribeRequest(int i) {
        try {
            return (UceSubscribeRequest) this.mUceSubscribeRequestMap.get(Integer.valueOf(i));
        } catch (ClassCastException e) {
            ImsLog.e(this.mSlotId, "ClassCastException:" + e.toString());
            return null;
        } catch (NullPointerException e2) {
            ImsLog.e(this.mSlotId, "NullPointerException:" + e2.toString());
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeSubscribeRequest(int i) {
        try {
            this.mUceSubscribeRequestMap.remove(Integer.valueOf(i));
            ImsLog.d(this.mSlotId, "remove key:" + i);
        } catch (ClassCastException e) {
            ImsLog.e(this.mSlotId, "ClassCastException:" + e.toString());
        } catch (NullPointerException e2) {
            ImsLog.e(this.mSlotId, "NullPointerException:" + e2.toString());
        } catch (UnsupportedOperationException e3) {
            ImsLog.e(this.mSlotId, "UnsupportedOperationException:" + e3.toString());
        }
    }

    @Override // com.android.imsstack.enabler.uce.impl.jni.IUceJNIListener
    public void onSubscribeResponseMessage(Parcel parcel) {
        Message messageObtain = Message.obtain();
        int i = 0;
        switch (parcel.readInt()) {
            case 3060:
                ImsLog.d(this.mSlotId, "UCE_SUBSCRIBE_RESPONSE_IND");
                messageObtain.what = 509;
                int i2 = parcel.readInt();
                int i3 = parcel.readInt();
                String string = parcel.readString();
                int i4 = parcel.readInt();
                String string2 = parcel.readString();
                ImsLog.d(this.mSlotId, "responseCode:" + i3 + ", reason:" + string + "reasonHeaderCause" + i4 + "reasonHeaderText:" + string2);
                messageObtain.arg1 = i2;
                UceResponseData uceResponseData = new UceResponseData(i3, string);
                uceResponseData.setReasonHeaderCause(i4);
                uceResponseData.setReasonHeaderText(string2);
                messageObtain.obj = uceResponseData;
                break;
            case 3061:
                ImsLog.d(this.mSlotId, "UCE_PRESENCE_NOTIFY_IND");
                messageObtain.what = 510;
                int i5 = parcel.readInt();
                int i6 = parcel.readInt();
                ArrayList arrayList = new ArrayList();
                while (i < i6) {
                    arrayList.add(parcel.readString());
                    i++;
                }
                messageObtain.arg1 = i5;
                messageObtain.obj = arrayList;
                break;
            case 3062:
                ImsLog.d(this.mSlotId, "UCE_SUBSCRIBE_CMD_ERROR_IND");
                messageObtain.what = 511;
                int i7 = parcel.readInt();
                int i8 = parcel.readInt();
                messageObtain.arg1 = i7;
                messageObtain.arg2 = i8;
                break;
            case 3063:
                ImsLog.d(this.mSlotId, "UCE_SUBSCRIBE_RESOURCE_TERMINATED_IND");
                messageObtain.what = 513;
                int i9 = parcel.readInt();
                int i10 = parcel.readInt();
                ArrayList arrayList2 = new ArrayList();
                while (i < i10) {
                    String string3 = parcel.readString();
                    String string4 = parcel.readString();
                    if (!TextUtils.isEmpty(string3)) {
                        arrayList2.add(new UceResourceInfo(string3, string4));
                    }
                    i++;
                }
                messageObtain.arg1 = i9;
                messageObtain.obj = arrayList2;
                break;
            case 3064:
                ImsLog.d(this.mSlotId, "UCE_SUBSCRIBE_TERMINATED_IND");
                messageObtain.what = 512;
                int i11 = parcel.readInt();
                String string5 = parcel.readString();
                int i12 = parcel.readInt();
                messageObtain.arg1 = i11;
                messageObtain.arg2 = i12;
                Bundle bundle = new Bundle();
                bundle.putString("reason", string5);
                messageObtain.setData(bundle);
                break;
            default:
                return;
        }
        this.mUceSubscribeControllerHandler.sendMessage(messageObtain);
    }
}
