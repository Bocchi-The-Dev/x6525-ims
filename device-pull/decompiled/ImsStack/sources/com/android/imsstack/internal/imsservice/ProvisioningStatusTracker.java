package com.android.imsstack.internal.imsservice;

import android.telephony.ims.ProvisioningManager;
import android.util.SparseArray;
import androidx.appcompat.app.WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.Sim;
import com.android.imsstack.core.agents.SimInterface;
import com.android.imsstack.util.ImsLog;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class ProvisioningStatusTracker {
    private static final SparseArray sProvisioningStatusTracker = new SparseArray();
    private final int mSlotId;
    private int mSubId = -1;
    private final Sim.Listener mSimListener = new Sim.Listener() { // from class: com.android.imsstack.internal.imsservice.ProvisioningStatusTracker.1
        @Override // com.android.imsstack.core.agents.Sim.Listener
        public void onSimStateChanged() {
            ProvisioningStatusTracker.this.updateCallback();
        }
    };
    private final Set mListeners = new CopyOnWriteArraySet();
    private final ProvisioningManager.FeatureProvisioningCallback mCallback = new ProvisioningManager.FeatureProvisioningCallback() { // from class: com.android.imsstack.internal.imsservice.ProvisioningStatusTracker.2
        @Override // android.telephony.ims.ProvisioningManager.FeatureProvisioningCallback
        public void onFeatureProvisioningChanged(int i, int i2, boolean z) {
            ImsLog.i(ProvisioningStatusTracker.this.mSlotId, "onFeatureProvisioningChanged : Capability: " + i + ", Tech: " + i2 + ", Provisioned: " + z);
            ProvisioningStatusTracker.this.handleProvisioningChanged(i, i2, z);
        }

        @Override // android.telephony.ims.ProvisioningManager.FeatureProvisioningCallback
        public void onRcsFeatureProvisioningChanged(int i, int i2, boolean z) {
            ImsLog.i(ProvisioningStatusTracker.this.mSlotId, "onRcsFeatureProvisioningChanged : Capability: " + i + ", Tech: " + i2 + ", Provisioned: " + z);
        }
    };
    private final Executor mExecutor = AppContext.getInstance().getMainExecutor();

    ProvisioningStatusTracker(int i) {
        this.mSlotId = i;
    }

    public static ProvisioningStatusTracker getInstance(int i) {
        ProvisioningStatusTracker provisioningStatusTracker;
        SparseArray sparseArray = sProvisioningStatusTracker;
        synchronized (sparseArray) {
            try {
                provisioningStatusTracker = (ProvisioningStatusTracker) sparseArray.get(i);
                if (provisioningStatusTracker == null) {
                    provisioningStatusTracker = new ProvisioningStatusTracker(i);
                    sparseArray.put(i, provisioningStatusTracker);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return provisioningStatusTracker;
    }

    public static void setInstance(int i, ProvisioningStatusTracker provisioningStatusTracker) {
        SparseArray sparseArray = sProvisioningStatusTracker;
        synchronized (sparseArray) {
            sparseArray.put(i, provisioningStatusTracker);
        }
    }

    public void start() {
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        if (simInterface != null) {
            simInterface.addListener(this.mSimListener);
        }
        updateCallback();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCallback() {
        int subId = MSimUtils.getSubId(this.mSlotId);
        int i = this.mSubId;
        int i2 = this.mSlotId;
        if (subId == i) {
            ImsLog.i(i2, "do not update callback for subId " + this.mSubId);
            return;
        }
        ImsLog.i(i2, "updateCallback old subId is " + this.mSubId + ", new subId is " + subId);
        if (this.mSubId != -1) {
            unregisterFeatureProvisioningCallback();
        }
        this.mSubId = subId;
        if (subId != -1) {
            registerFeatureProvisioningCallback();
        }
    }

    private void registerFeatureProvisioningCallback() {
        SystemServiceProxy.ProvisioningManagerProxy provisioningManagerProxy = getProvisioningManagerProxy();
        if (provisioningManagerProxy != null) {
            provisioningManagerProxy.registerFeatureProvisioningChangedCallback(this.mExecutor, this.mCallback);
        }
    }

    private void unregisterFeatureProvisioningCallback() {
        SystemServiceProxy.ProvisioningManagerProxy provisioningManagerProxy = getProvisioningManagerProxy();
        if (provisioningManagerProxy != null) {
            provisioningManagerProxy.unregisterFeatureProvisioningChangedCallback(this.mCallback);
        }
    }

    private SystemServiceProxy.ProvisioningManagerProxy getProvisioningManagerProxy() {
        return ((SystemServiceProxy.ImsManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.ImsManagerProxy.class)).getProvisioningManagerProxy(this.mSubId);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleProvisioningChanged(int i, int i2, boolean z) {
        Iterator it = this.mListeners.iterator();
        if (it.hasNext()) {
            WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(it.next());
            throw null;
        }
    }
}
