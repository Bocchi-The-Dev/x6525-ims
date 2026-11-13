package com.android.imsstack.core.agents;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.core.agents.dcm.DcFactory;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.core.config.ServiceCaps;
import com.android.imsstack.internal.imsservice.ImsServiceRegistry;
import com.android.imsstack.internal.imsservice.MmTelFeatureRegistry;
import com.android.imsstack.system.ISystem;
import com.android.imsstack.system.SystemInterface;
import com.android.imsstack.util.ImsLog;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/* JADX INFO: loaded from: classes.dex */
public class NativeStateAgent implements NativeStateInterface {
    private final Handler mHandler;
    private final Set mListeners;
    private boolean mServiceReady;
    private final int mSlotId;

    @Override // com.android.imsstack.core.agents.IAgent
    public void init(Context context) {
    }

    public NativeStateAgent(int i) {
        this(i, AppContext.getInstance().getMainLooper());
    }

    protected NativeStateAgent(int i, Looper looper) {
        this.mListeners = new CopyOnWriteArraySet();
        this.mSlotId = i;
        this.mHandler = new Handler(looper);
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void cleanup() {
        CellInfoInterface cellInfoInterface = (CellInfoInterface) AgentFactory.getInstance().getAgent(CellInfoInterface.class, this.mSlotId);
        if (cellInfoInterface != null) {
            cellInfoInterface.stopTrackingCellInfo();
        }
        this.mHandler.removeCallbacksAndMessages(null);
        this.mListeners.clear();
    }

    @Override // com.android.imsstack.core.agents.NativeStateInterface
    public boolean isServiceReady() {
        return this.mServiceReady;
    }

    @Override // com.android.imsstack.core.agents.NativeStateInterface
    public void addListener(final NativeStateInterface.Listener listener) {
        this.mListeners.add(listener);
        if (isServiceReady()) {
            this.mHandler.post(new Runnable() { // from class: com.android.imsstack.core.agents.NativeStateAgent$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$addListener$0(listener);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$addListener$0(NativeStateInterface.Listener listener) {
        if (this.mListeners.contains(listener)) {
            listener.onNativeServiceReady();
        }
    }

    @Override // com.android.imsstack.core.agents.NativeStateInterface
    public void removeListener(NativeStateInterface.Listener listener) {
        this.mListeners.remove(listener);
    }

    public void updateServiceReady(final boolean z) {
        this.mHandler.post(new Runnable() { // from class: com.android.imsstack.core.agents.NativeStateAgent$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateServiceReady$1(z);
            }
        });
    }

    private void initState() {
        CellInfoInterface cellInfoInterface;
        BatteryStateInterface batteryStateInterface = (BatteryStateInterface) AgentFactory.getInstance().getAgent(BatteryStateInterface.class);
        if (batteryStateInterface != null) {
            batteryStateInterface.notifyLowBatteryState(this.mSlotId);
        }
        ISystem system = SystemInterface.getInstance().getSystem(this.mSlotId);
        if (system != null) {
            IDcNetWatcher iDcNetWatcher = (IDcNetWatcher) DcFactory.getDcAgent(IDcNetWatcher.class, this.mSlotId);
            if (iDcNetWatcher != null) {
                system.notifyEvent(64, iDcNetWatcher.isVopsSupported() ? 1 : 0, 0);
            }
            MmTelFeatureRegistry mmTelFeatureRegistry = ImsServiceRegistry.getInstance(this.mSlotId).getMmTelFeatureRegistry();
            system.notifyEvent(256, mmTelFeatureRegistry.isAdvancedCallingSettingEnabled() ? 1 : 0, 0);
            system.notifyEvent(128, mmTelFeatureRegistry.isVoWiFiSettingEnabled() ? 1 : 0, mmTelFeatureRegistry.getVoWiFiModeSetting());
            system.notifyEvent(1024, mmTelFeatureRegistry.getRttMode(), 0);
        }
        if (!ServiceCaps.isWfcEnabledByPlatform(this.mSlotId) || (cellInfoInterface = (CellInfoInterface) AgentFactory.getInstance().getAgent(CellInfoInterface.class, this.mSlotId)) == null) {
            return;
        }
        cellInfoInterface.startTrackingCellInfo();
    }

    private void notifyNativeServiceReady() {
        ImsLog.i(this, this.mSlotId, "notifyNativeServiceReady");
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((NativeStateInterface.Listener) it.next()).onNativeServiceReady();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: setServiceReady, reason: merged with bridge method [inline-methods] */
    public void lambda$updateServiceReady$1(boolean z) {
        if (this.mServiceReady != z) {
            ImsLog.i(this, this.mSlotId, "setServiceReady: " + this.mServiceReady + " >> " + z);
            this.mServiceReady = z;
        }
        if (isServiceReady()) {
            initState();
        }
        notifyNativeServiceReady();
    }
}
