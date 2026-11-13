package kotlinx.atomicfu;

/* JADX INFO: compiled from: AtomicFU.kt */
/* JADX INFO: loaded from: classes.dex */
public abstract class AtomicFU {
    public static final AtomicRef atomic(Object obj, TraceBase traceBase) {
        traceBase.getClass();
        return new AtomicRef(obj, traceBase);
    }

    public static final AtomicRef atomic(Object obj) {
        return atomic(obj, TraceBase.None.INSTANCE);
    }
}
