package com.android.imsstack.core.agents.dcm;

import android.content.Context;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.os.Message;
import android.telephony.PreciseDataConnectionState;
import android.telephony.TelephonyCallback;
import android.telephony.data.ApnSetting;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.base.TelephonyManagerProxy;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.NativeStateInterface;
import com.android.imsstack.core.agents.Sim;
import com.android.imsstack.core.agents.SimInterface;
import com.android.imsstack.core.agents.dcmif.EApnType;
import com.android.imsstack.core.agents.dcmif.EDataState;
import com.android.imsstack.core.agents.dcmif.EIpVersion;
import com.android.imsstack.core.agents.dcmif.IApn;
import com.android.imsstack.core.agents.dcmif.IDcApn;
import com.android.imsstack.util.ImsLog;
import java.io.FileDescriptor;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class DcApn implements IDcApn {
    protected Context mContext;
    private Sim.Listener mSimListener;
    private final int mSlotId;
    private final Object mLock = new Object();
    private int mSubId = -1;
    protected LinkedHashMap mMapApn = new LinkedHashMap();
    protected LinkedHashMap mMapLocalIP = new LinkedHashMap();
    protected PreciseDcStateListener mPreciseDcStateListener = null;

    public DcApn(int i) {
        ImsLog.d(i, "");
        this.mSlotId = i;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDc
    public void init(Context context) {
        ImsLog.d(this.mSlotId, "");
        if (context == null) {
            return;
        }
        this.mContext = context;
        apnFactory();
        this.mSimListener = new Sim.Listener() { // from class: com.android.imsstack.core.agents.dcm.DcApn.1
            @Override // com.android.imsstack.core.agents.Sim.Listener
            public void onSimStateChanged() {
                DcApn.this.updateSubscription();
            }
        };
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        if (simInterface != null) {
            simInterface.addListener(this.mSimListener);
        }
        int subId = MSimUtils.getSubId(this.mSlotId);
        this.mSubId = subId;
        if (subId != -1) {
            TelephonyManagerProxy telephonyManagerProxy = AppContext.getTelephonyManagerProxy(subId);
            PreciseDcStateListener preciseDcStateListener = new PreciseDcStateListener();
            this.mPreciseDcStateListener = preciseDcStateListener;
            preciseDcStateListener.register(telephonyManagerProxy);
        }
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDc
    public void cleanup() {
        ImsLog.d(this.mSlotId, "");
        if (this.mSimListener != null) {
            SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
            if (simInterface != null) {
                simInterface.removeListener(this.mSimListener);
            }
            this.mSimListener = null;
        }
        PreciseDcStateListener preciseDcStateListener = this.mPreciseDcStateListener;
        if (preciseDcStateListener != null) {
            preciseDcStateListener.unregister();
            this.mPreciseDcStateListener = null;
        }
        cleanUpApns();
        this.mMapLocalIP.clear();
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcApn
    public boolean connect(int i) {
        if (!isNativeServiceReady()) {
            ImsLog.w(this.mSlotId, "native is not ready, apnType = " + i);
            return false;
        }
        IApn apnControl = getApnControl(i);
        if (apnControl == null) {
            ImsLog.w(this.mSlotId, "apn is null, apnType = " + i);
            return false;
        }
        if (i == EApnType.EMERGENCY.getType() && this.mSubId == -1 && this.mPreciseDcStateListener == null) {
            synchronized (this.mLock) {
                this.mPreciseDcStateListener = new PreciseDcStateListener();
                this.mPreciseDcStateListener.register((TelephonyManagerProxy) AppContext.getInstance().getSystemServiceProxy(TelephonyManagerProxy.class));
            }
        }
        return apnControl.connect();
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcApn
    public boolean disconnect(int i) {
        IApn apnControl = getApnControl(i);
        if (apnControl == null) {
            ImsLog.w(this.mSlotId, "apn is null, apnType = " + i);
            return false;
        }
        return apnControl.disconnect();
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcApn
    public int getDataState(int i) {
        IApn apnControl = getApnControl(i);
        if (apnControl == null) {
            return EDataState.convertFromTMtoImsType(0);
        }
        return EDataState.convertFromTMtoImsType(apnControl.getDataState());
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcApn
    public String getApn(int i) {
        IApn apnControl = getApnControl(i);
        if (apnControl == null) {
            return null;
        }
        ImsLog.i(this.mSlotId, "apn :: apnType=" + i + ", name=" + apnControl.getApn());
        return apnControl.getApn();
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcApn
    public String[] getHostByName(int i, int i2, String str) {
        InetAddress[] allByName;
        if (this.mContext == null) {
            return null;
        }
        Network networkByCapability = getNetworkByCapability(i);
        int i3 = this.mSlotId;
        if (networkByCapability == null) {
            ImsLog.w(i3, "Network is null, apnType = " + i);
            return null;
        }
        ImsLog.i(i3, "Network :: netId=" + networkByCapability.getNetId());
        try {
            allByName = networkByCapability.getAllByName(str);
        } catch (UnknownHostException e) {
            ImsLog.e(this.mSlotId, "UnknownHostException :: " + e.toString());
            allByName = null;
        }
        if (allByName == null) {
            ImsLog.w(this.mSlotId, "InetAddress[] is null, apnType = " + i);
            return null;
        }
        if (allByName.length == 0) {
            ImsLog.w(this.mSlotId, "InetAddress[] is zero-length, apnType = " + i);
            return null;
        }
        ArrayList arrayList = new ArrayList();
        int i4 = 0;
        if (i2 == EIpVersion.IPV4.getInt()) {
            while (i4 < allByName.length) {
                InetAddress inetAddress = allByName[i4];
                if (inetAddress instanceof Inet4Address) {
                    arrayList.add(inetAddress.getHostAddress());
                }
                i4++;
            }
        } else {
            while (i4 < allByName.length) {
                InetAddress inetAddress2 = allByName[i4];
                if (inetAddress2 instanceof Inet6Address) {
                    arrayList.add(inetAddress2.getHostAddress());
                }
                i4++;
            }
        }
        ImsLog.i(this.mSlotId, "apnType=" + i + ", ipVersion=" + i2 + ", size=" + arrayList.size());
        if (arrayList.isEmpty()) {
            return null;
        }
        return (String[]) arrayList.toArray(new String[arrayList.size()]);
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcApn
    public int getIfaceId(int i) {
        if (this.mContext == null) {
            return -1;
        }
        Network networkByCapability = getNetworkByCapability(i);
        int i2 = this.mSlotId;
        if (networkByCapability == null) {
            ImsLog.w(i2, "Network is null, apnType = " + i);
            return -1;
        }
        ImsLog.i(i2, "Network :: apnType=" + i + ", netId=" + networkByCapability.getNetId());
        return networkByCapability.getNetId();
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcApn
    public String getIfaceName(int i) {
        LinkProperties linkProperties = getLinkProperties(i);
        if (linkProperties == null) {
            ImsLog.w(this.mSlotId, "LinkProperties is null, apnType = " + i);
            return null;
        }
        String interfaceName = linkProperties.getInterfaceName();
        int i2 = this.mSlotId;
        if (interfaceName == null) {
            ImsLog.w(i2, "ifaceName is null, apnType = " + i);
            return null;
        }
        ImsLog.i(i2, "NetworkInterface :: apnType=" + i + ", name=" + interfaceName);
        return interfaceName;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcApn
    public int getIpcanCategory(int i) {
        IApn apnControl = getApnControl(i);
        if (apnControl != null) {
            return apnControl.getIpcanCategory();
        }
        return 0;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcApn
    public String getLocalAddress(int i, int i2) {
        boolean z = false;
        if (i2 == -1) {
            ImsLog.w(this.mSlotId, "cache is required");
            z = true;
            i2 = 0;
        }
        if (i2 == 0) {
            i2 = getIpVersion(i);
        }
        LinkProperties linkProperties = getLinkProperties(i);
        if (linkProperties == null) {
            ImsLog.w(this.mSlotId, "LinkProperties is null, apnType = " + i);
            return null;
        }
        List<LinkAddress> linkAddresses = linkProperties.getLinkAddresses();
        boolean zIsEmpty = linkAddresses.isEmpty();
        int i3 = this.mSlotId;
        if (zIsEmpty) {
            ImsLog.w(i3, "LinkAddresses is empty, apnType = " + i);
            return null;
        }
        ImsLog.i(i3, "LinkAddress :: apnType=" + i + ", size=" + linkAddresses.size());
        String ipAddress = getIpAddress(linkAddresses, i2);
        if (z) {
            LinkedHashMap linkedHashMap = this.mMapLocalIP;
            if (ipAddress == null) {
                linkedHashMap.remove(Integer.valueOf(i));
                return ipAddress;
            }
            linkedHashMap.put(Integer.valueOf(i), ipAddress);
        }
        return ipAddress;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcApn
    public String getCachedLocalAddress(int i) {
        return (String) this.mMapLocalIP.get(Integer.valueOf(i));
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcApn
    public String[] getPcscfAddress(int i, int i2) {
        int i3;
        LinkProperties linkProperties = getLinkProperties(i);
        if (linkProperties == null) {
            ImsLog.w(this.mSlotId, "LinkProperties is null, apnType = " + i);
            return null;
        }
        List pcscfServers = linkProperties.getPcscfServers();
        if (pcscfServers == null || pcscfServers.isEmpty()) {
            ImsLog.d(this.mSlotId, "pcscfAddresses is empty");
            return null;
        }
        if (i2 == 0) {
            i2 = getIpVersion(i);
            if (i2 == EIpVersion.IPV4V6.getInt() || i2 == EIpVersion.IPV4.getInt()) {
                i3 = EIpVersion.IPV4.getInt();
            } else {
                i3 = EIpVersion.IPV6.getInt();
            }
        } else {
            i3 = i2;
        }
        ImsLog.i(this.mSlotId, "P-CSCF address::apnType=" + EApnType.getApnSettingTypeFromType(i) + ", ipVersion=" + i2 + ", preferred ipVersion=" + i3);
        String[] validPcscf = getValidPcscf(pcscfServers, i3);
        List<LinkAddress> linkAddresses = linkProperties.getLinkAddresses();
        String ipAddress = getIpAddress(linkAddresses, i3);
        if (validPcscf == null || validPcscf.length == 0 || ipAddress == null) {
            if (i2 == EIpVersion.IPV4V6.getInt()) {
                EIpVersion eIpVersion = EIpVersion.IPV6;
                if (getIpAddress(linkAddresses, eIpVersion.getInt()) != null) {
                    return getValidPcscf(pcscfServers, eIpVersion.getInt());
                }
            } else if (i2 == EIpVersion.IPV6V4.getInt()) {
                EIpVersion eIpVersion2 = EIpVersion.IPV4;
                if (getIpAddress(linkAddresses, eIpVersion2.getInt()) != null) {
                    return getValidPcscf(pcscfServers, eIpVersion2.getInt());
                }
            }
        }
        return validPcscf;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcApn
    public int getMtu(int i) {
        LinkProperties linkProperties = getLinkProperties(i);
        int i2 = this.mSlotId;
        if (linkProperties == null) {
            ImsLog.w(i2, "LinkProperties is null, apnType = " + i);
            return 0;
        }
        ImsLog.i(i2, "MTU = " + linkProperties.getMtu() + ", apnType = " + i);
        return linkProperties.getMtu();
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcApn
    public boolean bindSocket(int i, FileDescriptor fileDescriptor) {
        Network networkByCapability = getNetworkByCapability(i);
        ImsLog.d(this.mSlotId, "bindSocket: network=" + networkByCapability);
        if (networkByCapability == null || fileDescriptor == null) {
            return false;
        }
        try {
            networkByCapability.bindSocket(fileDescriptor);
            return true;
        } catch (IOException e) {
            ImsLog.e(this.mSlotId, "bindSocket: " + e.toString());
            return false;
        }
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcApn
    public IApn getApnControl(int i) {
        IApn iApn = (IApn) this.mMapApn.get(Integer.valueOf(i));
        if (iApn != null) {
            return iApn;
        }
        ImsLog.w(this.mSlotId, "IApn is null; type=" + i);
        return null;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcApn
    public Network getNetworkByCapability(int i) {
        IApn apnControl = getApnControl(i);
        if (apnControl != null) {
            return apnControl.getCachedNetwork();
        }
        return null;
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcApn
    public boolean isIpv6Preferred(int i) {
        IApn apnControl = getApnControl(i);
        return apnControl != null && apnControl.getIpVersion() == EIpVersion.IPV6V4.getInt();
    }

    private void apnFactory() {
        if (this.mContext == null) {
            return;
        }
        this.mMapApn.put(Integer.valueOf(EApnType.IMS.getType()), new ApnIms(this.mContext, this.mSlotId));
        this.mMapApn.put(Integer.valueOf(EApnType.EMERGENCY.getType()), new ApnEmergency(this.mContext, this.mSlotId));
        this.mMapApn.put(Integer.valueOf(EApnType.XCAP.getType()), new ApnXcap(this.mContext, this.mSlotId));
        this.mMapApn.put(Integer.valueOf(EApnType.INTERNET.getType()), new ApnInternet(this.mContext, this.mSlotId));
    }

    private void cleanUpApns() {
        Iterator it = this.mMapApn.keySet().iterator();
        while (it.hasNext()) {
            try {
                IApn iApn = (IApn) this.mMapApn.get((Integer) it.next());
                if (iApn != null) {
                    iApn.disconnect();
                    iApn.cleanup();
                }
            } catch (ConcurrentModificationException unused) {
                this.mMapApn.clear();
                return;
            }
        }
        this.mMapApn.clear();
    }

    private LinkProperties getLinkProperties(int i) {
        SystemServiceProxy.ConnectivityManagerProxy connectivityManagerProxy = (SystemServiceProxy.ConnectivityManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.ConnectivityManagerProxy.class);
        Network networkByCapability = getNetworkByCapability(i);
        if (networkByCapability != null) {
            return connectivityManagerProxy.getLinkProperties(networkByCapability);
        }
        return null;
    }

    private String getIpAddress(Collection collection, int i) {
        Iterator it;
        String hostAddress = null;
        if (collection == null || (it = collection.iterator()) == null) {
            return null;
        }
        while (it.hasNext()) {
            LinkAddress linkAddress = (LinkAddress) it.next();
            if (linkAddress == null) {
                ImsLog.w(this.mSlotId, "linkAddress is null");
            } else {
                InetAddress address = linkAddress.getAddress();
                if (address == null) {
                    ImsLog.w(this.mSlotId, "Resolving InetAddress failed - " + linkAddress.toString());
                } else if (address.isAnyLocalAddress() || address.isLinkLocalAddress() || address.isLoopbackAddress()) {
                    ImsLog.w(this.mSlotId, "Invalid InetAddress - " + linkAddress.toString());
                } else if (i == EIpVersion.IPV6.getInt() || i == EIpVersion.IPV6V4.getInt()) {
                    if (address instanceof Inet6Address) {
                        return address.getHostAddress();
                    }
                    if ((address instanceof Inet4Address) && i == EIpVersion.IPV6V4.getInt()) {
                        hostAddress = address.getHostAddress();
                    }
                } else if (i == EIpVersion.IPV4.getInt() || i == EIpVersion.IPV4V6.getInt()) {
                    if (address instanceof Inet4Address) {
                        return address.getHostAddress();
                    }
                    if ((address instanceof Inet6Address) && i == EIpVersion.IPV4V6.getInt()) {
                        hostAddress = address.getHostAddress();
                    }
                }
            }
        }
        return hostAddress;
    }

    /* JADX WARN: Code duplicated, block: B:38:0x006e  */
    /* JADX WARN: Code duplicated, block: B:40:0x0076  */
    /* JADX WARN: Code duplicated, block: B:61:0x007c A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:73:0x0010 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:80:0x0077 A[SYNTHETIC] */
    private String[] getValidPcscf(Collection collection, int i) {
        String hostAddress;
        int i2;
        boolean z;
        Iterator it = collection.iterator();
        if (it == null) {
            return null;
        }
        String[] strArr = new String[collection.size()];
        int i3 = 0;
        while (it.hasNext()) {
            InetAddress inetAddress = (InetAddress) it.next();
            if (inetAddress != null) {
                if (inetAddress.isAnyLocalAddress() || inetAddress.isLinkLocalAddress() || inetAddress.isLoopbackAddress()) {
                    ImsLog.w(this.mSlotId, "Invalid InetAddress - " + inetAddress.toString());
                } else if (inetAddress instanceof Inet6Address) {
                    if (!((Inet6Address) inetAddress).isIPv4CompatibleAddress() && i != EIpVersion.IPV4.getInt() && i != EIpVersion.IPV4V6.getInt()) {
                        hostAddress = inetAddress.getHostAddress();
                        z = false;
                        for (i2 = 0; i2 < i3; i2++) {
                            if (strArr[i2].equals(hostAddress)) {
                                z = true;
                            }
                        }
                        if (!z) {
                            strArr[i3] = hostAddress;
                            i3++;
                        }
                    }
                } else if ((inetAddress instanceof Inet4Address) && i != EIpVersion.IPV6.getInt() && i != EIpVersion.IPV6V4.getInt()) {
                    hostAddress = inetAddress.getHostAddress();
                    z = false;
                    while (i2 < i3) {
                        if (strArr[i2].equals(hostAddress)) {
                            z = true;
                        }
                    }
                    if (!z) {
                        strArr[i3] = hostAddress;
                        i3++;
                    }
                }
            }
        }
        ImsLog.i(this.mSlotId, "Count of valid addresses :: " + i3);
        if (collection.size() == i3) {
            return strArr;
        }
        String[] strArr2 = new String[i3];
        for (int i4 = 0; i4 < i3; i4++) {
            strArr2[i4] = strArr[i4];
        }
        return strArr2;
    }

    private int getIpVersion(int i) {
        IApn apnControl = getApnControl(i);
        if (apnControl == null) {
            ImsLog.w(this.mSlotId, "Apn is null; apnType=" + i);
            return 0;
        }
        return apnControl.getIpVersion();
    }

    private boolean isNativeServiceReady() {
        NativeStateInterface nativeStateInterface = (NativeStateInterface) AgentFactory.getInstance().getAgent(NativeStateInterface.class, this.mSlotId);
        return nativeStateInterface != null && nativeStateInterface.isServiceReady();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendDataConnectionState(int i, PreciseDataConnectionState preciseDataConnectionState) {
        IApn apnControl = getApnControl(i);
        if (apnControl != null) {
            Message messageObtain = Message.obtain();
            messageObtain.what = 1005;
            messageObtain.obj = preciseDataConnectionState;
            apnControl.sendMessage(messageObtain);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSubscription() {
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        if (simInterface == null || !simInterface.isSimLoadCompleted()) {
            return;
        }
        synchronized (this.mLock) {
            try {
                int subId = simInterface.getSubId();
                if (this.mSubId == subId) {
                    return;
                }
                ImsLog.i(this.mSlotId, "updateSubscription :: subId=" + subId);
                PreciseDcStateListener preciseDcStateListener = this.mPreciseDcStateListener;
                if (preciseDcStateListener != null) {
                    preciseDcStateListener.unregister();
                    this.mPreciseDcStateListener = null;
                }
                this.mSubId = subId;
                if (subId != -1) {
                    this.mPreciseDcStateListener = new PreciseDcStateListener();
                    this.mPreciseDcStateListener.register(AppContext.getTelephonyManagerProxy(this.mSubId));
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public class PreciseDcStateListener extends TelephonyCallback implements TelephonyCallback.PreciseDataConnectionStateListener {
        private TelephonyManagerProxy mTelephonyManagerProxy = null;

        PreciseDcStateListener() {
        }

        public void register(TelephonyManagerProxy telephonyManagerProxy) {
            this.mTelephonyManagerProxy = telephonyManagerProxy;
            if (telephonyManagerProxy != null) {
                telephonyManagerProxy.registerTelephonyCallback(AppContext.getInstance().getMainExecutor(), this);
            }
        }

        public void unregister() {
            TelephonyManagerProxy telephonyManagerProxy = this.mTelephonyManagerProxy;
            if (telephonyManagerProxy != null) {
                telephonyManagerProxy.unregisterTelephonyCallback(this);
                this.mTelephonyManagerProxy = null;
            }
        }

        @Override // android.telephony.TelephonyCallback.PreciseDataConnectionStateListener
        public void onPreciseDataConnectionStateChanged(PreciseDataConnectionState preciseDataConnectionState) {
            ImsLog.d(DcApn.this.mSlotId, "onPreciseDataConnectionStateChanged :: " + preciseDataConnectionState);
            ApnSetting apnSetting = preciseDataConnectionState.getApnSetting();
            if (apnSetting == null) {
                ImsLog.i(DcApn.this.mSlotId, "Invalid apnSetting");
                return;
            }
            int apnTypeBitmask = apnSetting.getApnTypeBitmask();
            if ((apnTypeBitmask & 64) != 0) {
                DcApn.this.sendDataConnectionState(EApnType.IMS.getType(), preciseDataConnectionState);
            }
            if ((apnTypeBitmask & 512) != 0) {
                DcApn.this.sendDataConnectionState(EApnType.EMERGENCY.getType(), preciseDataConnectionState);
            }
            if ((apnTypeBitmask & 2048) != 0) {
                DcApn.this.sendDataConnectionState(EApnType.XCAP.getType(), preciseDataConnectionState);
            }
        }
    }

    protected int getSlotId(int i) {
        return MSimUtils.getSlotId(i);
    }
}
