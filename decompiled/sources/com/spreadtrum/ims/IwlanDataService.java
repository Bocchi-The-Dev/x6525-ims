package com.spreadtrum.ims;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.LinkProperties;
import android.os.AsyncResult;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.telephony.data.DataCallResponse;
import android.telephony.data.DataProfile;
import android.telephony.data.DataService;
import android.telephony.data.DataServiceCallback;
import android.telephony.data.IDataService;
import android.telephony.data.NetworkSliceInfo;
import android.telephony.data.TrafficDescriptor;
import android.util.Log;
import android.util.SparseArray;
import com.android.ims.internal.IImsDataCallListChangedCallback;
import com.android.ims.internal.IImsServiceEx;
import com.android.ims.internal.IVoWiFiAttachCallback;
import com.android.ims.internal.ImsManagerEx;
import com.android.internal.telephony.CommandException;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class IwlanDataService extends DataService {
    private static final boolean DBG = true;
    private static final int DEACTIVATE_DATA_ALL_COMPLETE = 2;
    private static final int IMS_DATA_CALL_LIST_CHANGED = 1002;
    private static final int IWLAN_PDN_STATE_CHANGED = 1001;
    private static final int REQUEST_DATA_CALL_LIST_COMPLETE = 5;
    private static final int SETUP_DATA_CALL_COMPLETE = 1;
    private static final int SET_DATA_PROFILE_COMPLETE = 4;
    private static final int SET_INITIAL_ATTACH_APN_COMPLETE = 3;
    private static final String TAG = IwlanDataService.class.getSimpleName();
    private static final int VOWIFI_IMS_DATA_CALL_CID = 100;
    private static final int VOWIFI_MMS_DATA_CALL_CID = 101;
    public IImsServiceEx mIImsServiceEx;
    public boolean mIsImsListenerRegistered;
    public int[] mIwlanPdnState;
    private TelephonyManager mTelephonyManager;
    public final DataServiceHandler mHandler = new DataServiceHandler(this);
    public SparseArray<IwlanDataServiceProvider> mIwlanProviderArray = new SparseArray<>();
    private int mPhoneCount = 2;
    private List<DataCallResponse> mDataCallList = new ArrayList();
    private BroadcastReceiver mImsIntentReceiver = new BroadcastReceiver() { // from class: com.spreadtrum.ims.IwlanDataService.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            IwlanDataService.this.tryRegisterImsListener();
        }
    };
    private IVoWiFiAttachCallback.Stub mImsListenerBinder = new IVoWiFiAttachCallback.Stub() { // from class: com.spreadtrum.ims.IwlanDataService.2
        @Override // com.android.ims.internal.IVoWiFiAttachCallback
        public void onVoWiFiAttachStateChanged(int slotId, int pdnState) {
            if (!SubscriptionManager.isValidSlotIndex(slotId)) {
                IwlanDataService.this.log("onVoWiFiAttachStateChanged, invalid slotId:" + slotId);
                return;
            }
            for (int i = 0; i < IwlanDataService.this.mPhoneCount; i++) {
                boolean isVoWifiRegistered = IwlanDataService.this.isVoWiFiRegisteredForPhone(i);
                if (IwlanDataService.this.mIwlanPdnState[i] != pdnState) {
                    IwlanDataService.this.log("onVoWiFiAttachStateChanged, slot:" + i + " pdnState:" + pdnState + " register:" + isVoWifiRegistered);
                    IwlanDataService.this.mIwlanPdnState[i] = pdnState;
                    IwlanDataService.this.mHandler.sendMessage(IwlanDataService.this.mHandler.obtainMessage(1001, i, IwlanDataService.this.mIwlanPdnState[i]));
                }
            }
        }
    };
    private IImsDataCallListChangedCallback.Stub mImsDataCallListenerBinder = new IImsDataCallListChangedCallback.Stub() { // from class: com.spreadtrum.ims.IwlanDataService.3
        @Override // com.android.ims.internal.IImsDataCallListChangedCallback
        public void onImsDataCallListChanged(int slotId, List<com.android.ims.internal.DataCallResponse> dcList) {
            if (!SubscriptionManager.isValidSlotIndex(slotId)) {
                IwlanDataService.this.log("onImsDataCallListChanged, invalid slotId:" + slotId);
                return;
            }
            IwlanDataServiceProvider provider = IwlanDataService.this.mIwlanProviderArray.get(new Integer(slotId).intValue());
            if (provider != null) {
                List<DataCallResponse> dataCallResponse = new ArrayList<>();
                if (dcList != null) {
                    for (com.android.ims.internal.DataCallResponse result : dcList) {
                        dataCallResponse.add(IwlanDataService.convertHalDataCallResult(result));
                    }
                }
                provider.notifyDataCallListChanged(dataCallResponse);
            }
        }
    };

    public void onCreate() {
        log("IWLAN Data Service onCreate.");
        super.onCreate();
        this.mTelephonyManager = (TelephonyManager) getApplicationContext().getSystemService("phone");
        this.mPhoneCount = this.mTelephonyManager.getActiveModemCount();
        this.mIwlanPdnState = new int[this.mPhoneCount];
        for (int i = 0; i < this.mPhoneCount; i++) {
            this.mIwlanProviderArray.put(i, new IwlanDataServiceProvider(i));
            this.mIwlanPdnState[i] = 0;
        }
        tryRegisterImsListener();
        IntentFilter filter = new IntentFilter();
        filter.addAction("com.android.ims.IMS_SERVICE_UP");
        getApplicationContext().registerReceiver(this.mImsIntentReceiver, filter);
    }

    public class IwlanDataServiceProvider extends DataService.DataServiceProvider {
        static final int ACTION_DEACTIVATE_DATA = 2;
        static final int ACTION_NONE = 0;
        static final int ACTION_SETUP_DATA_CALL = 1;
        public int mActionType;
        private final Map<Integer, DataServiceCallback> mCallbackMap;
        private final Handler mHandler;
        private Messenger mMessenger;
        private final int mSlotIndex;

        public boolean isStartPdnActive() {
            return this.mActionType == 1;
        }

        public boolean isStartPdnDeactive() {
            return this.mActionType == 2;
        }

        public void resetActionType() {
            this.mActionType = 0;
        }

        public Message getResponseMessage(int what) {
            for (Map.Entry<Integer, DataServiceCallback> entry : this.mCallbackMap.entrySet()) {
                int msgWhat = entry.getKey().intValue();
                if (msgWhat == what) {
                    return Message.obtain(this.mHandler, what);
                }
            }
            return null;
        }

        public DataCallResponse getPdnResponse(boolean isActive) {
            int cause = 65535;
            if (isActive) {
                cause = 0;
            }
            return new DataCallResponse(cause, 0, 100, isActive ? 2 : 0, 0, (String) null, (List) null, (List) null, (List) null, (List) null, 0);
        }

        public void notifyActionComplete() {
            DataCallResponse response = null;
            IwlanDataService.this.log("notifyActionComplete slot:" + getSlotIndex() + " mIwlanPdnState:" + IwlanDataService.this.mIwlanPdnState[getSlotIndex()] + " mActionType:" + this.mActionType);
            if (!isStartPdnActive() || !isStartPdnDeactive()) {
                return;
            }
            Message msg = getResponseMessage(isStartPdnActive() ? 1 : 2);
            if (msg == null) {
                IwlanDataService.this.log("notifyActionComplete， Can not find msg");
                return;
            }
            boolean actionSuccess = false;
            if (isStartPdnActive() && IwlanDataService.this.isPdnActived(getSlotIndex())) {
                response = getPdnResponse(true);
                actionSuccess = true;
            } else if (isStartPdnDeactive() && IwlanDataService.this.isPdnDeactived(getSlotIndex())) {
                actionSuccess = true;
            }
            AsyncResult.forMessage(msg, response, actionSuccess ? null : new CommandException(CommandException.Error.GENERIC_FAILURE));
            msg.sendToTarget();
            resetActionType();
        }

        private IwlanDataServiceProvider(final int slotId) {
            super(IwlanDataService.this, slotId);
            this.mCallbackMap = new HashMap();
            this.mActionType = 0;
            this.mSlotIndex = slotId;
            this.mHandler = new Handler(Looper.myLooper()) { // from class: com.spreadtrum.ims.IwlanDataService.IwlanDataServiceProvider.1
                @Override // android.os.Handler
                public void handleMessage(Message message) {
                    DataServiceCallback callback = (DataServiceCallback) IwlanDataServiceProvider.this.mCallbackMap.remove(Integer.valueOf(message.what));
                    if (callback == null) {
                        IwlanDataService.this.log("handleMessage callback is null, msg: " + message.what);
                    }
                    Bundle bundle = message.getData();
                    boolean exception = bundle.getBoolean("hasException", false);
                    IwlanDataService.this.log("handleMessage callback has exception: " + exception);
                    switch (message.what) {
                        case 1:
                            if (exception) {
                                IwlanDataService.this.setMmsTransportState(slotId, true);
                            }
                            com.android.ims.internal.DataCallResponse extResponse = null;
                            if (bundle.getParcelable("result", com.android.ims.internal.DataCallResponse.class) != null) {
                                extResponse = (com.android.ims.internal.DataCallResponse) bundle.getParcelable("result", com.android.ims.internal.DataCallResponse.class);
                            }
                            DataCallResponse response = (exception || extResponse == null) ? IwlanDataServiceProvider.this.getPdnResponse(false) : IwlanDataService.convertHalDataCallResult(extResponse);
                            callback.onSetupDataCallComplete(exception ? 4 : 0, response);
                            break;
                        case 2:
                            callback.onDeactivateDataCallComplete(exception ? 4 : 0);
                            break;
                        case 3:
                            callback.onSetInitialAttachApnComplete(exception ? 4 : 0);
                            break;
                        case 4:
                            callback.onSetDataProfileComplete(exception ? 4 : 0);
                            break;
                        case 5:
                            callback.onRequestDataCallListComplete(exception ? 4 : 0, IwlanDataService.this.mDataCallList);
                            break;
                        default:
                            IwlanDataService.this.log("Unexpected event: " + message.what);
                            break;
                    }
                }
            };
            this.mMessenger = new Messenger(this.mHandler);
        }

        public void setupDataCall(int accessNetworkType, DataProfile dataProfile, boolean isRoaming, boolean allowRoaming, int reason, LinkProperties linkProperties, int pduSessionId, NetworkSliceInfo sliceInfo, TrafficDescriptor trafficDescriptor, boolean matchAllRuleAllowed, DataServiceCallback callback) {
            Message message;
            IImsServiceEx imsServiceEx;
            IwlanDataService.this.log("setupDataCall " + getSlotIndex() + "callback:" + callback);
            if (accessNetworkType != 5) {
                IwlanDataService.this.log("setupDataCall, invalid accessNetworkType:" + accessNetworkType);
                callback.onSetupDataCallComplete(4, (DataCallResponse) null);
                return;
            }
            int apnTypeBitmask = dataProfile.getSupportedApnTypesBitmask();
            IwlanDataService.this.log("setupDataCall, apnTypeBitmask:" + apnTypeBitmask);
            boolean isIMS = (apnTypeBitmask & 64) == 64;
            boolean isMMS = (apnTypeBitmask & 2) == 2;
            if (!isIMS && !isMMS) {
                IwlanDataService.this.log("setupDataCall, invalid apn type:" + apnTypeBitmask);
                callback.onSetupDataCallComplete(4, (DataCallResponse) null);
                return;
            }
            if (callback != null) {
                Message message2 = Message.obtain(this.mHandler, 1);
                this.mCallbackMap.put(1, callback);
                if (isIMS) {
                    this.mActionType = 1;
                    if (!IwlanDataService.this.isPdnActived(getSlotIndex())) {
                        message = message2;
                    } else {
                        AsyncResult.forMessage(message2, getPdnResponse(true), (Throwable) null);
                        message2.sendToTarget();
                        resetActionType();
                        message = message2;
                    }
                } else if (isMMS && (imsServiceEx = ImsManagerEx.getIImsServiceEx()) != null) {
                    try {
                        message = message2;
                        try {
                            imsServiceEx.setupImsDataCall(accessNetworkType, dataProfile, isRoaming, allowRoaming, reason, linkProperties, pduSessionId, sliceInfo, trafficDescriptor, matchAllRuleAllowed, this.mMessenger, 1, this.mSlotIndex);
                        } catch (RemoteException e) {
                            e = e;
                            Log.e(IwlanDataService.TAG, "regiseterforImsException: " + e);
                        }
                    } catch (RemoteException e2) {
                        e = e2;
                        message = message2;
                    }
                } else {
                    message = message2;
                }
            }
        }

        public void deactivateDataCall(int cid, int reason, DataServiceCallback callback) {
            IImsServiceEx imsServiceEx;
            IwlanDataService.this.log("deactivateDataCall " + getSlotIndex() + "callback:" + callback);
            if (cid != 100 && cid != 101) {
                IwlanDataService.this.log("deactivateDataCall, invalid cid:" + cid);
                callback.onDeactivateDataCallComplete(4);
                return;
            }
            if (callback != null) {
                Message message = Message.obtain(this.mHandler, 2);
                this.mCallbackMap.put(2, callback);
                if (cid == 100) {
                    this.mActionType = 2;
                    if (IwlanDataService.this.isPdnDeactived(getSlotIndex())) {
                        AsyncResult.forMessage(message, (Object) null, (Throwable) null);
                        message.sendToTarget();
                        resetActionType();
                        return;
                    }
                    return;
                }
                if (cid == 101 && (imsServiceEx = ImsManagerEx.getIImsServiceEx()) != null) {
                    try {
                        imsServiceEx.deactivateImsDataCall(cid, reason, this.mMessenger, 2, this.mSlotIndex);
                    } catch (RemoteException e) {
                        Log.e(IwlanDataService.TAG, "regiseterforImsException: " + e);
                    }
                }
            }
        }

        public void setInitialAttachApn(DataProfile dataProfile, boolean isRoaming, DataServiceCallback callback) {
            IwlanDataService.this.log("setInitialAttachApn " + getSlotIndex() + "callback:" + callback);
            if (callback != null) {
                Message message = Message.obtain(this.mHandler, 3);
                AsyncResult.forMessage(message, (Object) null, (Throwable) null);
                this.mCallbackMap.put(3, callback);
                message.sendToTarget();
            }
        }

        public void setDataProfile(List<DataProfile> dps, boolean isRoaming, DataServiceCallback callback) {
            IwlanDataService.this.log("setDataProfile " + getSlotIndex() + "callback:" + callback);
            if (callback != null) {
                Message message = Message.obtain(this.mHandler, 4);
                AsyncResult.forMessage(message, (Object) null, (Throwable) null);
                this.mCallbackMap.put(4, callback);
                message.sendToTarget();
            }
        }

        public void requestDataCallList(DataServiceCallback callback) {
            IwlanDataService.this.log("requestDataCallList " + getSlotIndex() + "callback:" + callback);
            if (callback != null) {
                Message message = Message.obtain(this.mHandler, 5);
                AsyncResult.forMessage(message, getPdnResponse(IwlanDataService.this.isPdnDeactived(getSlotIndex())), (Throwable) null);
                this.mCallbackMap.put(5, callback);
                message.sendToTarget();
            }
        }

        public void close() {
            IwlanDataService.this.log("DataServiceProvider close, slot:" + getSlotIndex());
        }
    }

    public DataService.DataServiceProvider onCreateDataServiceProvider(int slotIndex) {
        log("DataServiceProvider created for slot " + slotIndex);
        if (SubscriptionManager.isValidSlotIndex(slotIndex)) {
            return this.mIwlanProviderArray.get(new Integer(slotIndex).intValue());
        }
        log("onCreateDataServiceProvider, invalid slotId！");
        return null;
    }

    public IBinder onBind(Intent intent) {
        if (intent != null && intent.hasCategory("com.unisoc.ims.tests")) {
            log("onBind for test");
            return new IwlanDataServiceConnector(super.onBind(intent));
        }
        return super.onBind(intent);
    }

    public boolean onUnbind(Intent intent) {
        return super.onUnbind(intent);
    }

    public void onDestroy() {
        super.onDestroy();
        tryUnregisterImsListener();
        getApplicationContext().unregisterReceiver(this.mImsIntentReceiver);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void tryRegisterImsListener() {
        this.mIImsServiceEx = ImsManagerEx.getIImsServiceEx();
        if (this.mIImsServiceEx != null) {
            try {
                if (!this.mIsImsListenerRegistered) {
                    this.mIsImsListenerRegistered = true;
                    this.mIImsServiceEx.registerforVoWiFiAttachStateChanged(this.mImsListenerBinder);
                    this.mIImsServiceEx.registerForDataCallListChanged(this.mImsDataCallListenerBinder);
                }
            } catch (RemoteException e) {
                Log.e(TAG, "regiseterforImsException: " + e);
            }
        }
    }

    private synchronized void tryUnregisterImsListener() {
        try {
            if (this.mIsImsListenerRegistered) {
                this.mIsImsListenerRegistered = false;
                this.mIImsServiceEx.unregisterVoWiFiAttachStateChanged(this.mImsListenerBinder);
                this.mIImsServiceEx.unregisterForDataCallListChanged(this.mImsDataCallListenerBinder);
            }
        } catch (RemoteException e) {
            Log.e(TAG, "finalize: " + e);
        }
    }

    private static class DataServiceHandler extends Handler {
        WeakReference<IwlanDataService> IwlanDataServiceWR;

        DataServiceHandler(IwlanDataService outerIwlanDataService) {
            this.IwlanDataServiceWR = new WeakReference<>(outerIwlanDataService);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            IwlanDataService iwlanDataService = this.IwlanDataServiceWR.get();
            if (iwlanDataService == null) {
                Log.e(IwlanDataService.TAG, "handleMessage->outer reference is null. msg drop:" + message.what);
            }
            iwlanDataService.log("handleMessage:" + message.what);
            switch (message.what) {
                case 1001:
                    int slotIndex = message.arg1;
                    int state = message.arg2;
                    iwlanDataService.notifyVoWiFiAttachStateChanged(slotIndex, state);
                    break;
            }
        }
    }

    public void notifyVoWiFiAttachStateChanged(int slotIndex, int state) {
        IwlanDataServiceProvider provider;
        log("notifyVoWiFiAttachStateChanged, slotIndex:" + slotIndex + " state：" + state);
        if (SubscriptionManager.isValidSlotIndex(slotIndex) && (provider = this.mIwlanProviderArray.get(new Integer(slotIndex).intValue())) != null) {
            switch (state) {
                case 0:
                    provider.notifyActionComplete();
                    break;
                case 1:
                    provider.notifyActionComplete();
                    break;
            }
        }
    }

    public boolean isVoWiFiRegisteredForPhone(int phoneId) {
        boolean zEndsWith;
        String voWifiState = SystemProperties.get("gsm.sys.vowifi.state");
        if (voWifiState == null) {
            return false;
        }
        if (phoneId == 0) {
            zEndsWith = voWifiState.startsWith("1");
        } else {
            zEndsWith = phoneId == 1 ? voWifiState.endsWith(",1") : false;
        }
        boolean isVoWifiRegistered = zEndsWith;
        return isVoWifiRegistered;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isPdnActived(int slodId) {
        return SubscriptionManager.isValidSlotIndex(slodId) && this.mIwlanPdnState[slodId] == 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isPdnDeactived(int slodId) {
        return SubscriptionManager.isValidSlotIndex(slodId) && this.mIwlanPdnState[slodId] == 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setMmsTransportState(int slodId, boolean isMmsRetry) {
        synchronized (this) {
            if (this.mIImsServiceEx != null) {
                try {
                    this.mIImsServiceEx.notifyMmsTranportStateChange(slodId, isMmsRetry);
                } catch (RemoteException e) {
                    Log.e(TAG, "setMmsTransportState RemoteException: " + e);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void log(String s) {
        Log.d(TAG, s);
    }

    public class IwlanDataServiceConnector extends Binder {
        final IBinder mBase;

        IwlanDataServiceConnector(IBinder base) {
            this.mBase = base;
        }

        public IDataService getConnector() {
            return IDataService.Stub.asInterface(this.mBase);
        }

        public IwlanDataService getService() {
            return IwlanDataService.this;
        }
    }

    public static DataCallResponse convertHalDataCallResult(com.android.ims.internal.DataCallResponse result) {
        if (result == null) {
            return null;
        }
        return new DataCallResponse.Builder().setCause(result.getCause()).setRetryDurationMillis(result.getSuggestedRetryTime()).setId(result.getId()).setLinkStatus(result.getLinkStatus()).setProtocolType(result.getProtocolType()).setInterfaceName(result.getInterfaceName()).setAddresses(result.getAddresses()).setDnsAddresses(result.getDnsAddresses()).setGatewayAddresses(result.getGatewayAddresses()).setPcscfAddresses(result.getPcscfAddresses()).setMtu(Math.max(result.getMtuV4(), result.getMtuV6())).setMtuV4(result.getMtuV4()).setMtuV6(result.getMtuV6()).setHandoverFailureMode(result.getHandoverFailureMode()).setPduSessionId(result.getPduSessionId()).setDefaultQos(result.getDefaultQos()).setQosBearerSessions(result.getQosBearerSessions()).setSliceInfo(result.getSliceInfo()).setTrafficDescriptors(result.getTrafficDescriptors()).build();
    }
}
