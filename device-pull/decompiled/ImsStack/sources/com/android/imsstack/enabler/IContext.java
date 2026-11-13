package com.android.imsstack.enabler;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public interface IContext {
    Context getContext();

    Handler getDefaultHandler();

    Looper getDefaultLooper();

    Executor getExecutor();

    int getPhoneId();

    int getSlotId();

    int getSubId();
}
