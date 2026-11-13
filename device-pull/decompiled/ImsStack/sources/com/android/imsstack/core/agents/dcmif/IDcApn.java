package com.android.imsstack.core.agents.dcmif;

import android.net.Network;
import java.io.FileDescriptor;

/* JADX INFO: loaded from: classes.dex */
public interface IDcApn extends IDc {
    boolean bindSocket(int i, FileDescriptor fileDescriptor);

    boolean connect(int i);

    boolean disconnect(int i);

    String getApn(int i);

    IApn getApnControl(int i);

    String getCachedLocalAddress(int i);

    int getDataState(int i);

    String[] getHostByName(int i, int i2, String str);

    int getIfaceId(int i);

    String getIfaceName(int i);

    int getIpcanCategory(int i);

    String getLocalAddress(int i, int i2);

    int getMtu(int i);

    Network getNetworkByCapability(int i);

    String[] getPcscfAddress(int i, int i2);

    boolean isIpv6Preferred(int i);
}
