package com.android.imsstack.internal.enabler;

import android.util.ArraySet;
import android.util.SparseArray;
import com.android.imsstack.base.AppContext;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes.dex */
public abstract class ImsStateStore {
    private static SparseArray sImsStates = new SparseArray();

    public interface Listener {
        void onStateChanged();
    }

    public static RegState getRegState(int i) {
        return getImsState(i).getRegState();
    }

    public static MmTelState getMmTelState(int i) {
        return getImsState(i).getMmTelState();
    }

    public static CallState getCallState(int i) {
        return getImsState(i).getCallState();
    }

    public static void init(int i) {
        ImsState imsState = getImsState(i);
        imsState.getRegState().init();
        imsState.getMmTelState().init();
        imsState.getCallState().init();
    }

    public class RegState {
        private int mState = 0;
        private int mNetworkType = 0;
        private final ArraySet mListeners = new ArraySet();

        RegState() {
        }

        public void init() {
            boolean z;
            boolean z2 = true;
            if (this.mState != 0) {
                this.mState = 0;
                z = true;
            } else {
                z = false;
            }
            if (this.mNetworkType != 0) {
                this.mNetworkType = 0;
            } else {
                z2 = z;
            }
            if (z2) {
                notifyStateChanged();
            }
        }

        public String toString() {
            return "[ RegState: state=" + this.mState + " networkType=" + this.mNetworkType + " ]";
        }

        private void notifyStateChanged() {
            AppContext.runTask(new Runnable() { // from class: com.android.imsstack.internal.enabler.ImsStateStore$RegState$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyStateChanged$1();
                }
            }, 0L);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyStateChanged$1() {
            synchronized (this.mListeners) {
                this.mListeners.forEach(new Consumer() { // from class: com.android.imsstack.internal.enabler.ImsStateStore$RegState$$ExternalSyntheticLambda1
                    @Override // java.util.function.Consumer
                    public final void accept(Object obj) {
                        ((ImsStateStore.Listener) obj).onStateChanged();
                    }
                });
            }
        }
    }

    public class MmTelState {
        private int mRegisteredServiceType = 0;
        private int mVoLteProvisioned = 0;
        private int mVtProvisioned = 0;
        private int mWfcProvisioned = 0;
        private final ArraySet mListeners = new ArraySet();

        MmTelState() {
        }

        public void init() {
            boolean z;
            boolean z2 = true;
            if (this.mRegisteredServiceType != 0) {
                this.mRegisteredServiceType = 0;
                z = true;
            } else {
                z = false;
            }
            if (this.mVoLteProvisioned != 0) {
                this.mVoLteProvisioned = 0;
                z = true;
            }
            if (this.mVtProvisioned != 0) {
                this.mVtProvisioned = 0;
                z = true;
            }
            if (this.mWfcProvisioned != 0) {
                this.mWfcProvisioned = 0;
            } else {
                z2 = z;
            }
            if (z2) {
                notifyStateChanged();
            }
        }

        public int getRegisteredServiceType() {
            return this.mRegisteredServiceType;
        }

        public boolean isVoLteProvisioned() {
            return this.mVoLteProvisioned == 1;
        }

        public boolean isVtProvisioned() {
            return this.mVtProvisioned == 1;
        }

        public void setRegisteredServiceType(int i) {
            if (this.mRegisteredServiceType != i) {
                this.mRegisteredServiceType = i;
                notifyStateChanged();
            }
        }

        public void setProvisioned(int i, int i2, int i3) {
            boolean z;
            boolean z2 = true;
            if (this.mVoLteProvisioned != i) {
                this.mVoLteProvisioned = i;
                z = true;
            } else {
                z = false;
            }
            if (this.mVtProvisioned != i2) {
                this.mVtProvisioned = i2;
                z = true;
            }
            if (this.mWfcProvisioned != i3) {
                this.mWfcProvisioned = i3;
            } else {
                z2 = z;
            }
            if (z2) {
                notifyStateChanged();
            }
        }

