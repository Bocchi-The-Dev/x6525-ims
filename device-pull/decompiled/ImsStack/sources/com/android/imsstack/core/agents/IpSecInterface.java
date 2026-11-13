package com.android.imsstack.core.agents;

import com.android.imsstack.system.IpSecSaParameter;
import java.io.FileDescriptor;

/* JADX INFO: loaded from: classes.dex */
public interface IpSecInterface extends IAgent {
    int addIpSecSaParameter(IpSecSaParameter ipSecSaParameter);

    int applyIpSecSa(int i, int i2, int i3, FileDescriptor fileDescriptor);

    void removeIpSecSa(int i, int i2, int i3, FileDescriptor fileDescriptor);

    void removeIpSecSaParameter(int i);
}
