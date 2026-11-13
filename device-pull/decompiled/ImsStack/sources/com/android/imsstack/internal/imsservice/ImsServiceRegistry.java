package com.android.imsstack.internal.imsservice;

import android.telephony.ims.feature.MmTelFeature;
import android.telephony.ims.stub.ImsConfigImplBase;
import android.util.SparseArray;
import com.android.imsstack.util.ImsLog;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/* JADX INFO: loaded from: classes.dex */
public class ImsServiceRegistry {
    private static SparseArray sImsServiceRegistrys = new SparseArray(2);
    private final MmTelFeatureRegistry mMmTelFeatureRegistry;
    private final int mSlotId;
    private final Set mListeners = new CopyOnWriteArraySet();
    private volatile boolean mImsEnabled = true;
    private volatile MmTelFeature mMmTelFeature = null;
    private volatile ImsConfigImplBase mImsConfig = null;
    private final MmTelMediaRegistry mMmTelMediaRegistry = new MmTelMediaRegistry();

    public interface Listener {
        void onImsOnOffChanged();

        default void onMmTelFeatureChanged() {
        }
    }

    ImsServiceRegistry(int i) {
        this.mSlotId = i;
        this.mMmTelFeatureRegistry = new MmTelFeatureRegistry(i);
    }

    public static ImsServiceRegistry getInstance(int i) {
        ImsServiceRegistry imsServiceRegistry;
        synchronized (sImsServiceRegistrys) {
            try {
                imsServiceRegistry = (ImsServiceRegistry) sImsServiceRegistrys.get(i);
                if (imsServiceRegistry == null) {
                    imsServiceRegistry = new ImsServiceRegistry(i);
                    sImsServiceRegistrys.put(i, imsServiceRegistry);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return imsServiceRegistry;
    }

    public MmTelFeature getMmTelFeature() {
        return this.mMmTelFeature;
    }

    public void setMmTelFeature(MmTelFeature mmTelFeature) {
        if (Objects.equals(this.mMmTelFeature, mmTelFeature)) {
            return;
        }
        this.mMmTelFeature = mmTelFeature;
        notifyMmTelFeatureChanged();
    }

    public ImsConfigImplBase getImsConfig() {
        return this.mImsConfig;
    }

    public void setImsConfig(ImsConfigImplBase imsConfigImplBase) {
        if (Objects.equals(this.mImsConfig, imsConfigImplBase)) {
            return;
        }
        this.mImsConfig = imsConfigImplBase;
    }

    public boolean isImsEnabled() {
        return this.mImsEnabled;
    }

    public void setImsEnabled(boolean z) {
        if (this.mImsEnabled != z) {
            ImsLog.i(this.mSlotId, "setImsEnabled: " + this.mImsEnabled + " >> " + z);
            this.mImsEnabled = z;
            notifyImsOnOffChanged();
        }
    }

    public MmTelMediaRegistry getMmTelMediaRegistry() {
        return this.mMmTelMediaRegistry;
    }

    public MmTelMediaQualityReporter createMediaQualityReporter(String str) {
        return new MmTelMediaQualityReporter(this.mMmTelMediaRegistry, this.mMmTelFeature, str);
    }

    public void addListener(Listener listener) {
        this.mListeners.add(listener);
    }

    public void removeListener(Listener listener) {
        this.mListeners.remove(listener);
    }

    public MmTelFeatureRegistry getMmTelFeatureRegistry() {
        return this.mMmTelFeatureRegistry;
    }

    private void notifyMmTelFeatureChanged() {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((Listener) it.next()).onMmTelFeatureChanged();
        }
    }

    private void notifyImsOnOffChanged() {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((Listener) it.next()).onImsOnOffChanged();
        }
    }
}
