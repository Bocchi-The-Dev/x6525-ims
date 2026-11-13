package com.android.imsstack.core.agents;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.telephony.BarringInfo;
import android.telephony.CellIdentityNr;
import android.telephony.TelephonyCallback;
import android.telephony.ims.feature.ConnectionFailureInfo;
import android.telephony.ims.feature.ImsTrafficSessionCallback;
import android.telephony.ims.feature.MmTelFeature;
import androidx.appcompat.app.WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0;
import androidx.emoji2.text.ConcurrencyHelpers$$ExternalSyntheticLambda0;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.ImsPrivateProperties;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.TelephonyManagerProxy;
import com.android.imsstack.core.agents.dcm.DcFactory;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.internal.imsservice.ImsServiceRegistry;
import com.android.imsstack.system.ISystem;
import com.android.imsstack.system.SystemInterface;
import com.android.imsstack.util.ImsLog;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;

/* JADX INFO: loaded from: classes.dex */
public class ImsRadioAgent implements ImsRadioInterface {
    protected static final int EVENT_SIMULTANEOUS_CALLING_SUPPORT_CHANGED = 4;
    private Handler mHandler;
    private ImsSccsListener mImsSccsListener;
    private ImsTrafficListener mImsTrafficListener;
    private NativeStateInterface.Listener mNativeStateListener;
    private ImsRadioPhoneStateListener mPhoneStateListener;
    protected boolean mSimulatedImsHalEnabled;
    private final int mSlotId;
    private SsacInfo mSsacInfo;
    private AtomicInteger mIdGenerator = new AtomicInteger(1000000);
    private Map mConnectionListeners = new HashMap();
    private Map mTrafficCallbacks = new HashMap();
    private Set mPriorityListeners = new CopyOnWriteArraySet();

    /* JADX INFO: Access modifiers changed from: private */
    public static int convertConnectionFailureReason(int i) {
        switch (i) {
            case 1:
                return 1;
            case 2:
                return 2;
            case 3:
                return 3;
            case EVENT_SIMULTANEOUS_CALLING_SUPPORT_CHANGED /* 4 */:
                return EVENT_SIMULTANEOUS_CALLING_SUPPORT_CHANGED;
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                return 5;
            case 6:
                return 6;
            case 7:
                return 7;
            case 8:
                return 8;
            case 9:
                return 9;
            default:
                return 10;
        }
    }

    private static int convertTrafficDirection(int i) {
        return i == 0 ? 1 : 0;
    }

    private static int convertTrafficType(int i) {
        switch (i) {
            case 1:
                return 0;
            case 2:
                return 1;
            case 3:
                return 2;
            case EVENT_SIMULTANEOUS_CALLING_SUPPORT_CHANGED /* 4 */:
                return 3;
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                return EVENT_SIMULTANEOUS_CALLING_SUPPORT_CHANGED;
            case 6:
                return 5;
            case 7:
                return 6;
            default:
                return -1;
        }
    }

