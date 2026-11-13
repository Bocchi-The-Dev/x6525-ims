package androidx.savedstate;

import android.os.Bundle;

/* JADX INFO: compiled from: SavedStateWriter.android.kt */
/* JADX INFO: loaded from: classes.dex */
public abstract class SavedStateWriter {
    /* JADX INFO: renamed from: constructor-impl, reason: not valid java name */
    public static Bundle m72constructorimpl(Bundle bundle) {
        bundle.getClass();
        return bundle;
    }

    /* JADX INFO: renamed from: putSavedState-impl, reason: not valid java name */
    public static final void m74putSavedStateimpl(Bundle bundle, String str, Bundle bundle2) {
        str.getClass();
        bundle2.getClass();
        bundle.putBundle(str, bundle2);
    }

    /* JADX INFO: renamed from: putAll-impl, reason: not valid java name */
    public static final void m73putAllimpl(Bundle bundle, Bundle bundle2) {
        bundle2.getClass();
        bundle.putAll(bundle2);
    }

    /* JADX INFO: renamed from: remove-impl, reason: not valid java name */
    public static final void m75removeimpl(Bundle bundle, String str) {
        str.getClass();
        bundle.remove(str);
    }
}
