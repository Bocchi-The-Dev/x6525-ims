package com.android.imsstack.core.agents;

import com.android.imsstack.core.agents.dcm.DcFactory;
import com.android.imsstack.core.agents.dcmif.EDataState;
import com.android.imsstack.core.agents.dcmif.IDcApn;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.core.agents.dcmif.IDcUtils;
import com.android.imsstack.core.config.CarrierConfig;
import com.android.imsstack.system.ISystem;
import com.android.imsstack.system.IpSecSaParameter;
import com.android.imsstack.system.SystemCallInterface;
import com.android.imsstack.system.SystemInterface;
import com.android.imsstack.util.Log;
import java.io.FileDescriptor;
import java.util.Collections;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class SystemCallAgent implements SystemCallInterface {
    private final int mSlotId;

    @Override // com.android.imsstack.system.SystemCallInterface
    public void logSipMessage(String str, int i, int i2) {
    }

    public SystemCallAgent(int i) {
        this.mSlotId = i;
        setSystemCallInterface(this);
    }

    public void destroy() {
        setSystemCallInterface(null);
    }

    public void setSystemCallInterface(SystemCallInterface systemCallInterface) {
        ISystem system = SystemInterface.getInstance().getSystem(this.mSlotId);
        if (system != null) {
            system.setSystemCallInterface(systemCallInterface);
        }
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public CarrierConfig getCarrierConfig() {
        ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, this.mSlotId);
        if (configInterface != null) {
            return configInterface.getCarrierConfig();
        }
        return null;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public int addIpSecSaParameter(IpSecSaParameter ipSecSaParameter) {
        IpSecInterface ipSecInterface = (IpSecInterface) AgentFactory.getInstance().getAgent(IpSecInterface.class, this.mSlotId);
        if (ipSecInterface != null) {
            return ipSecInterface.addIpSecSaParameter(ipSecSaParameter);
        }
        return -1;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public void removeIpSecSaParameter(int i) {
        IpSecInterface ipSecInterface = (IpSecInterface) AgentFactory.getInstance().getAgent(IpSecInterface.class, this.mSlotId);
        if (ipSecInterface != null) {
            ipSecInterface.removeIpSecSaParameter(i);
        }
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public int applyIpSecSa(int i, int i2, int i3, FileDescriptor fileDescriptor) {
        IpSecInterface ipSecInterface = (IpSecInterface) AgentFactory.getInstance().getAgent(IpSecInterface.class, this.mSlotId);
        if (ipSecInterface != null) {
            return ipSecInterface.applyIpSecSa(i, i2, i3, fileDescriptor);
        }
        return -1;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public void removeIpSecSa(int i, int i2, int i3, FileDescriptor fileDescriptor) {
        IpSecInterface ipSecInterface = (IpSecInterface) AgentFactory.getInstance().getAgent(IpSecInterface.class, this.mSlotId);
        if (ipSecInterface != null) {
            ipSecInterface.removeIpSecSa(i, i2, i3, fileDescriptor);
        }
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public String getIsimState() {
        SimAgent simAgent = (SimAgent) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        return simAgent != null ? simAgent.getIsimStateString() : "UNKNOWN";
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public List getIsimRecord(int i) {
        SimAgent simAgent = (SimAgent) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        List listUnmodifiableList = null;
        if (simAgent != null) {
            if (i == 28418) {
                String isimImpi = simAgent.getIsimImpi();
                if (isimImpi != null) {
                    listUnmodifiableList = List.of(isimImpi);
                }
            } else if (i == 28419) {
                String isimDomain = simAgent.getIsimDomain();
                if (isimDomain != null) {
                    listUnmodifiableList = List.of(isimDomain);
                }
            } else if (i == 28420) {
                listUnmodifiableList = Collections.unmodifiableList(simAgent.getIsimImpu());
            } else if (i == 28425) {
                listUnmodifiableList = Collections.unmodifiableList(simAgent.getIsimPcscf());
            }
            Log.d(this, "ISIM" + this.mSlotId + " record: fileId=" + Integer.toHexString(i) + ", name=" + Sim.isimFileIdToString(i) + ", record=" + listUnmodifiableList);
        }
        return listUnmodifiableList != null ? listUnmodifiableList : Collections.EMPTY_LIST;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public int requestIsimAuthentication(String str, long j) {
        SimAgent simAgent = (SimAgent) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        if (simAgent == null) {
            return 0;
        }
        simAgent.requestSimAuthentication(5, str, j);
        return 1;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public int requestUsimAuthentication(String str, long j) {
        SimAgent simAgent = (SimAgent) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        if (simAgent == null) {
            return 0;
        }
        simAgent.requestSimAuthentication(2, str, j);
        return 1;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public int getCsCallState() {
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mSlotId);
        if (telephonyInterface != null) {
            return telephonyInterface.getCsCallState();
        }
        return 0;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public int getCsCallStateInOtherSlot() {
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mSlotId);
        if (telephonyInterface != null) {
            return telephonyInterface.getCsCallStateInOtherSlot();
        }
        return 0;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public int getNetworkType() {
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mSlotId);
        if (telephonyInterface != null) {
            return telephonyInterface.getNetworkType();
        }
        return 0;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public int getVoiceNetworkType() {
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mSlotId);
        if (telephonyInterface != null) {
            return telephonyInterface.getVoiceNetworkType();
        }
        return 0;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public String getImei() {
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mSlotId);
        if (telephonyInterface != null) {
            return telephonyInterface.getImei();
        }
        return null;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public String getDeviceSoftwareVersion() {
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mSlotId);
        if (telephonyInterface != null) {
            return telephonyInterface.getDeviceSoftwareVersion();
        }
        return null;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public String getPhoneNumber() {
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mSlotId);
        return telephonyInterface != null ? telephonyInterface.getPhoneNumber() : "";
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public String getSubscriberId() {
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mSlotId);
        if (telephonyInterface != null) {
            return telephonyInterface.getSubscriberId();
        }
        return null;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public String getSimMcc() {
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mSlotId);
        if (telephonyInterface != null) {
            return telephonyInterface.getSimMcc();
        }
        return null;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public String getSimMnc() {
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mSlotId);
        if (telephonyInterface != null) {
            return telephonyInterface.getSimMnc();
        }
        return null;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public String getSimCountryIso() {
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mSlotId);
        return telephonyInterface != null ? telephonyInterface.getSimCountryIso() : "";
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public String getNetworkOperator() {
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mSlotId);
        return telephonyInterface != null ? telephonyInterface.getNetworkOperator() : "";
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public String getNetworkCountryIso() {
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mSlotId);
        return telephonyInterface != null ? telephonyInterface.getNetworkCountryIso() : "";
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public boolean isEmergencyNumber(String str) {
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mSlotId);
        if (telephonyInterface != null) {
            return telephonyInterface.isEmergencyNumber(str);
        }
        return false;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public boolean requestNetwork(int i) {
        IDcApn dcApn = getDcApn();
        if (dcApn != null) {
            return dcApn.connect(i);
        }
        return false;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public boolean releaseNetwork(int i) {
        IDcApn dcApn = getDcApn();
        if (dcApn != null) {
            return dcApn.disconnect(i);
        }
        return false;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public String getApnName(int i) {
        IDcApn dcApn = getDcApn();
        return dcApn != null ? dcApn.getApn(i) : "";
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public int getDataConnectionState(int i) {
        IDcApn dcApn = getDcApn();
        if (dcApn != null) {
            return dcApn.getDataState(i);
        }
        return EDataState.DATA_STATE_DISCONNECTED.getState();
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public int getIfaceId(int i) {
        IDcApn dcApn = getDcApn();
        if (dcApn != null) {
            return dcApn.getIfaceId(i);
        }
        return -1;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public String getIfaceName(int i) {
        IDcApn dcApn = getDcApn();
        return dcApn != null ? dcApn.getIfaceName(i) : "";
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public int getMtu(int i) {
        IDcApn dcApn = getDcApn();
        if (dcApn != null) {
            return dcApn.getMtu(i);
        }
        return 0;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public int getIpcanCategory(int i) {
        IDcApn dcApn = getDcApn();
        if (dcApn != null) {
            return dcApn.getIpcanCategory(i);
        }
        return 0;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public String getLocalAddress(int i, int i2) {
        IDcApn dcApn = getDcApn();
        return dcApn != null ? dcApn.getLocalAddress(i, i2) : "";
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public String[] getPcscfAddresses(int i, int i2) {
        IDcApn dcApn = getDcApn();
        String[] pcscfAddress = dcApn != null ? dcApn.getPcscfAddress(i, i2) : null;
        return pcscfAddress != null ? pcscfAddress : new String[0];
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public boolean isIpv6Preferred(int i) {
        IDcApn dcApn = getDcApn();
        if (dcApn != null) {
            return dcApn.isIpv6Preferred(i);
        }
        return false;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public String[] getHostByName(int i, int i2, String str) {
        IDcApn dcApn = getDcApn();
        if (dcApn != null) {
            return dcApn.getHostByName(i, i2, str);
        }
        return null;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public boolean bindSocket(int i, FileDescriptor fileDescriptor) {
        IDcApn dcApn = getDcApn();
        if (dcApn != null) {
            return dcApn.bindSocket(i, fileDescriptor);
        }
        return false;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public int getVoiceServiceState() {
        IDcNetWatcher dcNetWatcher = getDcNetWatcher();
        if (dcNetWatcher != null) {
            return dcNetWatcher.getVoiceServiceState();
        }
        return 1;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public int getVoiceRoamingType() {
        IDcNetWatcher dcNetWatcher = getDcNetWatcher();
        if (dcNetWatcher != null) {
            return dcNetWatcher.getVoiceRoamingType();
        }
        return 0;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public int getCellularDataServiceState() {
        IDcNetWatcher dcNetWatcher = getDcNetWatcher();
        if (dcNetWatcher != null) {
            return dcNetWatcher.getCellularDataServiceState();
        }
        return 1;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public int getDataServiceState() {
        IDcNetWatcher dcNetWatcher = getDcNetWatcher();
        if (dcNetWatcher != null) {
            return dcNetWatcher.getDataServiceState();
        }
        return 1;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public int getDataRoamingType() {
        IDcNetWatcher dcNetWatcher = getDcNetWatcher();
        if (dcNetWatcher != null) {
            return dcNetWatcher.getDataRoamingType();
        }
        return 0;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public boolean isNetworkRoaming() {
        IDcNetWatcher dcNetWatcher = getDcNetWatcher();
        if (dcNetWatcher != null) {
            return dcNetWatcher.isRoaming();
        }
        return false;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public boolean isEmergencyOnly() {
        IDcNetWatcher dcNetWatcher = getDcNetWatcher();
        if (dcNetWatcher != null) {
            return dcNetWatcher.isEmergencyOnly();
        }
        return false;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public boolean isEmergencyAttachSupported() {
        IDcNetWatcher dcNetWatcher = getDcNetWatcher();
        if (dcNetWatcher != null) {
            return dcNetWatcher.isEmergencyServiceSupported();
        }
        return false;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public boolean isMobileDataEnabled() {
        IDcUtils iDcUtils = (IDcUtils) DcFactory.getDcAgent(IDcUtils.class, this.mSlotId);
        if (iDcUtils != null) {
            return iDcUtils.isMobileDataEnabled();
        }
        return false;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public IDcUtils.AccessNetworkInfo getAccessNetworkInfo(int i) {
        IDcUtils iDcUtils = (IDcUtils) DcFactory.getDcAgent(IDcUtils.class, this.mSlotId);
        if (iDcUtils != null) {
            return iDcUtils.getAccessNetworkInfo(i);
        }
        return new IDcUtils.AccessNetworkInfo(i, null);
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public String[] getLastAccessNetworkInfo(int i) {
        String[] accessNetworkInfo;
        CellInfoInterface cellInfoInterface = (CellInfoInterface) AgentFactory.getInstance().getAgent(CellInfoInterface.class, this.mSlotId);
        if (cellInfoInterface == null) {
            accessNetworkInfo = null;
        } else if (i == 0) {
            accessNetworkInfo = cellInfoInterface.getAccessNetworkInfo();
        } else {
            accessNetworkInfo = cellInfoInterface.getAccessNetworkInfo(i);
        }
        return accessNetworkInfo != null ? accessNetworkInfo : new String[0];
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public void startImsTraffic(int i, int i2, int i3, int i4) {
        ImsRadioInterface imsRadioInterface = (ImsRadioInterface) AgentFactory.getInstance().getAgent(ImsRadioInterface.class, this.mSlotId);
        if (imsRadioInterface != null) {
            imsRadioInterface.startImsTraffic(i, i2, i3, i4);
        }
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public void stopImsTraffic(int i) {
        ImsRadioInterface imsRadioInterface = (ImsRadioInterface) AgentFactory.getInstance().getAgent(ImsRadioInterface.class, this.mSlotId);
        if (imsRadioInterface != null) {
            imsRadioInterface.stopImsTraffic(i);
        }
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public boolean triggerEpsFallback(int i) {
        ImsRadioInterface imsRadioInterface = (ImsRadioInterface) AgentFactory.getInstance().getAgent(ImsRadioInterface.class, this.mSlotId);
        if (imsRadioInterface != null) {
            return imsRadioInterface.triggerEpsFallback(i);
        }
        return false;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public boolean isImsVoiceCallSupported() {
        IDcNetWatcher dcNetWatcher = getDcNetWatcher();
        if (dcNetWatcher != null) {
            return dcNetWatcher.isVopsSupported();
        }
        return false;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public int updateNativeServiceReady(boolean z) {
        NativeStateAgent nativeStateAgent = (NativeStateAgent) AgentFactory.getInstance().getAgent(NativeStateInterface.class, this.mSlotId);
        if (nativeStateAgent == null) {
            return 0;
        }
        nativeStateAgent.updateServiceReady(z);
        return 1;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public String[] getLastKnownLocation(int i) {
        LocationInterface locationInterface = (LocationInterface) AgentFactory.getInstance().getAgent(LocationInterface.class, this.mSlotId);
        String[] lastKnownLocation = locationInterface != null ? locationInterface.getLastKnownLocation(i) : null;
        return lastKnownLocation != null ? lastKnownLocation : new String[0];
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public void startListeningForLocation(int i) {
        LocationInterface locationInterface = (LocationInterface) AgentFactory.getInstance().getAgent(LocationInterface.class, this.mSlotId);
        if (locationInterface != null) {
            locationInterface.startListeningForLocation(i);
        }
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public void stopListeningForLocation() {
        LocationInterface locationInterface = (LocationInterface) AgentFactory.getInstance().getAgent(LocationInterface.class, this.mSlotId);
        if (locationInterface != null) {
            locationInterface.stopListeningForLocation();
        }
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public int requestLocationUpdate(int i) {
        LocationInterface locationInterface = (LocationInterface) AgentFactory.getInstance().getAgent(LocationInterface.class, this.mSlotId);
        if (locationInterface != null) {
            return locationInterface.requestLocationUpdate(i);
        }
        return 0;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public void cancelLocationUpdate(int i) {
        LocationInterface locationInterface = (LocationInterface) AgentFactory.getInstance().getAgent(LocationInterface.class, this.mSlotId);
        if (locationInterface != null) {
            locationInterface.cancelLocationUpdate(i);
        }
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public int getNetworkRegistrationRejectCause() {
        IDcNetWatcher dcNetWatcher = getDcNetWatcher();
        if (dcNetWatcher != null) {
            return dcNetWatcher.getNetworkRegistrationRejectCause();
        }
        return 0;
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public String getAccessNetworkPlmn() {
        IDcUtils iDcUtils = (IDcUtils) DcFactory.getDcAgent(IDcUtils.class, this.mSlotId);
        return iDcUtils != null ? iDcUtils.getAccessNetworkPlmn() : "";
    }

    @Override // com.android.imsstack.system.SystemCallInterface
    public boolean isDataNetworkRoaming() {
        IDcNetWatcher dcNetWatcher = getDcNetWatcher();
        if (dcNetWatcher != null) {
            return dcNetWatcher.isDataNetworkRoaming();
        }
        return false;
    }

    private IDcApn getDcApn() {
        return (IDcApn) DcFactory.getDcAgent(IDcApn.class, this.mSlotId);
    }

    private IDcNetWatcher getDcNetWatcher() {
        return (IDcNetWatcher) DcFactory.getDcAgent(IDcNetWatcher.class, this.mSlotId);
    }
}