    public ImsRadioAgent(int i) {
        this.mSlotId = i;
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void init(Context context) {
        this.mHandler = new Handler(Looper.myLooper());
        ImsRadioPhoneStateListener imsRadioPhoneStateListener = new ImsRadioPhoneStateListener();
        this.mPhoneStateListener = imsRadioPhoneStateListener;
        imsRadioPhoneStateListener.setListener();
        this.mSsacInfo = new SsacInfo();
        NativeStateInterface nativeStateInterface = (NativeStateInterface) AgentFactory.getInstance().getAgent(NativeStateInterface.class, this.mSlotId);
        if (nativeStateInterface != null) {
            NativeStateInterface.Listener listener = new NativeStateInterface.Listener() { // from class: com.android.imsstack.core.agents.ImsRadioAgent.1
                @Override // com.android.imsstack.core.agents.NativeStateInterface.Listener
                public void onNativeServiceReady() {
                    ImsLog.i(this, ImsRadioAgent.this.mSlotId, "NativeState: service ready.");
                    ImsRadioAgent.this.notifySsacInfoToNative();
                }
            };
            this.mNativeStateListener = listener;
            nativeStateInterface.addListener(listener);
        }
        this.mImsTrafficListener = new ImsTrafficListener();
        ImsTrafficInterface imsTrafficInterface = (ImsTrafficInterface) AgentFactory.getInstance().getAgent(ImsTrafficInterface.class);
        if (imsTrafficInterface != null) {
            imsTrafficInterface.addListener(this.mImsTrafficListener);
        }
        int subId = MSimUtils.getSubId(this.mSlotId);
        if (MSimUtils.isValidSubId(subId)) {
            ImsSccsListener imsSccsListener = new ImsSccsListener(subId);
            this.mImsSccsListener = imsSccsListener;
            imsSccsListener.register();
        }
        this.mSimulatedImsHalEnabled = ImsPrivateProperties.Persistent.getBoolean("test_simulated_ims_hal", false, this.mSlotId);
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void cleanup() {
        if (this.mNativeStateListener != null) {
            NativeStateInterface nativeStateInterface = (NativeStateInterface) AgentFactory.getInstance().getAgent(NativeStateInterface.class, this.mSlotId);
            if (nativeStateInterface != null) {
                nativeStateInterface.removeListener(this.mNativeStateListener);
            }
            this.mNativeStateListener = null;
        }
        if (this.mImsTrafficListener != null) {
            ImsTrafficInterface imsTrafficInterface = (ImsTrafficInterface) AgentFactory.getInstance().getAgent(ImsTrafficInterface.class);
            if (imsTrafficInterface != null) {
                imsTrafficInterface.removeListener(this.mImsTrafficListener);
            }
            this.mImsTrafficListener = null;
        }
        ImsSccsListener imsSccsListener = this.mImsSccsListener;
        if (imsSccsListener != null) {
            imsSccsListener.unregister();
            this.mImsSccsListener = null;
        }
        this.mSsacInfo = null;
        this.mPhoneStateListener.dispose();
        this.mHandler.removeCallbacksAndMessages(null);
        this.mConnectionListeners.clear();
        this.mTrafficCallbacks.clear();
        this.mPriorityListeners.clear();
    }

    @Override // com.android.imsstack.core.agents.ImsRadioInterface
    public boolean isImsTrafficAllowed(int i) {
        ImsTrafficInterface imsTrafficInterface = (ImsTrafficInterface) AgentFactory.getInstance().getAgent(ImsTrafficInterface.class);
        if (imsTrafficInterface != null) {
            return imsTrafficInterface.isAllowed(i, this.mSlotId);
        }
        return true;
    }

    @Override // com.android.imsstack.core.agents.ImsRadioInterface
    public void startImsTraffic(int i, int i2, int i3, ImsRadioInterface.ConnectionListener connectionListener) {
        int id;
        ImsRadioAgent imsRadioAgent;
        Iterator it = this.mConnectionListeners.keySet().iterator();
        while (true) {
            if (!it.hasNext()) {
                id = -1;
                break;
            }
            Integer num = (Integer) it.next();
            if (this.mConnectionListeners.get(num) == connectionListener) {
                id = num.intValue();
                break;
            }
        }
        if (id < 0) {
            id = getId();
            this.mConnectionListeners.put(Integer.valueOf(id), connectionListener);
            TrafficCallback trafficCallback = new TrafficCallback(id);
            this.mTrafficCallbacks.put(Integer.valueOf(id), trafficCallback);
            int iConvertTrafficType = convertTrafficType(i);
            int iConvertAccessNetworkType = convertAccessNetworkType(i2);
            int iConvertTrafficDirection = convertTrafficDirection(i3);
            Handler handler = this.mHandler;
            Objects.requireNonNull(handler);
            imsRadioAgent = this;
            imsRadioAgent.invokeStartImsTrafficSession(iConvertTrafficType, iConvertAccessNetworkType, iConvertTrafficDirection, new ConcurrencyHelpers$$ExternalSyntheticLambda0(handler), trafficCallback);
        } else {
            imsRadioAgent = this;
            TrafficCallback trafficCallback2 = (TrafficCallback) imsRadioAgent.mTrafficCallbacks.get(Integer.valueOf(id));
            if (trafficCallback2 != null) {
                int iConvertAccessNetworkType2 = imsRadioAgent.convertAccessNetworkType(i2);
                Handler handler2 = imsRadioAgent.mHandler;
                Objects.requireNonNull(handler2);
                imsRadioAgent.invokeModifyImsTrafficSession(iConvertAccessNetworkType2, trafficCallback2, new ConcurrencyHelpers$$ExternalSyntheticLambda0(handler2));
            }
        }
        ImsLog.d(imsRadioAgent, imsRadioAgent.mSlotId, "startImsTraffic - type=" + i + ", network type=" + i2 + ", id=" + id + ", size=" + imsRadioAgent.mConnectionListeners.size());
    }

    @Override // com.android.imsstack.core.agents.ImsRadioInterface
    public void stopImsTraffic(ImsRadioInterface.ConnectionListener connectionListener) {
        for (Integer num : this.mConnectionListeners.keySet()) {
            if (this.mConnectionListeners.get(num) == connectionListener) {
                TrafficCallback trafficCallback = (TrafficCallback) this.mTrafficCallbacks.get(num);
                if (trafficCallback != null) {
                    invokeStopImsTrafficSession(trafficCallback);
                    this.mTrafficCallbacks.remove(num);
                }
                this.mConnectionListeners.remove(num);
                break;
            }
        }
        ImsLog.d(this, this.mSlotId, "stopImsTraffic - size=" + this.mConnectionListeners.size());
    }

    @Override // com.android.imsstack.core.agents.ImsRadioInterface
    public void startImsTraffic(int i, int i2, int i3, int i4) {
        ImsLog.d(this, this.mSlotId, "startImsTraffic - id=" + i + ", type=" + i2 + ", network type=" + i3 + ", dir=" + i4);
        for (Integer num : this.mTrafficCallbacks.keySet()) {
            if (num.intValue() == i) {
                TrafficCallback trafficCallback = (TrafficCallback) this.mTrafficCallbacks.get(num);
                if (trafficCallback != null) {
                    int iConvertAccessNetworkType = convertAccessNetworkType(i3);
                    Handler handler = this.mHandler;
                    Objects.requireNonNull(handler);
                    invokeModifyImsTrafficSession(iConvertAccessNetworkType, trafficCallback, new ConcurrencyHelpers$$ExternalSyntheticLambda0(handler));
                    return;
                }
                return;
            }
        }
        TrafficCallback trafficCallback2 = new TrafficCallback(i);
        this.mTrafficCallbacks.put(Integer.valueOf(i), trafficCallback2);
        int iConvertTrafficType = convertTrafficType(i2);
        int iConvertAccessNetworkType2 = convertAccessNetworkType(i3);
        int iConvertTrafficDirection = convertTrafficDirection(i4);
        Handler handler2 = this.mHandler;
        Objects.requireNonNull(handler2);
        invokeStartImsTrafficSession(iConvertTrafficType, iConvertAccessNetworkType2, iConvertTrafficDirection, new ConcurrencyHelpers$$ExternalSyntheticLambda0(handler2), trafficCallback2);
    }

    @Override // com.android.imsstack.core.agents.ImsRadioInterface
    public void stopImsTraffic(int i) {
        ImsLog.d(this, this.mSlotId, "stopImsTraffic - id=" + i);
        TrafficCallback trafficCallback = (TrafficCallback) this.mTrafficCallbacks.get(Integer.valueOf(i));
        if (trafficCallback != null) {
            invokeStopImsTrafficSession(trafficCallback);
            this.mTrafficCallbacks.remove(Integer.valueOf(i));
        }
    }

    @Override // com.android.imsstack.core.agents.ImsRadioInterface
    public boolean triggerEpsFallback(int i) {
        ImsLog.d(this, this.mSlotId, "triggerEpsFallback - reason=" + i);
        MmTelFeature mmTelFeature = ImsServiceRegistry.getInstance(this.mSlotId).getMmTelFeature();
        if (mmTelFeature == null) {
            return false;
        }
        try {
            mmTelFeature.triggerEpsFallback(i);
            return true;
        } catch (IllegalStateException e) {
            ImsLog.e(this, this.mSlotId, "triggerEpsFallback: " + e.toString());
            return false;
        }
    }

    private static IDcNetWatcher getDcNetWatcher(int i) {
        return (IDcNetWatcher) DcFactory.getDcAgent(IDcNetWatcher.class, i);
    }

    private int convertAccessNetworkType(int i) {
        IDcNetWatcher dcNetWatcher;
        if (i == 0 && (dcNetWatcher = getDcNetWatcher(this.mSlotId)) != null) {
            if (dcNetWatcher.is4G()) {
                return 3;
            }
            if (dcNetWatcher.is5G()) {
                return 6;
            }
            if (dcNetWatcher.is3G()) {
                return 2;
            }
        }
        if (i == 1) {
            return 2;
        }
        if (i == 2) {
            return 3;
        }
        if (i != 3) {
            return i != EVENT_SIMULTANEOUS_CALLING_SUPPORT_CHANGED ? 0 : 5;
        }
        return 6;
    }

    private int getId() {
        int iIncrementAndGet = this.mIdGenerator.incrementAndGet();
        if (iIncrementAndGet <= 1100000) {
            return iIncrementAndGet;
        }
        this.mIdGenerator.set(1000000);
        return 1000000;
    }

    protected void handleBarringInfo(BarringInfo barringInfo) {
        if (barringInfo.getCellIdentity() instanceof CellIdentityNr) {
            ImsLog.i(this, this.mSlotId, "handleBarringInfo: Ignoring, cellType=NR");
            return;
        }
        SsacInfo ssacInfo = new SsacInfo();
        BarringInfo.BarringServiceInfo barringServiceInfo = barringInfo.getBarringServiceInfo(6);
        int conditionalBarringFactor = barringServiceInfo.getConditionalBarringFactor();
        int conditionalBarringTimeSeconds = barringServiceInfo.getConditionalBarringTimeSeconds();
        if (barringServiceInfo.isBarred() || (conditionalBarringFactor > 0 && conditionalBarringFactor < 100)) {
            ssacInfo.setForVoice(conditionalBarringFactor, conditionalBarringTimeSeconds);
        }
        BarringInfo.BarringServiceInfo barringServiceInfo2 = barringInfo.getBarringServiceInfo(7);
        int conditionalBarringFactor2 = barringServiceInfo2.getConditionalBarringFactor();
        int conditionalBarringTimeSeconds2 = barringServiceInfo2.getConditionalBarringTimeSeconds();
        if (barringServiceInfo2.isBarred() || (conditionalBarringFactor2 > 0 && conditionalBarringFactor2 < 100)) {
            ssacInfo.setForVideo(conditionalBarringFactor2, conditionalBarringTimeSeconds2);
        }
        ImsLog.d(this, this.mSlotId, "voice - factor=" + conditionalBarringFactor + ", time=" + conditionalBarringTimeSeconds + " : video - factor=" + conditionalBarringFactor2 + ", time=" + conditionalBarringTimeSeconds2);
        notifySsacInfo(ssacInfo);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTrafficCallbackOnError(int i, int i2, int i3, int i4) {
        ImsLog.d(this, this.mSlotId, "handleTrafficCallbackOnError - id=" + i + ", reason=" + i2 + " , cause=" + i3 + " , timeM=" + i4);
        if (i2 == 10) {
            handleTrafficCallbackOnReady(i);
            return;
        }
        if (i4 < 0) {
            i4 = 0;
        }
        int i5 = i4;
        if (i >= 1000000) {
            ImsRadioInterface.ConnectionListener connectionListener = (ImsRadioInterface.ConnectionListener) this.mConnectionListeners.get(Integer.valueOf(i));
            if (connectionListener != null) {
                connectionListener.onConnectionFailed(i2, i3, i5);
                return;
            }
            return;
        }
        ISystem system = SystemInterface.getInstance().getSystem(this.mSlotId);
        if (system != null) {
            system.notifyRadioConnectionFailed(1, i, i2, i3, i5);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTrafficCallbackOnReady(int i) {
        ImsLog.d(this, this.mSlotId, "handleTrafficCallbackOnReady - id=" + i);
        if (i >= 1000000) {
            ImsRadioInterface.ConnectionListener connectionListener = (ImsRadioInterface.ConnectionListener) this.mConnectionListeners.get(Integer.valueOf(i));
            if (connectionListener != null) {
                connectionListener.onConnectionSetupPrepared();
                return;
            }
            return;
        }
        ISystem system = SystemInterface.getInstance().getSystem(this.mSlotId);
        if (system != null) {
            system.notifyRadioConnectionSetupPrepared(2, i);
        }
    }

    private void invokeModifyImsTrafficSession(int i, final ImsTrafficSessionCallback imsTrafficSessionCallback, Executor executor) {
        if (this.mSimulatedImsHalEnabled) {
            executor.execute(new Runnable() { // from class: com.android.imsstack.core.agents.ImsRadioAgent$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    imsTrafficSessionCallback.onReady();
                }
            });
            return;
        }
        MmTelFeature mmTelFeature = ImsServiceRegistry.getInstance(this.mSlotId).getMmTelFeature();
        if (mmTelFeature != null) {
            try {
                mmTelFeature.modifyImsTrafficSession(i, imsTrafficSessionCallback);
            } catch (IllegalStateException e) {
                ImsLog.e(this, this.mSlotId, "modifyImsTrafficSession: " + e.toString());
            }
        }
    }

    private void invokeStartImsTrafficSession(int i, int i2, int i3, Executor executor, final ImsTrafficSessionCallback imsTrafficSessionCallback) {
        if (this.mSimulatedImsHalEnabled) {
            executor.execute(new Runnable() { // from class: com.android.imsstack.core.agents.ImsRadioAgent$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    imsTrafficSessionCallback.onReady();
                }
            });
            return;
        }
        MmTelFeature mmTelFeature = ImsServiceRegistry.getInstance(this.mSlotId).getMmTelFeature();
        if (mmTelFeature != null) {
            try {
                mmTelFeature.startImsTrafficSession(i, i2, i3, executor, imsTrafficSessionCallback);
            } catch (IllegalStateException e) {
                ImsLog.e(this, this.mSlotId, "startImsTrafficSession: " + e.toString());
            }
        }
    }

    private void invokeStopImsTrafficSession(ImsTrafficSessionCallback imsTrafficSessionCallback) {
        MmTelFeature mmTelFeature;
        if (this.mSimulatedImsHalEnabled || (mmTelFeature = ImsServiceRegistry.getInstance(this.mSlotId).getMmTelFeature()) == null) {
            return;
        }
        try {
            mmTelFeature.stopImsTrafficSession(imsTrafficSessionCallback);
        } catch (IllegalStateException e) {
            ImsLog.e(this, this.mSlotId, "stopImsTrafficSession: " + e.toString());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void invokeTrafficPriorityListener() {
        this.mHandler.post(new Runnable() { // from class: com.android.imsstack.core.agents.ImsRadioAgent.2
            @Override // java.lang.Runnable
            public void run() {
                Iterator it = ImsRadioAgent.this.mPriorityListeners.iterator();
                if (it.hasNext()) {
                    WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(it.next());
                    throw null;
                }
            }
        });
    }

    private void notifySsacInfo(SsacInfo ssacInfo) {
        if (this.mSsacInfo.isChanged(ssacInfo)) {
            this.mSsacInfo.update(ssacInfo);
            notifySsacInfoToNative();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifySsacInfoToNative() {
        this.mHandler.post(new Runnable() { // from class: com.android.imsstack.core.agents.ImsRadioAgent.3
            @Override // java.lang.Runnable
            public void run() {
                ISystem system = SystemInterface.getInstance().getSystem(ImsRadioAgent.this.mSlotId);
                if (system != null) {
                    system.notifySsacInfo(3, ImsRadioAgent.this.mSsacInfo.mBarringFactorForVoice, ImsRadioAgent.this.mSsacInfo.mBarringTimeSecForVoice, ImsRadioAgent.this.mSsacInfo.mBarringFactorForVideo, ImsRadioAgent.this.mSsacInfo.mBarringTimeSecForVideo);
                }
            }
        });
    }

    final class ImsRadioPhoneStateListener implements ImsPhoneStateListener {
        private IPhoneStateNotifier mNotifier;
        private PhoneStateInterface mPhoneState;

        ImsRadioPhoneStateListener() {
        }

        public void dispose() {
            IPhoneStateNotifier iPhoneStateNotifier = this.mNotifier;
            if (iPhoneStateNotifier != null) {
                PhoneStateInterface phoneStateInterface = this.mPhoneState;
                if (phoneStateInterface != null) {
                    phoneStateInterface.removeNotifier(iPhoneStateNotifier);
                }
                this.mNotifier.setListener(null);
                this.mNotifier = null;
            }
        }

        public void setListener() {
            PhoneStateInterface phoneStateInterface = (PhoneStateInterface) AgentFactory.getInstance().getAgent(PhoneStateInterface.class, ImsRadioAgent.this.mSlotId);
            this.mPhoneState = phoneStateInterface;
            if (phoneStateInterface != null) {
                IPhoneStateNotifier iPhoneStateNotifierCreateNotifier = phoneStateInterface.createNotifier(this, Looper.myLooper());
                this.mNotifier = iPhoneStateNotifierCreateNotifier;
                iPhoneStateNotifierCreateNotifier.setEvents(128);
                this.mPhoneState.addNotifier(this.mNotifier);
            }
        }

        @Override // com.android.imsstack.core.agents.ImsPhoneStateListener
        public void onBarringInfoChanged(BarringInfo barringInfo) {
            ImsRadioAgent.this.handleBarringInfo(barringInfo);
        }
    }

    final class SsacInfo {
        private int mBarringFactorForVoice = 100;
        private int mBarringTimeSecForVoice = 0;
        private int mBarringFactorForVideo = 100;
        private int mBarringTimeSecForVideo = 0;

        SsacInfo() {
        }

        public boolean isChanged(SsacInfo ssacInfo) {
            return (this.mBarringFactorForVoice == ssacInfo.mBarringFactorForVoice && this.mBarringTimeSecForVoice == ssacInfo.mBarringTimeSecForVoice && this.mBarringFactorForVideo == ssacInfo.mBarringFactorForVideo && this.mBarringTimeSecForVideo == ssacInfo.mBarringTimeSecForVideo) ? false : true;
        }

        public void setForVideo(int i, int i2) {
            this.mBarringFactorForVideo = i;
            this.mBarringTimeSecForVideo = i2;
        }

        public void setForVoice(int i, int i2) {
            this.mBarringFactorForVoice = i;
            this.mBarringTimeSecForVoice = i2;
        }

        public void update(SsacInfo ssacInfo) {
            this.mBarringFactorForVoice = ssacInfo.mBarringFactorForVoice;
            this.mBarringTimeSecForVoice = ssacInfo.mBarringTimeSecForVoice;
            this.mBarringFactorForVideo = ssacInfo.mBarringFactorForVideo;
            this.mBarringTimeSecForVideo = ssacInfo.mBarringTimeSecForVideo;
            ImsLog.d(this, ImsRadioAgent.this.mSlotId, "ssac-update: voicefactor=" + this.mBarringFactorForVoice + ", timeSec=" + this.mBarringTimeSecForVoice + ", videofactor=" + this.mBarringFactorForVideo + ", timeSec=" + this.mBarringTimeSecForVideo);
        }
    }

    final class TrafficCallback implements ImsTrafficSessionCallback {
        private final int mId;

        TrafficCallback(int i) {
            this.mId = i;
        }

        public void onReady() {
            ImsRadioAgent.this.handleTrafficCallbackOnReady(this.mId);
        }

        public void onError(ConnectionFailureInfo connectionFailureInfo) {
            ImsRadioAgent.this.handleTrafficCallbackOnError(this.mId, ImsRadioAgent.convertConnectionFailureReason(connectionFailureInfo.getReason()), connectionFailureInfo.getCauseCode(), connectionFailureInfo.getWaitTimeMillis());
        }
    }

    final class ImsTrafficListener implements ImsTrafficInterface.PriorityListener {
        private ImsTrafficListener() {
        }

        @Override // com.android.imsstack.core.agents.ImsTrafficInterface.PriorityListener
        public void onTrafficPriorityChanged() {
            ImsRadioAgent.this.invokeTrafficPriorityListener();
        }
    }

    final class ImsSccsListener extends TelephonyCallback implements TelephonyCallback.SimultaneousCellularCallingSupportListener {
        private boolean mIsSimultaneousCallingSupported = false;
        private final int mSubId;

        ImsSccsListener(int i) {
            this.mSubId = i;
        }

        public void register() {
            TelephonyManagerProxy telephonyManagerProxy = AppContext.getTelephonyManagerProxy(this.mSubId);
            Handler handler = ImsRadioAgent.this.mHandler;
            Objects.requireNonNull(handler);
            telephonyManagerProxy.registerTelephonyCallback(new ConcurrencyHelpers$$ExternalSyntheticLambda0(handler), this);
        }

        public void unregister() {
            AppContext.getTelephonyManagerProxy(this.mSubId).unregisterTelephonyCallback(this);
        }

        public void onSimultaneousCellularCallingSubscriptionsChanged(Set set) {
            boolean zContains = set.contains(Integer.valueOf(this.mSubId));
            if (zContains == this.mIsSimultaneousCallingSupported) {
                return;
            }
            ImsLog.d(this, ImsRadioAgent.this.mSlotId, "Simultaneous calling support for SubId[" + this.mSubId + "]=" + zContains);
            this.mIsSimultaneousCallingSupported = zContains;
            ImsTrafficInterface imsTrafficInterface = (ImsTrafficInterface) AgentFactory.getInstance().getAgent(ImsTrafficInterface.class);
            if (imsTrafficInterface != null) {
                imsTrafficInterface.setSimultaneousCallingSupported(zContains, ImsRadioAgent.this.mSlotId);
            }
            ISystem system = SystemInterface.getInstance().getSystem(ImsRadioAgent.this.mSlotId);
            if (system != null) {
                system.notifySimultaneousCallingSupportChanged(ImsRadioAgent.EVENT_SIMULTANEOUS_CALLING_SUPPORT_CHANGED, zContains);
            }
        }
    }
}
