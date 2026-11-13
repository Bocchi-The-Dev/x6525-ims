package com.android.telephony.qns;

import android.content.Context;
import android.util.Log;
import android.util.SparseArray;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
class QnsComponents {
    private final SparseArray mCellularNetworkStatusTrackers;
    private final SparseArray mCellularQualityMonitors;
    private final Context mContext;
    private IwlanNetworkStatusTracker mIwlanNetworkStatusTracker;
    private final String mLogTag;
    private final SparseArray mQnsCallStatusTracker;
    private final SparseArray mQnsCarrierConfigManagers;
    private final SparseArray mQnsEventDispatchers;
    private final SparseArray mQnsImsManagers;
    private QnsMetrics mQnsMetrics;
    private final SparseArray mQnsProvisioningListeners;
    private final SparseArray mQnsTelephonyListeners;
    private QnsTimer mQnsTimer;
    private final List mSlotIds;
    private final SparseArray mWifiBackhaulMonitors;
    private WifiQualityMonitor mWifiQualityMonitor;

    QnsComponents(Context context) {
        this.mLogTag = QnsComponents.class.getSimpleName();
        this.mContext = context;
        this.mCellularNetworkStatusTrackers = new SparseArray();
        this.mCellularQualityMonitors = new SparseArray();
        this.mQnsImsManagers = new SparseArray();
        this.mQnsCarrierConfigManagers = new SparseArray();
        this.mQnsEventDispatchers = new SparseArray();
        this.mQnsProvisioningListeners = new SparseArray();
        this.mQnsTelephonyListeners = new SparseArray();
        this.mQnsCallStatusTracker = new SparseArray();
        this.mWifiBackhaulMonitors = new SparseArray();
        this.mSlotIds = new ArrayList();
    }

    synchronized void createQnsComponents(int i) {
        try {
            this.mSlotIds.add(Integer.valueOf(i));
            this.mQnsTelephonyListeners.put(i, new QnsTelephonyListener(this.mContext, i));
            this.mQnsImsManagers.put(i, new QnsImsManager(this.mContext, i));
            this.mCellularNetworkStatusTrackers.put(i, new CellularNetworkStatusTracker((QnsTelephonyListener) this.mQnsTelephonyListeners.get(i), i));
            this.mQnsProvisioningListeners.put(i, new QnsProvisioningListener(this.mContext, (QnsImsManager) this.mQnsImsManagers.get(i), i));
            this.mQnsEventDispatchers.put(i, new QnsEventDispatcher(this.mContext, (QnsProvisioningListener) this.mQnsProvisioningListeners.get(i), (QnsImsManager) this.mQnsImsManagers.get(i), i));
            this.mQnsCarrierConfigManagers.put(i, new QnsCarrierConfigManager(this.mContext, (QnsEventDispatcher) this.mQnsEventDispatchers.get(i), i));
            this.mCellularQualityMonitors.put(i, new CellularQualityMonitor(this.mContext, (QnsCarrierConfigManager) this.mQnsCarrierConfigManagers.get(i), (QnsTelephonyListener) this.mQnsTelephonyListeners.get(i), i));
            if (this.mQnsTimer == null) {
                this.mQnsTimer = new QnsTimer(this.mContext);
            }
            this.mQnsCallStatusTracker.put(i, new QnsCallStatusTracker((QnsTelephonyListener) this.mQnsTelephonyListeners.get(i), (QnsCarrierConfigManager) this.mQnsCarrierConfigManagers.get(i), this.mQnsTimer, i));
            this.mWifiBackhaulMonitors.put(i, new WifiBackhaulMonitor(this.mContext, (QnsCarrierConfigManager) this.mQnsCarrierConfigManagers.get(i), (QnsImsManager) this.mQnsImsManagers.get(i), this.mQnsTimer, i));
            if (this.mWifiQualityMonitor == null) {
                this.mWifiQualityMonitor = new WifiQualityMonitor(this.mContext, this.mQnsTimer);
            }
            if (this.mIwlanNetworkStatusTracker == null) {
                this.mIwlanNetworkStatusTracker = new IwlanNetworkStatusTracker(this.mContext);
            }
            this.mIwlanNetworkStatusTracker.initBySlotIndex((QnsCarrierConfigManager) this.mQnsCarrierConfigManagers.get(i), (QnsEventDispatcher) this.mQnsEventDispatchers.get(i), (QnsImsManager) this.mQnsImsManagers.get(i), (QnsTelephonyListener) this.mQnsTelephonyListeners.get(i), i);
            if (this.mQnsMetrics == null) {
                this.mQnsMetrics = new QnsMetrics(this.mContext);
            }
            Log.d(this.mLogTag, "QnsComponents created for slot " + i);
        } catch (Throwable th) {
            throw th;
        }
    }

