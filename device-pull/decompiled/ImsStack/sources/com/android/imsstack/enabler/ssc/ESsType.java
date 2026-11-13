package com.android.imsstack.enabler.ssc;

/* JADX INFO: loaded from: classes.dex */
public enum ESsType {
    NONE(null, null),
    OIP("originating-identity-presentation", "oip_oir.xsd"),
    OIR("originating-identity-presentation-restriction", "oip_oir.xsd"),
    TIP("terminating-identity-presentation", "tip_tir.xsd"),
    TIR("terminating-identity-presentation-restriction", "tip_tir.xsd"),
    CF("communication-diversion", "cf.xsd"),
    CFSC("communication-diversion-serv-cap", "cf_serv_cap.xsd"),
    OCB("outgoing-communication-barring", "cb.xsd"),
    ICB("incoming-communication-barring", "cb.xsd"),
    CBSC("communication-barring-serv-cap", "cb_serv_cap.xsd"),
    CW("communication-waiting", "cw.xsd"),
    XE("xcap-error", "xe.xsd");

    private final String mSchemaFileName;
    private final String mSsName;

    ESsType(String str, String str2) {
        this.mSsName = str;
        this.mSchemaFileName = str2;
    }

    public String getSsName() {
        return this.mSsName;
    }

    @Override // java.lang.Enum
    public String toString() {
        return name();
    }
}
