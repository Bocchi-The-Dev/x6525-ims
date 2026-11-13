package com.android.imsstack.core.agents;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.telephony.CellIdentityGsm;
import android.telephony.CellIdentityLte;
import android.telephony.CellIdentityNr;
import android.telephony.CellIdentityWcdma;
import android.telephony.CellInfo;
import android.telephony.CellInfoGsm;
import android.telephony.CellInfoLte;
import android.telephony.CellInfoNr;
import android.telephony.CellInfoWcdma;
import android.telephony.TelephonyCallback;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.ArrayMap;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.ImsPrivateProperties;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.TelephonyManagerProxy;
import com.android.imsstack.core.CapabilityConfigs;
import com.android.imsstack.core.agents.dcm.DcFactory;
import com.android.imsstack.core.agents.dcm.DcUtils;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.Log;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/* JADX INFO: loaded from: classes.dex */
public class CellInfoAgent implements CellInfoInterface {
    private static final Map ACCESS_NETWORK_TYPE_TO_TELEPHONY_NETWORK_TYPE;
    protected static final int ANI_INDEX_CELL_INFO_AGE = 2;
    protected static final int ANI_INDEX_NETWORK_TYPE = 0;
    protected static final int ANI_INDEX_UTC_TIME_FORMAT = 1;
    private int mCellInfoCacheExpirationDuration;
    private TelephonyManager.CellInfoCallback mCellInfoCallback;
    private final CellInfoHandler mCellInfoHandler;
    private CellInfoListener mCellInfoListener;
    private final ArrayMap mCellInfoPerAccessNetworkType;
    private IDcNetWatcher.Listener mNetWatcherListener;
    private final ImsCellInfo mRecentCellInfo;
    private final int mSlotId;
    private boolean mTimeOffsetEnabledForUtcTimeFormat;
    private final ConfigInterface.Listener mConfigListener = new ConfigInterface.Listener() { // from class: com.android.imsstack.core.agents.CellInfoAgent.1
        @Override // com.android.imsstack.core.agents.ConfigInterface.Listener
        public void onCarrierConfigChanged(int i, int i2) {
            ImsLog.d(this, CellInfoAgent.this.mSlotId, "onCarrierConfigChanged");
            CellInfoAgent cellInfoAgent = CellInfoAgent.this;
            cellInfoAgent.mTimeOffsetEnabledForUtcTimeFormat = cellInfoAgent.isTimeOffsetEnabledForUtcTimeFormat();
            CellInfoAgent cellInfoAgent2 = CellInfoAgent.this;
            cellInfoAgent2.mCellInfoCacheExpirationDuration = cellInfoAgent2.getCellInfoCacheExpirationDuration();
        }
    };
    private int mNetworkType = 13;

    static {
        Integer numValueOf = Integer.valueOf(ANI_INDEX_UTC_TIME_FORMAT);
        Integer numValueOf2 = Integer.valueOf(ANI_INDEX_CELL_INFO_AGE);
        ACCESS_NETWORK_TYPE_TO_TELEPHONY_NETWORK_TYPE = Map.ofEntries(Map.entry(3, List.of(13)), Map.entry(6, List.of(20)), Map.entry(numValueOf2, List.of(3, 8, 15, 9, 10, 17)), Map.entry(numValueOf, List.of(numValueOf, numValueOf2, 16)));
    }

    final class ImsCellInfo {
        private CellInfo mCellInfo;
        private long mTimestamp;

        private ImsCellInfo() {
        }

        public void copyFrom(ImsCellInfo imsCellInfo) {
            this.mCellInfo = imsCellInfo.mCellInfo;
            this.mTimestamp = imsCellInfo.mTimestamp;
        }

        public CellInfo getCellInfo() {
            return this.mCellInfo;
        }

        public long getTimestamp() {
            return this.mTimestamp;
        }

        public void setCellInfo(CellInfo cellInfo) {
            this.mCellInfo = cellInfo;
            this.mTimestamp = System.currentTimeMillis();
        }

        public String toString() {
            StringBuilder sb = new StringBuilder("{ ImsCellInfo: cellInfo=");
            CellInfo cellInfo = this.mCellInfo;
            sb.append(cellInfo != null ? Log.pii(cellInfo.toString()) : "null");
            sb.append(", timestamp=");
            sb.append(this.mTimestamp);
            sb.append(" }");
            return sb.toString();
        }
    }

