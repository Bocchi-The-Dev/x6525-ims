package com.android.imsstack.enabler.ssc;

import org.w3c.dom.Document;

/* JADX INFO: loaded from: classes.dex */
public interface ISscHttpConnection {
    void close();

    Document getInputStream();

    int sendRequest(int i, String str, String str2, String str3, int i2);
}
