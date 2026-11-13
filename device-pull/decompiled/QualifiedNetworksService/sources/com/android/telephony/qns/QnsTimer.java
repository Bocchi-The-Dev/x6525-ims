package com.android.telephony.qns;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.os.PowerManager;
import android.util.Log;
import java.io.PrintWriter;
import java.util.Comparator;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.ToLongFunction;

/* JADX INFO: loaded from: classes.dex */
class QnsTimer {
    private static final String TAG = "QnsTimer";
    private static final AtomicInteger sTimerId = new AtomicInteger();
    private final AlarmManager mAlarmManager;
    private final BroadcastReceiver mBroadcastReceiver;
    private final Context mContext;
    Handler mHandler;
    private final HandlerThread mHandlerThread;
    private boolean mIsAlarmRequired;
    private PendingIntent mPendingIntent;
    private final PowerManager mPowerManager;
    private final PriorityQueue mTimerInfos;
    private long mMinAlarmTimeMs = 10000;
    private int mCurrentAlarmTimerId = -1;
    private int mCurrentHandlerTimerId = -1;
    private long mLastAlarmTriggerAtMs = Long.MAX_VALUE;
    private int mCallType = 0;

    QnsTimer(Context context) {
        this.mContext = context;
        this.mAlarmManager = (AlarmManager) context.getSystemService(AlarmManager.class);
        this.mPowerManager = (PowerManager) context.getSystemService(PowerManager.class);
        AlarmReceiver alarmReceiver = new AlarmReceiver();
        this.mBroadcastReceiver = alarmReceiver;
        this.mTimerInfos = new PriorityQueue(Comparator.comparingLong(new ToLongFunction() { // from class: com.android.telephony.qns.QnsTimer$$ExternalSyntheticLambda2
            @Override // java.util.function.ToLongFunction
            public final long applyAsLong(Object obj) {
                return ((QnsTimer.TimerInfo) obj).getExpireAtElapsedMillis();
            }
        }));
        HandlerThread handlerThread = new HandlerThread(TAG);
        this.mHandlerThread = handlerThread;
        handlerThread.start();
        this.mHandler = new QnsTimerHandler();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("com.android.telephony.qns.action.ALARM_TIMER_EXPIRED");
        intentFilter.addAction("android.intent.action.SCREEN_OFF");
        intentFilter.addAction("android.intent.action.SCREEN_ON");
        intentFilter.addAction("android.os.action.LIGHT_DEVICE_IDLE_MODE_CHANGED");
        intentFilter.addAction("android.os.action.DEVICE_IDLE_MODE_CHANGED");
        context.registerReceiver(alarmReceiver, intentFilter, 2);
    }

    int registerTimer(Message message, long j) {
        int andIncrement = sTimerId.getAndIncrement();
        final TimerInfo timerInfo = new TimerInfo(andIncrement);
        timerInfo.setMessage(message);
        timerInfo.setExpireAtElapsedMillis(QnsUtils.getSystemElapsedRealTime() + j);
        logd("register timer for timerId=" + andIncrement + ", with delay=" + j);
        this.mHandler.post(new Runnable() { // from class: com.android.telephony.qns.QnsTimer$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$registerTimer$0(timerInfo);
            }
        });
        return andIncrement;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$registerTimer$0(TimerInfo timerInfo) {
        this.mTimerInfos.add(timerInfo);
        updateToShortestDelay(this.mIsAlarmRequired, false);
    }

