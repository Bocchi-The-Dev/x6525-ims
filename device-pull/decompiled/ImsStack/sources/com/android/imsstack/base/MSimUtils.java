package com.android.imsstack.base;

/* JADX INFO: loaded from: classes.dex */
public abstract class MSimUtils {
    public static boolean isMultiImsEnabled() {
        return true;
    }

    public static int getPhoneId(int i) {
        return getPhoneId(i, 0);
    }

    public static int getPhoneId(int i, int i2) {
        int slotIndex = getSubscriptionManagerProxy().getSlotIndex(i);
        return slotIndex < 0 ? i2 : slotIndex;
    }

    public static int getSlotId(int i) {
        return getSubscriptionManagerProxy().getSlotIndex(i);
    }

    public static int getSubId(int i) {
        return getSubscriptionManagerProxy().getSubscriptionId(i);
    }

    public static int getDefaultVoiceSubId() {
        return getSubscriptionManagerProxy().getDefaultVoiceSubscriptionId();
    }

    public static boolean isUsableSubId(int i) {
        return getSubscriptionManagerProxy().isUsableSubscriptionId(i);
    }

    public static boolean isValidSubId(int i) {
        return getSubscriptionManagerProxy().isValidSubscriptionId(i);
    }

    private static SystemServiceProxy.SubscriptionManagerProxy getSubscriptionManagerProxy() {
        return (SystemServiceProxy.SubscriptionManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.SubscriptionManagerProxy.class);
    }
}
