package com.android.imsstack.imsservice.mmtel.base;

import com.android.imsstack.base.AppContext;
import com.android.imsstack.util.ImsLog;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/* JADX INFO: loaded from: classes.dex */
public class TtyModeTracker {
    private final Set mListeners = new CopyOnWriteArraySet();
    private int mTtyMode = 0;

    public interface Listener {
        void onTtyModeChanged(int i);
    }

    public static int getTtyModeOff() {
        return 0;
    }

    public static boolean isTtyModeOff(int i) {
        return i == 0;
    }

    public void addListener(Listener listener) {
        this.mListeners.add(listener);
    }

    public void removeListener(Listener listener) {
        this.mListeners.remove(listener);
    }

    public int getTtyMode() {
        return this.mTtyMode;
    }

    public void setTtyMode(int i) {
        if (this.mTtyMode != i) {
            logi("setTtyMode :: " + this.mTtyMode + " >> " + i);
            this.mTtyMode = i;
            AppContext.runTask(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.base.TtyModeTracker.1
                @Override // java.lang.Runnable
                public void run() {
                    TtyModeTracker.this.onTtyModeChanged();
                }
            }, 0L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onTtyModeChanged() {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((Listener) it.next()).onTtyModeChanged(this.mTtyMode);
        }
    }

    private static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }
}
