package androidx.fragment.app;

import androidx.collection.SimpleArrayMap;

/* JADX INFO: loaded from: classes.dex */
public abstract class FragmentFactory {
    private static final SimpleArrayMap sClassCacheMap = new SimpleArrayMap();

    public abstract Fragment instantiate(ClassLoader classLoader, String str);

    private static Class loadClass(ClassLoader classLoader, String str) throws ClassNotFoundException {
        SimpleArrayMap simpleArrayMap = sClassCacheMap;
        SimpleArrayMap simpleArrayMap2 = (SimpleArrayMap) simpleArrayMap.get(classLoader);
        if (simpleArrayMap2 == null) {
            simpleArrayMap2 = new SimpleArrayMap();
            simpleArrayMap.put(classLoader, simpleArrayMap2);
        }
        Class cls = (Class) simpleArrayMap2.get(str);
        if (cls != null) {
            return cls;
        }
        Class<?> cls2 = Class.forName(str, false, classLoader);
        simpleArrayMap2.put(str, cls2);
        return cls2;
    }

    static boolean isFragmentClass(ClassLoader classLoader, String str) {
        try {
            return Fragment.class.isAssignableFrom(loadClass(classLoader, str));
        } catch (ClassNotFoundException unused) {
            return false;
        }
    }

    public static Class loadFragmentClass(ClassLoader classLoader, String str) {
        try {
            return loadClass(classLoader, str);
        } catch (ClassCastException e) {
            Fragment$$ExternalSyntheticBUOutline1.m(str, ": make sure class is a valid subclass of Fragment", e);
            return null;
        } catch (ClassNotFoundException e2) {
            Fragment$$ExternalSyntheticBUOutline1.m(str, ": make sure class name exists", e2);
            return null;
        }
    }
}