    public CellInfoAgent(int i) {
        this.mRecentCellInfo = new ImsCellInfo();
        ArrayMap arrayMap = new ArrayMap(ACCESS_NETWORK_TYPE_TO_TELEPHONY_NETWORK_TYPE.size());
        this.mCellInfoPerAccessNetworkType = arrayMap;
        this.mSlotId = i;
        this.mCellInfoHandler = new CellInfoHandler(AppContext.getInstance().getMainLooper());
        arrayMap.put(3, new ImsCellInfo());
        arrayMap.put(6, new ImsCellInfo());
        arrayMap.put(Integer.valueOf(ANI_INDEX_CELL_INFO_AGE), new ImsCellInfo());
        arrayMap.put(Integer.valueOf(ANI_INDEX_UTC_TIME_FORMAT), new ImsCellInfo());
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void init(Context context) {
        ImsLog.d(this, this.mSlotId, "init");
        ConfigInterface configInterface = getConfigInterface();
        if (configInterface != null) {
            configInterface.addListener(this.mConfigListener);
        }
        this.mCellInfoCacheExpirationDuration = getCellInfoCacheExpirationDuration();
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void cleanup() {
        this.mCellInfoHandler.removeCallbacksAndMessages(null);
        stopTrackingCellInfo();
        this.mTimeOffsetEnabledForUtcTimeFormat = false;
        ConfigInterface configInterface = getConfigInterface();
        if (configInterface != null) {
            configInterface.removeListener(this.mConfigListener);
        }
    }

    @Override // com.android.imsstack.core.agents.CellInfoInterface
    public String[] getAccessNetworkInfo() {
        return formAccessNetworkInfo(this.mNetworkType, this.mRecentCellInfo);
    }

    @Override // com.android.imsstack.core.agents.CellInfoInterface
    public String[] getAccessNetworkInfo(int i) {
        return formAccessNetworkInfo(i, (ImsCellInfo) this.mCellInfoPerAccessNetworkType.get(Integer.valueOf(getAccessNetworkTypeFromTelephonyNetworkType(i))));
    }

    @Override // com.android.imsstack.core.agents.CellInfoInterface
    public void startTrackingCellInfo() {
        IDcNetWatcher iDcNetWatcher;
        if (this.mCellInfoListener == null) {
            SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
            int subId = simInterface != null ? simInterface.getSubId() : -1;
            if (!MSimUtils.isValidSubId(subId)) {
                ImsLog.w(this, this.mSlotId, "CellInfo: Invalid sub id.");
                return;
            }
            CellInfoListener cellInfoListener = new CellInfoListener(subId);
            this.mCellInfoListener = cellInfoListener;
            cellInfoListener.register();
            if (this.mNetWatcherListener == null && (iDcNetWatcher = (IDcNetWatcher) DcFactory.getDcAgent(IDcNetWatcher.class, this.mSlotId)) != null) {
                NetWatcherListener netWatcherListener = new NetWatcherListener();
                this.mNetWatcherListener = netWatcherListener;
                iDcNetWatcher.addListener(netWatcherListener);
            }
            ImsLog.i(this, this.mSlotId, "CellInfo: start");
            this.mCellInfoHandler.sendEmptyMessage(1001);
        }
    }

    @Override // com.android.imsstack.core.agents.CellInfoInterface
    public void stopTrackingCellInfo() {
        if (this.mCellInfoListener != null) {
            ImsLog.i(this, this.mSlotId, "CellInfo: stop");
            this.mCellInfoListener.unregister();
            this.mCellInfoListener = null;
            if (this.mNetWatcherListener != null) {
                IDcNetWatcher iDcNetWatcher = (IDcNetWatcher) DcFactory.getDcAgent(IDcNetWatcher.class, this.mSlotId);
                if (iDcNetWatcher != null) {
                    iDcNetWatcher.removeListener(this.mNetWatcherListener);
                }
                this.mNetWatcherListener = null;
            }
        }
    }

    protected void setTimeOffsetEnabledForUtcTimeFormat(boolean z) {
        this.mTimeOffsetEnabledForUtcTimeFormat = z;
    }

    private String[] formAccessNetworkInfo(int i, ImsCellInfo imsCellInfo) {
        String[] strArrFormCellIdentity = formCellIdentity(imsCellInfo.getCellInfo(), this.mSlotId);
        if (strArrFormCellIdentity == null) {
            ImsLog.d(this, this.mSlotId, "CellInfo: fallback to cached LANI.");
            return getAccessNetworkInfoFromPersistentStorage();
        }
        if (!isCellInfoValid(getCellInfoAge(imsCellInfo.getTimestamp()))) {
            ImsLog.d(this, this.mSlotId, "Cached CellInfo age expired.");
            return null;
        }
        String[] strArr = new String[8];
        strArr[ANI_INDEX_NETWORK_TYPE] = String.valueOf(i);
        strArr[ANI_INDEX_UTC_TIME_FORMAT] = convertTimeToUtcFormat(imsCellInfo.getTimestamp());
        strArr[ANI_INDEX_CELL_INFO_AGE] = String.valueOf(getCellInfoAge(imsCellInfo.getTimestamp()));
        System.arraycopy(strArrFormCellIdentity, ANI_INDEX_NETWORK_TYPE, strArr, 3, strArrFormCellIdentity.length);
        return strArr;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public List getAllCellInfo() {
        List allCellInfo;
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        int subId = simInterface != null ? simInterface.getSubId() : -1;
        if (MSimUtils.isValidSubId(subId)) {
            TelephonyManagerProxy telephonyManagerProxy = AppContext.getTelephonyManagerProxy(subId);
            allCellInfo = telephonyManagerProxy.getAllCellInfo();
            if (allCellInfo == null || allCellInfo.isEmpty()) {
                if (this.mCellInfoCallback == null) {
                    this.mCellInfoCallback = new TelephonyManager.CellInfoCallback() { // from class: com.android.imsstack.core.agents.CellInfoAgent.2
                        @Override // android.telephony.TelephonyManager.CellInfoCallback
                        public void onCellInfo(List list) {
                            ImsLog.d(this, CellInfoAgent.this.mSlotId, "onCellInfo");
                            CellInfoAgent.this.updateAllCellInfo(list);
                        }
                    };
                }
                CellInfoHandler cellInfoHandler = this.mCellInfoHandler;
                Objects.requireNonNull(cellInfoHandler);
                telephonyManagerProxy.requestCellInfoUpdate(new CellInfoAgent$$ExternalSyntheticLambda4(cellInfoHandler), this.mCellInfoCallback);
            }
        } else {
            allCellInfo = null;
        }
        return allCellInfo != null ? allCellInfo : Collections.EMPTY_LIST;
    }

    private int updateCellInfo(CellInfo cellInfo) {
        int iCheckAndGetAccessNetworkTypeFromCellInfo = checkAndGetAccessNetworkTypeFromCellInfo(cellInfo);
        ImsCellInfo imsCellInfo = (ImsCellInfo) this.mCellInfoPerAccessNetworkType.get(Integer.valueOf(iCheckAndGetAccessNetworkTypeFromCellInfo));
        if (imsCellInfo != null) {
            imsCellInfo.setCellInfo(cellInfo);
        }
        return iCheckAndGetAccessNetworkTypeFromCellInfo;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateAllCellInfo(List list) {
        if (list.isEmpty()) {
            return;
        }
        final ArrayList arrayList = new ArrayList();
        list.stream().filter(new Predicate() { // from class: com.android.imsstack.core.agents.CellInfoAgent$$ExternalSyntheticLambda2
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return CellInfoAgent.m93$r8$lambda$5viVl8VtSSZuWQ19RBS9VL2c68((CellInfo) obj);
            }
        }).forEach(new Consumer() { // from class: com.android.imsstack.core.agents.CellInfoAgent$$ExternalSyntheticLambda3
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$updateAllCellInfo$1(arrayList, (CellInfo) obj);
            }
        });
        if (!CapabilityConfigs.isNgranSupported(this.mSlotId)) {
            arrayList.remove((Object) 6);
        }
        if (arrayList.isEmpty()) {
            return;
        }
        List list2 = (List) arrayList.stream().sorted(Comparator.reverseOrder()).collect(Collectors.toList());
        Integer num = (Integer) list2.get(ANI_INDEX_NETWORK_TYPE);
        int iIntValue = num.intValue();
        ImsCellInfo imsCellInfo = (ImsCellInfo) this.mCellInfoPerAccessNetworkType.get(num);
        for (int i = ANI_INDEX_UTC_TIME_FORMAT; i < list2.size(); i += ANI_INDEX_UTC_TIME_FORMAT) {
            Integer num2 = (Integer) list2.get(i);
            int iIntValue2 = num2.intValue();
            ImsCellInfo imsCellInfo2 = (ImsCellInfo) this.mCellInfoPerAccessNetworkType.get(num2);
            if (imsCellInfo2.getCellInfo().getTimestampMillis() > imsCellInfo.getCellInfo().getTimestampMillis()) {
                imsCellInfo = imsCellInfo2;
                iIntValue = iIntValue2;
            }
        }
        this.mNetworkType = getTelephonyNetworkTypeFromAccessNetworkType(iIntValue);
        this.mRecentCellInfo.copyFrom(imsCellInfo);
        ImsLog.i(this, this.mSlotId, this.mRecentCellInfo.toString());
        setAccessNetworkInfoToPersistentStorage();
    }

    /* JADX INFO: renamed from: $r8$lambda$5viVl8VtSSZuWQ19RB-S9VL2c68, reason: not valid java name */
    public static /* synthetic */ boolean m93$r8$lambda$5viVl8VtSSZuWQ19RBS9VL2c68(CellInfo cellInfo) {
        return cellInfo != null && cellInfo.isRegistered();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$updateAllCellInfo$1(List list, CellInfo cellInfo) {
        int iUpdateCellInfo = updateCellInfo(cellInfo);
        if (iUpdateCellInfo != 0) {
            list.add(Integer.valueOf(iUpdateCellInfo));
        }
    }

    private String[] getAccessNetworkInfoFromPersistentStorage() {
        String[] strArrSplit = ImsPrivateProperties.Persistent.get("last_access_network_info", "", this.mSlotId).split(",");
        if (strArrSplit == null || strArrSplit.length != 8) {
            return null;
        }
        long cellInfoAge = getCellInfoAge(Long.parseLong(strArrSplit[ANI_INDEX_CELL_INFO_AGE]));
        if (!isCellInfoValid(cellInfoAge)) {
            ImsLog.d(this, this.mSlotId, "Cached CellInfo age expired.");
            return null;
        }
        strArrSplit[ANI_INDEX_CELL_INFO_AGE] = String.valueOf(cellInfoAge);
        return strArrSplit;
    }

    private void setAccessNetworkInfoToPersistentStorage() {
        String[] strArrFormCellIdentity = formCellIdentity(this.mRecentCellInfo.getCellInfo(), this.mSlotId);
        if (strArrFormCellIdentity != null) {
            StringBuilder sb = new StringBuilder();
            sb.append(this.mNetworkType);
            sb.append(",");
            sb.append(convertTimeToUtcFormat(this.mRecentCellInfo.getTimestamp()));
            sb.append(",");
            sb.append(this.mRecentCellInfo.getTimestamp());
            sb.append(",");
            sb.append(strArrFormCellIdentity[ANI_INDEX_NETWORK_TYPE]);
            for (int i = ANI_INDEX_UTC_TIME_FORMAT; i < strArrFormCellIdentity.length; i += ANI_INDEX_UTC_TIME_FORMAT) {
                sb.append(",");
                sb.append(strArrFormCellIdentity[i]);
            }
            String string = sb.toString();
            ImsPrivateProperties.Persistent.set("last_access_network_info", string, this.mSlotId);
            ImsLog.i(this, this.mSlotId, "CellInfo: store LANI=" + ImsLog.hiddenString(string));
        }
    }

    private String convertTimeToUtcFormat(long j) {
        DateTimeFormatter dateTimeFormatterOfPattern;
        ZonedDateTime zonedDateTimeAtZone;
        if (this.mTimeOffsetEnabledForUtcTimeFormat) {
            dateTimeFormatterOfPattern = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssxxx", Locale.US);
            zonedDateTimeAtZone = Instant.ofEpochMilli(j).atZone(ZoneId.systemDefault());
        } else {
            dateTimeFormatterOfPattern = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
            zonedDateTimeAtZone = Instant.ofEpochMilli(j).atZone(ZoneId.of("UTC"));
        }
        return zonedDateTimeAtZone.format(dateTimeFormatterOfPattern);
    }

    private int checkAndGetAccessNetworkTypeFromCellInfo(CellInfo cellInfo) {
        if (cellInfo instanceof CellInfoLte) {
            CellIdentityLte cellIdentityLte = (CellIdentityLte) cellInfo.getCellIdentity();
            if (isCellIdentityLteValid(cellIdentityLte)) {
                return 3;
            }
            ImsLog.i(this, this.mSlotId, cellIdentityLteToString(cellIdentityLte));
            return ANI_INDEX_NETWORK_TYPE;
        }
        if (cellInfo instanceof CellInfoNr) {
            CellIdentityNr cellIdentityNr = (CellIdentityNr) cellInfo.getCellIdentity();
            if (isCellIdentityNrValid(cellIdentityNr)) {
                return 6;
            }
            ImsLog.i(this, this.mSlotId, cellIdentityNrToString(cellIdentityNr));
            return ANI_INDEX_NETWORK_TYPE;
        }
        if (cellInfo instanceof CellInfoWcdma) {
            CellIdentityWcdma cellIdentityWcdma = (CellIdentityWcdma) cellInfo.getCellIdentity();
            if (isCellIdentityWcdmaValid(cellIdentityWcdma)) {
                return ANI_INDEX_CELL_INFO_AGE;
            }
            ImsLog.i(this, this.mSlotId, cellIdentityWcdmaToString(cellIdentityWcdma));
            return ANI_INDEX_NETWORK_TYPE;
        }
        if (!(cellInfo instanceof CellInfoGsm)) {
            return ANI_INDEX_NETWORK_TYPE;
        }
        CellIdentityGsm cellIdentityGsm = (CellIdentityGsm) cellInfo.getCellIdentity();
        if (isCellIdentityGsmValid(cellIdentityGsm)) {
            return ANI_INDEX_UTC_TIME_FORMAT;
        }
        ImsLog.i(this, this.mSlotId, cellIdentityGsmToString(cellIdentityGsm));
        return ANI_INDEX_NETWORK_TYPE;
    }

    private static int getAccessNetworkTypeFromTelephonyNetworkType(final int i) {
        return ((Integer) ACCESS_NETWORK_TYPE_TO_TELEPHONY_NETWORK_TYPE.entrySet().stream().filter(new Predicate() { // from class: com.android.imsstack.core.agents.CellInfoAgent$$ExternalSyntheticLambda0
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return ((List) ((Map.Entry) obj).getValue()).contains(Integer.valueOf(i));
            }
        }).map(new Function() { // from class: com.android.imsstack.core.agents.CellInfoAgent$$ExternalSyntheticLambda1
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return (Integer) ((Map.Entry) obj).getKey();
            }
        }).findFirst().orElse(Integer.valueOf(ANI_INDEX_NETWORK_TYPE))).intValue();
    }

    private static int getTelephonyNetworkTypeFromAccessNetworkType(final int i) {
        return ((Integer) ACCESS_NETWORK_TYPE_TO_TELEPHONY_NETWORK_TYPE.entrySet().stream().filter(new Predicate() { // from class: com.android.imsstack.core.agents.CellInfoAgent$$ExternalSyntheticLambda5
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return CellInfoAgent.$r8$lambda$l47OoS6iCPEWnNkr54JEE1Wsfj8(i, (Map.Entry) obj);
            }
        }).map(new Function() { // from class: com.android.imsstack.core.agents.CellInfoAgent$$ExternalSyntheticLambda6
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return (List) ((Map.Entry) obj).getValue();
            }
        }).flatMap(new Function() { // from class: com.android.imsstack.core.agents.CellInfoAgent$$ExternalSyntheticLambda7
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ((List) obj).stream();
            }
        }).findFirst().orElse(Integer.valueOf(ANI_INDEX_NETWORK_TYPE))).intValue();
    }

    public static /* synthetic */ boolean $r8$lambda$l47OoS6iCPEWnNkr54JEE1Wsfj8(int i, Map.Entry entry) {
        return ((Integer) entry.getKey()).intValue() == i;
    }

    private static long getCellInfoAge(long j) {
        return (System.currentTimeMillis() - j) / 1000;
    }

    private static String[] formCellIdentity(CellInfo cellInfo, int i) {
        if (cellInfo instanceof CellInfoLte) {
            CellIdentityLte cellIdentityLte = (CellIdentityLte) cellInfo.getCellIdentity();
            return formCellIdentity(cellIdentityLte.getMccString(), cellIdentityLte.getMncString(), Integer.toHexString(cellIdentityLte.getCi()), Integer.toHexString(cellIdentityLte.getTac()), DcUtils.getDuplexModeForLte(cellIdentityLte) == ANI_INDEX_CELL_INFO_AGE ? "TDD" : "FDD");
        }
        if (cellInfo instanceof CellInfoNr) {
            CellIdentityNr cellIdentityNr = (CellIdentityNr) cellInfo.getCellIdentity();
            return formCellIdentity(cellIdentityNr.getMccString(), cellIdentityNr.getMncString(), Long.toHexString(cellIdentityNr.getNci()), Integer.toHexString(cellIdentityNr.getTac()), DcUtils.getDuplexModeForNr(cellIdentityNr, i) != ANI_INDEX_UTC_TIME_FORMAT ? "TDD" : "FDD");
        }
        if (cellInfo instanceof CellInfoWcdma) {
            CellIdentityWcdma cellIdentityWcdma = (CellIdentityWcdma) cellInfo.getCellIdentity();
            return formCellIdentity(cellIdentityWcdma.getMccString(), cellIdentityWcdma.getMncString(), Integer.toHexString(cellIdentityWcdma.getCid()), Integer.toHexString(cellIdentityWcdma.getLac()), "");
        }
        if (!(cellInfo instanceof CellInfoGsm)) {
            return null;
        }
        CellIdentityGsm cellIdentityGsm = (CellIdentityGsm) cellInfo.getCellIdentity();
        return formCellIdentity(cellIdentityGsm.getMccString(), cellIdentityGsm.getMncString(), Integer.toHexString(cellIdentityGsm.getCid()), Integer.toHexString(cellIdentityGsm.getLac()), "");
    }

    private static boolean isCellIdentityLteValid(CellIdentityLte cellIdentityLte) {
        return (TextUtils.isEmpty(cellIdentityLte.getMccString()) || TextUtils.isEmpty(cellIdentityLte.getMncString()) || cellIdentityLte.getCi() == Integer.MAX_VALUE || cellIdentityLte.getTac() == Integer.MAX_VALUE) ? false : true;
    }

    private static boolean isCellIdentityNrValid(CellIdentityNr cellIdentityNr) {
        return (TextUtils.isEmpty(cellIdentityNr.getMccString()) || TextUtils.isEmpty(cellIdentityNr.getMncString()) || cellIdentityNr.getNci() == Long.MAX_VALUE || cellIdentityNr.getTac() == Integer.MAX_VALUE) ? false : true;
    }

    private static boolean isCellIdentityWcdmaValid(CellIdentityWcdma cellIdentityWcdma) {
        return (TextUtils.isEmpty(cellIdentityWcdma.getMccString()) || TextUtils.isEmpty(cellIdentityWcdma.getMncString()) || cellIdentityWcdma.getCid() == Integer.MAX_VALUE || cellIdentityWcdma.getLac() == Integer.MAX_VALUE) ? false : true;
    }

    private static boolean isCellIdentityGsmValid(CellIdentityGsm cellIdentityGsm) {
        return (TextUtils.isEmpty(cellIdentityGsm.getMccString()) || TextUtils.isEmpty(cellIdentityGsm.getMncString()) || cellIdentityGsm.getCid() == Integer.MAX_VALUE || cellIdentityGsm.getLac() == Integer.MAX_VALUE) ? false : true;
    }

    private static String cellIdentityLteToString(CellIdentityLte cellIdentityLte) {
        return cellIdentityLte.getClass().getSimpleName() + ": mcc=" + cellIdentityLte.getMccString() + ", mnc=" + cellIdentityLte.getMncString() + ", ci=" + ImsLog.hiddenString(String.valueOf(cellIdentityLte.getCi())) + ", tac=" + ImsLog.hiddenString(String.valueOf(cellIdentityLte.getTac()));
    }

    private static String cellIdentityNrToString(CellIdentityNr cellIdentityNr) {
        return cellIdentityNr.getClass().getSimpleName() + ": mcc=" + cellIdentityNr.getMccString() + ", mnc=" + cellIdentityNr.getMncString() + ", nci=" + ImsLog.hiddenString(String.valueOf(cellIdentityNr.getNci())) + ", tac=" + ImsLog.hiddenString(String.valueOf(cellIdentityNr.getTac()));
    }

    private static String cellIdentityWcdmaToString(CellIdentityWcdma cellIdentityWcdma) {
        return cellIdentityWcdma.getClass().getSimpleName() + ": mcc=" + cellIdentityWcdma.getMccString() + ", mnc=" + cellIdentityWcdma.getMncString() + ", cid=" + ImsLog.hiddenString(String.valueOf(cellIdentityWcdma.getCid())) + ", lac=" + ImsLog.hiddenString(String.valueOf(cellIdentityWcdma.getLac()));
    }

    private static String cellIdentityGsmToString(CellIdentityGsm cellIdentityGsm) {
        return cellIdentityGsm.getClass().getSimpleName() + ": mcc=" + cellIdentityGsm.getMccString() + ", mnc=" + cellIdentityGsm.getMncString() + ", cid=" + ImsLog.hiddenString(String.valueOf(cellIdentityGsm.getCid())) + ", lac=" + ImsLog.hiddenString(String.valueOf(cellIdentityGsm.getLac()));
    }

    private static String[] formCellIdentity(String str, String str2, String str3, String str4, String str5) {
        return new String[]{str, str2, str3, str4, str5};
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isTimeOffsetEnabledForUtcTimeFormat() {
        ConfigInterface configInterface = getConfigInterface();
        if (configInterface != null) {
            return configInterface.getCarrierConfig().getBoolean("ims.cellular_network_info_utc_offset_enabled_bool");
        }
        return false;
    }

    private boolean isCellInfoValid(long j) {
        int i = this.mCellInfoCacheExpirationDuration;
        if (i == 0) {
            return true;
        }
        return j >= 0 && ((long) i) > j;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getCellInfoCacheExpirationDuration() {
        ConfigInterface configInterface = getConfigInterface();
        if (configInterface != null) {
            return configInterface.getCarrierConfig().getInt("ims.cellular_network_info_cache_expiration_sec_int", 7200);
        }
        return 7200;
    }

    private ConfigInterface getConfigInterface() {
        return (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, this.mSlotId);
    }

    final class CellInfoListener extends TelephonyCallback implements TelephonyCallback.CellInfoListener {
        private final int mSubId;

        public CellInfoListener(int i) {
            ImsLog.i(this, CellInfoAgent.this.mSlotId, "CellInfoListener: subId=" + i);
            this.mSubId = i;
        }

        public void register() {
            TelephonyManagerProxy telephonyManagerProxy = AppContext.getTelephonyManagerProxy(this.mSubId);
            CellInfoHandler cellInfoHandler = CellInfoAgent.this.mCellInfoHandler;
            Objects.requireNonNull(cellInfoHandler);
            telephonyManagerProxy.registerTelephonyCallback(new CellInfoAgent$$ExternalSyntheticLambda4(cellInfoHandler), this);
        }

        public void unregister() {
            AppContext.getTelephonyManagerProxy(this.mSubId).unregisterTelephonyCallback(this);
        }

        @Override // android.telephony.TelephonyCallback.CellInfoListener
        public void onCellInfoChanged(List list) {
            CellInfoAgent.this.updateAllCellInfo(list);
        }
    }

    final class NetWatcherListener implements IDcNetWatcher.Listener {
        private NetWatcherListener() {
        }

        @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher.Listener
        public void onDataNetworkTypeChanged() {
            CellInfoAgent.this.mCellInfoHandler.sendEmptyMessage(1002);
        }

        @Override // com.android.imsstack.core.agents.dcmif.IDcNetWatcher.Listener
        public void onVoiceNetworkTypeChanged() {
            CellInfoAgent.this.mCellInfoHandler.sendEmptyMessage(1003);
        }
    }

    final class CellInfoHandler extends Handler {
        public CellInfoHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            ImsLog.i(this, CellInfoAgent.this.mSlotId, "handleMessage: msg=" + message.what);
            switch (message.what) {
                case 1001:
                case 1002:
                case 1003:
                    IDcNetWatcher iDcNetWatcher = (IDcNetWatcher) DcFactory.getDcAgent(IDcNetWatcher.class, CellInfoAgent.this.mSlotId);
                    if (iDcNetWatcher != null) {
                        if (iDcNetWatcher.getNetworkType() != 0 || iDcNetWatcher.getVoiceNetworkType() != 0) {
                            CellInfoAgent cellInfoAgent = CellInfoAgent.this;
                            cellInfoAgent.updateAllCellInfo(cellInfoAgent.getAllCellInfo());
                        }
                    }
                    break;
            }
        }
    }
}
