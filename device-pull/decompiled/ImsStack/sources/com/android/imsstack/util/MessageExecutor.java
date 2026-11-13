package com.android.imsstack.util;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class MessageExecutor extends Handler implements Executor {
    public MessageExecutor(String str) {
        this(createLooper(str));
    }

    public MessageExecutor(Looper looper) {
        super(looper);
    }

    @Override // java.util.concurrent.Executor
    public void execute(Runnable runnable) {
        Message.obtain(this, 0, runnable).sendToTarget();
    }

    @Override // android.os.Handler
    public void handleMessage(Message message) {
        Object obj = message.obj;
        if (obj instanceof Runnable) {
            executeInternal((Runnable) obj);
            return;
        }
        Log.d(this, "handleMessage: Not runnable object - " + message);
    }

    private void executeInternal(Runnable runnable) {
        try {
            runnable.run();
        } catch (Throwable th) {
            Log.e(this, "executeInternal: " + runnable);
            th.printStackTrace();
        }
    }

    private static Looper createLooper(String str) {
        HandlerThread handlerThread = new HandlerThread(str);
        handlerThread.start();
        Looper looper = handlerThread.getLooper();
        Log.d(MessageExecutor.class, "createLooper: name=" + str + ", tid=" + handlerThread.getThreadId());
        return looper;
    }
}
