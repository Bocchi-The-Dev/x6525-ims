package com.android.telephony.qns;

import android.location.Country;
import java.util.function.Consumer;

/* JADX INFO: compiled from: R8$$SyntheticClass */
/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class IwlanNetworkStatusTracker$$ExternalSyntheticLambda0 implements Consumer {
    public final /* synthetic */ IwlanNetworkStatusTracker f$0;

    public /* synthetic */ IwlanNetworkStatusTracker$$ExternalSyntheticLambda0(IwlanNetworkStatusTracker iwlanNetworkStatusTracker) {
        this.f$0 = iwlanNetworkStatusTracker;
    }

    @Override // java.util.function.Consumer
    public final void accept(Object obj) {
        this.f$0.updateCountryCode((Country) obj);
    }
}
