package com.android.imsstack.system;

import com.android.imsstack.core.agents.dcmif.IDcUtils;
import com.android.imsstack.core.config.CarrierConfig;
import java.io.FileDescriptor;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public interface SystemCallInterface {
    int addIpSecSaParameter(IpSecSaParameter ipSecSaParameter);

    int applyIpSecSa(int i, int i2, int i3, FileDescriptor fileDescriptor);

    boolean bindSocket(int i, FileDescriptor fileDescriptor);

    void cancelLocationUpdate(int i);

    IDcUtils.AccessNetworkInfo getAccessNetworkInfo(int i);

    String getAccessNetworkPlmn();

    String getApnName(int i);

    CarrierConfig getCarrierConfig();

    int getCellularDataServiceState();

    int getCsCallState();

    int getCsCallStateInOtherSlot();

    int getDataConnectionState(int i);

    int getDataRoamingType();

    int getDataServiceState();

    String getDeviceSoftwareVersion();

    String[] getHostByName(int i, int i2, String str);

    int getIfaceId(int i);

    String getIfaceName(int i);

    String getImei();

    int getIpcanCategory(int i);

    List getIsimRecord(int i);

    String getIsimState();

    String[] getLastAccessNetworkInfo(int i);

    String[] getLastKnownLocation(int i);

    String getLocalAddress(int i, int i2);

    int getMtu(int i);

    String getNetworkCountryIso();

    String getNetworkOperator();

    int getNetworkRegistrationRejectCause();

    int getNetworkType();

    String[] getPcscfAddresses(int i, int i2);

    String getPhoneNumber();

    String getSimCountryIso();

    String getSimMcc();

    String getSimMnc();

    String getSubscriberId();

    int getVoiceNetworkType();

    int getVoiceRoamingType();

    int getVoiceServiceState();

    boolean isDataNetworkRoaming();

    boolean isEmergencyAttachSupported();

    boolean isEmergencyNumber(String str);

    boolean isEmergencyOnly();

    boolean isImsVoiceCallSupported();

    boolean isIpv6Preferred(int i);

    boolean isMobileDataEnabled();

    boolean isNetworkRoaming();

    void logSipMessage(String str, int i, int i2);

    boolean releaseNetwork(int i);

    void removeIpSecSa(int i, int i2, int i3, FileDescriptor fileDescriptor);

    void removeIpSecSaParameter(int i);

    int requestIsimAuthentication(String str, long j);

    int requestLocationUpdate(int i);

    boolean requestNetwork(int i);

    int requestUsimAuthentication(String str, long j);

    void startImsTraffic(int i, int i2, int i3, int i4);

    void startListeningForLocation(int i);

    void stopImsTraffic(int i);

    void stopListeningForLocation();

    boolean triggerEpsFallback(int i);

    int updateNativeServiceReady(boolean z);
}