        public String toString() {
            return "[ MmTelState: registeredServiceType=" + this.mRegisteredServiceType + " voLteProvisioned=" + this.mVoLteProvisioned + " vtProvisioned=" + this.mVtProvisioned + " wfcProvisioned=" + this.mWfcProvisioned + " ]";
        }

        private void notifyStateChanged() {
            AppContext.runTask(new Runnable() { // from class: com.android.imsstack.internal.enabler.ImsStateStore$MmTelState$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyStateChanged$1();
                }
            }, 0L);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyStateChanged$1() {
            synchronized (this.mListeners) {
                this.mListeners.forEach(new Consumer() { // from class: com.android.imsstack.internal.enabler.ImsStateStore$MmTelState$$ExternalSyntheticLambda1
                    @Override // java.util.function.Consumer
                    public final void accept(Object obj) {
                        ((ImsStateStore.Listener) obj).onStateChanged();
                    }
                });
            }
        }
    }

    public class CallState {
        private int mState = 0;
        private int mConnectedCallOnWifi = 0;
        private final ArraySet mListeners = new ArraySet();

        CallState() {
        }

        public void init() {
            boolean z;
            boolean z2 = true;
            if (this.mState != 0) {
                this.mState = 0;
                z = true;
            } else {
                z = false;
            }
            if (this.mConnectedCallOnWifi != 0) {
                this.mConnectedCallOnWifi = 0;
            } else {
                z2 = z;
            }
            if (z2) {
                notifyStateChanged();
            }
        }

        public int getConnectedCallOnWifi() {
            return this.mConnectedCallOnWifi;
        }

        public void setState(int i) {
            if (this.mState != i) {
                this.mState = i;
                notifyStateChanged();
            }
        }

        public void setConnectedCallOnWifi(int i) {
            if (this.mConnectedCallOnWifi != i) {
                this.mConnectedCallOnWifi = i;
                notifyStateChanged();
            }
        }

        public void addListener(Listener listener) {
            synchronized (this.mListeners) {
                this.mListeners.add(listener);
            }
        }

        public void removeListener(Listener listener) {
            synchronized (this.mListeners) {
                this.mListeners.remove(listener);
            }
        }

        public String toString() {
            return "[ CallState: state=" + this.mState + " connectedCallOnWifi=" + this.mConnectedCallOnWifi + " ]";
        }

        private void notifyStateChanged() {
            AppContext.runTask(new Runnable() { // from class: com.android.imsstack.internal.enabler.ImsStateStore$CallState$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyStateChanged$1();
                }
            }, 0L);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$notifyStateChanged$1() {
            synchronized (this.mListeners) {
                this.mListeners.forEach(new Consumer() { // from class: com.android.imsstack.internal.enabler.ImsStateStore$CallState$$ExternalSyntheticLambda1
                    @Override // java.util.function.Consumer
                    public final void accept(Object obj) {
                        ((ImsStateStore.Listener) obj).onStateChanged();
                    }
                });
            }
        }
    }

    static ImsState getImsState(int i) {
        ImsState imsState = (ImsState) sImsStates.get(i);
        if (imsState != null) {
            return imsState;
        }
        ImsState imsState2 = new ImsState();
        sImsStates.put(i, imsState2);
        return imsState2;
    }

    class ImsState {
        private final RegState mRegState = new RegState();
        private final MmTelState mMmTelState = new MmTelState();
        private final CallState mCallState = new CallState();

        ImsState() {
        }

        public RegState getRegState() {
            return this.mRegState;
        }

        public MmTelState getMmTelState() {
            return this.mMmTelState;
        }

        public CallState getCallState() {
            return this.mCallState;
        }

        public String toString() {
            return "[ ImsState: " + this.mRegState.toString() + " " + this.mMmTelState.toString() + " " + this.mCallState.toString() + " ]";
        }
    }
}
