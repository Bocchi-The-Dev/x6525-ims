package com.android.imsstack.base;

import android.net.Uri;
import android.telephony.ServiceState;
import android.telephony.TelephonyCallback;
import android.telephony.TelephonyManager;
import android.telephony.gba.UaSecurityProtocolIdentifier;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public interface TelephonyManagerProxy {
    void bootstrapAuthenticationRequest(int i, Uri uri, UaSecurityProtocolIdentifier uaSecurityProtocolIdentifier, boolean z, Executor executor, TelephonyManager.BootstrapAuthenticationCallback bootstrapAuthenticationCallback);

    TelephonyManagerProxy createForSubscriptionId(int i);

    int getActiveModemCount();

    List getAllCellInfo();

    int getCarrierIdFromSimMccMnc();

    int getDataNetworkType(int i);

    String getDeviceSoftwareVersion(int i);

    Map getEmergencyNumberList();

    String getGroupIdLevel1();

    String getIccAuthentication(int i, int i2, String str);

    String getImei(int i);

    List getImsPcscfAddresses();

    String getImsPrivateUserIdentity();

    List getImsPublicUserIdentities();

    String getIsimDomain();

    String getNetworkCountryIso();

    String getNetworkOperator();

    ServiceState getServiceState(int i);

    int getSimApplicationState();

    int getSimCardState();

    int getSimCarrierId();

    String getSimCountryIso();

    String getSimOperator();

    String getSimOperatorName();

    String getSimSerialNumber();

    byte[] getSimServiceTable(int i);

    int getSimSpecificCarrierId();

    int getSimState(int i);

    String getSubscriberId();

    int getSupportedModemCount();

    int getVoiceNetworkType(int i);

    boolean isApplicationOnUicc(int i);

    boolean isDataEnabled();

    boolean isDataRoamingEnabled();

    boolean isEmergencyNumber(String str);

    void registerTelephonyCallback(Executor executor, TelephonyCallback telephonyCallback);

    void requestCellInfoUpdate(Executor executor, TelephonyManager.CellInfoCallback cellInfoCallback);

    Set requestUiccIari();

    String sendEnvelopeWithStatus(String str);

    void unregisterTelephonyCallback(TelephonyCallback telephonyCallback);
}
