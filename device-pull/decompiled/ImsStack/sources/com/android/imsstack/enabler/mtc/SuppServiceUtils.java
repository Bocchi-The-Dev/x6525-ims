package com.android.imsstack.enabler.mtc;

import android.os.Parcel;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public abstract class SuppServiceUtils {
    private static final LinkedHashMap sTypeToKey = new LinkedHashMap();
    private static final LinkedHashMap sTypeToValueType = new LinkedHashMap();

    public class SuppService {
        public boolean boolValue;
        public int intValue;
        public String strValue;
        public int type;
    }

    public static void addKey(int i, String str) {
        sTypeToKey.put(Integer.valueOf(i), str);
    }

    public static void addValueType(int i, int i2) {
        sTypeToValueType.put(Integer.valueOf(i), Integer.valueOf(i2));
    }

    public static String getKey(int i) {
        return (String) sTypeToKey.get(Integer.valueOf(i));
    }

    public static boolean isValueBoolean(int i) {
        return ((Integer) sTypeToValueType.getOrDefault(Integer.valueOf(i), -1)).intValue() == 1;
    }

    public static boolean isValueInt(int i) {
        return ((Integer) sTypeToValueType.getOrDefault(Integer.valueOf(i), -1)).intValue() == 2;
    }

    public static boolean isValueString(int i) {
        return ((Integer) sTypeToValueType.getOrDefault(Integer.valueOf(i), -1)).intValue() == 3;
    }

    public static void addService(List list, int i, boolean z, int i2, String str) {
        SuppService suppService = new SuppService();
        suppService.type = i;
        suppService.strValue = str;
        suppService.intValue = i2;
        suppService.boolValue = z;
        list.add(suppService);
    }

    public static void addServiceStr(List list, int i, String str) {
        if (isService(list, i)) {
            getService(list, i).strValue = str;
            return;
        }
        SuppService suppService = new SuppService();
        suppService.type = i;
        suppService.strValue = str;
        list.add(suppService);
    }

    public static void addServiceInt(List list, int i, int i2) {
        if (isService(list, i)) {
            getService(list, i).intValue = i2;
            return;
        }
        SuppService suppService = new SuppService();
        suppService.type = i;
        suppService.intValue = i2;
        list.add(suppService);
    }

    public static void addServiceBool(List list, int i, boolean z) {
        if (isService(list, i)) {
            getService(list, i).boolValue = z;
            return;
        }
        SuppService suppService = new SuppService();
        suppService.type = i;
        suppService.boolValue = z;
        list.add(suppService);
    }

    public static boolean isService(List list, int i) {
        return getService(list, i) != null;
    }

    public static SuppService getService(List list, int i) {
        Iterator it = list.iterator();
        while (it.hasNext()) {
            SuppService suppService = (SuppService) it.next();
            if (suppService.type == i) {
                return suppService;
            }
        }
        return null;
    }

    public static void readSuppFromParcel(List list, Parcel parcel) {
        int i = parcel.readInt();
        list.clear();
        for (int i2 = 0; i2 < i; i2++) {
            SuppService suppService = new SuppService();
            suppService.type = parcel.readInt();
            suppService.strValue = parcel.readString();
            suppService.intValue = parcel.readInt();
            boolean z = true;
            if (parcel.readInt() != 1) {
                z = false;
            }
            suppService.boolValue = z;
            list.add(suppService);
        }
    }

    public static void writeSuppToParcel(List list, Parcel parcel) {
        parcel.writeInt(list.size());
        Iterator it = list.iterator();
        while (it.hasNext()) {
            SuppService suppService = (SuppService) it.next();
            parcel.writeInt(suppService.type);
            parcel.writeString(suppService.strValue);
            parcel.writeInt(suppService.intValue);
            parcel.writeInt(suppService.boolValue ? 1 : 0);
        }
    }
}
