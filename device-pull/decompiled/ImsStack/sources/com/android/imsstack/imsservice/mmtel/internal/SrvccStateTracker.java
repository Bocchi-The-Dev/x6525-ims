package com.android.imsstack.imsservice.mmtel.internal;

import androidx.appcompat.app.WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.IPhoneStateNotifier;
import com.android.imsstack.core.agents.ImsPhoneStateListener;
import com.android.imsstack.core.agents.PhoneStateInterface;
import com.android.imsstack.enabler.IBaseContext;
import com.android.imsstack.imsservice.mmtel.base.ISrvccStateTracker;
import com.android.imsstack.util.ImsLog;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/* JADX INFO: loaded from: classes.dex */
public final class SrvccStateTracker implements ISrvccStateTracker {
    private final IBaseContext mContext;
    private final Set mListeners = new CopyOnWriteArraySet();
    private int mState = 0;
    private VoLteServiceStateListener mVoLteServiceStateListener = new VoLteServiceStateListener();

    public void start() {
    }

    public SrvccStateTracker(IBaseContext iBaseContext) {
        this.mContext = iBaseContext;
        setVoLteServiceStateListener(true);
    }

    public void dispose() {
        setVoLteServiceStateListener(false);
        this.mListeners.clear();
        this.mVoLteServiceStateListener.dispose();
    }

    public void stop() {
        clearState();
    }

    public void clearState() {
        setState(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getState() {
        return this.mState;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setState(int i) {
        if (this.mState != i) {
            logi("setState :: " + stateToString(this.mState) + " >> " + stateToString(i));
            this.mState = i;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onHandoverStarted() {
        Iterator it = this.mListeners.iterator();
        if (it.hasNext()) {
            WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(it.next());
            throw null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onHandoverCompleted() {
        Iterator it = this.mListeners.iterator();
        if (it.hasNext()) {
            WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(it.next());
            throw null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onHandoverCanceled() {
        Iterator it = this.mListeners.iterator();
        if (it.hasNext()) {
            WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(it.next());
            throw null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onHandoverFailed() {
        Iterator it = this.mListeners.iterator();
        if (it.hasNext()) {
            WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(it.next());
            throw null;
        }
    }

    private void setVoLteServiceStateListener(boolean z) {
        VoLteServiceStateListener voLteServiceStateListener = this.mVoLteServiceStateListener;
        if (z) {
            voLteServiceStateListener.setListener();
        } else {
            voLteServiceStateListener.dispose();
        }
    }

    private static String stateToString(int i) {
        if (i == 0) {
            return "IDLE";
        }
        if (i == 1) {
            return "PENDING";
        }
        if (i == 2) {
            return "ACTIVE";
        }
        return "__UNKNOWN__";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }

    final class VoLteServiceStateListener implements ImsPhoneStateListener {
        private IPhoneStateNotifier mNotifier = null;

        public VoLteServiceStateListener() {
        }

        public void dispose() {
            if (this.mNotifier != null) {
                PhoneStateInterface phoneStateInterface = (PhoneStateInterface) AgentFactory.getInstance().getAgent(PhoneStateInterface.class, SrvccStateTracker.this.mContext.getSlotId());
                if (phoneStateInterface != null) {
                    phoneStateInterface.removeNotifier(this.mNotifier);
                }
                this.mNotifier.setListener(null);
                this.mNotifier = null;
            }
        }

        public void setListener() {
            PhoneStateInterface phoneStateInterface = (PhoneStateInterface) AgentFactory.getInstance().getAgent(PhoneStateInterface.class, SrvccStateTracker.this.mContext.getSlotId());
            if (phoneStateInterface != null) {
                IPhoneStateNotifier iPhoneStateNotifierCreateNotifier = phoneStateInterface.createNotifier(this, SrvccStateTracker.this.mContext.getDefaultLooper());
                this.mNotifier = iPhoneStateNotifierCreateNotifier;
                iPhoneStateNotifierCreateNotifier.setEvents(8);
                phoneStateInterface.addNotifier(this.mNotifier);
            }
        }

        @Override // com.android.imsstack.core.agents.ImsPhoneStateListener
        public void onSrvccStateChanged(int i) {
            SrvccStateTracker.logi("onSrvccStateChanged :: slotId=" + SrvccStateTracker.this.mContext.getSlotId() + ", state=" + i);
            if (i == 0) {
                if (SrvccStateTracker.this.getState() == 0) {
                    SrvccStateTracker.this.setState(1);
                    SrvccStateTracker.this.onHandoverStarted();
                    return;
                }
                return;
            }
            if (i == 1) {
                if (SrvccStateTracker.this.getState() == 1) {
                    SrvccStateTracker.this.setState(2);
                    SrvccStateTracker.this.onHandoverCompleted();
                    return;
                }
                return;
            }
            if (i == 2) {
                if (SrvccStateTracker.this.getState() == 1) {
                    SrvccStateTracker.this.setState(0);
                    SrvccStateTracker.this.onHandoverFailed();
                    return;
                }
                return;
            }
            if (i == 3) {
                SrvccStateTracker.this.setState(0);
                SrvccStateTracker.this.onHandoverCanceled();
            } else {
                SrvccStateTracker.log("Unknown SRVCC state");
            }
        }
    }
}
