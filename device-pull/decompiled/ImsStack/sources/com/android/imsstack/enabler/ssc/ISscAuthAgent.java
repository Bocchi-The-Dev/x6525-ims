package com.android.imsstack.enabler.ssc;

/* JADX INFO: loaded from: classes.dex */
public interface ISscAuthAgent {
    boolean calculateResponse(String str, String str2, String str3);

    String getCipherSuite();

    String getCredentialInfoString();

    String getETag();

    int getGbaMode(int i);

    int getLastSuccessfulGbaMode();

    String getNafFqdnFromRealm();

    boolean isCredentialInfoUpdated();

    void parse(String str);

    void setCipherSuite(String str);

    void setETag(String str);

    void setGbaKeys(String str, String str2);

    void setIsCredentialInfoUpdated(boolean z);

    void setLastSuccessfulGbaMode(int i);
}
