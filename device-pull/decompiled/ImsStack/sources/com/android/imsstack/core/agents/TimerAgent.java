package com.android.imsstack.core.agents;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.ArrayMap;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.system.SystemInterface;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.ImsWakeLock;
import com.android.imsstack.util.MapIntLong;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/* JADX INFO: loaded from: classes.dex */
public class TimerAgent implements TimerInterface {
    private static final boolean DBG_IMS_ALARM = ImsLog.isDebuggable();
    private ImsWakeLock mWakeLock;
    private int mMaxTimerId = 65535;
    private final ArrayMap mTimerListeners = new ArrayMap();
    private final ArrayList mLongTimers = new ArrayList();
    private final MapIntLong mActiveTimers = new MapIntLong();
    private final AtomicInteger mTimerIdTracker = new AtomicInteger(1);
    private final ArrayList mImsAlarms = new ArrayList();
    private final TimerHandler mTimerHandler = new TimerHandler(createLooper());
    private final TimerBroadcastReceiver mBroadcastReceiver = new TimerBroadcastReceiver();

    private static boolean isImsAlarmRequired(long j) {
        return j < 5000;
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void init(Context context) {
        this.mBroadcastReceiver.register();
        this.mWakeLock = new ImsWakeLock((PowerManager) AppContext.getInstance().getSystemService(PowerManager.class), "ImsAlarmHandler");
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void cleanup() {
        ImsWakeLock imsWakeLock = this.mWakeLock;
        if (imsWakeLock != null) {
            imsWakeLock.clear();
            this.mWakeLock = null;
        }
        this.mBroadcastReceiver.unregister();
        this.mTimerHandler.getLooper().quit();
    }

    @Override // com.android.imsstack.core.agents.TimerInterface
    public long startTimer(long j, TimerInterface.Listener listener) {
        long timerId = getTimerId();
        if (timerId == -1) {
            loge(this, "start - Invalid timer id.");
            return -1L;
        }
        int iAddActiveTimer = addActiveTimer(timerId);
        logi(this, "start - tid=" + timerId + ", duration=" + j + ", reqCode=" + iAddActiveTimer);
        if (!setTimer(timerId, j, iAddActiveTimer, false)) {
            removeActiveTimer(timerId);
            return -1L;
        }
        synchronized (this.mTimerListeners) {
            this.mTimerListeners.put(Long.valueOf(timerId), listener);
        }
        return timerId;
    }

    @Override // com.android.imsstack.core.agents.TimerInterface
    public void stopTimer(long j) {
        synchronized (this.mTimerListeners) {
            this.mTimerListeners.remove(Long.valueOf(j));
        }
        int iRemoveActiveTimer = removeActiveTimer(j);
        logd(this, "stop - tid=" + j + ", reqCode=" + iRemoveActiveTimer);
        if (iRemoveActiveTimer == -1) {
            logi(this, "stop - already expired; tid=" + j);
            return;
        }
        cancelTimer(j, iRemoveActiveTimer, false);
    }

    public boolean startNativeTimer(long j, long j2) {
        if (j == 0) {
            loge(this, "startNative - Invalid timer id.");
            return false;
        }
        addLongTimer(j, j2);
        int iAddActiveTimer = addActiveTimer(j);
        logi(this, "startNative - tid=" + j + ", duration=" + j2 + ", reqCode=" + iAddActiveTimer);
        return setTimer(j, j2, iAddActiveTimer, true);
    }

    public void stopNativeTimer(long j) {
        int iRemoveActiveTimer = removeActiveTimer(j);
        logi(this, "stopNative - tid=" + j + ", reqCode=" + iRemoveActiveTimer);
        checkAndRemoveLongTimer(j);
        if (iRemoveActiveTimer == -1) {
            logi(this, "stopNative - already expired; tid=" + j);
            return;
        }
        cancelTimer(j, iRemoveActiveTimer, true);
    }

    protected Looper getTimerLooper() {
        return this.mTimerHandler.getLooper();
    }

    protected void setMaxTimerId(int i) {
        this.mMaxTimerId = i;
    }

    private boolean setTimer(long j, long j2, int i, boolean z) {
        if (isImsAlarmRequired(j2)) {
            startImsAlarm(j, i, j2, z);
            return true;
        }
        AlarmManager alarmManager = (AlarmManager) AppContext.getInstance().getSystemService(AlarmManager.class);
        if (alarmManager == null) {
            loge(this, "AlarmManager is null");
            return false;
        }
        alarmManager.setExactAndAllowWhileIdle(2, SystemClock.elapsedRealtime() + j2, PendingIntent.getBroadcast(AppContext.getInstance(), i, createIntent(j, z, false), 335544320));
        return true;
    }

    private void cancelTimer(long j, int i, boolean z) {
        if (stopImsAlarm(j, i, z)) {
            return;
        }
        AlarmManager alarmManager = (AlarmManager) AppContext.getInstance().getSystemService(AlarmManager.class);
        if (alarmManager == null) {
            loge(this, "AlarmManager is null");
        } else {
            alarmManager.cancel(PendingIntent.getBroadcast(AppContext.getInstance(), i, createIntent(j, z, true), 67108864));
        }
    }

    private long getTimerId() {
        for (int i = 1; i < this.mMaxTimerId; i++) {
            long newTimerId = getNewTimerId();
            if (!isActiveTimer(Long.valueOf(newTimerId))) {
                return newTimerId;
            }
        }
        loge(this, "getTimerId - no available timer id.");
        return -1L;
    }

    private int getNewTimerId() {
        int i;
        int i2;
        do {
            i = this.mTimerIdTracker.get();
            i2 = i + 1;
            if (i2 == this.mMaxTimerId) {
                i2 = 1;
            }
        } while (!this.mTimerIdTracker.compareAndSet(i, i2));
        return i;
    }

    private boolean isActiveTimer(Long l) {
        boolean zContainsKey;
        synchronized (this.mTimerListeners) {
            zContainsKey = this.mTimerListeners.containsKey(l);
        }
        return zContainsKey;
    }

    private void addLongTimer(long j, long j2) {
        if (j2 >= 30000) {
            synchronized (this.mLongTimers) {
                this.mLongTimers.add(Long.valueOf(j));
            }
        }
    }

    private boolean checkAndRemoveLongTimer(long j) {
        boolean zRemove;
        synchronized (this.mLongTimers) {
            zRemove = this.mLongTimers.remove(Long.valueOf(j));
        }
        return zRemove;
    }

    private int addActiveTimer(long j) {
        int newKey = this.mActiveTimers.getNewKey();
        this.mActiveTimers.add(newKey, j);
        return newKey;
    }

    private int removeActiveTimer(long j) {
        int key = this.mActiveTimers.getKey(j);
        this.mActiveTimers.remove(key);
        return key;
    }

    private void addImsAlarm(ImsAlarm imsAlarm) {
        synchronized (this.mImsAlarms) {
            this.mImsAlarms.add(imsAlarm);
        }
        if (DBG_IMS_ALARM) {
            logd(this, "add=" + imsAlarm + ", count=" + this.mImsAlarms.size());
        }
    }

    private ImsAlarm getImsAlarm(long j, int i, boolean z) {
        synchronized (this.mImsAlarms) {
            for (int i2 = 0; i2 < this.mImsAlarms.size(); i2++) {
                try {
                    ImsAlarm imsAlarm = (ImsAlarm) this.mImsAlarms.get(i2);
                    if (imsAlarm != null && imsAlarm.isSameAlarm(j, i, z)) {
                        return imsAlarm;
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
            return null;
        }
    }

    private void removeImsAlarm(ImsAlarm imsAlarm) {
        synchronized (this.mImsAlarms) {
            this.mImsAlarms.remove(imsAlarm);
        }
        if (DBG_IMS_ALARM) {
            logd(this, "remove=" + imsAlarm + ", count=" + this.mImsAlarms.size());
        }
    }

    private void startImsAlarm(long j, int i, long j2, boolean z) {
        ImsAlarm imsAlarm = new ImsAlarm(j, i, z);
        addImsAlarm(imsAlarm);
        this.mWakeLock.acquire(imsAlarm);
        this.mTimerHandler.postDelayed(imsAlarm, j2);
    }

    private boolean stopImsAlarm(long j, int i, boolean z) {
        ImsAlarm imsAlarm = getImsAlarm(j, i, z);
        if (imsAlarm == null) {
            return false;
        }
        this.mTimerHandler.removeCallbacks(imsAlarm);
        this.mWakeLock.release(imsAlarm);
        removeImsAlarm(imsAlarm);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processNativeTimerExpired(long j) {
        stopImsAlarm(j, removeActiveTimer(j), true);
        boolean zCheckAndRemoveLongTimer = checkAndRemoveLongTimer(j);
        WakeLockInterface wakeLockInterface = (WakeLockInterface) AgentFactory.getInstance().getAgent(WakeLockInterface.class);
        if (wakeLockInterface != null) {
            wakeLockInterface.acquire(zCheckAndRemoveLongTimer ? 3000 : SimAgent.IsimLoadedState.MAX_DELAY_MS);
        }
        SystemInterface.getInstance().notifyTimerExpired(j);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processTimerExpired(final long j) {
        stopImsAlarm(j, removeActiveTimer(j), false);
        if (isActiveTimer(Long.valueOf(j))) {
            WakeLockInterface wakeLockInterface = (WakeLockInterface) AgentFactory.getInstance().getAgent(WakeLockInterface.class);
            if (wakeLockInterface != null) {
                wakeLockInterface.acquire(SimAgent.IsimLoadedState.MAX_DELAY_MS);
            }
            AppContext.runTask(new Runnable() { // from class: com.android.imsstack.core.agents.TimerAgent$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$processTimerExpired$0(j);
                }
            }, 0L);
            return;
        }
        logd(this, "Not active timer: tid=" + j);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: notifyTimerExpired, reason: merged with bridge method [inline-methods] */
    public void lambda$processTimerExpired$0(long j) {
        TimerInterface.Listener listener;
        synchronized (this.mTimerListeners) {
            listener = (TimerInterface.Listener) this.mTimerListeners.remove(Long.valueOf(j));
        }
        if (listener != null) {
            listener.onTimerExpired(j);
            return;
        }
        logd(this, "No listener for tid=" + j);
    }

    protected static Intent createIntent(long j, boolean z, boolean z2) {
        Intent intent = new Intent(z ? "com.android.imsstack.action.ALARM_NATIVE_TIMER" : "com.android.imsstack.action.ALARM_TIMER");
        intent.putExtra("tid", j);
        if (!z2) {
            intent.addFlags(268435456);
        }
        return intent;
    }

    private static Looper createLooper() {
        HandlerThread handlerThread = new HandlerThread("ImsAlarmHandler");
        handlerThread.start();
        return handlerThread.getLooper();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logd(Object obj, String str) {
        ImsLog.d(obj, "Timer: " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void loge(Object obj, String str) {
        ImsLog.e(obj, "Timer: " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logi(Object obj, String str) {
        ImsLog.i(obj, "Timer: " + str);
    }

    final class TimerBroadcastReceiver extends BroadcastReceiver {
        private TimerBroadcastReceiver() {
        }

        public void register() {
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction("com.android.imsstack.action.ALARM_NATIVE_TIMER");
            intentFilter.addAction("com.android.imsstack.action.ALARM_TIMER");
            AppContext.getInstance().getBroadcastReceiverProxy().registerReceiver(this, intentFilter, TimerAgent.this.mTimerHandler);
        }

        public void unregister() {
            AppContext.getInstance().getBroadcastReceiverProxy().unregisterReceiver(this);
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            long longExtra = intent.getLongExtra("tid", -1L);
            TimerAgent.logi(this, ImsLog.lastSubString(action, ".") + ": tid = " + longExtra);
            if ("com.android.imsstack.action.ALARM_NATIVE_TIMER".equals(action)) {
                TimerAgent.this.processNativeTimerExpired(longExtra);
            } else if ("com.android.imsstack.action.ALARM_TIMER".equals(action)) {
                TimerAgent.this.processTimerExpired(longExtra);
            }
        }
    }

    final class TimerHandler extends Handler {
        TimerHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            Object obj = message.obj;
            if (obj instanceof Runnable) {
                notifyAlarm((Runnable) obj);
                return;
            }
            TimerAgent.logd(this, "Unknown message - " + message.what);
        }

        private void notifyAlarm(Runnable runnable) {
            try {
                runnable.run();
            } catch (Throwable th) {
                TimerAgent.loge(this, "notifyAlarm - task=" + runnable);
                th.printStackTrace();
            }
        }
    }

    final class ImsAlarm implements Runnable {
        private boolean mNativeTimer;
        private int mRequestCode;
        private long mTid;

        ImsAlarm(long j, int i, boolean z) {
            this.mTid = j;
            this.mRequestCode = i;
            this.mNativeTimer = z;
        }

        @Override // java.lang.Runnable
        public void run() {
            TimerAgent.logd(this, "expired=" + this);
            boolean z = this.mNativeTimer;
            TimerAgent timerAgent = TimerAgent.this;
            if (z) {
                timerAgent.processNativeTimerExpired(this.mTid);
            } else {
                timerAgent.processTimerExpired(this.mTid);
            }
        }

        public boolean equals(Object obj) {
            if (!(obj instanceof ImsAlarm)) {
                return false;
            }
            ImsAlarm imsAlarm = (ImsAlarm) obj;
            return isSameAlarm(imsAlarm.mTid, imsAlarm.mRequestCode, imsAlarm.mNativeTimer);
        }

        public int hashCode() {
            return Long.valueOf(this.mTid).hashCode() + (this.mRequestCode * 31) + (this.mNativeTimer ? 1 : 0);
        }

        public String toString() {
            return "{ ImsAlarm: tid=" + this.mTid + ", reqCode=" + this.mRequestCode + ", native=" + this.mNativeTimer + " }";
        }

        public boolean isSameAlarm(long j, int i, boolean z) {
            return this.mTid == j && this.mRequestCode == i && this.mNativeTimer == z;
        }
    }
}
