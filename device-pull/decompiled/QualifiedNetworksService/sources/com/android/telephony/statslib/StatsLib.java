package com.android.telephony.statslib;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.util.StatsEvent;
import android.util.StatsLog;

/* JADX INFO: loaded from: classes.dex */
public class StatsLib {
    private static final String LOG_TAG = "StatsLib";
    private final WritePushedAtomHandler mHandler;
    private final StatsLibPulledAtomCallback mStatsLibPulledAtomCallback;

    public StatsLib(Context context) {
        this.mStatsLibPulledAtomCallback = new StatsLibPulledAtomCallback(context);
        log("created StatsLib.");
        HandlerThread handlerThread = new HandlerThread("StatsLibStorage");
        handlerThread.start();
        this.mHandler = new WritePushedAtomHandler(handlerThread.getLooper());
    }

    protected StatsLib(StatsLibPulledAtomCallback statsLibPulledAtomCallback) {
        this.mStatsLibPulledAtomCallback = statsLibPulledAtomCallback;
        log("created StatsLib.");
        HandlerThread handlerThread = new HandlerThread("StatsLibStorage");
        handlerThread.start();
        this.mHandler = new WritePushedAtomHandler(handlerThread.getLooper());
    }

    public void registerPulledAtomCallback(int i) {
        this.mStatsLibPulledAtomCallback.registerAtom(i);
    }

    public boolean isRegisteredPulledAtomCallback(int i) {
        return this.mStatsLibPulledAtomCallback.isRegisteredAtom(i);
    }

    public void write(AtomsPushed atomsPushed) {
        if (atomsPushed == null) {
            loge("writePushedAtoms: pushed is null");
        } else {
            WritePushedAtomHandler writePushedAtomHandler = this.mHandler;
            writePushedAtomHandler.sendMessage(Message.obtain(writePushedAtomHandler, 0, atomsPushed));
        }
    }

    protected void onWritePushedAtom(AtomsPushed atomsPushed) {
        StatsEvent.Builder builderNewBuilder = StatsEvent.newBuilder();
        builderNewBuilder.setAtomId(atomsPushed.getStatsId());
        atomsPushed.build(builderNewBuilder);
        builderNewBuilder.usePooledBuffer();
        StatsLog.write(builderNewBuilder.build());
        log("writePushedAtoms: pushed=" + atomsPushed);
        append(atomsPushed);
    }

    class WritePushedAtomHandler extends Handler {
        WritePushedAtomHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            try {
                StatsLib.this.onWritePushedAtom((AtomsPushed) message.obj);
                Thread.sleep(50L);
            } catch (ClassCastException | InterruptedException e) {
                StatsLib.this.loge("WritePushedAtomHandler, e:" + e);
            }
        }
    }

    private void append(AtomsPushed atomsPushed) {
        StatsLibStorage storage = getStorage();
        if (storage == null) {
            loge("appendPushedAtoms: storage is null");
            return;
        }
        storage.appendPushedAtoms(atomsPushed);
        log("appendPushedAtoms: pushed=" + atomsPushed);
    }

    public void append(AtomsPulled atomsPulled) {
        if (atomsPulled == null) {
            return;
        }
        StatsLibStorage storage = getStorage();
        if (storage == null) {
            loge("appendPulledAtoms: storage is null");
            return;
        }
        if (!isRegisteredPulledAtomCallback(atomsPulled.getStatsId())) {
            registerPulledAtomCallback(atomsPulled.getStatsId());
        }
        storage.appendPulledAtoms(atomsPulled);
        log("appendPulledAtoms: pulled=" + atomsPulled);
    }

    private StatsLibStorage getStorage() {
        StatsLibPulledAtomCallback statsLibPulledAtomCallback = this.mStatsLibPulledAtomCallback;
        if (statsLibPulledAtomCallback == null) {
            return null;
        }
        return statsLibPulledAtomCallback.getStatsLibStorage();
    }

    private void log(String str) {
        Log.d(LOG_TAG, str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loge(String str) {
        Log.e(LOG_TAG, str);
    }
}
