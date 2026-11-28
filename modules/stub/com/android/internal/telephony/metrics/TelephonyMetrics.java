package com.android.internal.telephony.metrics;

/**
 * No-op stand-in for the platform class com.spreadtrum.ims links against.
 *
 * The vendor IMS APK (versionCode 35, built for Android 15) resolves this class
 * from the boot classpath in ImsRadioInterface: once in the constructor
 * (getInstance) and once per solicited RIL response. Android 16 dropped it from
 * telephony-common.jar and framework.jar, which kills the app before onCreate:
 *
 *   java.lang.NoClassDefFoundError: Failed resolution of:
 *       Lcom/android/internal/telephony/metrics/TelephonyMetrics;
 *     at com.spreadtrum.ims.ImsRadioInterface.&lt;init&gt;(ImsRadioInterface.java:219)
 *
 * The reference is only a metrics sink - the app never reads anything back - so
 * an empty implementation restores the app without touching its behaviour.
 *
 * This class is appended to the APK as a secondary dex and never shadows a real
 * implementation: class resolution asks the boot classpath first, so on a
 * platform that still ships TelephonyMetrics that one is used and this copy is
 * never loaded.
 */
public class TelephonyMetrics {

    private static final TelephonyMetrics INSTANCE = new TelephonyMetrics();

    private TelephonyMetrics() {
    }

    /** Referenced as TelephonyMetrics;.getInstance:()LTelephonyMetrics; */
    public static TelephonyMetrics getInstance() {
        return INSTANCE;
    }

    /**
     * Referenced as
     * TelephonyMetrics;.writeOnRilSolicitedResponse:(IIIILjava/lang/Object;)V
     */
    public void writeOnRilSolicitedResponse(int phoneId, int rilSerial, int rilError,
            int rilRequest, Object ret) {
        // Metrics only; nothing to record off the vendor IMS stack.
    }
}