    QnsComponents(Context context, CellularNetworkStatusTracker cellularNetworkStatusTracker, CellularQualityMonitor cellularQualityMonitor, IwlanNetworkStatusTracker iwlanNetworkStatusTracker, QnsImsManager qnsImsManager, QnsCarrierConfigManager qnsCarrierConfigManager, QnsEventDispatcher qnsEventDispatcher, QnsProvisioningListener qnsProvisioningListener, QnsTelephonyListener qnsTelephonyListener, QnsCallStatusTracker qnsCallStatusTracker, QnsTimer qnsTimer, WifiBackhaulMonitor wifiBackhaulMonitor, WifiQualityMonitor wifiQualityMonitor, QnsMetrics qnsMetrics, int i) {
        this(context);
        this.mSlotIds.add(Integer.valueOf(i));
        this.mQnsTelephonyListeners.put(i, qnsTelephonyListener);
        this.mQnsImsManagers.put(i, qnsImsManager);
        this.mCellularNetworkStatusTrackers.put(i, cellularNetworkStatusTracker);
        this.mCellularQualityMonitors.put(i, cellularQualityMonitor);
        this.mQnsCallStatusTracker.put(i, qnsCallStatusTracker);
        this.mQnsProvisioningListeners.put(i, qnsProvisioningListener);
        this.mQnsEventDispatchers.put(i, qnsEventDispatcher);
        this.mQnsCarrierConfigManagers.put(i, qnsCarrierConfigManager);
        this.mWifiBackhaulMonitors.put(i, wifiBackhaulMonitor);
        this.mWifiQualityMonitor = wifiQualityMonitor;
        this.mQnsTimer = qnsTimer;
        this.mIwlanNetworkStatusTracker = iwlanNetworkStatusTracker;
        iwlanNetworkStatusTracker.initBySlotIndex(qnsCarrierConfigManager, qnsEventDispatcher, qnsImsManager, qnsTelephonyListener, i);
        this.mQnsMetrics = qnsMetrics;
    }

    CellularNetworkStatusTracker getCellularNetworkStatusTracker(int i) {
        return (CellularNetworkStatusTracker) this.mCellularNetworkStatusTrackers.get(i);
    }

    CellularQualityMonitor getCellularQualityMonitor(int i) {
        return (CellularQualityMonitor) this.mCellularQualityMonitors.get(i);
    }

    QnsCallStatusTracker getQnsCallStatusTracker(int i) {
        return (QnsCallStatusTracker) this.mQnsCallStatusTracker.get(i);
    }

    QnsImsManager getQnsImsManager(int i) {
        return (QnsImsManager) this.mQnsImsManagers.get(i);
    }

    QnsCarrierConfigManager getQnsCarrierConfigManager(int i) {
        return (QnsCarrierConfigManager) this.mQnsCarrierConfigManagers.get(i);
    }

    QnsEventDispatcher getQnsEventDispatcher(int i) {
        return (QnsEventDispatcher) this.mQnsEventDispatchers.get(i);
    }

    QnsProvisioningListener getQnsProvisioningListener(int i) {
        return (QnsProvisioningListener) this.mQnsProvisioningListeners.get(i);
    }

    QnsTelephonyListener getQnsTelephonyListener(int i) {
        return (QnsTelephonyListener) this.mQnsTelephonyListeners.get(i);
    }

    WifiBackhaulMonitor getWifiBackhaulMonitor(int i) {
        return (WifiBackhaulMonitor) this.mWifiBackhaulMonitors.get(i);
    }

    IwlanNetworkStatusTracker getIwlanNetworkStatusTracker() {
        return this.mIwlanNetworkStatusTracker;
    }

    WifiQualityMonitor getWifiQualityMonitor() {
        return this.mWifiQualityMonitor;
    }

