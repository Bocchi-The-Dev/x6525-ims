package com.android.imsstack.enabler.uce.interf;

import android.content.Context;
import com.android.imsstack.enabler.uce.impl.UceImpl;
import com.android.imsstack.util.ImsLog;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public abstract class UceManager {
    private static Map mSimSlotListMap = new HashMap();
    private static Object mLockObj = new Object();

    public static IUceApi create(Context context, int i) {
        synchronized (mLockObj) {
            try {
                if (context == null) {
                    ImsLog.i("context is null");
                    return null;
                }
                if (mSimSlotListMap.get(Integer.valueOf(i)) == null) {
                    UceImpl uceImpl = new UceImpl(i);
                    mSimSlotListMap.put(Integer.valueOf(i), uceImpl);
                    ImsLog.i("create UceImpl for simSlot : " + i);
                    return uceImpl;
                }
                ImsLog.i("there is already UceImpl for simSlot : " + i);
                return (IUceApi) mSimSlotListMap.get(Integer.valueOf(i));
            } catch (Throwable th) {
                throw th;
            }
        }
    }
}
