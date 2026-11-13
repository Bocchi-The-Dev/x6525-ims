package com.android.imsstack.core.agents;

import android.net.LinkProperties;
import android.net.Network;
import android.net.QosCallback;
import android.net.QosCallbackException;
import android.net.QosSession;
import android.net.QosSessionAttributes;
import android.net.QosSocketInfo;
import android.telephony.data.EpsBearerQosSessionAttributes;
import android.telephony.data.NrQosSessionAttributes;
import android.util.Pair;
import android.util.SparseArray;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.core.agents.dcm.DcFactory;
import com.android.imsstack.core.agents.dcmif.EApnType;
import com.android.imsstack.core.agents.dcmif.IDcApn;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.ImsUtils;
import java.io.IOException;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class QosAgent {
    private ImsQosCallback mCallback;
    private final int mSlotId;
    private final SparseArray mSockets = new SparseArray(10);

    public interface ImsQosCallback {
        void onNotifyQosConnectionAvailable(InetSocketAddress inetSocketAddress);

        void onNotifyQosConnectionLost(InetSocketAddress inetSocketAddress);
    }

    class QosSocket extends QosCallback {
        public DatagramSocket mSocket;

        QosSocket(DatagramSocket datagramSocket) {
            this.mSocket = datagramSocket;
        }

        public void close() {
            DatagramSocket datagramSocket = this.mSocket;
            if (datagramSocket != null) {
                datagramSocket.close();
                this.mSocket = null;
            }
        }

        public void onError(QosCallbackException qosCallbackException) {
            ImsLog.d(this, QosAgent.this.mSlotId, "onError: " + qosCallbackException.toString());
        }

        public void onQosSessionAvailable(QosSession qosSession, QosSessionAttributes qosSessionAttributes) {
            int qosIdentifier;
            ImsLog.d(this, QosAgent.this.mSlotId, "onQosSessionAvailable - QosSession: " + qosSession + ", QosSessionAttributes: " + qosSessionAttributes);
            if (qosSession.getSessionType() == 1) {
                EpsBearerQosSessionAttributes epsBearerQosSessionAttributes = (EpsBearerQosSessionAttributes) qosSessionAttributes;
                qosIdentifier = epsBearerQosSessionAttributes.getQosIdentifier();
                ImsLog.d(this, QosAgent.this.mSlotId, "EpsBearerQosSessionAttributes - qci: " + qosIdentifier + ", MAXUplink: " + epsBearerQosSessionAttributes.getMaxUplinkBitRateKbps() + ", MAXDownlink: " + epsBearerQosSessionAttributes.getMaxDownlinkBitRateKbps() + ", gbrUplink: " + epsBearerQosSessionAttributes.getGuaranteedUplinkBitRateKbps() + ", gbrDownlink: " + epsBearerQosSessionAttributes.getGuaranteedDownlinkBitRateKbps());
            } else if (qosSession.getSessionType() == 2) {
                NrQosSessionAttributes nrQosSessionAttributes = (NrQosSessionAttributes) qosSessionAttributes;
                qosIdentifier = nrQosSessionAttributes.getQosIdentifier();
                ImsLog.d(this, QosAgent.this.mSlotId, "NrQosSessionAttributes - qci: " + qosIdentifier + ", MAXUplink: " + nrQosSessionAttributes.getMaxUplinkBitRateKbps() + ", MAXDownlink: " + nrQosSessionAttributes.getMaxDownlinkBitRateKbps() + ", gbrUplink: " + nrQosSessionAttributes.getGuaranteedUplinkBitRateKbps() + ", gbrDownlink: " + nrQosSessionAttributes.getGuaranteedDownlinkBitRateKbps());
            } else {
                qosIdentifier = 0;
            }
            if (qosIdentifier == 0) {
                ImsLog.d(this, QosAgent.this.mSlotId, "Invalid QCI value");
            } else {
                QosAgent.this.notifyQosConnectionAvailable((InetSocketAddress) this.mSocket.getRemoteSocketAddress());
            }
        }

        public void onQosSessionLost(QosSession qosSession) {
            ImsLog.d(this, QosAgent.this.mSlotId, "onQosSessionLost - QosSession: " + qosSession);
            QosAgent.this.notifyQosConnectionLost((InetSocketAddress) this.mSocket.getRemoteSocketAddress());
        }
    }

    public QosAgent(int i) {
        this.mSlotId = i;
    }

    public void setCallback(ImsQosCallback imsQosCallback) {
        this.mCallback = imsQosCallback;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyQosConnectionAvailable(InetSocketAddress inetSocketAddress) {
        this.mCallback.onNotifyQosConnectionAvailable(inetSocketAddress);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyQosConnectionLost(InetSocketAddress inetSocketAddress) {
        this.mCallback.onNotifyQosConnectionLost(inetSocketAddress);
    }

    public Pair createQosConnection(String str, int i) {
        InetAddress inetAddressCreateInetAddress = createInetAddress(str);
        Network networkForIpAddress = getNetworkForIpAddress(inetAddressCreateInetAddress);
        ImsLog.d(this, this.mSlotId, "createQosConnection without remote address");
        if (networkForIpAddress == null) {
            return null;
        }
        DatagramSocket datagramSocketCreateDatagramSocket = createDatagramSocket(networkForIpAddress, inetAddressCreateInetAddress, i);
        DatagramSocket datagramSocketCreateDatagramSocket2 = createDatagramSocket(networkForIpAddress, inetAddressCreateInetAddress, i + 1);
        if (datagramSocketCreateDatagramSocket == null || datagramSocketCreateDatagramSocket2 == null) {
            return null;
        }
        return new Pair(datagramSocketCreateDatagramSocket, datagramSocketCreateDatagramSocket2);
    }

    public boolean updateQosConnection(DatagramSocket datagramSocket, DatagramSocket datagramSocket2, String str, int i, boolean z) {
        if (datagramSocket == null || datagramSocket2 == null || str.isEmpty() || i <= 0) {
            ImsLog.e(this, this.mSlotId, "updateQosConnection - Sockets are null or invalid remote address");
            return false;
        }
        if (z) {
            removeQosConnection(datagramSocket, datagramSocket2, false);
        }
        InetAddress inetAddressCreateInetAddress = createInetAddress(str);
        if (inetAddressCreateInetAddress == null) {
            ImsLog.e(this, this.mSlotId, "updateQosConnection - Remote address not found; rtpSocket: " + datagramSocket + " remotePort: " + i);
            return false;
        }
        Network networkForIpAddress = getNetworkForIpAddress(datagramSocket.getLocalAddress());
        int i2 = this.mSlotId;
        if (networkForIpAddress == null) {
            ImsLog.e(this, i2, "updateQosConnection - Network not found; rtpSocket: " + datagramSocket + " remotePort: " + i);
            return false;
        }
        ImsLog.d(this, i2, "updateQosConnection - rtpSocket: " + datagramSocket + " remotePort: " + i);
        datagramSocket.connect(inetAddressCreateInetAddress, i);
        datagramSocket2.connect(inetAddressCreateInetAddress, i + 1);
        QosSocket qosSocket = new QosSocket(datagramSocket);
        this.mSockets.put(i, qosSocket);
        registerQosCallback(networkForIpAddress, datagramSocket, qosSocket);
        return true;
    }

    public void destroyQosConnection(DatagramSocket datagramSocket, DatagramSocket datagramSocket2) {
        if (datagramSocket2 != null) {
            ImsUtils.closeQuietly(datagramSocket2);
        }
        if (datagramSocket != null) {
            removeQosConnection(datagramSocket, datagramSocket2, true);
            ImsUtils.closeQuietly(datagramSocket);
        }
    }

    private void removeQosConnection(DatagramSocket datagramSocket, DatagramSocket datagramSocket2, boolean z) {
        if (datagramSocket != null) {
            int port = datagramSocket.getPort();
            QosSocket qosSocket = (QosSocket) this.mSockets.get(port);
            if (qosSocket != null) {
                unregisterQosCallback(qosSocket);
                this.mSockets.remove(port);
                int i = this.mSlotId;
                if (z) {
                    ImsLog.d(this, i, "removeQosConnection - QosSocket closed");
                    qosSocket.close();
                    return;
                }
                ImsLog.d(this, i, "removeQosConnection - disconnect; rtpSocket: " + datagramSocket + " remotePort: " + port);
                datagramSocket.disconnect();
                datagramSocket2.disconnect();
                return;
            }
            ImsLog.d(this, this.mSlotId, "removeQosConnection - QosSocket for remotePort: " + port + "is not found");
        }
    }

    private DatagramSocket createDatagramSocket(Network network, InetAddress inetAddress, int i) {
        DatagramSocket datagramSocket;
        ImsLog.d(this, this.mSlotId, "createDatagramSocket - ipAddr=" + inetAddress + ", port=" + i);
        try {
            datagramSocket = new DatagramSocket((SocketAddress) null);
            try {
                datagramSocket.setReuseAddress(true);
                datagramSocket.bind(new InetSocketAddress(inetAddress, i));
                network.bindSocket(datagramSocket);
                return datagramSocket;
            } catch (IOException e) {
                e = e;
                ImsLog.e(this, this.mSlotId, "createDatagramSocket: " + e.toString());
                if (datagramSocket == null) {
                    return datagramSocket;
                }
                datagramSocket.close();
                return null;
            }
        } catch (IOException e2) {
            e = e2;
            datagramSocket = null;
        }
    }

    private Network getNetworkForIpAddress(InetAddress inetAddress) {
        SystemServiceProxy.ConnectivityManagerProxy connectivityManagerProxy = getConnectivityManagerProxy();
        List<Network> allNetworks = getAllNetworks(this.mSlotId);
        if (allNetworks.isEmpty()) {
            ImsLog.w(this, this.mSlotId, "No networks");
            return null;
        }
        for (Network network : allNetworks) {
            LinkProperties linkProperties = connectivityManagerProxy.getLinkProperties(network);
            if (linkProperties != null) {
                Iterator it = linkProperties.getAddresses().iterator();
                while (it.hasNext()) {
                    if (inetAddress.equals((InetAddress) it.next())) {
                        return network;
                    }
                }
            }
        }
        return null;
    }

    private void registerQosCallback(Network network, DatagramSocket datagramSocket, QosCallback qosCallback) {
        SystemServiceProxy.ConnectivityManagerProxy connectivityManagerProxy = getConnectivityManagerProxy();
        ImsLog.d(this, this.mSlotId, "registerQosCallback: " + qosCallback);
        try {
            connectivityManagerProxy.registerQosCallback(new QosSocketInfo(network, datagramSocket), AppContext.getInstance().getMainExecutor(), qosCallback);
        } catch (Throwable th) {
            ImsLog.e(this, this.mSlotId, "registerQosCallback: " + th.toString());
        }
    }

    private void unregisterQosCallback(QosCallback qosCallback) {
        SystemServiceProxy.ConnectivityManagerProxy connectivityManagerProxy = getConnectivityManagerProxy();
        ImsLog.d(this, this.mSlotId, "unregisterQosCallback: " + qosCallback);
        try {
            connectivityManagerProxy.unregisterQosCallback(qosCallback);
        } catch (Throwable th) {
            ImsLog.e(this, this.mSlotId, "unregisterQosCallback: " + th.toString());
        }
    }

    private static InetAddress createInetAddress(String str) {
        try {
            return InetAddress.getByName(str);
        } catch (IOException e) {
            ImsLog.e((Object) null, "getByName: " + e);
            return null;
        }
    }

    private static List getAllNetworks(int i) {
        ArrayList arrayList = new ArrayList();
        IDcApn iDcApn = (IDcApn) DcFactory.getDcAgent(IDcApn.class, i);
        if (iDcApn != null) {
            Network networkByCapability = iDcApn.getNetworkByCapability(EApnType.IMS.getType());
            if (networkByCapability != null) {
                arrayList.add(networkByCapability);
            }
            Network networkByCapability2 = iDcApn.getNetworkByCapability(EApnType.EMERGENCY.getType());
            if (networkByCapability2 != null) {
                arrayList.add(networkByCapability2);
            }
        }
        WifiInterface wifiInterface = (WifiInterface) AgentFactory.getInstance().getAgent(WifiInterface.class);
        if (wifiInterface != null && wifiInterface.isWifiConnected()) {
            arrayList.add(wifiInterface.getNetwork());
        }
        return arrayList;
    }

    private static SystemServiceProxy.ConnectivityManagerProxy getConnectivityManagerProxy() {
        return (SystemServiceProxy.ConnectivityManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.ConnectivityManagerProxy.class);
    }
}
