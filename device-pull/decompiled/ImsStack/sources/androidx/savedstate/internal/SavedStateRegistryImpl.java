package androidx.savedstate.internal;

import android.os.Bundle;
import androidx.appcompat.app.WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0;
import androidx.collection.MutableScatterMap;
import androidx.collection.ScatterMapKt;
import androidx.core.os.BundleKt;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.savedstate.Recreator$$ExternalSyntheticBUOutline1;
import androidx.savedstate.SavedStateReader;
import androidx.savedstate.SavedStateRegistryOwner;
import androidx.savedstate.SavedStateWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: SavedStateRegistryImpl.kt */
/* JADX INFO: loaded from: classes.dex */
public final class SavedStateRegistryImpl {
    private static final Companion Companion = new Companion(null);
    private boolean attached;
    private boolean isAllowingSavingState;
    private boolean isRestored;
    private final MutableScatterMap keyToProviders;
    private final SynchronizedObject lock;
    private final Function0 onAttach;
    private final SavedStateRegistryOwner owner;
    private Bundle restoredState;

    public SavedStateRegistryImpl(SavedStateRegistryOwner savedStateRegistryOwner, Function0 function0) {
        savedStateRegistryOwner.getClass();
        function0.getClass();
        this.owner = savedStateRegistryOwner;
        this.onAttach = function0;
        this.lock = new SynchronizedObject();
        this.keyToProviders = ScatterMapKt.mutableScatterMapOf();
        this.isAllowingSavingState = true;
    }

    /* JADX WARN: Code duplicated, block: B:30:0x00ae A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:31:0x00b0 A[Catch: all -> 0x00aa, LOOP:0: B:18:0x0073->B:31:0x00b0, LOOP_END, TryCatch #0 {all -> 0x00aa, blocks: (B:15:0x0063, B:18:0x0073, B:20:0x0083, B:22:0x008f, B:24:0x0098, B:25:0x009c, B:26:0x00a9, B:31:0x00b0, B:32:0x00b3), top: B:40:0x0063 }] */
    /* JADX WARN: Code duplicated, block: B:43:0x00b3 A[EDGE_INSN: B:43:0x00b3->B:32:0x00b3 BREAK  A[LOOP:0: B:18:0x0073->B:31:0x00b0], SYNTHETIC] */
    public final void performSave$savedstate(Bundle bundle) {
        Pair[] pairArr;
        bundle.getClass();
        Map mapEmptyMap = MapsKt.emptyMap();
        if (mapEmptyMap.isEmpty()) {
            pairArr = new Pair[0];
        } else {
            ArrayList arrayList = new ArrayList(mapEmptyMap.size());
            for (Map.Entry entry : mapEmptyMap.entrySet()) {
                arrayList.add(TuplesKt.to((String) entry.getKey(), entry.getValue()));
            }
            pairArr = (Pair[]) arrayList.toArray(new Pair[0]);
        }
        Bundle bundleBundleOf = BundleKt.bundleOf((Pair[]) Arrays.copyOf(pairArr, pairArr.length));
        Bundle bundleM72constructorimpl = SavedStateWriter.m72constructorimpl(bundleBundleOf);
        Bundle bundle2 = this.restoredState;
        if (bundle2 != null) {
            SavedStateWriter.m73putAllimpl(bundleM72constructorimpl, bundle2);
        }
        synchronized (this.lock) {
            try {
                MutableScatterMap mutableScatterMap = this.keyToProviders;
                Object[] objArr = mutableScatterMap.keys;
                Object[] objArr2 = mutableScatterMap.values;
                long[] jArr = mutableScatterMap.metadata;
                int length = jArr.length - 2;
                if (length >= 0) {
                    int i = 0;
                    while (true) {
                        long j = jArr[i];
                        if ((((~j) << 7) & j & (-9187201950435737472L)) == -9187201950435737472L) {
                            if (i != length) {
                                break;
                                break;
                            }
                            i++;
                        } else {
                            int i2 = 8 - ((~(i - length)) >>> 31);
                            for (int i3 = 0; i3 < i2; i3++) {
                                if ((255 & j) < 128) {
                                    int i4 = (i << 3) + i3;
                                    Object obj = objArr[i4];
                                    WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(objArr2[i4]);
                                    throw null;
                                }
                                j >>= 8;
                            }
                            if (i2 != 8) {
                                break;
                            } else if (i != length) {
                                break;
                            } else {
                                i++;
                            }
                        }
                    }
                }
                Unit unit = Unit.INSTANCE;
            } catch (Throwable th) {
                throw th;
            }
        }
        if (SavedStateReader.m71isEmptyimpl(SavedStateReader.m67constructorimpl(bundleBundleOf))) {
            return;
        }
        SavedStateWriter.m74putSavedStateimpl(SavedStateWriter.m72constructorimpl(bundle), "androidx.lifecycle.BundlableSavedStateRegistry.key", bundleBundleOf);
    }

