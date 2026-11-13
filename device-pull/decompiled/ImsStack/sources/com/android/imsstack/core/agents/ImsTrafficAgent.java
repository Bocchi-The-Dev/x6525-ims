package com.android.imsstack.core.agents;

import android.content.Context;
import android.os.Handler;
import android.util.SparseArray;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.DeviceConfig;
import com.android.imsstack.util.ImsLog;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/* JADX INFO: loaded from: classes.dex */
public class ImsTrafficAgent implements ImsTrafficInterface {
    private static final Map PRIORITY_TYPE_TO_STRING = Map.ofEntries(Map.entry(0, "TRAFFIC_PRIORITY_NONE"), Map.entry(1, "TRAFFIC_PRIORITY_REGISTRATION"), Map.entry(2, "TRAFFIC_PRIORITY_SMS"), Map.entry(4, "TRAFFIC_PRIORITY_VIDEO"), Map.entry(8, "TRAFFIC_PRIORITY_VOICE"), Map.entry(16, "TRAFFIC_PRIORITY_EMERGENCY_SMS"), Map.entry(32, "TRAFFIC_PRIORITY_EMERGENCY"));
    private Handler mHandler;
    private final Set mPriorityListeners = new CopyOnWriteArraySet();
    private final SparseArray mTraffics;

    private static int getPriorityType(int i) {
        switch (i) {
            case 1:
                return 32;
            case 2:
                return 16;
            case 3:
                return 8;
            case 4:
                return 4;
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                return 2;
            case 6:
                return 1;
            default:
                return 0;
        }
    }

