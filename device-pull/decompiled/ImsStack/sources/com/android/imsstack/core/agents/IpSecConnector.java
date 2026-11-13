package com.android.imsstack.core.agents;

import android.net.IpSecAlgorithm;
import android.net.IpSecManager;
import android.net.IpSecTransform;
import android.util.SparseArray;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.system.IpSecSaParameter;
import com.android.imsstack.system.IpSecSaPolicy;
import com.android.imsstack.util.ImsLog;
import java.io.FileDescriptor;
import java.net.InetAddress;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class IpSecConnector {
    private final IpSecSaParameter mParam;
    private IpSecAlgorithm mEncryptionAlgorithm = null;
    private IpSecAlgorithm mIntegrityAlgorithm = null;
    private boolean mRemoved = false;
    private final SparseArray mTransforms = new SparseArray(4);

    public IpSecConnector(IpSecSaParameter ipSecSaParameter) {
        this.mParam = ipSecSaParameter;
    }

    public boolean applySa(int i, int i2, FileDescriptor fileDescriptor) {
        logd(this, "applySa - spi=" + i + ", intFd=" + i2);
        Transform transform = (Transform) this.mTransforms.get(i);
        if (transform == null) {
            loge(this, "Transform is not found");
            return false;
        }
        IpSecSaPolicy policy = this.mParam.getPolicy(i);
        if (policy == null) {
            loge(this, "Policy is not found");
            return false;
        }
        SystemServiceProxy.IpSecManagerProxy ipSecManagerProxy = getIpSecManagerProxy();
        if (policy.getMode() == 0) {
            try {
                ipSecManagerProxy.applyTransportModeTransform(fileDescriptor, policy.getDirection() == 0 ? 0 : 1, transform.getIpSecTransform());
            } catch (IllegalArgumentException | IllegalStateException | UnsupportedOperationException e) {
                loge(this, "applyTransportMode - " + e.toString());
                return false;
            } catch (Throwable th) {
                loge(this, "applyTransportMode - " + th.toString());
                return false;
            }
        } else {
            policy.getMode();
        }
        transform.addSocket(i2, fileDescriptor);
        return true;
    }

    public void removeSa(int i, int i2, FileDescriptor fileDescriptor) {
        logd(this, "removeSa - spi=" + i + ", intFd=" + i2);
        Transform transform = (Transform) this.mTransforms.get(i);
        if (transform == null) {
            loge(this, "Transform is not found");
            return;
        }
        if (!transform.removeSocket(i2)) {
            logi(this, "SA is already removed - spi=" + i + ", intFd=" + i2);
            return;
        }
        if (this.mParam.getPolicy(i) == null) {
            loge(this, "Policy is not found");
        }
    }

    public void close() {
        int i = 0;
        while (true) {
            int size = this.mTransforms.size();
            SparseArray sparseArray = this.mTransforms;
            if (i < size) {
                Transform transform = (Transform) sparseArray.valueAt(i);
                SparseArray sockets = transform.getSockets();
                if (sockets.size() > 0) {
                    logi(this, "Sockets exist on close.");
                    for (int i2 = 0; i2 < sockets.size(); i2++) {
                        removeSa(transform.getSecurityParameterIndex().getSpi(), sockets.keyAt(i2), (FileDescriptor) sockets.valueAt(i2));
                    }
                }
                transform.close();
                i++;
            } else {
                sparseArray.clear();
                this.mEncryptionAlgorithm = null;
                this.mIntegrityAlgorithm = null;
                return;
            }
        }
    }

    public IpSecSaParameter getSaParameter() {
        return this.mParam;
    }

    public boolean init() {
        if (this.mParam.getEncryptionAlgorithm() == 2) {
            this.mEncryptionAlgorithm = null;
        } else {
            IpSecAlgorithm ipSecAlgorithmCreateEncryptionAlgorithm = createEncryptionAlgorithm(this.mParam);
            this.mEncryptionAlgorithm = ipSecAlgorithmCreateEncryptionAlgorithm;
            if (ipSecAlgorithmCreateEncryptionAlgorithm == null) {
                loge(this, "EncryptionAlgorithm is null");
                return false;
            }
        }
        IpSecAlgorithm ipSecAlgorithmCreateIntegrityAlgorithm = createIntegrityAlgorithm(this.mParam);
        this.mIntegrityAlgorithm = ipSecAlgorithmCreateIntegrityAlgorithm;
        if (ipSecAlgorithmCreateIntegrityAlgorithm == null) {
            loge(this, "IntegrityAlgorithm is null");
            return false;
        }
        List policys = this.mParam.getPolicys();
        for (int i = 0; i < policys.size(); i++) {
            IpSecSaPolicy ipSecSaPolicy = (IpSecSaPolicy) policys.get(i);
            int spi = ipSecSaPolicy.getSpi();
            if (this.mTransforms.get(spi) != null) {
                logd(this, "Duplicate SA policy for a different transport - ignored.");
            } else {
                Transform transform = new Transform();
                if (!transform.create(ipSecSaPolicy, this.mIntegrityAlgorithm, this.mEncryptionAlgorithm)) {
                    close();
                    return false;
                }
                this.mTransforms.put(spi, transform);
            }
        }
        return true;
    }

    public boolean isAllSocketsDetached() {
        for (int i = 0; i < this.mTransforms.size(); i++) {
            if (((Transform) this.mTransforms.valueAt(i)).getSockets().size() > 0) {
                return false;
            }
        }
        return true;
    }

    public boolean isRemoved() {
        return this.mRemoved;
    }

    public void markAsRemoved() {
        this.mRemoved = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static SystemServiceProxy.IpSecManagerProxy getIpSecManagerProxy() {
        return (SystemServiceProxy.IpSecManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.IpSecManagerProxy.class);
    }

    private static IpSecAlgorithm createEncryptionAlgorithm(IpSecSaParameter ipSecSaParameter) {
        int encryptionAlgorithm = ipSecSaParameter.getEncryptionAlgorithm();
        byte[] ck = ipSecSaParameter.getCk();
        String str = encryptionAlgorithm == 1 ? "cbc(aes)" : null;
        if (str == null) {
            return null;
        }
        return new IpSecAlgorithm(str, ck, 0);
    }

    private static IpSecAlgorithm createIntegrityAlgorithm(IpSecSaParameter ipSecSaParameter) {
        String str;
        int integrityAlgorithm = ipSecSaParameter.getIntegrityAlgorithm();
        byte[] ik = ipSecSaParameter.getIk();
        if (integrityAlgorithm == 0) {
            str = "hmac(md5)";
        } else {
            str = integrityAlgorithm == 1 ? "hmac(sha1)" : null;
        }
        if (str == null) {
            return null;
        }
        return new IpSecAlgorithm(str, ik, 96);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logd(Object obj, String str) {
        ImsLog.d(obj, "IpSec: " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void loge(Object obj, String str) {
        ImsLog.e(obj, "IpSec: " + str);
    }

    private static void logi(Object obj, String str) {
        ImsLog.i(obj, "IpSec: " + str);
    }

    class Transform {
        private final SparseArray mSockets = new SparseArray(2);
        private IpSecManager.SecurityParameterIndex mSpi;
        private IpSecTransform mTransform;

        public IpSecTransform getIpSecTransform() {
            return this.mTransform;
        }

        public IpSecManager.SecurityParameterIndex getSecurityParameterIndex() {
            return this.mSpi;
        }

        public void close() {
            IpSecConnector.logd(this, "Sockets=" + this.mSockets.size());
            try {
                IpSecTransform ipSecTransform = this.mTransform;
                if (ipSecTransform != null) {
                    ipSecTransform.close();
                    this.mTransform = null;
                }
                IpSecManager.SecurityParameterIndex securityParameterIndex = this.mSpi;
                if (securityParameterIndex != null) {
                    securityParameterIndex.close();
                    this.mSpi = null;
                }
            } catch (Throwable th) {
                IpSecConnector.loge(this, "close - " + th.toString());
            }
        }

        public boolean create(IpSecSaPolicy ipSecSaPolicy, IpSecAlgorithm ipSecAlgorithm, IpSecAlgorithm ipSecAlgorithm2) {
            SystemServiceProxy.IpSecManagerProxy ipSecManagerProxy = IpSecConnector.getIpSecManagerProxy();
            if (this.mSpi == null) {
                try {
                    this.mSpi = ipSecManagerProxy.allocateSecurityParameterIndex(InetAddress.getByName(ipSecSaPolicy.getRemoteIp()), ipSecSaPolicy.getSpi());
                } catch (IpSecManager.ResourceUnavailableException | IpSecManager.SpiUnavailableException e) {
                    IpSecConnector.loge(this, "Allocating SPI failed - " + e.toString());
                    return false;
                } catch (Throwable th) {
                    IpSecConnector.loge(this, "Error - " + th.toString());
                    return false;
                }
            }
            if (this.mTransform == null) {
                try {
                    InetAddress byName = InetAddress.getByName(ipSecSaPolicy.getLocalIp());
                    IpSecTransform.Builder builder = new IpSecTransform.Builder(AppContext.getInstance());
                    builder.setAuthentication(ipSecAlgorithm);
                    if (ipSecAlgorithm2 != null) {
                        builder.setEncryption(ipSecAlgorithm2);
                    }
                    if (ipSecSaPolicy.getMode() == 0) {
                        this.mTransform = builder.buildTransportModeTransform(byName, this.mSpi);
                    } else if (ipSecSaPolicy.getMode() == 1) {
                        IpSecConnector.logd(this, "Invalid argument - unsupported mode (tunnel)");
                        close();
                        return false;
                    }
                } catch (Throwable th2) {
                    IpSecConnector.loge(this, "Error - " + th2.toString());
                    close();
                    return false;
                }
            }
            return true;
        }

        public SparseArray getSockets() {
            return this.mSockets;
        }

        public void addSocket(int i, FileDescriptor fileDescriptor) {
            this.mSockets.put(i, fileDescriptor);
        }

        public boolean removeSocket(int i) {
            if (!this.mSockets.contains(i)) {
                return false;
            }
            this.mSockets.remove(i);
            return true;
        }
    }
}
