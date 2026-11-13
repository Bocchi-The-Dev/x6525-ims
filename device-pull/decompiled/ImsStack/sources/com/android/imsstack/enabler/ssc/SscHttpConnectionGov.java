package com.android.imsstack.enabler.ssc;

import com.android.imsstack.core.agents.dcmif.EApnType;
import com.android.imsstack.util.ImsLog;
import java.util.HashMap;
import java.util.Map;
import org.w3c.dom.Document;

/* JADX INFO: loaded from: classes.dex */
public class SscHttpConnectionGov implements ISscHttpConnectionGov {
    private static final SscHttpConnectionGov sSscHttpConnectionGov = new SscHttpConnectionGov();
    private static Map sSscHttpConnections = new HashMap();

    public static ISscHttpConnectionGov getInstance() {
        return sSscHttpConnectionGov;
    }

    @Override // com.android.imsstack.enabler.ssc.ISscHttpConnectionGov
    public void open(int i, EApnType eApnType) {
        ISscHttpConnection sscHttpConnection;
        if (SscConfig.isTls(i)) {
            sscHttpConnection = new SscHttpsConnection(i, eApnType);
        } else {
            sscHttpConnection = new SscHttpConnection(i, eApnType);
        }
        setHttpConnectionForSlot(i, sscHttpConnection);
    }

    @Override // com.android.imsstack.enabler.ssc.ISscHttpConnectionGov
    public void close(int i) {
        ISscHttpConnection iSscHttpConnection = (ISscHttpConnection) sSscHttpConnections.get(Integer.valueOf(i));
        if (iSscHttpConnection == null) {
            ImsLog.e(i, "close()");
        } else {
            iSscHttpConnection.close();
            sSscHttpConnections.remove(Integer.valueOf(i));
        }
    }

    @Override // com.android.imsstack.enabler.ssc.ISscHttpConnectionGov
    public int sendRequest(int i, int i2, String str, String str2, String str3, int i3) {
        ISscHttpConnection iSscHttpConnection = (ISscHttpConnection) sSscHttpConnections.get(Integer.valueOf(i));
        if (iSscHttpConnection == null) {
            ImsLog.e(i, "sendRequest()");
            return 0;
        }
        return iSscHttpConnection.sendRequest(i2, str, str2, str3, i3);
    }

    @Override // com.android.imsstack.enabler.ssc.ISscHttpConnectionGov
    public Document getInputStream(int i) {
        ISscHttpConnection iSscHttpConnection = (ISscHttpConnection) sSscHttpConnections.get(Integer.valueOf(i));
        if (iSscHttpConnection == null) {
            ImsLog.e(i, "getInputStream()");
            return null;
        }
        return iSscHttpConnection.getInputStream();
    }

    private void setHttpConnectionForSlot(int i, ISscHttpConnection iSscHttpConnection) {
        ISscHttpConnection iSscHttpConnection2 = (ISscHttpConnection) sSscHttpConnections.get(Integer.valueOf(i));
        if (iSscHttpConnection2 != null) {
            iSscHttpConnection2.close();
        }
        sSscHttpConnections.put(Integer.valueOf(i), iSscHttpConnection);
    }
}
