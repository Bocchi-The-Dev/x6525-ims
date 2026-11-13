package com.android.imsstack.enabler.mtc;

import com.android.imsstack.enabler.IBaseContext;
import com.android.imsstack.enabler.mtc.reg.MtcServiceState;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/* JADX INFO: loaded from: classes.dex */
public final class MtcServiceStateTracker extends MtcApp.ServiceStateListener implements IServiceStateTracker {
    private final IBaseContext mContext;
    private final Set mListeners = new CopyOnWriteArraySet();
    private int mServiceState = 0;
    private int mEmergencyServiceState = 0;
    private int mEmergencyServiceReason = 0;

    public MtcServiceStateTracker(IBaseContext iBaseContext) {
        this.mContext = iBaseContext;
    }

    public void dispose() {
        clear();
    }

    public void clear() {
        setServiceState(0);
        setEmergencyServiceState(0);
        setEmergencyServiceReason(0);
    }

    @Override // com.android.imsstack.enabler.mtc.MtcApp.ServiceStateListener
    public void onEmergencyServiceStateChanged(MtcApp mtcApp, int i, int i2) {
        updateEmergencyState(i, i2);
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((IServiceStateTracker.Listener) it.next()).onEmergencyServiceStateChanged(new MtcServiceState(4, i, i2));
        }
    }

    @Override // com.android.imsstack.enabler.mtc.MtcApp.ServiceStateListener
    public void onServiceStateChanged(MtcApp mtcApp, int i, int i2) {
        if (i == 4) {
            return;
        }
        updateState(i);
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((IServiceStateTracker.Listener) it.next()).onNormalServiceStateChanged(new MtcServiceState(i, -1, i2));
        }
    }

    @Override // com.android.imsstack.enabler.mtc.IServiceStateTracker
    public boolean isServiceRegistered(int i) {
        if (i == 4) {
            return isEmergencyServiceState(2);
        }
        int registeredServiceType = MtcStateUtils.getRegisteredServiceType(this.mContext.getContext(), this.mContext.getPhoneId());
        if (i == 1) {
            return registeredServiceType == 3 || registeredServiceType == 1;
        }
        if (i == 3) {
            return registeredServiceType == 3;
        }
        if (i == 2) {
            if (registeredServiceType == 2) {
                return true;
            }
            if (registeredServiceType == 3) {
                return MtcStateUtils.isVtProvisioned(this.mContext.getContext(), this.mContext.getPhoneId());
            }
        }
        return false;
    }

    @Override // com.android.imsstack.enabler.mtc.IServiceStateTracker
    public void handleEmergencyCallDestroyed() {
        if (isEmergencyServiceState(3)) {
            setEmergencyServiceState(0);
            setEmergencyServiceReason(0);
        }
    }

    @Override // com.android.imsstack.enabler.mtc.IServiceStateTracker
    public void addListener(IServiceStateTracker.Listener listener) {
        this.mListeners.add(listener);
        if (isServiceRegistered(4) || isEmergencyServiceState(3)) {
            notifyServiceStateIfEmergencyServiceRegistered();
        }
        if (isServiceRegistered(3)) {
            notifyServiceStateIfServiceRegistered(3);
            return;
        }
        if (isServiceRegistered(1)) {
            notifyServiceStateIfServiceRegistered(1);
        }
        if (isServiceRegistered(2)) {
            notifyServiceStateIfServiceRegistered(2);
        }
    }

    @Override // com.android.imsstack.enabler.mtc.IServiceStateTracker
    public void removeListener(IServiceStateTracker.Listener listener) {
        this.mListeners.remove(listener);
    }

    private void notifyServiceStateIfEmergencyServiceRegistered() {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((IServiceStateTracker.Listener) it.next()).onEmergencyServiceStateChanged(new MtcServiceState(4, this.mEmergencyServiceState, this.mEmergencyServiceReason));
        }
    }

    void setServiceState(int i) {
        this.mServiceState = i;
    }

    void setEmergencyServiceState(int i) {
        this.mEmergencyServiceState = i;
    }

    void setEmergencyServiceReason(int i) {
        this.mEmergencyServiceReason = i;
    }

    boolean isServiceState(int i) {
        return this.mServiceState == i;
    }

    boolean isEmergencyServiceState(int i) {
        return this.mEmergencyServiceState == i;
    }

    private void notifyServiceStateIfServiceRegistered(int i) {
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((IServiceStateTracker.Listener) it.next()).onNormalServiceStateChanged(new MtcServiceState(i));
        }
    }

    private void updateEmergencyState(int i, int i2) {
        setEmergencyServiceState(i);
        setEmergencyServiceReason(i2);
        if (isEmergencyServiceState(0)) {
            setEmergencyServiceReason(0);
        }
    }

    private void updateState(int i) {
        if (!isServiceState(i) && i >= 0 && i <= 5) {
            setServiceState(i);
            if (isServiceState(0) || isServiceState(1) || isServiceState(2) || isServiceState(3)) {
                MtcStateUtils.updateRegState(this.mContext.getContext(), this.mContext.getSlotId(), this.mServiceState);
            }
        }
    }
}
