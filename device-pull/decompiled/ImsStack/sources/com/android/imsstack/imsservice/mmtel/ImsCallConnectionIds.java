package com.android.imsstack.imsservice.mmtel;

import com.android.imsstack.base.DeviceConfig;
import com.android.imsstack.util.ImsLog;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public abstract class ImsCallConnectionIds {
    private static Map sCallConnectionIdTable = new HashMap();

    public static int getNewId(int i) {
        List connectionIds = getConnectionIds(i);
        if (connectionIds == null) {
            ImsLog.d("[ISIL] No call connection ids");
            return 1;
        }
        if (connectionIds.isEmpty()) {
            return 1;
        }
        int i2 = 0;
        while (i2 < connectionIds.size()) {
            Integer num = (Integer) connectionIds.get(i2);
            i2++;
            if (!num.equals(Integer.valueOf(i2))) {
                return i2;
            }
        }
        return ((Integer) connectionIds.get(connectionIds.size() - 1)).intValue() + 1;
    }

    public static void add(int i, int i2) {
        if (i2 > 0) {
            List connectionIds = getConnectionIds(i);
            if (connectionIds == null) {
                ImsLog.d("[ISIL] No call connection ids");
                return;
            }
            connectionIds.add(Integer.valueOf(i2));
            Collections.sort(connectionIds);
            if (ImsLog.isDebuggable()) {
                displayCallConnectionIds(connectionIds, "add");
            }
        }
    }

    public static void remove(int i, int i2) {
        if (i2 > 0) {
            List connectionIds = getConnectionIds(i);
            if (connectionIds == null) {
                ImsLog.d("[ISIL] No call connection ids");
                return;
            }
            connectionIds.remove(Integer.valueOf(i2));
            if (ImsLog.isDebuggable()) {
                displayCallConnectionIds(connectionIds, "remove");
            }
        }
    }

    public static void removeAll(int i) {
        List connectionIds = getConnectionIds(i);
        if (connectionIds == null) {
            ImsLog.d("[ISIL] No call connection ids");
        } else {
            if (connectionIds.isEmpty()) {
                return;
            }
            displayCallConnectionIds(connectionIds, "removeAll");
            connectionIds.clear();
        }
    }

    private static List getConnectionIds(int i) {
        if (i < 0 || i >= sCallConnectionIdTable.size()) {
            return null;
        }
        return (List) sCallConnectionIdTable.get(Integer.valueOf(i));
    }

    private static void displayCallConnectionIds(List list, String str) {
        ImsLog.d("[ISIL] ImsCallConnectionIds :: " + str + " - " + list.toString());
    }

    static {
        int supportedSimCount = DeviceConfig.getSupportedSimCount();
        for (int i = 0; i < supportedSimCount; i++) {
            sCallConnectionIdTable.put(Integer.valueOf(i), new ArrayList());
        }
    }
}
