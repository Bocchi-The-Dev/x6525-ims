package com.google.android.iwlan;

import android.net.LinkAddress;
import java.util.function.Predicate;

/* JADX INFO: compiled from: R8$$SyntheticClass */
/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class IwlanDataService$IwlanDataServiceProvider$$ExternalSyntheticLambda3 implements Predicate {
    @Override // java.util.function.Predicate
    public final boolean test(Object obj) {
        return ((LinkAddress) obj).isIpv6();
    }
}
