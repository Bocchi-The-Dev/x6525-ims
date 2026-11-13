package com.android.imsstack.core.agents;

import android.content.Context;
import android.util.SparseArray;
import com.android.imsstack.system.IpSecSaParameter;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.IndentingPrintWriter;
import com.android.imsstack.util.LocalLog;
import java.io.FileDescriptor;

/* JADX INFO: loaded from: classes.dex */
public class IpSecAgent implements IpSecInterface {
    private final int mSlotId;
    private final LocalLog mLocalLog = new LocalLog(10);
    private final SparseArray mConnectors = new SparseArray(3);

    @Override // com.android.imsstack.core.agents.IAgent
    public void cleanup() {
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void init(Context context) {
    }

    public IpSecAgent(int i) {
        this.mSlotId = i;
    }

    @Override // com.android.imsstack.core.agents.IpSecInterface
    public int addIpSecSaParameter(IpSecSaParameter ipSecSaParameter) {
        logd("IpSec: add=" + ipSecSaParameter.toString());
        if (((IpSecConnector) this.mConnectors.get(ipSecSaParameter.getId())) != null) {
            return 1;
        }
        IpSecConnector ipSecConnector = new IpSecConnector(ipSecSaParameter);
        if (!ipSecConnector.init()) {
            ImsLog.e(this, this.mSlotId, "IpSec: Creating IpSecConnector failed.");
            return -1;
        }
        this.mConnectors.put(ipSecSaParameter.getId(), ipSecConnector);
        return 1;
    }

    @Override // com.android.imsstack.core.agents.IpSecInterface
    public void removeIpSecSaParameter(int i) {
        IpSecConnector ipSecConnector = (IpSecConnector) this.mConnectors.get(i);
        StringBuilder sb = new StringBuilder("IpSec: remove=");
        sb.append(ipSecConnector != null ? ipSecConnector.getSaParameter().toString() : "not-found");
        logd(sb.toString());
        if (ipSecConnector != null) {
            ipSecConnector.markAsRemoved();
            ipSecConnector.close();
            this.mConnectors.remove(i);
        }
    }

    @Override // com.android.imsstack.core.agents.IpSecInterface
    public int applyIpSecSa(int i, int i2, int i3, FileDescriptor fileDescriptor) {
        IpSecConnector ipSecConnector = (IpSecConnector) this.mConnectors.get(i);
        return (ipSecConnector == null || !ipSecConnector.applySa(i2, i3, fileDescriptor)) ? -1 : 1;
    }

    @Override // com.android.imsstack.core.agents.IpSecInterface
    public void removeIpSecSa(int i, int i2, int i3, FileDescriptor fileDescriptor) {
        IpSecConnector ipSecConnector = (IpSecConnector) this.mConnectors.get(i);
        if (ipSecConnector != null) {
            ipSecConnector.removeSa(i2, i3, fileDescriptor);
            if (ipSecConnector.isRemoved() && ipSecConnector.isAllSocketsDetached()) {
                ImsLog.d(this, this.mSlotId, "IpSec: removeIpSecSa=" + ipSecConnector.getSaParameter().toString());
                this.mConnectors.remove(i);
            }
        }
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void dump(IndentingPrintWriter indentingPrintWriter) {
        indentingPrintWriter.println("IpSecAgent:");
        indentingPrintWriter.increaseIndent();
        indentingPrintWriter.println("Most recent logs:");
        indentingPrintWriter.increaseIndent();
        this.mLocalLog.dump(indentingPrintWriter);
        indentingPrintWriter.decreaseIndent();
        indentingPrintWriter.decreaseIndent();
    }

    private void logd(String str) {
        ImsLog.d(this, this.mSlotId, str);
        this.mLocalLog.log(str);
    }
}
