package com.android.imsstack.core.agents.dcmif;

import android.content.Context;
import com.android.imsstack.util.IndentingPrintWriter;

/* JADX INFO: loaded from: classes.dex */
public interface IDc {
    void cleanup();

    default void dump(IndentingPrintWriter indentingPrintWriter) {
    }

    void init(Context context);
}