    QnsTimer getQnsTimer() {
        return this.mQnsTimer;
    }

    QnsMetrics getQnsMetrics() {
        return this.mQnsMetrics;
    }

    Context getContext() {
        return this.mContext;
    }

    synchronized void closeComponents(int i) {
        try {
            if (this.mSlotIds.contains(Integer.valueOf(i))) {
                this.mIwlanNetworkStatusTracker.closeBySlotIndex(i);
                if (this.mSlotIds.size() == 1) {
                    this.mIwlanNetworkStatusTracker.close();
                    this.mWifiQualityMonitor.close();
                    this.mQnsMetrics.close();
                    this.mIwlanNetworkStatusTracker = null;
                    this.mWifiQualityMonitor = null;
                    this.mQnsMetrics = null;
                }
                WifiBackhaulMonitor wifiBackhaulMonitor = (WifiBackhaulMonitor) this.mWifiBackhaulMonitors.get(i);
                if (wifiBackhaulMonitor != null) {
                    this.mWifiBackhaulMonitors.remove(i);
                    wifiBackhaulMonitor.close();
                }
                QnsCallStatusTracker qnsCallStatusTracker = (QnsCallStatusTracker) this.mQnsCallStatusTracker.get(i);
                if (qnsCallStatusTracker != null) {
                    this.mQnsCallStatusTracker.remove(i);
                    qnsCallStatusTracker.close();
                }
                if (this.mSlotIds.size() == 1) {
                    this.mQnsTimer.close();
                    this.mQnsTimer = null;
                }
                CellularQualityMonitor cellularQualityMonitor = (CellularQualityMonitor) this.mCellularQualityMonitors.get(i);
                if (cellularQualityMonitor != null) {
                    this.mCellularQualityMonitors.remove(i);
                    cellularQualityMonitor.close();
                }
                QnsCarrierConfigManager qnsCarrierConfigManager = (QnsCarrierConfigManager) this.mQnsCarrierConfigManagers.get(i);
                if (qnsCarrierConfigManager != null) {
                    this.mQnsCarrierConfigManagers.remove(i);
                    qnsCarrierConfigManager.close();
                }
                QnsEventDispatcher qnsEventDispatcher = (QnsEventDispatcher) this.mQnsEventDispatchers.get(i);
                if (qnsEventDispatcher != null) {
                    this.mQnsEventDispatchers.remove(i);
                    qnsEventDispatcher.close();
                }
                QnsProvisioningListener qnsProvisioningListener = (QnsProvisioningListener) this.mQnsProvisioningListeners.get(i);
                if (qnsProvisioningListener != null) {
                    this.mQnsProvisioningListeners.remove(i);
                    qnsProvisioningListener.close();
                }
                CellularNetworkStatusTracker cellularNetworkStatusTracker = (CellularNetworkStatusTracker) this.mCellularNetworkStatusTrackers.get(i);
                if (cellularNetworkStatusTracker != null) {
                    this.mCellularNetworkStatusTrackers.remove(i);
                    cellularNetworkStatusTracker.close();
                }
                QnsImsManager qnsImsManager = (QnsImsManager) this.mQnsImsManagers.get(i);
                if (qnsImsManager != null) {
                    this.mQnsImsManagers.remove(i);
                    qnsImsManager.close();
                }
                QnsTelephonyListener qnsTelephonyListener = (QnsTelephonyListener) this.mQnsTelephonyListeners.get(i);
                if (qnsTelephonyListener != null) {
                    this.mQnsTelephonyListeners.remove(i);
                    qnsTelephonyListener.close();
                }
                this.mSlotIds.remove(Integer.valueOf(i));
                Log.d(this.mLogTag, "QnsComponents closed for slot " + i);
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    void dump(PrintWriter printWriter) {
        IwlanNetworkStatusTracker iwlanNetworkStatusTracker = this.mIwlanNetworkStatusTracker;
        if (iwlanNetworkStatusTracker != null) {
            iwlanNetworkStatusTracker.dump(printWriter, "  ");
        }
        if (this.mIwlanNetworkStatusTracker != null) {
            this.mWifiQualityMonitor.dump(printWriter, "  ");
        }
        if (this.mIwlanNetworkStatusTracker != null) {
            this.mQnsTimer.dump(printWriter, " ");
        }
    }
}