    public final Bundle consumeRestoredStateForKey(String str) {
        str.getClass();
        if (!this.isRestored) {
            Recreator$$ExternalSyntheticBUOutline1.m("You can 'consumeRestoredStateForKey' only after the corresponding component has moved to the 'CREATED' state");
            return null;
        }
        Bundle bundle = this.restoredState;
        if (bundle == null) {
            return null;
        }
        Bundle bundleM67constructorimpl = SavedStateReader.m67constructorimpl(bundle);
        Bundle bundleM69getSavedStateimpl = SavedStateReader.m68containsimpl(bundleM67constructorimpl, str) ? SavedStateReader.m69getSavedStateimpl(bundleM67constructorimpl, str) : null;
        SavedStateWriter.m75removeimpl(SavedStateWriter.m72constructorimpl(bundle), str);
        if (SavedStateReader.m71isEmptyimpl(SavedStateReader.m67constructorimpl(bundle))) {
            this.restoredState = null;
        }
        return bundleM69getSavedStateimpl;
    }

    public final void performAttach() {
        if (this.owner.getLifecycle().getCurrentState() != Lifecycle.State.INITIALIZED) {
            Recreator$$ExternalSyntheticBUOutline1.m("Restarter must be created only during owner's initialization stage");
        } else {
            if (this.attached) {
                Recreator$$ExternalSyntheticBUOutline1.m("SavedStateRegistry was already attached.");
                return;
            }
            this.onAttach.invoke();
            this.owner.getLifecycle().addObserver(new LifecycleEventObserver() { // from class: androidx.savedstate.internal.SavedStateRegistryImpl$$ExternalSyntheticLambda0
                @Override // androidx.lifecycle.LifecycleEventObserver
                public final void onStateChanged(LifecycleOwner lifecycleOwner, Lifecycle.Event event) {
                    SavedStateRegistryImpl.m76$r8$lambda$5QegvSvQ4YauZ4gWTh7H_1UcBY(this.f$0, lifecycleOwner, event);
                }
            });
            this.attached = true;
        }
    }

    /* JADX INFO: renamed from: $r8$lambda$5QegvSvQ4Y-auZ4gWTh7H_1UcBY, reason: not valid java name */
    public static void m76$r8$lambda$5QegvSvQ4YauZ4gWTh7H_1UcBY(SavedStateRegistryImpl savedStateRegistryImpl, LifecycleOwner lifecycleOwner, Lifecycle.Event event) {
        lifecycleOwner.getClass();
        event.getClass();
        if (event == Lifecycle.Event.ON_START) {
            savedStateRegistryImpl.isAllowingSavingState = true;
        } else if (event == Lifecycle.Event.ON_STOP) {
            savedStateRegistryImpl.isAllowingSavingState = false;
        }
    }

    public final void performRestore$savedstate(Bundle bundle) {
        if (!this.attached) {
            performAttach();
        }
        if (this.owner.getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.STARTED)) {
            throw new IllegalStateException(("performRestore cannot be called when owner is " + this.owner.getLifecycle().getCurrentState()).toString());
        }
        if (this.isRestored) {
            Recreator$$ExternalSyntheticBUOutline1.m("SavedStateRegistry was already restored.");
            return;
        }
        Bundle bundleM69getSavedStateimpl = null;
        if (bundle != null) {
            Bundle bundleM67constructorimpl = SavedStateReader.m67constructorimpl(bundle);
            if (SavedStateReader.m68containsimpl(bundleM67constructorimpl, "androidx.lifecycle.BundlableSavedStateRegistry.key")) {
                bundleM69getSavedStateimpl = SavedStateReader.m69getSavedStateimpl(bundleM67constructorimpl, "androidx.lifecycle.BundlableSavedStateRegistry.key");
            }
        }
        this.restoredState = bundleM69getSavedStateimpl;
        this.isRestored = true;
    }

    /* JADX INFO: compiled from: SavedStateRegistryImpl.kt */
    final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }
    }
}
