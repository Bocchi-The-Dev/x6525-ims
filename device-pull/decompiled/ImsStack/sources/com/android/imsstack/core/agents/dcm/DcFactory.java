package com.android.imsstack.core.agents.dcm;

import android.content.Context;
import android.util.SparseArray;
import com.android.imsstack.core.agents.dcmif.IDc;
import com.android.imsstack.core.agents.dcmif.IDcApn;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.core.agents.dcmif.IDcSettings;
import com.android.imsstack.core.agents.dcmif.IDcUtils;
import com.android.imsstack.util.IndentingPrintWriter;
import com.android.imsstack.util.Log;
import java.io.PrintWriter;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/* JADX INFO: loaded from: classes.dex */
public abstract class DcFactory {
    private static volatile SparseArray sDcAgents = new SparseArray(2);

    public static void clear(int i) {
        sDcAgents.remove(i);
    }

    public static IDc getDcAgent(Class cls, int i) {
        Map map = (Map) sDcAgents.get(i);
        if (map != null) {
            return (IDc) map.get(cls);
        }
        return null;
    }

    public static void setDcAgent(Class cls, IDc iDc, int i) {
        if (i < 0) {
            return;
        }
        Map linkedHashMap = (Map) sDcAgents.get(i);
        if (linkedHashMap == null) {
            linkedHashMap = new LinkedHashMap();
            sDcAgents.put(i, linkedHashMap);
        }
        linkedHashMap.put(cls, iDc);
    }

    public static void createDcAgents(int i) {
        Map linkedHashMap = (Map) sDcAgents.get(i);
        if (linkedHashMap == null) {
            linkedHashMap = new LinkedHashMap();
            sDcAgents.put(i, linkedHashMap);
        } else if (!linkedHashMap.isEmpty()) {
            return;
        }
        Log.i(DcFactory.class, "createDcAgents: slot" + i);
        linkedHashMap.put(IDcUtils.class, new DcUtils(i));
        linkedHashMap.put(IDcSettings.class, new DcSettings(i));
        linkedHashMap.put(IDcNetWatcher.class, new DcNetWatcher(i));
        linkedHashMap.put(IDcApn.class, new DcApn(i));
    }

    public static void initDcAgents(Context context, int i) {
        Log.i(DcFactory.class, "initDcAgents: slot" + i);
        Map map = (Map) sDcAgents.get(i);
        if (map != null) {
            for (IDc iDc : map.values()) {
                if (iDc != null) {
                    iDc.init(context);
                }
            }
        }
    }

    public static void cleanUpDcAgents(int i) {
        Log.i(DcFactory.class, "cleanUpDcAgents: slot" + i);
        Map map = (Map) sDcAgents.get(i);
        if (map != null) {
            for (IDc iDc : reverseCollection(map.values())) {
                if (iDc != null) {
                    iDc.cleanup();
                }
            }
        }
    }

    public static void dump(PrintWriter printWriter) {
        IndentingPrintWriter indentingPrintWriter = new IndentingPrintWriter(printWriter, "  ");
        for (int i = 0; i < sDcAgents.size(); i++) {
            int iKeyAt = sDcAgents.keyAt(i);
            indentingPrintWriter.printf("Slot%d:\n", Integer.valueOf(iKeyAt));
            indentingPrintWriter.increaseIndent();
            for (IDc iDc : ((Map) sDcAgents.get(iKeyAt)).values()) {
                if (iDc != null) {
                    iDc.dump(indentingPrintWriter);
                }
            }
            indentingPrintWriter.decreaseIndent();
        }
        indentingPrintWriter.println();
    }

    private static Collection reverseCollection(Collection collection) {
        return (Collection) collection.stream().collect(Collectors.collectingAndThen(Collectors.toList(), new Function() { // from class: com.android.imsstack.core.agents.dcm.DcFactory$$ExternalSyntheticLambda0
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return DcFactory.m239$r8$lambda$U0VpZ0ykjddEo_d6kFRCuGFo1Y((List) obj);
            }
        }));
    }

    /* JADX INFO: renamed from: $r8$lambda$U0Vp-Z0ykjddEo_d6kFRCuGFo1Y, reason: not valid java name */
    public static /* synthetic */ List m239$r8$lambda$U0VpZ0ykjddEo_d6kFRCuGFo1Y(List list) {
        Collections.reverse(list);
        return list;
    }
}
