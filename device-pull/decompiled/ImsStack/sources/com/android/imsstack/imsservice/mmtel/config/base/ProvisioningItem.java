package com.android.imsstack.imsservice.mmtel.config.base;

/* JADX INFO: Access modifiers changed from: package-private */
/* JADX INFO: loaded from: classes.dex */
public class ProvisioningItem {
    String mCarrierConfigKey;
    String mName;
    Class mType;

    public ProvisioningItem(String str, Class cls, String str2) {
        this.mName = str;
        this.mType = cls;
        this.mCarrierConfigKey = str2;
    }

    public String getName() {
        return this.mName;
    }

    public String getCarrierConfigKey() {
        return this.mCarrierConfigKey;
    }

    public boolean isBooleanFormat() {
        return this.mType == Boolean.class;
    }

    public boolean isIntegerFormat() {
        return this.mType == Integer.class;
    }

    public boolean isStringFormat() {
        return this.mType == String.class;
    }
}
