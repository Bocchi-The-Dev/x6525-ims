package com.android.imsstack.core.agents;

import java.util.List;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public interface SimInterface extends IAgent {
    void addIsimListener(Sim.IsimListener isimListener);

    void addListener(Sim.Listener listener);

    String getIsimImpi();

    List getIsimImpu();

    byte[] getIsimServiceTable();

    int getIsimState();

    int getSimCardState();

    int getSimState();

    int getSlotId();

    int getSubId();

    Set getUiccIari();

    UsatInterface getUsatInterface();

    byte[] getUsimServiceTable();

    boolean isGbaAvailable();

    boolean isSimLoadCompleted();

    boolean isSimLoaded();

    void removeIsimListener(Sim.IsimListener isimListener);

    void removeListener(Sim.Listener listener);
}
