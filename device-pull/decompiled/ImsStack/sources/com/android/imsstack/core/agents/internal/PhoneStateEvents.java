package com.android.imsstack.core.agents.internal;

import android.util.ArraySet;
import android.util.SparseArray;
import com.android.imsstack.core.agents.IPhoneStateNotifier;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class PhoneStateEvents {
    private static final List PS_EVENTS = List.of(1, 2, 4, 8, 16, 32, 64, 128);
    private final SparseArray mEventRefs = new SparseArray(8);
    private int mEvents = 131;

    public static boolean isEventSet(int i, int i2) {
        return (i & i2) != 0;
    }

    public PhoneStateEvents() {
        int i = 0;
        while (true) {
            List list = PS_EVENTS;
            if (i >= list.size()) {
                return;
            }
            Integer num = (Integer) list.get(i);
            if (num != null) {
                this.mEventRefs.put(num.intValue(), new ArraySet());
            }
            i++;
        }
    }

    public int getEvents() {
        int i;
        synchronized (this.mEventRefs) {
            i = this.mEvents;
        }
        return i;
    }

    public boolean updateEvents(int i, IPhoneStateNotifier iPhoneStateNotifier) {
        List list;
        boolean z;
        if (iPhoneStateNotifier == null) {
            return false;
        }
        synchronized (this.mEventRefs) {
            int i2 = 0;
            while (true) {
                try {
                    list = PS_EVENTS;
                    if (i2 >= list.size()) {
                        break;
                    }
                    Integer num = (Integer) list.get(i2);
                    if (num != null) {
                        setOrRemoveEvent(this.mEventRefs, i, num.intValue(), iPhoneStateNotifier);
                    }
                    i2++;
                } catch (Throwable th) {
                    throw th;
                }
            }
            int i3 = this.mEvents;
            int iCalculateEvents = calculateEvents(list, this.mEventRefs) | 131;
            this.mEvents = iCalculateEvents;
            z = i3 != iCalculateEvents;
        }
        return z;
    }

    private static int calculateEvents(List list, SparseArray sparseArray) {
        int iCheckAndGetEvent = 0;
        for (int i = 0; i < list.size(); i++) {
            Integer num = (Integer) list.get(i);
            if (num != null) {
                iCheckAndGetEvent |= checkAndGetEvent(sparseArray, num.intValue());
            }
        }
        return iCheckAndGetEvent;
    }

    private static int checkAndGetEvent(SparseArray sparseArray, int i) {
        ArraySet arraySet = (ArraySet) sparseArray.get(i);
        if (arraySet == null || arraySet.isEmpty()) {
            return 0;
        }
        return i;
    }

    private static void removeEvent(SparseArray sparseArray, int i, IPhoneStateNotifier iPhoneStateNotifier) {
        ArraySet arraySet = (ArraySet) sparseArray.get(i);
        if (arraySet != null) {
            arraySet.remove(iPhoneStateNotifier);
        }
    }

    private static void setEvent(SparseArray sparseArray, int i, IPhoneStateNotifier iPhoneStateNotifier) {
        ArraySet arraySet = (ArraySet) sparseArray.get(i);
        if (arraySet != null) {
            arraySet.add(iPhoneStateNotifier);
        }
    }

    private static void setOrRemoveEvent(SparseArray sparseArray, int i, int i2, IPhoneStateNotifier iPhoneStateNotifier) {
        if (isEventSet(i, i2)) {
            setEvent(sparseArray, i2, iPhoneStateNotifier);
        } else {
            removeEvent(sparseArray, i2, iPhoneStateNotifier);
        }
    }
}
