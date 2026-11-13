package com.android.telephony.qns;

import android.content.Context;
import android.os.Binder;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.telephony.CellSignalStrength;
import android.telephony.CellSignalStrengthGsm;
import android.telephony.CellSignalStrengthLte;
import android.telephony.CellSignalStrengthNr;
import android.telephony.CellSignalStrengthWcdma;
import android.telephony.SignalStrength;
import android.telephony.SignalStrengthUpdateRequest;
import android.telephony.SignalThresholdInfo;
import android.telephony.TelephonyCallback;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.util.SparseArray;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
class CellularQualityMonitor extends QualityMonitor {
    private QnsCarrierConfigManager mConfigManager;
    final Handler mHandler;
    private final HandlerThread mHandlerThread;
    private boolean mIsQnsListenerRegistered;
    private final QnsTelephonyListener mQnsTelephonyListener;
    private SignalStrengthUpdateRequest mSSUpdateRequest;
    private final CellularSignalStrengthListener mSignalStrengthListener;
    private final List mSignalThresholdInfoList;
    private final int mSlotIndex;
    private int mSubId;
    private final String mTag;
    private TelephonyManager mTelephonyManager;
    private final ConcurrentHashMap mThresholdMatrix;
    private HashMap mThresholdWaitTimer;
    private final HashMap mThresholdsRegistered;

    interface OnSignalStrengthListener {
        void onSignalStrengthsChanged(SignalStrength signalStrength);
    }

    private static boolean isValidThreshold(int i, int i2) {
        switch (i) {
            case 1:
                return i2 >= -113 && i2 <= -51;
            case 2:
                return i2 >= -120 && i2 <= -25;
            case 3:
                return i2 >= -140 && i2 <= -44;
            case 4:
                return i2 >= -34 && i2 <= 3;
            case 5:
                return i2 >= -20 && i2 <= 30;
            case 6:
                return i2 >= -140 && i2 <= -44;
            case 7:
                return i2 >= -43 && i2 <= 20;
            case 8:
                return i2 >= -23 && i2 <= 40;
            case 9:
                return i2 >= -24 && i2 <= 1;
            default:
                return false;
        }
    }

    CellularQualityMonitor(Context context, QnsCarrierConfigManager qnsCarrierConfigManager, QnsTelephonyListener qnsTelephonyListener, int i) {
        super(QualityMonitor.class.getSimpleName() + "-C-" + i);
        this.mThresholdMatrix = new ConcurrentHashMap();
        this.mThresholdsRegistered = new HashMap();
        this.mThresholdWaitTimer = new HashMap();
        this.mContext = context;
        this.mSlotIndex = i;
        this.mQnsTelephonyListener = qnsTelephonyListener;
        String str = CellularQualityMonitor.class.getSimpleName() + "-" + i;
        this.mTag = str;
        this.mSubId = QnsUtils.getSubId(this.mContext, i);
        this.mIsQnsListenerRegistered = false;
        this.mSignalThresholdInfoList = new ArrayList();
        HandlerThread handlerThread = new HandlerThread(str);
        this.mHandlerThread = handlerThread;
        handlerThread.start();
        CellularEventsHandler cellularEventsHandler = new CellularEventsHandler(handlerThread.getLooper());
        this.mHandler = cellularEventsHandler;
        this.mTelephonyManager = (TelephonyManager) this.mContext.getSystemService(TelephonyManager.class);
        qnsTelephonyListener.registerSubscriptionIdListener(cellularEventsHandler, 1005, null);
        TelephonyManager telephonyManager = this.mTelephonyManager;
        if (telephonyManager != null) {
            this.mTelephonyManager = telephonyManager.createForSubscriptionId(this.mSubId);
        } else {
            Log.e(str, "Failed to get Telephony Service");
        }
        this.mConfigManager = qnsCarrierConfigManager;
        CellularSignalStrengthListener cellularSignalStrengthListener = new CellularSignalStrengthListener(this.mContext.getMainExecutor());
        this.mSignalStrengthListener = cellularSignalStrengthListener;
        cellularSignalStrengthListener.setSignalStrengthListener(new OnSignalStrengthListener() { // from class: com.android.telephony.qns.CellularQualityMonitor$$ExternalSyntheticLambda0
            @Override // com.android.telephony.qns.CellularQualityMonitor.OnSignalStrengthListener
            public final void onSignalStrengthsChanged(SignalStrength signalStrength) {
                this.f$0.onSignalStrengthsChanged(signalStrength);
            }
        });
    }

