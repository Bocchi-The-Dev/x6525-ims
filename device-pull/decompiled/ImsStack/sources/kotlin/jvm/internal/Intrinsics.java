package kotlin.jvm.internal;

/* JADX INFO: loaded from: classes.dex */
public abstract class Intrinsics {
    public static boolean areEqual(Object obj, Object obj2) {
        if (obj == null) {
            return obj2 == null;
        }
        return obj.equals(obj2);
    }
}