    void unregisterTimer(final int i) {
        if (i == -1) {
            return;
        }
        logd("unregisterTimer for timerId=" + i);
        this.mHandler.post(new Runnable() { // from class: com.android.telephony.qns.QnsTimer$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$unregisterTimer$1(i);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$unregisterTimer$1(int i) {
        logd("Cancel timerId=" + i);
        if (this.mTimerInfos.remove(new TimerInfo(i)) && i == this.mCurrentAlarmTimerId) {
            updateToShortestDelay(this.mIsAlarmRequired, false);
        }
    }

    void updateCallState(int i) {
        if (this.mCallType == 0 && i != 0) {
            this.mHandler.post(new Runnable() { // from class: com.android.telephony.qns.QnsTimer$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$updateCallState$2();
                }
            });
        }
        this.mCallType = i;
        if (i == 0 && this.mIsAlarmRequired) {
            if (this.mPowerManager.isDeviceIdleMode()) {
                this.mMinAlarmTimeMs = 60000L;
            } else if (this.mPowerManager.isDeviceLightIdleMode()) {
                this.mMinAlarmTimeMs = 30000L;
            } else {
                this.mMinAlarmTimeMs = 10000L;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$updateCallState$2() {
        this.mMinAlarmTimeMs = 0L;
        if (this.mIsAlarmRequired) {
            updateToShortestDelay(true, true);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateToShortestDelay(boolean z, boolean z2) {
        TimerInfo timerInfo = (TimerInfo) this.mTimerInfos.peek();
        long systemElapsedRealTime = QnsUtils.getSystemElapsedRealTime();
        while (timerInfo != null && timerInfo.getExpireAtElapsedMillis() <= systemElapsedRealTime) {
            logd("Notify timerInfo=" + timerInfo);
            timerInfo.getMessage().sendToTarget();
            this.mTimerInfos.poll();
            timerInfo = (TimerInfo) this.mTimerInfos.peek();
        }
        if (timerInfo == null) {
            logd("No timers are pending to run");
            clearAllTimers();
            return;
        }
        long expireAtElapsedMillis = timerInfo.getExpireAtElapsedMillis() - systemElapsedRealTime;
        if (timerInfo.getTimerId() != this.mCurrentHandlerTimerId || z2) {
            this.mHandler.removeMessages(1);
            this.mHandler.sendEmptyMessageDelayed(1, expireAtElapsedMillis);
            this.mCurrentHandlerTimerId = timerInfo.getTimerId();
        }
        if (timerInfo.getTimerId() != this.mCurrentAlarmTimerId || z2) {
            if (z) {
                long jMax = Math.max(expireAtElapsedMillis, this.mMinAlarmTimeMs);
                if (this.mTimerInfos.contains(new TimerInfo(this.mCurrentAlarmTimerId)) && this.mLastAlarmTriggerAtMs - systemElapsedRealTime < jMax && this.mPendingIntent != null) {
                    logd("Skip update since minimum Alarm Timer already running for timerId=" + this.mCurrentAlarmTimerId);
                    return;
                } else {
                    logd("Setup alarm for delay " + jMax);
                    long j = systemElapsedRealTime + jMax;
                    this.mLastAlarmTriggerAtMs = j;
                    setupAlarmFor(j);
                }
            } else {
                PendingIntent pendingIntent = this.mPendingIntent;
                if (pendingIntent != null) {
                    this.mAlarmManager.cancel(pendingIntent);
                    this.mPendingIntent = null;
                }
            }
            this.mCurrentAlarmTimerId = timerInfo.getTimerId();
            logd("Update timer to timer id=" + this.mCurrentAlarmTimerId);
        }
    }

    private void clearAllTimers() {
        this.mHandler.removeMessages(1);
        if (this.mPendingIntent != null) {
            logd("Cancel Alarm");
            this.mAlarmManager.cancel(this.mPendingIntent);
        }
        this.mPendingIntent = null;
    }

    private void setupAlarmFor(long j) {
        PendingIntent broadcast = PendingIntent.getBroadcast(this.mContext, 0, new Intent("com.android.telephony.qns.action.ALARM_TIMER_EXPIRED"), 201326592);
        this.mPendingIntent = broadcast;
        this.mAlarmManager.setExactAndAllowWhileIdle(2, j, broadcast);
    }

    class AlarmReceiver extends BroadcastReceiver {
        private AlarmReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            QnsTimer.this.logd("onReceive action=" + action);
            action.hashCode();
            switch (action) {
                case "android.intent.action.SCREEN_OFF":
                    QnsTimer.this.mHandler.post(new Runnable() { // from class: com.android.telephony.qns.QnsTimer$AlarmReceiver$$ExternalSyntheticLambda0
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$onReceive$0();
                        }
                    });
                    break;
                case "com.android.telephony.qns.action.ALARM_TIMER_EXPIRED":
                    QnsTimer.this.mHandler.sendEmptyMessage(1);
                    break;
                case "android.intent.action.SCREEN_ON":
                    QnsTimer.this.mHandler.post(new Runnable() { // from class: com.android.telephony.qns.QnsTimer$AlarmReceiver$$ExternalSyntheticLambda1
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$onReceive$1();
                        }
                    });
                    break;
                case "android.os.action.LIGHT_DEVICE_IDLE_MODE_CHANGED":
                    QnsTimer.this.mHandler.post(new Runnable() { // from class: com.android.telephony.qns.QnsTimer$AlarmReceiver$$ExternalSyntheticLambda2
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$onReceive$2();
                        }
                    });
                    break;
                case "android.os.action.DEVICE_IDLE_MODE_CHANGED":
                    QnsTimer.this.mHandler.post(new Runnable() { // from class: com.android.telephony.qns.QnsTimer$AlarmReceiver$$ExternalSyntheticLambda3
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$onReceive$3();
                        }
                    });
                    break;
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onReceive$0() {
            QnsTimer qnsTimer = QnsTimer.this;
            qnsTimer.mMinAlarmTimeMs = qnsTimer.mCallType == 0 ? 10000L : 0L;
            if (QnsTimer.this.mIsAlarmRequired) {
                return;
            }
            QnsTimer.this.mIsAlarmRequired = true;
            QnsTimer.this.updateToShortestDelay(true, true);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onReceive$1() {
            if (QnsTimer.this.mIsAlarmRequired) {
                QnsTimer.this.mIsAlarmRequired = false;
                QnsTimer.this.updateToShortestDelay(false, true);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onReceive$2() {
            boolean zIsDeviceLightIdleMode = QnsTimer.this.mPowerManager.isDeviceLightIdleMode();
            QnsTimer qnsTimer = QnsTimer.this;
            if (zIsDeviceLightIdleMode) {
                qnsTimer.mMinAlarmTimeMs = qnsTimer.mCallType == 0 ? 30000L : 0L;
                if (QnsTimer.this.mIsAlarmRequired) {
                    return;
                }
                QnsTimer.this.mIsAlarmRequired = true;
                QnsTimer.this.updateToShortestDelay(true, true);
                return;
            }
            qnsTimer.mMinAlarmTimeMs = qnsTimer.mCallType == 0 ? 10000L : 0L;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onReceive$3() {
            boolean zIsDeviceIdleMode = QnsTimer.this.mPowerManager.isDeviceIdleMode();
            QnsTimer qnsTimer = QnsTimer.this;
            if (zIsDeviceIdleMode) {
                qnsTimer.mMinAlarmTimeMs = qnsTimer.mCallType == 0 ? 60000L : 0L;
                if (QnsTimer.this.mIsAlarmRequired) {
                    return;
                }
                QnsTimer.this.mIsAlarmRequired = true;
                QnsTimer.this.updateToShortestDelay(true, true);
                return;
            }
            qnsTimer.mMinAlarmTimeMs = qnsTimer.mCallType == 0 ? 10000L : 0L;
        }
    }

    class QnsTimerHandler extends Handler {
        QnsTimerHandler() {
            super(QnsTimer.this.mHandlerThread.getLooper());
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            super.handleMessage(message);
            QnsTimer.this.logd("handleMessage msg.what=" + message.what);
            if (message.what != 1) {
                return;
            }
            QnsTimer.this.logd("Timer expired");
            QnsTimer qnsTimer = QnsTimer.this;
            qnsTimer.updateToShortestDelay(qnsTimer.mIsAlarmRequired, false);
        }
    }

    class TimerInfo {
        private long mExpireAtElapsedMillis;
        private Message mMsg;
        private final int mTimerId;

        TimerInfo(int i) {
            this.mTimerId = i;
        }

        public int getTimerId() {
            return this.mTimerId;
        }

        public Message getMessage() {
            return this.mMsg;
        }

        public void setMessage(Message message) {
            this.mMsg = message;
        }

        public long getExpireAtElapsedMillis() {
            return this.mExpireAtElapsedMillis;
        }

        public void setExpireAtElapsedMillis(long j) {
            this.mExpireAtElapsedMillis = j;
        }

        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            return (obj instanceof TimerInfo) && this.mTimerId == ((TimerInfo) obj).mTimerId;
        }

        public int hashCode() {
            return Objects.hash(Integer.valueOf(this.mTimerId));
        }

        public String toString() {
            return "TimerInfo{mTimerId=" + this.mTimerId + ", mExpireAtElapsedMillis=" + this.mExpireAtElapsedMillis + ", mMsg=" + this.mMsg + '}';
        }
    }

    PriorityQueue getTimersInfo() {
        return this.mTimerInfos;
    }

    void close() {
        logd("Closing QnsTimer");
        this.mHandlerThread.quitSafely();
        this.mContext.unregisterReceiver(this.mBroadcastReceiver);
        this.mTimerInfos.clear();
        clearAllTimers();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void logd(String str) {
        Log.d(TAG, str);
    }

    void dump(PrintWriter printWriter, String str) {
        printWriter.println(str + "------------------------------");
        printWriter.println(str + "QnsTimer:");
        printWriter.println(str + "mIsAlarmRequired=" + this.mIsAlarmRequired + ", mCurrentAlarmTimerId=" + this.mCurrentAlarmTimerId + ", mCurrentHandlerTimerId=" + this.mCurrentHandlerTimerId + ", latest timerId=" + sTimerId.get() + ", Current elapsed time=" + QnsUtils.getSystemElapsedRealTime());
        StringBuilder sb = new StringBuilder();
        sb.append(str);
        sb.append("mTimerInfos=");
        sb.append(this.mTimerInfos);
        printWriter.println(sb.toString());
        StringBuilder sb2 = new StringBuilder();
        sb2.append(str);
        sb2.append("mPendingIntent=");
        sb2.append(this.mPendingIntent);
        printWriter.println(sb2.toString());
    }
}
