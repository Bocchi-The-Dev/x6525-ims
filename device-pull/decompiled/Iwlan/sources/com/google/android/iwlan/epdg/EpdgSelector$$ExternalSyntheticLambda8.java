package com.google.android.iwlan.epdg;

import java.util.List;
import java.util.function.Consumer;

/* JADX INFO: compiled from: R8$$SyntheticClass */
/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class EpdgSelector$$ExternalSyntheticLambda8 implements Consumer {
    public final /* synthetic */ List f$0;

    public /* synthetic */ EpdgSelector$$ExternalSyntheticLambda8(List list) {
        this.f$0 = list;
    }

    @Override // java.util.function.Consumer
    public final void accept(Object obj) {
        this.f$0.addAll((List) obj);
    }
}
