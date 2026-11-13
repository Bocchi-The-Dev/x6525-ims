package com.android.imsstack.imsservice.mmtel.ut.base;

import android.content.Context;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public interface IUtInterface {

    public interface TerminalBasedSupplementaryServiceConfigurationChangeListener {
        void onSupplementaryServiceConfigurationChanged(List list);
    }

    void addTbSscChangeListener(TerminalBasedSupplementaryServiceConfigurationChangeListener terminalBasedSupplementaryServiceConfigurationChangeListener);

    void changeCapabilities(List list, List list2);

    void close();

    boolean isUtAvailable();

    void onServiceStateChanged();

    void queryCLIP(int i);

    void queryCLIR(int i);

    void queryCOLP(int i);

    void queryCOLR(int i);

    void queryCallBarringForServiceClass(int i, int i2, int i3);

    void queryCallForward(int i, int i2, String str);

    void queryCallWaiting(int i);

    void removeTbSscChangeListener(TerminalBasedSupplementaryServiceConfigurationChangeListener terminalBasedSupplementaryServiceConfigurationChangeListener);

    void setListener(IUtListener iUtListener);

    void setServiceStateListener(IUtServiceStateListener iUtServiceStateListener);

    void start(Context context);

    void updateCLIP(int i, boolean z);

    void updateCLIR(int i, int i2);

    void updateCOLP(int i, boolean z);

    void updateCOLR(int i, int i2);

    void updateCallBarringWithPassword(int i, int i2, int i3, String[] strArr, int i4, String str);

    void updateCallForward(int i, int i2, int i3, String str, int i4, int i5);

    void updateCallWaiting(int i, boolean z, int i2);

    public abstract class SupplementaryServiceConfiguration {
        private final int mStatus;
        private final int mType;

        SupplementaryServiceConfiguration(int i, int i2) {
            this.mType = i;
            this.mStatus = i2;
        }

        public int getType() {
            return this.mType;
        }

        public int getStatus() {
            return this.mStatus;
        }
    }

    public final class CbData extends SupplementaryServiceConfiguration {
        private final int mCondition;
        private final int mServiceClass;

        public CbData(int i, int i2, int i3) {
            super(0, i3);
            this.mCondition = i;
            this.mServiceClass = i2;
        }

        public int getCondition() {
            return this.mCondition;
        }

        public int getServiceClass() {
            return this.mServiceClass;
        }
    }

    public final class OipData extends SupplementaryServiceConfiguration {
        public OipData(int i) {
            super(1, i);
        }
    }

    public final class OirData extends SupplementaryServiceConfiguration {
        public OirData(int i) {
            super(2, i);
        }
    }

    public final class TipData extends SupplementaryServiceConfiguration {
        public TipData(int i) {
            super(3, i);
        }
    }

    public final class TirData extends SupplementaryServiceConfiguration {
        public TirData(int i) {
            super(4, i);
        }
    }
}