    class CellularSignalStrengthListener extends TelephonyCallback implements TelephonyCallback.SignalStrengthsListener {
        private Executor mExecutor;
        private OnSignalStrengthListener mSignalStrengthListener;

        CellularSignalStrengthListener(Executor executor) {
            this.mExecutor = executor;
        }

        void setSignalStrengthListener(OnSignalStrengthListener onSignalStrengthListener) {
            this.mSignalStrengthListener = onSignalStrengthListener;
        }

        void register() {
            long jClearCallingIdentity = Binder.clearCallingIdentity();
            try {
                CellularQualityMonitor.this.mTelephonyManager.registerTelephonyCallback(this.mExecutor, this);
            } finally {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
            }
        }

        void unregister() {
            CellularQualityMonitor.this.mTelephonyManager.unregisterTelephonyCallback(this);
        }

        @Override // android.telephony.TelephonyCallback.SignalStrengthsListener
        public void onSignalStrengthsChanged(SignalStrength signalStrength) {
            if (this.mSignalStrengthListener != null) {
                Log.d(CellularQualityMonitor.this.mTag, "Signal Strength Changed : " + signalStrength);
                this.mSignalStrengthListener.onSignalStrengthsChanged(signalStrength);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSignalStrengthsChanged(SignalStrength signalStrength) {
        List<CellSignalStrength> cellSignalStrengths = signalStrength.getCellSignalStrengths();
        if (cellSignalStrengths.isEmpty()) {
            return;
        }
        Iterator<CellSignalStrength> it = cellSignalStrengths.iterator();
        while (it.hasNext()) {
            checkAndNotifySignalStrength(it.next());
        }
    }

    private void checkAndNotifySignalStrength(CellSignalStrength cellSignalStrength) {
        Log.d(this.mTag, "CellSignalStrength Changed: " + cellSignalStrength);
        for (Map.Entry entry : this.mThresholdsList.entrySet()) {
            if (((Boolean) this.mWaitingThresholds.getOrDefault(entry.getKey(), Boolean.FALSE)).booleanValue()) {
                Log.d(this.mTag, "Backhaul timer already running for the threshold");
            } else {
                ArrayList arrayList = new ArrayList();
                for (Threshold threshold : (List) entry.getValue()) {
                    int signalStrength = getSignalStrength(threshold.getAccessNetwork(), threshold.getMeasurementType(), cellSignalStrength);
                    if (signalStrength != Integer.MAX_VALUE && threshold.isMatching(signalStrength)) {
                        Threshold thresholdCopy = threshold.copy();
                        thresholdCopy.setThreshold(signalStrength);
                        arrayList.add(thresholdCopy);
                    }
                }
                if (arrayList.size() > 0) {
                    notifyThresholdChange((String) entry.getKey(), (Threshold[]) arrayList.toArray(new Threshold[0]));
                }
            }
        }
    }

    @Override // com.android.telephony.qns.QualityMonitor
    synchronized int getCurrentQuality(int i, int i2) {
        SignalStrength signalStrength = this.mTelephonyManager.getSignalStrength();
        int i3 = Integer.MAX_VALUE;
        if (signalStrength != null) {
            Iterator<CellSignalStrength> it = signalStrength.getCellSignalStrengths().iterator();
            int signalStrength2 = Integer.MAX_VALUE;
            while (it.hasNext()) {
                signalStrength2 = getSignalStrength(i, i2, it.next());
                if (signalStrength2 != Integer.MAX_VALUE) {
                    return signalStrength2;
                }
            }
            i3 = signalStrength2;
        }
        return i3;
    }

    @Override // com.android.telephony.qns.QualityMonitor
    synchronized void registerThresholdChange(ThresholdCallback thresholdCallback, int i, Threshold[] thresholdArr, int i2) {
        Log.d(this.mTag, "registerThresholdChange for netCapability= " + i);
        super.registerThresholdChange(thresholdCallback, i, thresholdArr, i2);
        updateThresholdsForNetCapability(i, i2, thresholdArr);
    }

    @Override // com.android.telephony.qns.QualityMonitor
    synchronized void unregisterThresholdChange(int i, int i2) {
        Log.d(this.mTag, "unregisterThresholdChange for netCapability= " + i);
        super.unregisterThresholdChange(i, i2);
        updateThresholdsMatrix(i, null);
        if (updateRegisteredThresholdsArray()) {
            createSignalThresholdsInfoList();
            listenRequests();
        }
    }

    @Override // com.android.telephony.qns.QualityMonitor
    synchronized void updateThresholdsForNetCapability(int i, int i2, Threshold[] thresholdArr) {
        try {
            Log.d(this.mTag, "updateThresholdsForNetCapability for netCapability= " + i);
            super.updateThresholdsForNetCapability(i, i2, thresholdArr);
            if (thresholdArr != null && thresholdArr.length > 0 && !validateThresholdList(thresholdArr)) {
                throw new IllegalStateException("Thresholds are not in valid range.");
            }
            updateThresholdsMatrix(i, thresholdArr);
            if (updateRegisteredThresholdsArray()) {
                createSignalThresholdsInfoList();
                listenRequests();
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    protected void notifyThresholdChange(String str, Threshold[] thresholdArr) {
        IThresholdListener iThresholdListener = (IThresholdListener) this.mThresholdCallbackMap.get(str);
        Log.d(this.mTag, "Notify Threshold Change to listener = " + iThresholdListener);
        if (iThresholdListener != null) {
            iThresholdListener.onCellularThresholdChanged(thresholdArr);
        }
    }

    private void createSignalThresholdsInfoList() {
        this.mSignalThresholdInfoList.clear();
        for (Map.Entry entry : this.mThresholdsRegistered.entrySet()) {
            if (((int[]) entry.getValue()).length != 0) {
                int i = Integer.parseInt(((String) entry.getKey()).split("_")[0]);
                int i2 = Integer.parseInt(((String) entry.getKey()).split("_")[1]);
                SignalThresholdInfo.Builder thresholds = new SignalThresholdInfo.Builder().setRadioAccessNetworkType(i).setSignalMeasurementType(i2).setThresholds((int[]) entry.getValue());
                int iIntValue = ((Integer) this.mThresholdWaitTimer.getOrDefault(entry.getKey(), -1)).intValue();
                if (iIntValue > 0) {
                    thresholds.setHysteresisMs(iIntValue);
                }
                thresholds.setHysteresisDb(this.mConfigManager.getWwanHysteresisDbLevel(i, i2));
                this.mSignalThresholdInfoList.add(thresholds.build());
                Log.d(this.mTag, "Updated SignalThresholdInfo List: " + this.mSignalThresholdInfoList);
            }
        }
    }

    private boolean updateRegisteredThresholdsArray() {
        boolean z = false;
        for (Map.Entry entry : this.mThresholdMatrix.entrySet()) {
            SparseArray sparseArray = (SparseArray) this.mThresholdMatrix.getOrDefault(entry.getKey(), new SparseArray());
            HashSet hashSet = new HashSet();
            int i = 0;
            for (int i2 = 0; i2 < sparseArray.size() && i <= 4; i2++) {
                for (Integer num : (List) sparseArray.get(sparseArray.keyAt(i2), new ArrayList())) {
                    num.intValue();
                    if (hashSet.add(num)) {
                        i++;
                    }
                    if (i >= 4) {
                        break;
                    }
                }
            }
            int[] iArr = new int[hashSet.size()];
            Iterator it = hashSet.iterator();
            int i3 = 0;
            while (it.hasNext()) {
                iArr[i3] = ((Integer) it.next()).intValue();
                i3++;
            }
            Arrays.sort(iArr);
            int[] iArr2 = (int[]) this.mThresholdsRegistered.get(entry.getKey());
            Log.d(this.mTag, "For measurement type= " + ((String) entry.getKey()) + " old Threshold= " + Arrays.toString(iArr2) + " new Threshold= " + Arrays.toString(iArr));
            if (!Arrays.equals(iArr, iArr2)) {
                this.mThresholdsRegistered.put((String) entry.getKey(), iArr);
                z = true;
            }
        }
        return z;
    }

    private void updateThresholdsMatrix(int i, Threshold[] thresholdArr) {
        Log.d(this.mTag, "Current threshold matrix: " + this.mThresholdMatrix);
        Iterator it = this.mThresholdMatrix.entrySet().iterator();
        while (it.hasNext()) {
            SparseArray sparseArray = (SparseArray) this.mThresholdMatrix.get(((Map.Entry) it.next()).getKey());
            if (sparseArray != null) {
                sparseArray.remove(i);
            }
        }
        if (thresholdArr == null || thresholdArr.length == 0) {
            return;
        }
        for (Threshold threshold : thresholdArr) {
            String str = threshold.getAccessNetwork() + "_" + threshold.getMeasurementType();
            SparseArray sparseArray2 = (SparseArray) this.mThresholdMatrix.getOrDefault(str, new SparseArray());
            List list = (List) sparseArray2.get(i, new ArrayList());
            list.add(Integer.valueOf(threshold.getThreshold()));
            sparseArray2.put(i, list);
            this.mThresholdMatrix.put(str, sparseArray2);
            this.mThresholdWaitTimer.put(str, Integer.valueOf(threshold.getWaitTime()));
        }
        Log.d(this.mTag, "updated thresholds matrix: " + this.mThresholdMatrix);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void clearOldRequests() {
        try {
            if (this.mSSUpdateRequest != null) {
                Log.d(this.mTag, "Clearing request: " + this.mSSUpdateRequest);
                this.mTelephonyManager.clearSignalStrengthUpdateRequest(this.mSSUpdateRequest);
                this.mSSUpdateRequest = null;
            }
            this.mSignalStrengthListener.unregister();
        } catch (Throwable th) {
            throw th;
        }
    }

    private void listenRequests() {
        clearOldRequests();
        if (this.mSignalThresholdInfoList.size() > 0) {
            SignalStrengthUpdateRequest signalStrengthUpdateRequestBuild = new SignalStrengthUpdateRequest.Builder().setSignalThresholdInfos(this.mSignalThresholdInfoList).setReportingRequestedWhileIdle(true).build();
            this.mSSUpdateRequest = signalStrengthUpdateRequestBuild;
            this.mTelephonyManager.setSignalStrengthUpdateRequest(signalStrengthUpdateRequestBuild);
            Log.d(this.mTag, "Listening to request: " + this.mSSUpdateRequest);
            this.mSignalStrengthListener.register();
            if (this.mIsQnsListenerRegistered) {
                return;
            }
            this.mQnsTelephonyListener.registerQnsTelephonyInfoChanged(4, this.mHandler, 1001, null, false);
            this.mIsQnsListenerRegistered = true;
            return;
        }
        Log.d(this.mTag, "No requests are pending to listen");
        this.mQnsTelephonyListener.unregisterQnsTelephonyInfoChanged(4, this.mHandler);
        this.mIsQnsListenerRegistered = false;
    }

    private int getSignalStrength(int i, int i2, CellSignalStrength cellSignalStrength) {
        switch (i2) {
            case 1:
                if (i == 1 && (cellSignalStrength instanceof CellSignalStrengthGsm)) {
                    return ((CellSignalStrengthGsm) cellSignalStrength).getRssi();
                }
                return Integer.MAX_VALUE;
            case 2:
                if (i == 2 && (cellSignalStrength instanceof CellSignalStrengthWcdma)) {
                    return ((CellSignalStrengthWcdma) cellSignalStrength).getDbm();
                }
                return Integer.MAX_VALUE;
            case 3:
                if (i == 3 && (cellSignalStrength instanceof CellSignalStrengthLte)) {
                    return ((CellSignalStrengthLte) cellSignalStrength).getRsrp();
                }
                return Integer.MAX_VALUE;
            case 4:
                if (i == 3 && (cellSignalStrength instanceof CellSignalStrengthLte)) {
                    return ((CellSignalStrengthLte) cellSignalStrength).getRsrq();
                }
                return Integer.MAX_VALUE;
            case 5:
                if (i == 3 && (cellSignalStrength instanceof CellSignalStrengthLte)) {
                    return ((CellSignalStrengthLte) cellSignalStrength).getRssnr();
                }
                return Integer.MAX_VALUE;
            case 6:
                if (i == 6 && (cellSignalStrength instanceof CellSignalStrengthNr)) {
                    return ((CellSignalStrengthNr) cellSignalStrength).getSsRsrp();
                }
                return Integer.MAX_VALUE;
            case 7:
                if (i == 6 && (cellSignalStrength instanceof CellSignalStrengthNr)) {
                    return ((CellSignalStrengthNr) cellSignalStrength).getSsRsrq();
                }
                return Integer.MAX_VALUE;
            case 8:
                if (i == 6 && (cellSignalStrength instanceof CellSignalStrengthNr)) {
                    return ((CellSignalStrengthNr) cellSignalStrength).getSsSinr();
                }
                return Integer.MAX_VALUE;
            case 9:
                if (i == 2 && (cellSignalStrength instanceof CellSignalStrengthWcdma)) {
                    return ((CellSignalStrengthWcdma) cellSignalStrength).getEcNo();
                }
                return Integer.MAX_VALUE;
            default:
                Log.d(this.mTag, "measurement type = " + i2 + " not handled.");
                return Integer.MAX_VALUE;
        }
    }

    private boolean validateThresholdList(Threshold[] thresholdArr) {
        for (Threshold threshold : thresholdArr) {
            if (!isValidThreshold(threshold.getMeasurementType(), threshold.getThreshold())) {
                return false;
            }
        }
        return true;
    }

    List getSignalThresholdInfo() {
        return this.mSignalThresholdInfoList;
    }

    class CellularEventsHandler extends Handler {
        QnsTelephonyListener.QnsTelephonyInfo mLastQnsTelephonyInfo;

        CellularEventsHandler(Looper looper) {
            super(looper);
            this.mLastQnsTelephonyInfo = null;
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            Log.d(CellularQualityMonitor.this.mTag, "handleMessage what = " + message.what);
            int i = message.what;
            if (i == 1001) {
                QnsAsyncResult qnsAsyncResult = (QnsAsyncResult) message.obj;
                if (qnsAsyncResult.mException == null) {
                    Object obj = qnsAsyncResult.mResult;
                    if (obj instanceof QnsTelephonyListener.QnsTelephonyInfo) {
                        onQnsTelephonyInfoChanged((QnsTelephonyListener.QnsTelephonyInfo) obj);
                        return;
                    }
                    return;
                }
                return;
            }
            if (i == 1005) {
                int iIntValue = ((Integer) ((QnsAsyncResult) message.obj).mResult).intValue();
                CellularQualityMonitor.this.clearOldRequests();
                CellularQualityMonitor.this.mSubId = iIntValue;
                CellularQualityMonitor cellularQualityMonitor = CellularQualityMonitor.this;
                cellularQualityMonitor.mTelephonyManager = ((TelephonyManager) cellularQualityMonitor.mContext.getSystemService(TelephonyManager.class)).createForSubscriptionId(CellularQualityMonitor.this.mSubId);
                return;
            }
            Log.d(CellularQualityMonitor.this.mTag, "Not Handled !");
        }

        private void onQnsTelephonyInfoChanged(QnsTelephonyListener.QnsTelephonyInfo qnsTelephonyInfo) {
            QnsTelephonyListener.QnsTelephonyInfo qnsTelephonyInfo2 = this.mLastQnsTelephonyInfo;
            if (qnsTelephonyInfo2 != null && qnsTelephonyInfo2.getDataNetworkType() == qnsTelephonyInfo.getDataNetworkType() && this.mLastQnsTelephonyInfo.getDataRegState() == qnsTelephonyInfo.getDataRegState() && this.mLastQnsTelephonyInfo.isCellularAvailable() == qnsTelephonyInfo.isCellularAvailable()) {
                return;
            }
            if (!qnsTelephonyInfo.isCellularAvailable()) {
                CellularQualityMonitor.this.clearOldRequests();
            }
            this.mLastQnsTelephonyInfo = qnsTelephonyInfo;
        }
    }

    public void close() {
        this.mQnsTelephonyListener.unregisterSubscriptionIdChanged(this.mHandler);
        clearOldRequests();
        this.mSignalThresholdInfoList.clear();
        this.mIsQnsListenerRegistered = false;
        HandlerThread handlerThread = this.mHandlerThread;
        if (handlerThread != null) {
            handlerThread.quit();
        }
    }

    @Override // com.android.telephony.qns.QualityMonitor
    void dump(PrintWriter printWriter, String str) {
        printWriter.println(str + "------------------------------");
        printWriter.println(str + "CellularQualityMonitor[" + this.mSlotIndex + "]:");
        StringBuilder sb = new StringBuilder();
        sb.append(str);
        sb.append("mSubId=");
        sb.append(this.mSubId);
        printWriter.println(sb.toString());
        super.dump(printWriter, str);
        printWriter.println(str + "mIsQnsListenerRegistered=" + this.mIsQnsListenerRegistered);
        printWriter.println(str + "mSignalThresholdInfoList=" + this.mSignalThresholdInfoList);
        printWriter.println(str + "mSSUpdateRequest=" + this.mSSUpdateRequest);
        printWriter.println(str + "mThresholdMatrix=" + this.mThresholdMatrix);
        printWriter.println(str + "mThresholdsRegistered=" + this.mThresholdsRegistered);
        printWriter.println(str + "mThresholdWaitTimer=" + this.mThresholdWaitTimer);
    }
}
