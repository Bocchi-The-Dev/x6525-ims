package com.android.imsstack.internal.enabler;

import android.util.SparseArray;
import com.android.imsstack.base.DeviceConfig;
import com.android.imsstack.enabler.mtc.Call;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/* JADX INFO: loaded from: classes.dex */
public class MtcCallRegistry {
    private static SparseArray sMtcCallRegistry = new SparseArray(DeviceConfig.getSupportedSimCount());
    private final Set mListeners = new CopyOnWriteArraySet();

    public interface Listener {
        void onCallCreated(Call call);

        void onCallDestroyed(Call call);
    }

    public static MtcCallRegistry getInstance(int i) {
        MtcCallRegistry mtcCallRegistry;
        synchronized (sMtcCallRegistry) {
            try {
                mtcCallRegistry = (MtcCallRegistry) sMtcCallRegistry.get(i);
                if (mtcCallRegistry == null) {
                    mtcCallRegistry = new MtcCallRegistry();
                    sMtcCallRegistry.put(i, mtcCallRegistry);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return mtcCallRegistry;
    }

    public static void clearInstances() {
        synchronized (sMtcCallRegistry) {
            sMtcCallRegistry.clear();
        }
    }

    public void addListener(Listener listener) {
        this.mListeners.add(listener);
    }

    public void removeListener(Listener listener) {
        this.mListeners.remove(listener);
    }

    public void notifyCallCreated(Call call) {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((Listener) it.next()).onCallCreated(call);
        }
    }

    public void notifyCallDestroyed(Call call) {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((Listener) it.next()).onCallDestroyed(call);
        }
    }
}
