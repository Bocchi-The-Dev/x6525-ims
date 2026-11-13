package com.android.imsstack.core.agents.dcmif;

import android.net.Network;
import android.os.Message;

/* JADX INFO: loaded from: classes.dex */
public interface IApn {

    public interface Listener {
        default void onCrossSimStatusChanged(boolean z, boolean z2) {
        }

        default void onHandoverStateChanged(int i, int i2, int i3) {
        }

        default void onIpcanCategoryChanged(int i, int i2) {
        }

        default void onPreciseDataConnectionStateChanged(int i, int i2, int i3, int i4) {
        }
    }

    void addListener(Listener listener);

    void cleanup();

    boolean connect();

    boolean disconnect();

    String getApn();

    Network getCachedNetwork();

    int getDataState();

    int getIpVersion();

    int getIpcanCategory();

    void removeListener(Listener listener);

    boolean sendMessage(Message message);
}
