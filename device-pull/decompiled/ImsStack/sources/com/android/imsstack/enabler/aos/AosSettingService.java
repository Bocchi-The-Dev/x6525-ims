package com.android.imsstack.enabler.aos;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.telephony.TelephonyCallback;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.NativeStateInterface;
import com.android.imsstack.core.agents.Sim;
import com.android.imsstack.core.agents.SimInterface;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class AosSettingService {
    private Handler mHandler;
    private IntentReceiverListener mIntentReceiverListener;
    private boolean mMobileDataEnabled;
    private NativeStateListener mNativeStateListener;
    private Sim.Listener mSimListener;
    private final int mSlotId;
    private UserMobileDataStateListener mUserMobileDataStateListener;
    private final Object mLock = new Object();
    private int mSubId = -1;

    public AosSettingService(int i) {
        ImsLog.d(i, "");
        this.mSlotId = i;
    }

    public void init() {
        ImsLog.d(this.mSlotId, "");
        this.mHandler = new SettingServiceHandler(Looper.myLooper());
        NativeStateInterface nativeStateInterface = (NativeStateInterface) AgentFactory.getInstance().getAgent(NativeStateInterface.class, this.mSlotId);
        if (nativeStateInterface != null) {
            NativeStateListener nativeStateListener = new NativeStateListener();
            this.mNativeStateListener = nativeStateListener;
            nativeStateInterface.addListener(nativeStateListener);
        }
        IntentReceiverListener intentReceiverListener = new IntentReceiverListener();
        this.mIntentReceiverListener = intentReceiverListener;
        intentReceiverListener.register();
        this.mSimListener = new Sim.Listener() { // from class: com.android.imsstack.enabler.aos.AosSettingService.1
            @Override // com.android.imsstack.core.agents.Sim.Listener
            public void onSimStateChanged() {
                AosSettingService.this.updateSubscription();
            }
        };
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        if (simInterface != null) {
            simInterface.addListener(this.mSimListener);
        }
        int subId = MSimUtils.getSubId(this.mSlotId);
        this.mSubId = subId;
        if (subId != -1) {
            UserMobileDataStateListener userMobileDataStateListener = new UserMobileDataStateListener(this.mSubId);
            this.mUserMobileDataStateListener = userMobileDataStateListener;
            setListener(userMobileDataStateListener);
        }
    }

    public void cleanup() {
        ImsLog.d(this.mSlotId, "");
        UserMobileDataStateListener userMobileDataStateListener = this.mUserMobileDataStateListener;
        if (userMobileDataStateListener != null) {
            removeListener(userMobileDataStateListener);
            this.mUserMobileDataStateListener = null;
        }
        if (this.mSimListener != null) {
            SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
            if (simInterface != null) {
                simInterface.removeListener(this.mSimListener);
            }
            this.mSimListener = null;
        }
        IntentReceiverListener intentReceiverListener = this.mIntentReceiverListener;
        if (intentReceiverListener != null) {
            intentReceiverListener.unregister();
            this.mIntentReceiverListener = null;
        }
        if (this.mNativeStateListener != null) {
            NativeStateInterface nativeStateInterface = (NativeStateInterface) AgentFactory.getInstance().getAgent(NativeStateInterface.class, this.mSlotId);
            if (nativeStateInterface != null) {
                nativeStateInterface.removeListener(this.mNativeStateListener);
            }
            this.mNativeStateListener = null;
        }
        Handler handler = this.mHandler;
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
            this.mHandler = null;
        }
    }

    private void setListener(UserMobileDataStateListener userMobileDataStateListener) {
        AppContext.getTelephonyManagerProxy(userMobileDataStateListener.getSubId()).registerTelephonyCallback(AppContext.getInstance().getMainExecutor(), userMobileDataStateListener);
    }

    private void removeListener(UserMobileDataStateListener userMobileDataStateListener) {
        AppContext.getTelephonyManagerProxy(userMobileDataStateListener.getSubId()).unregisterTelephonyCallback(userMobileDataStateListener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSubscription() {
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        if (simInterface == null || !simInterface.isSimLoadCompleted()) {
            return;
        }
        synchronized (this.mLock) {
            try {
                int subId = simInterface.getSubId();
                if (this.mSubId != subId && subId != -1) {
                    this.mSubId = subId;
                    ImsLog.i(this.mSlotId, "updateSubscription :: subId=" + subId);
                    UserMobileDataStateListener userMobileDataStateListener = this.mUserMobileDataStateListener;
                    if (userMobileDataStateListener != null) {
                        removeListener(userMobileDataStateListener);
                        UserMobileDataStateListener userMobileDataStateListener2 = new UserMobileDataStateListener(this.mSubId);
                        this.mUserMobileDataStateListener = userMobileDataStateListener2;
                        setListener(userMobileDataStateListener2);
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleMobileDataStateChanged(Message message) {
        boolean zBooleanValue = ((Boolean) message.obj).booleanValue();
        if (this.mMobileDataEnabled == zBooleanValue) {
            return;
        }
        ImsLog.d(this.mSlotId, "enabled : " + zBooleanValue);
        this.mMobileDataEnabled = zBooleanValue;
        IAosInfo aosInfo = AosFactory.getInstance().getAosInfo(this.mSlotId);
        if (aosInfo != null) {
            aosInfo.notifyMobileDataSetting(zBooleanValue);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyPowerOff() {
        ImsLog.d(this.mSlotId, "");
        IAosInfo aosInfo = AosFactory.getInstance().getAosInfo(this.mSlotId);
        if (aosInfo != null) {
            aosInfo.notifyPowerOff();
        }
    }

    Handler getHandler() {
        return this.mHandler;
    }

    final class SettingServiceHandler extends Handler {
        private SettingServiceHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message != null) {
                ImsLog.i(AosSettingService.this.mSlotId, "handleMessage :: msg= " + message.what);
                switch (message.what) {
                    case 1001:
                        AosSettingService.this.handleMobileDataStateChanged(message);
                        break;
                    case 1002:
                    case 1003:
                        AosSettingService.this.notifyPowerOff();
                        break;
                }
            }
        }
    }

    UserMobileDataStateListener getUserMobileDataStateListener() {
        return this.mUserMobileDataStateListener;
    }

    final class UserMobileDataStateListener extends TelephonyCallback implements TelephonyCallback.UserMobileDataStateListener {
        private final int mSubId;

        public UserMobileDataStateListener(int i) {
            this.mSubId = i;
            ImsLog.i(AosSettingService.this.mSlotId, "UserMobileDataStateListener :: subId=" + i);
        }

        public int getSubId() {
            return this.mSubId;
        }

        @Override // android.telephony.TelephonyCallback.UserMobileDataStateListener
        public void onUserMobileDataStateChanged(boolean z) {
            ImsLog.d(AosSettingService.this.mSlotId, "");
            Message.obtain(AosSettingService.this.mHandler, 1001, Boolean.valueOf(z)).sendToTarget();
        }
    }

    IntentReceiverListener getIntentReceiverListener() {
        return this.mIntentReceiverListener;
    }

    final class IntentReceiverListener extends BroadcastReceiver {
        IntentReceiverListener() {
        }

        public void register() {
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction("android.intent.action.REBOOT");
            intentFilter.addAction("android.intent.action.ACTION_SHUTDOWN");
            AppContext.getInstance().getBroadcastReceiverProxy().registerReceiver(this, intentFilter);
        }

        public void unregister() {
            AppContext.getInstance().getBroadcastReceiverProxy().unregisterReceiver(this);
        }

        @Override // android.content.BroadcastReceiver
        public synchronized void onReceive(Context context, Intent intent) {
            try {
                ImsLog.d(AosSettingService.this.mSlotId, printIntent(intent));
                if (intent != null && AosSettingService.this.mHandler != null) {
                    String action = intent.getAction();
                    Message messageObtain = Message.obtain();
                    if ("android.intent.action.REBOOT".equals(action)) {
                        messageObtain.what = 1002;
                    } else if (!"android.intent.action.ACTION_SHUTDOWN".equals(action)) {
                        return;
                    } else {
                        messageObtain.what = 1003;
                    }
                    AosSettingService.this.mHandler.sendMessage(messageObtain);
                }
            } catch (Throwable th) {
                throw th;
            }
        }

        private String printIntent(Intent intent) {
            if (intent == null) {
                return "null";
            }
            return "intent=" + intent.getAction();
        }
    }

    final class NativeStateListener implements NativeStateInterface.Listener {
        private NativeStateListener() {
        }

        @Override // com.android.imsstack.core.agents.NativeStateInterface.Listener
        public void onNativeServiceReady() {
            ImsLog.i(AosSettingService.this.mSlotId, "NativeState: service ready.");
            IAosInfo aosInfo = AosFactory.getInstance().getAosInfo(AosSettingService.this.mSlotId);
            if (aosInfo != null) {
                aosInfo.notifyMobileDataSetting(AosSettingService.this.mMobileDataEnabled);
            }
        }
    }
}