    public ImsTrafficAgent() {
        int supportedSimCount = DeviceConfig.getSupportedSimCount();
        this.mTraffics = new SparseArray(supportedSimCount);
        for (int i = 0; i < supportedSimCount; i++) {
            this.mTraffics.put(i, new Traffic());
        }
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void init(Context context) {
        this.mHandler = new Handler(AppContext.getInstance().getMainLooper());
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void cleanup() {
        this.mHandler.removeCallbacksAndMessages(null);
        this.mPriorityListeners.clear();
    }

    @Override // com.android.imsstack.core.agents.ImsTrafficInterface
    public boolean isAllowed(int i, int i2) {
        synchronized (this.mTraffics) {
            try {
                if (isSimultaneousCallingSupported(i2)) {
                    return true;
                }
                if (isEmergency(i2)) {
                    ImsLog.d(this, i2, "emergency is ongoing");
                    return true;
                }
                if (isEmergencyInOtherSlot(i2)) {
                    ImsLog.d(this, i2, "emergency is ongoing in other slot");
                    return false;
                }
                if (!isWlan(i2) && !isWlanInOtherSlot(i2)) {
                    if (!isIdle() && getTopPrioritizedSlot() != i2) {
                        if (!hasHighPriorityInOtherSlot(getPriorityType(i), i2)) {
                            return true;
                        }
                        ImsLog.d(this, i2, "priority is low");
                        return false;
                    }
                    return true;
                }
                ImsLog.d(this, i2, "wlan is enabled");
                return true;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.android.imsstack.core.agents.ImsTrafficInterface
    public void setTrafficPriority(int i, int i2) {
        ImsLog.d(this, i2, "type=" + ((String) PRIORITY_TYPE_TO_STRING.get(Integer.valueOf(i))));
        synchronized (this.mTraffics) {
            try {
                Traffic traffic = (Traffic) this.mTraffics.get(i2);
                if (traffic != null) {
                    traffic.setPriorityType(i);
                    invokePriorityListener();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.android.imsstack.core.agents.ImsTrafficInterface
    public void setSimultaneousCallingSupported(boolean z, int i) {
        ImsLog.d(this, i, "setSimultaneousCallingSupported=" + z);
        synchronized (this.mTraffics) {
            try {
                Traffic traffic = (Traffic) this.mTraffics.get(i);
                if (traffic != null) {
                    traffic.setSimultaneousCallingSupported(z);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.android.imsstack.core.agents.ImsTrafficInterface
    public void setWlan(boolean z, int i) {
        ImsLog.d(this, i, "setWlan: enable=" + z);
        synchronized (this.mTraffics) {
            try {
                Traffic traffic = (Traffic) this.mTraffics.get(i);
                if (traffic != null) {
                    traffic.setWlan(z);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.android.imsstack.core.agents.ImsTrafficInterface
    public void addListener(ImsTrafficInterface.PriorityListener priorityListener) {
        this.mPriorityListeners.add(priorityListener);
    }

    @Override // com.android.imsstack.core.agents.ImsTrafficInterface
    public void removeListener(ImsTrafficInterface.PriorityListener priorityListener) {
        this.mPriorityListeners.remove(priorityListener);
    }

    private int getTopPrioritizedSlot() {
        int iKeyAt = 0;
        for (int i = 1; i < this.mTraffics.size(); i++) {
            if (((Traffic) this.mTraffics.valueAt(iKeyAt)).isWlan() || ((Traffic) this.mTraffics.valueAt(iKeyAt)).getPriorityType() < ((Traffic) this.mTraffics.valueAt(i)).getPriorityType()) {
                iKeyAt = this.mTraffics.keyAt(i);
            }
        }
        return iKeyAt;
    }

    private boolean hasHighPriorityInOtherSlot(int i, int i2) {
        for (int i3 = 0; i3 < this.mTraffics.size(); i3++) {
            Traffic traffic = (Traffic) this.mTraffics.valueAt(i3);
            if (this.mTraffics.keyAt(i3) != i2 && !traffic.isWlan() && traffic.getPriorityType() != 0 && traffic.getPriorityType() >= i) {
                return true;
            }
        }
        return false;
    }

    private void invokePriorityListener() {
        this.mHandler.post(new Runnable() { // from class: com.android.imsstack.core.agents.ImsTrafficAgent.1
            @Override // java.lang.Runnable
            public void run() {
                Iterator it = ImsTrafficAgent.this.mPriorityListeners.iterator();
                while (it.hasNext()) {
                    ((ImsTrafficInterface.PriorityListener) it.next()).onTrafficPriorityChanged();
                }
            }
        });
    }

    private boolean isEmergency(int i) {
        Traffic traffic = (Traffic) this.mTraffics.get(i);
        if (traffic != null) {
            return traffic.isEmergency();
        }
        return false;
    }

    private boolean isEmergencyInOtherSlot(int i) {
        for (int i2 = 0; i2 < this.mTraffics.size(); i2++) {
            if (this.mTraffics.keyAt(i2) != i && ((Traffic) this.mTraffics.valueAt(i2)).isEmergency()) {
                return true;
            }
        }
        return false;
    }

    private boolean isIdle() {
        for (int i = 0; i < this.mTraffics.size(); i++) {
            if (((Traffic) this.mTraffics.valueAt(i)).getPriorityType() != 0) {
                return false;
            }
        }
        return true;
    }

    private boolean isSimultaneousCallingSupported(int i) {
        Traffic traffic = (Traffic) this.mTraffics.get(i);
        if (traffic != null) {
            return traffic.isSimultaneousCallingSupported();
        }
        return false;
    }

    private boolean isWlan(int i) {
        Traffic traffic = (Traffic) this.mTraffics.get(i);
        if (traffic != null) {
            return traffic.isWlan();
        }
        return false;
    }

    private boolean isWlanInOtherSlot(int i) {
        if (this.mTraffics.size() == 1) {
            return false;
        }
        for (int i2 = 0; i2 < this.mTraffics.size(); i2++) {
            if (this.mTraffics.keyAt(i2) != i && !((Traffic) this.mTraffics.valueAt(i2)).isWlan()) {
                return false;
            }
        }
        return true;
    }

    final class Traffic {
        private int mPriorityType = 0;
        private boolean mWlan = false;
        private boolean mIsSimultaneousCallingSupported = false;

        Traffic() {
        }

        public int getPriorityType() {
            return this.mPriorityType;
        }

        public boolean isEmergency() {
            int i = this.mPriorityType;
            return i == 32 || i == 16;
        }

        public boolean isSimultaneousCallingSupported() {
            return this.mIsSimultaneousCallingSupported;
        }

        public boolean isWlan() {
            return this.mWlan;
        }

        public void setPriorityType(int i) {
            this.mPriorityType = i;
        }

        public void setSimultaneousCallingSupported(boolean z) {
            this.mIsSimultaneousCallingSupported = z;
        }

        public void setWlan(boolean z) {
            this.mWlan = z;
        }
    }
}
