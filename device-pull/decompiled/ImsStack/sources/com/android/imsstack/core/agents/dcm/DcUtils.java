package com.android.imsstack.core.agents.dcm;

import android.content.Context;
import android.telephony.CellIdentity;
import android.telephony.CellIdentityGsm;
import android.telephony.CellIdentityLte;
import android.telephony.CellIdentityNr;
import android.telephony.CellIdentityWcdma;
import android.telephony.NetworkRegistrationInfo;
import android.telephony.ServiceState;
import android.text.TextUtils;
import android.util.SparseArray;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.ImsPrivateProperties;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.TelephonyManagerProxy;
import com.android.imsstack.core.agents.dcmif.IDcUtils;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.Log;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/* JADX INFO: loaded from: classes.dex */
public class DcUtils implements IDcUtils {
    private final SparseArray mRecentAccessNetworkInfos = new SparseArray(2);
    int mRecentNetworkType = 0;
    private int mSlotId;

    @Override // com.android.imsstack.core.agents.dcmif.IDc
    public void cleanup() {
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDc
    public void init(Context context) {
    }

    public DcUtils(int i) {
        this.mSlotId = i;
    }

    /* JADX WARN: Code duplicated, block: B:31:0x0052  */
    @Override // com.android.imsstack.core.agents.dcmif.IDcUtils
    public IDcUtils.AccessNetworkInfo getAccessNetworkInfo(int i) {
        String[] accessNetworkInfoForGsm;
        ServiceState serviceState = getServiceState();
        NetworkRegistrationInfo networkRegistrationInfo = getNetworkRegistrationInfo(serviceState);
        int accessNetworkTechnology = networkRegistrationInfo != null ? networkRegistrationInfo.getAccessNetworkTechnology() : 0;
        if (accessNetworkTechnology == 0) {
            if (i > 0) {
                accessNetworkTechnology = i;
            } else {
                accessNetworkTechnology = this.mRecentNetworkType;
                if (accessNetworkTechnology == 0) {
                    accessNetworkTechnology = 13;
                }
            }
        }
        if (networkRegistrationInfo == null) {
            ImsLog.w(this.mSlotId, "NetworkRegistrationInfo is null");
            accessNetworkInfoForGsm = getAccessNetworkInfoFromCache(accessNetworkTechnology);
        } else if (accessNetworkTechnology == 1 || accessNetworkTechnology == 2) {
            accessNetworkInfoForGsm = getAccessNetworkInfoForGsm(networkRegistrationInfo);
        } else if (accessNetworkTechnology == 3) {
            accessNetworkInfoForGsm = getAccessNetworkInfoForWcdma(networkRegistrationInfo);
        } else if (accessNetworkTechnology == 13) {
            accessNetworkInfoForGsm = getAccessNetworkInfoForLte(networkRegistrationInfo, serviceState.getDuplexMode());
        } else if (accessNetworkTechnology == 15) {
            accessNetworkInfoForGsm = getAccessNetworkInfoForWcdma(networkRegistrationInfo);
        } else if (accessNetworkTechnology == 20) {
            accessNetworkInfoForGsm = getAccessNetworkInfoForNr(networkRegistrationInfo);
        } else {
            switch (accessNetworkTechnology) {
                case 8:
                case 9:
                case 10:
                    accessNetworkInfoForGsm = getAccessNetworkInfoForWcdma(networkRegistrationInfo);
                    break;
                default:
                    accessNetworkInfoForGsm = null;
                    break;
            }
        }
        ImsLog.i(this.mSlotId, "ANI: networkType=" + accessNetworkTechnology + ", info=" + ImsLog.hiddenString(accessNetworkInfoForGsm) + ", defaultNetworkType=" + i);
        return new IDcUtils.AccessNetworkInfo(accessNetworkTechnology, accessNetworkInfoForGsm);
    }

    /* JADX WARN: Code duplicated, block: B:14:0x0022  */
    @Override // com.android.imsstack.core.agents.dcmif.IDcUtils
    public String getAccessNetworkPlmn() {
        String mobileNetworkOperator;
        NetworkRegistrationInfo networkRegistrationInfo = getNetworkRegistrationInfo(getServiceState());
        CellIdentity cellIdentity = networkRegistrationInfo != null ? networkRegistrationInfo.getCellIdentity() : null;
        int iSwitchDispatch = DcUtils$$ExternalSyntheticTypeSwitchClass3.switchDispatch(cellIdentity, 0);
        if (iSwitchDispatch == 0) {
            mobileNetworkOperator = ((CellIdentityGsm) cellIdentity).getMobileNetworkOperator();
        } else if (iSwitchDispatch == 1) {
            mobileNetworkOperator = ((CellIdentityWcdma) cellIdentity).getMobileNetworkOperator();
        } else if (iSwitchDispatch == 2) {
            mobileNetworkOperator = ((CellIdentityLte) cellIdentity).getMobileNetworkOperator();
        } else if (iSwitchDispatch != 3) {
            mobileNetworkOperator = "";
        } else {
            CellIdentityNr cellIdentityNr = (CellIdentityNr) cellIdentity;
            if (TextUtils.isEmpty(cellIdentityNr.getMccString()) || TextUtils.isEmpty(cellIdentityNr.getMncString())) {
                mobileNetworkOperator = "";
            } else {
                mobileNetworkOperator = cellIdentityNr.getMccString() + cellIdentityNr.getMncString();
            }
        }
        return mobileNetworkOperator != null ? mobileNetworkOperator : "";
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcUtils
    public boolean isMobileDataEnabled() {
        return AppContext.getTelephonyManagerProxy(MSimUtils.getSubId(this.mSlotId)).isDataEnabled();
    }

    @Override // com.android.imsstack.core.agents.dcmif.IDcUtils
    public void updateAllCellInfoForcinglyOnLimitedServiceState() {
        ImsLog.w(this.mSlotId, "Not implemented");
    }

    protected ServiceState getServiceState() {
        return ((TelephonyManagerProxy) AppContext.getInstance().getSystemServiceProxy(TelephonyManagerProxy.class)).getServiceState(this.mSlotId);
    }

    protected String[] getAccessNetworkInfoFromCache(int i) {
        ImsLog.d(this.mSlotId, "ANI: from cache");
        List list = (List) this.mRecentAccessNetworkInfos.get(i);
        if (list != null) {
            return (String[]) list.toArray(new String[0]);
        }
        return null;
    }

    protected void storeAccessNetworkInfoToCache(int i, String[] strArr) {
        this.mRecentNetworkType = i;
        this.mRecentAccessNetworkInfos.put(i, Arrays.asList(strArr));
    }

    protected String[] getAccessNetworkInfoForLte(NetworkRegistrationInfo networkRegistrationInfo, int i) {
        CellIdentityLte cellIdentityLte = (CellIdentityLte) getCellIdentity(networkRegistrationInfo, CellIdentityLte.class);
        if (cellIdentityLte == null) {
            return getAccessNetworkInfoFromCache(13);
        }
        String[] accessNetworkInfoFromCellIdentityLte = getAccessNetworkInfoFromCellIdentityLte(cellIdentityLte, i);
        if (accessNetworkInfoFromCellIdentityLte == null) {
            return getAccessNetworkInfoFromCache(13);
        }
        storeAccessNetworkInfoToCache(13, accessNetworkInfoFromCellIdentityLte);
        return accessNetworkInfoFromCellIdentityLte;
    }

    protected String[] getAccessNetworkInfoForNr(NetworkRegistrationInfo networkRegistrationInfo) {
        CellIdentityNr cellIdentityNr = (CellIdentityNr) getCellIdentity(networkRegistrationInfo, CellIdentityNr.class);
        if (cellIdentityNr == null) {
            return getAccessNetworkInfoFromCache(20);
        }
        String[] accessNetworkInfoFromCellIdentityNr = getAccessNetworkInfoFromCellIdentityNr(cellIdentityNr, getDuplexModeForNr(cellIdentityNr, this.mSlotId));
        if (accessNetworkInfoFromCellIdentityNr == null) {
            return getAccessNetworkInfoFromCache(20);
        }
        storeAccessNetworkInfoToCache(20, accessNetworkInfoFromCellIdentityNr);
        return accessNetworkInfoFromCellIdentityNr;
    }

    protected String[] getAccessNetworkInfoForWcdma(NetworkRegistrationInfo networkRegistrationInfo) {
        CellIdentityWcdma cellIdentityWcdma = (CellIdentityWcdma) getCellIdentity(networkRegistrationInfo, CellIdentityWcdma.class);
        if (cellIdentityWcdma != null) {
            return getAccessNetworkInfoFromCellIdentityWcdma(cellIdentityWcdma);
        }
        return null;
    }

    protected String[] getAccessNetworkInfoForGsm(NetworkRegistrationInfo networkRegistrationInfo) {
        CellIdentityGsm cellIdentityGsm = (CellIdentityGsm) getCellIdentity(networkRegistrationInfo, CellIdentityGsm.class);
        if (cellIdentityGsm != null) {
            return getAccessNetworkInfoFromCellIdentityGsm(cellIdentityGsm);
        }
        return null;
    }

    private static NetworkRegistrationInfo getNetworkRegistrationInfo(ServiceState serviceState) {
        if (serviceState != null) {
            return serviceState.getNetworkRegistrationInfo(2, 1);
        }
        return null;
    }

    public static int getDuplexModeForLte(CellIdentityLte cellIdentityLte) {
        final int earfcn = cellIdentityLte.getEarfcn();
        if (earfcn == Integer.MAX_VALUE) {
            return 0;
        }
        final Set set = (Set) Arrays.stream(cellIdentityLte.getBands()).boxed().collect(Collectors.toSet());
        return ((Integer) Arrays.stream(EutranBandArfcnFrequency.values()).filter(new Predicate() { // from class: com.android.imsstack.core.agents.dcm.DcUtils$$ExternalSyntheticLambda0
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return set.contains(Integer.valueOf(((EutranBandArfcnFrequency) obj).getBand()));
            }
        }).filter(new Predicate() { // from class: com.android.imsstack.core.agents.dcm.DcUtils$$ExternalSyntheticLambda1
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return ((EutranBandArfcnFrequency) obj).isEarfcnInRange(earfcn);
            }
        }).findFirst().map(new Function() { // from class: com.android.imsstack.core.agents.dcm.DcUtils$$ExternalSyntheticLambda2
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return Integer.valueOf(((EutranBandArfcnFrequency) obj).getDuplexMode());
            }
        }).orElse(0)).intValue();
    }

    public static int getDuplexModeForNr(CellIdentityNr cellIdentityNr, int i) {
        String str = ImsPrivateProperties.Persistent.get("config_nr_duplex_mode", i);
        if (!TextUtils.isEmpty(str)) {
            ImsLog.d(i, "predefined nr mode: " + str);
            if (str.equals("TDD")) {
                return 2;
            }
            if (str.equals("FDD")) {
                return 1;
            }
        }
        int nrarfcn = cellIdentityNr.getNrarfcn();
        if (nrarfcn == Integer.MAX_VALUE) {
            return 2;
        }
        for (int i2 : cellIdentityNr.getBands()) {
            for (NgranBandArfcnFrequency ngranBandArfcnFrequency : NgranBandArfcnFrequency.values()) {
                if (i2 == ngranBandArfcnFrequency.getBand() && isInNrarfcnRange(ngranBandArfcnFrequency, nrarfcn)) {
                    return ngranBandArfcnFrequency.getDuplexMode();
                }
            }
        }
        return 2;
    }

    private static boolean isInNrarfcnRange(NgranBandArfcnFrequency ngranBandArfcnFrequency, int i) {
        return i >= ngranBandArfcnFrequency.getArfcnRangeFirst() && i <= ngranBandArfcnFrequency.getArfcnRangeLast();
    }

    private static Object getCellIdentity(NetworkRegistrationInfo networkRegistrationInfo, Class cls) {
        try {
            return cls != null ? cls.cast(networkRegistrationInfo.getCellIdentity()) : networkRegistrationInfo.getCellIdentity();
        } catch (ClassCastException e) {
            ImsLog.d("getCellIdentity: " + e + " class: " + cls.getName());
            return null;
        }
    }

    private static String[] getAccessNetworkInfoFromCellIdentityLte(CellIdentityLte cellIdentityLte, int i) {
        String mccString = cellIdentityLte.getMccString();
        String mncString = cellIdentityLte.getMncString();
        int ci = cellIdentityLte.getCi();
        int tac = cellIdentityLte.getTac();
        if (mccString != null && mncString != null && ci != Integer.MAX_VALUE && tac != Integer.MAX_VALUE) {
            return new String[]{mccString, mncString, Integer.toHexString(ci), Integer.toHexString(tac), i == 2 ? "TDD" : "FDD"};
        }
        ImsLog.w("CellIdentityLte: contains the invalid values - mcc=" + mccString + ", mnc=" + mncString + ", ci=" + pii(ci) + ", tac=" + pii(tac));
        return null;
    }

    private static String[] getAccessNetworkInfoFromCellIdentityNr(CellIdentityNr cellIdentityNr, int i) {
        String mccString = cellIdentityNr.getMccString();
        String mncString = cellIdentityNr.getMncString();
        long nci = cellIdentityNr.getNci();
        int tac = cellIdentityNr.getTac();
        if (mccString != null && mncString != null && nci != Long.MAX_VALUE && tac != Integer.MAX_VALUE) {
            return new String[]{mccString, mncString, Long.toHexString(nci), Integer.toHexString(tac), i == 1 ? "FDD" : "TDD"};
        }
        ImsLog.w("CellIdentityNr: contains the invalid values - mcc=" + mccString + ", mnc=" + mncString + ", ci=" + pii(nci) + ", tac=" + pii(tac));
        return null;
    }

    private static String[] getAccessNetworkInfoFromCellIdentityWcdma(CellIdentityWcdma cellIdentityWcdma) {
        String mccString = cellIdentityWcdma.getMccString();
        String mncString = cellIdentityWcdma.getMncString();
        int cid = cellIdentityWcdma.getCid();
        int lac = cellIdentityWcdma.getLac();
        if (mccString == null || mncString == null || cid == Integer.MAX_VALUE || lac == Integer.MAX_VALUE) {
            ImsLog.w("CellIdentityWcdma: contains the invalid values - mcc=" + mccString + ", mnc=" + mncString + ", ci=" + pii(cid) + ", lac=" + pii(lac));
            return null;
        }
        return new String[]{mccString, mncString, Integer.toHexString(cid), Integer.toHexString(lac), ""};
    }

    private static String[] getAccessNetworkInfoFromCellIdentityGsm(CellIdentityGsm cellIdentityGsm) {
        String mccString = cellIdentityGsm.getMccString();
        String mncString = cellIdentityGsm.getMncString();
        int cid = cellIdentityGsm.getCid();
        int lac = cellIdentityGsm.getLac();
        if (mccString == null || mncString == null || cid == Integer.MAX_VALUE || lac == Integer.MAX_VALUE) {
            ImsLog.w("CellIdentityGsm: contains the invalid values - mcc=" + mccString + ", mnc=" + mncString + ", ci=" + pii(cid) + ", lac=" + pii(lac));
            return null;
        }
        return new String[]{mccString, mncString, Integer.toHexString(cid), Integer.toHexString(lac), ""};
    }

    private static String pii(int i) {
        return (i == 0 || i == Integer.MAX_VALUE) ? String.valueOf(i) : Log.pii(String.valueOf(i));
    }

    private static String pii(long j) {
        return (j == 0 || j == Long.MAX_VALUE) ? String.valueOf(j) : Log.pii(String.valueOf(j));
    }
}
