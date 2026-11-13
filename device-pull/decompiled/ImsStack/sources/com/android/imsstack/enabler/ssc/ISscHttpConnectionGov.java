package com.android.imsstack.enabler.ssc;

import com.android.imsstack.core.agents.dcmif.EApnType;
import org.w3c.dom.Document;

/* JADX INFO: loaded from: classes.dex */
public interface ISscHttpConnectionGov {
    void close(int i);

    Document getInputStream(int i);

    void open(int i, EApnType eApnType);

    int sendRequest(int i, int i2, String str, String str2, String str3, int i3);
}
