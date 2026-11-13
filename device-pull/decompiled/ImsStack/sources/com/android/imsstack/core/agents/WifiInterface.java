package com.android.imsstack.core.agents;

import android.net.Network;
import java.io.FileDescriptor;

/* JADX INFO: loaded from: classes.dex */
public interface WifiInterface extends IAgent {

    public interface Listener {
        default void onWifiConnectionStateChanged() {
        }

        default void onWifiStateChanged() {
        }
    }

    void addListener(Listener listener);

    boolean bindSocket(FileDescriptor fileDescriptor);

    String getBssId();

    String[] getHostByName(int i, String str);

    int getIfaceId();

    String getIfaceName();

    String getLocalAddress(int i);

    String getMacAddress();

    int getMtu();

    Network getNetwork();

    String getSsId();

    boolean isWifiConnected();

    boolean isWifiEnabled();

    void removeListener(Listener listener);

    void requestWifiService(boolean z);
}
