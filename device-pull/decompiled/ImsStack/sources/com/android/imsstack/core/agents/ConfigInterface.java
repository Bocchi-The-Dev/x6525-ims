package com.android.imsstack.core.agents;

import android.os.PersistableBundle;
import com.android.imsstack.core.config.CarrierConfig;

/* JADX INFO: loaded from: classes.dex */
public interface ConfigInterface extends IAgent {

    public interface Listener {
        void onCarrierConfigChanged(int i, int i2);
    }

    void addListener(Listener listener);

    CarrierConfig getCarrierConfig();

    void notifyCarrierConfigChangedForNative();

    PersistableBundle readTestConfig();

    void removeListener(Listener listener);

    boolean writeTestConfig(PersistableBundle persistableBundle);
}
