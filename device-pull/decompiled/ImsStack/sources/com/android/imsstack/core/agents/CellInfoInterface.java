package com.android.imsstack.core.agents;

/* JADX INFO: loaded from: classes.dex */
public interface CellInfoInterface extends IAgent {
    String[] getAccessNetworkInfo();

    String[] getAccessNetworkInfo(int i);

    void startTrackingCellInfo();

    void stopTrackingCellInfo();
}
