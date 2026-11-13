package com.android.imsstack.internal.imsservice;

import android.telephony.ims.MediaThreshold;
import android.util.SparseArray;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/* JADX INFO: loaded from: classes.dex */
public class MmTelMediaRegistry {
    private final Set mListeners = new CopyOnWriteArraySet();
    private final SparseArray mMediaThresholds = new SparseArray(2);

    public interface Listener {
        void onMediaThresholdChanged(int i, MediaThreshold mediaThreshold);
    }

    public void setMediaThreshold(int i, MediaThreshold mediaThreshold) {
        if (Objects.equals((MediaThreshold) this.mMediaThresholds.get(i), mediaThreshold)) {
            return;
        }
        this.mMediaThresholds.put(i, mediaThreshold);
        notifyMediaThresholdChanged(i, mediaThreshold);
    }

    public MediaThreshold getMediaThreshold(int i) {
        return (MediaThreshold) this.mMediaThresholds.get(i);
    }

    public void addListener(Listener listener) {
        this.mListeners.add(listener);
    }

    public void removeListener(Listener listener) {
        this.mListeners.remove(listener);
    }

    private void notifyMediaThresholdChanged(int i, MediaThreshold mediaThreshold) {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((Listener) it.next()).onMediaThresholdChanged(i, mediaThreshold);
        }
    }
}
