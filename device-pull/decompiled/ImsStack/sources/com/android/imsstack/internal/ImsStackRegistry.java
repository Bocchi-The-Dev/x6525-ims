package com.android.imsstack.internal;

import android.util.SparseBooleanArray;
import com.android.imsstack.util.Log;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/* JADX INFO: loaded from: classes.dex */
public abstract class ImsStackRegistry {
    private static final SparseBooleanArray sImsServiceStates = new SparseBooleanArray();
    private static final Set sImsServiceListeners = new CopyOnWriteArraySet();

    public interface ImsServiceListener {
        void onImsServiceStarted(int i);

        void onImsServiceStopped(int i);
    }

    public static boolean isImsServiceStarted(int i) {
        return sImsServiceStates.get(i);
    }

    public static void setImsServiceState(int i, boolean z) {
        if (isImsServiceStarted(i) != z) {
            Log.i(ImsStackRegistry.class, "ImsService-state=" + z);
            sImsServiceStates.put(i, z);
            notifyImsServiceState(i, z);
        }
    }

    public static void addImsServiceListener(ImsServiceListener imsServiceListener) {
        sImsServiceListeners.add(imsServiceListener);
    }

    public static void removeImsServiceListener(ImsServiceListener imsServiceListener) {
        sImsServiceListeners.remove(imsServiceListener);
    }

    private static void notifyImsServiceState(int i, boolean z) {
        for (ImsServiceListener imsServiceListener : sImsServiceListeners) {
            if (z) {
                imsServiceListener.onImsServiceStarted(i);
            } else {
                imsServiceListener.onImsServiceStopped(i);
            }
        }
    }
}
