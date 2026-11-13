package androidx.core.os;

import android.os.Trace;

/* JADX INFO: loaded from: classes.dex */
public abstract class TraceCompat {
    public static void beginSection(String str) {
        Trace.beginSection(str);
    }

    public static void endSection() {
        Trace.endSection();
    }
}
