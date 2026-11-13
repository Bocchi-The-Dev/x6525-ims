package com.android.imsstack.core.agents;

import android.R;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.system.SystemInterface;
import com.android.imsstack.util.ImsLog;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

/* JADX INFO: loaded from: classes.dex */
public class BatteryStateAgent implements BatteryStateInterface {
    protected static final int DELAY_INSTALL_BATTERY_CHANGED_RECEIVER = 100;
    protected static final int LOW_BATTERY_WARNING_LEVEL_FOR_CALL = 2;
    private final BatteryChangedReceiver mBatteryChangedReceiver;
    private Runnable mBatteryChangedReceiverInstaller;
    private final BatteryStateReceiver mBatteryStateReceiver;
    private final Handler mHandler;
    private int mLevel;
    private boolean mLowBatteryNotified;
    private final int mLowBatteryWarningLevel;
    private int mPlugged;
    private final Map mPollingIntervals;
    private long mPollingTimerId;
    private int mStatus;
    private final TimerListener mTimerListener;

    public BatteryStateAgent() {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        this.mPollingIntervals = linkedHashMap;
        this.mStatus = 1;
        this.mPlugged = 0;
        this.mLevel = -1;
        this.mPollingTimerId = -1L;
        this.mHandler = new Handler(AppContext.getInstance().getMainLooper());
        this.mBatteryChangedReceiver = new BatteryChangedReceiver();
        this.mBatteryStateReceiver = new BatteryStateReceiver();
        this.mTimerListener = new TimerListener();
        int integer = AppContext.getInstance().getResources().getInteger(R.integer.config_multiuserMaximumUsers);
        this.mLowBatteryWarningLevel = integer;
        linkedHashMap.put(Integer.valueOf(integer), 0L);
        linkedHashMap.put(Integer.valueOf(integer + 10), 600000L);
        linkedHashMap.put(Integer.valueOf(integer + 20), 1200000L);
        linkedHashMap.put(Integer.valueOf(integer + 30), 2400000L);
        linkedHashMap.put(Integer.MAX_VALUE, 3600000L);
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void init(Context context) {
        this.mBatteryStateReceiver.register();
        updateCurrentBatteryStates();
        if (this.mPlugged != 0 || this.mStatus == LOW_BATTERY_WARNING_LEVEL_FOR_CALL) {
            startListeningForBatteryState(this.mLevel);
        } else if (this.mLevel <= this.mLowBatteryWarningLevel) {
            installBatteryChangedReceiver();
        }
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void cleanup() {
        uninstallBatteryChangedReceiver();
        this.mHandler.removeCallbacksAndMessages(null);
        this.mBatteryStateReceiver.unregister();
        stopPollingTimer();
    }

    @Override // com.android.imsstack.core.agents.BatteryStateInterface
    public int getBatteryLevel() {
        updateCurrentBatteryStates();
        return this.mLevel;
    }

    public boolean isLowBattery() {
        return getBatteryLevel() <= LOW_BATTERY_WARNING_LEVEL_FOR_CALL;
    }

    @Override // com.android.imsstack.core.agents.BatteryStateInterface
    public void notifyLowBatteryState(int i) {
        if (isLowBattery()) {
            SystemInterface.getInstance().notifyLowBatteryState(i);
        }
    }

    private void updateCurrentBatteryStates() {
        updateBatteryStates(AppContext.getInstance().getBroadcastReceiverProxy().registerReceiver(null, new IntentFilter("android.intent.action.BATTERY_CHANGED")));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBatteryStates(Intent intent) {
        if (intent != null) {
            this.mStatus = intent.getIntExtra("status", 1);
            this.mPlugged = intent.getIntExtra("plugged", 0);
            this.mLevel = intent.getIntExtra("level", -1);
        } else {
            this.mStatus = 1;
            this.mPlugged = 0;
            this.mLevel = -1;
        }
        ImsLog.i(this, "BatteryState: status=" + this.mStatus + ", plugged=" + this.mPlugged + ", level=" + this.mLevel);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleBatteryChanged() {
        int i = this.mLevel;
        if (i == -1) {
            i = LOW_BATTERY_WARNING_LEVEL_FOR_CALL;
        }
        if (i <= this.mLowBatteryWarningLevel || i % 5 == 0) {
            SystemInterface.getInstance().notifyBatteryLevelChanged(i);
        }
        boolean z = this.mLowBatteryNotified;
        if (i <= LOW_BATTERY_WARNING_LEVEL_FOR_CALL) {
            if (!z) {
                SystemInterface.getInstance().notifyLowBatteryState();
                this.mLowBatteryNotified = true;
            }
        } else if (z) {
            SystemInterface.getInstance().notifyLowBatteryStateChanged();
            this.mLowBatteryNotified = false;
        }
        if (i > this.mLowBatteryWarningLevel) {
            uninstallBatteryChangedReceiver();
            if (this.mPlugged != 0 || this.mStatus == LOW_BATTERY_WARNING_LEVEL_FOR_CALL) {
                startListeningForBatteryState(i);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void installBatteryChangedReceiver() {
        if (this.mBatteryChangedReceiverInstaller == null) {
            Runnable runnable = new Runnable() { // from class: com.android.imsstack.core.agents.BatteryStateAgent$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$installBatteryChangedReceiver$0();
                }
            };
            this.mBatteryChangedReceiverInstaller = runnable;
            this.mHandler.postDelayed(runnable, 100L);
            stopPollingTimer();
            return;
        }
        ImsLog.d(this, "BatteryChangedReceiver is already installed");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$installBatteryChangedReceiver$0() {
        ImsLog.d(this, "BatteryChangedReceiverInstaller is run");
        AppContext.getInstance().getBroadcastReceiverProxy().registerReceiver(this.mBatteryChangedReceiver, new IntentFilter("android.intent.action.BATTERY_CHANGED"), this.mHandler);
    }

    private void uninstallBatteryChangedReceiver() {
        Runnable runnable = this.mBatteryChangedReceiverInstaller;
        if (runnable != null) {
            if (this.mHandler.hasCallbacks(runnable)) {
                this.mHandler.removeCallbacks(this.mBatteryChangedReceiverInstaller);
            } else {
                AppContext.getInstance().getBroadcastReceiverProxy().unregisterReceiver(this.mBatteryChangedReceiver);
            }
            this.mBatteryChangedReceiverInstaller = null;
            return;
        }
        ImsLog.d(this, "BatteryChangedReceiver is already uninstalled");
    }

    private void startPollingTimer(long j) {
        if (this.mPollingTimerId != -1) {
            ImsLog.i(this, "Polling timer is already started");
            return;
        }
        TimerInterface timerInterface = (TimerInterface) AgentFactory.getInstance().getAgent(TimerInterface.class);
        if (timerInterface != null) {
            this.mPollingTimerId = timerInterface.startTimer(j, this.mTimerListener);
        }
        ImsLog.i(this, "Polling timer is started - tid=" + this.mPollingTimerId + ", interval=" + j);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopPollingTimer() {
        if (this.mPollingTimerId == -1) {
            ImsLog.i(this, "Polling timer is already stopped");
            return;
        }
        TimerInterface timerInterface = (TimerInterface) AgentFactory.getInstance().getAgent(TimerInterface.class);
        if (timerInterface != null) {
            timerInterface.stopTimer(this.mPollingTimerId);
        }
        this.mPollingTimerId = -1L;
        ImsLog.i(this, "Polling timer is stopped");
    }

    private long getPollingInterval(final int i) {
        return ((Long) this.mPollingIntervals.entrySet().stream().filter(new Predicate() { // from class: com.android.imsstack.core.agents.BatteryStateAgent$$ExternalSyntheticLambda0
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return BatteryStateAgent.$r8$lambda$kcc4yhei5p9Ha35q27pHbUv6CN8(i, (Map.Entry) obj);
            }
        }).map(new Function() { // from class: com.android.imsstack.core.agents.BatteryStateAgent$$ExternalSyntheticLambda1
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return (Long) ((Map.Entry) obj).getValue();
            }
        }).findFirst().orElse(3600000L)).longValue();
    }

    public static /* synthetic */ boolean $r8$lambda$kcc4yhei5p9Ha35q27pHbUv6CN8(int i, Map.Entry entry) {
        return i <= ((Integer) entry.getKey()).intValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startListeningForBatteryState(int i) {
        long pollingInterval = getPollingInterval(i);
        if (pollingInterval == 0) {
            installBatteryChangedReceiver();
        } else {
            startPollingTimer(pollingInterval);
        }
    }

    final class TimerListener implements TimerInterface.Listener {
        private TimerListener() {
        }

        @Override // com.android.imsstack.core.agents.TimerInterface.Listener
        public void onTimerExpired(long j) {
            if (BatteryStateAgent.this.mPollingTimerId == j) {
                ImsLog.i(this, "Polling timer is expired.");
                BatteryStateAgent.this.mPollingTimerId = -1L;
                BatteryStateAgent batteryStateAgent = BatteryStateAgent.this;
                batteryStateAgent.startListeningForBatteryState(batteryStateAgent.getBatteryLevel());
            }
        }
    }

    final class BatteryChangedReceiver extends BroadcastReceiver {
        private BatteryChangedReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public synchronized void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            ImsLog.i(this, ImsLog.lastSubString(action, "."));
            if ("android.intent.action.BATTERY_CHANGED".equals(action)) {
                BatteryStateAgent.this.updateBatteryStates(intent);
                BatteryStateAgent.this.handleBatteryChanged();
            }
        }
    }

    final class BatteryStateReceiver extends BroadcastReceiver {
        private BatteryStateReceiver() {
        }

        public void register() {
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction("android.intent.action.BATTERY_LOW");
            intentFilter.addAction("android.intent.action.ACTION_POWER_CONNECTED");
            intentFilter.addAction("android.intent.action.ACTION_POWER_DISCONNECTED");
            AppContext.getInstance().getBroadcastReceiverProxy().registerReceiver(this, intentFilter, BatteryStateAgent.this.mHandler);
        }

        public void unregister() {
            AppContext.getInstance().getBroadcastReceiverProxy().unregisterReceiver(this);
        }

        @Override // android.content.BroadcastReceiver
        public synchronized void onReceive(Context context, Intent intent) {
            try {
                String action = intent.getAction();
                ImsLog.i(this, ImsLog.lastSubString(action, "."));
                if ("android.intent.action.BATTERY_LOW".equals(action)) {
                    BatteryStateAgent.this.installBatteryChangedReceiver();
                } else if ("android.intent.action.ACTION_POWER_CONNECTED".equals(action)) {
                    BatteryStateAgent batteryStateAgent = BatteryStateAgent.this;
                    batteryStateAgent.startListeningForBatteryState(batteryStateAgent.getBatteryLevel());
                } else if ("android.intent.action.ACTION_POWER_DISCONNECTED".equals(action)) {
                    BatteryStateAgent.this.stopPollingTimer();
                    BatteryStateAgent batteryStateAgent2 = BatteryStateAgent.this;
                    batteryStateAgent2.startListeningForBatteryState(batteryStateAgent2.getBatteryLevel());
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }
}
