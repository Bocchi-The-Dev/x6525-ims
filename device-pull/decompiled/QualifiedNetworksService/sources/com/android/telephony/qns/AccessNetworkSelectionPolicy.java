package com.android.telephony.qns;

import android.util.Log;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/* JADX INFO: loaded from: classes.dex */
class AccessNetworkSelectionPolicy {
    private static final AtomicInteger sAid = new AtomicInteger();
    private ThresholdGroup mLastMatchedThresholdGroup;
    private final String mLogTag;
    private final int mNetCapability;
    private final int mPolicyId;
    private final PostCondition mPostCondition;
    private final PreCondition mPreCondition;
    private final int mTargetTransportType;

    AccessNetworkSelectionPolicy(int i, int i2, PreCondition preCondition, List list) {
        int andIncrement = sAid.getAndIncrement();
        this.mPolicyId = andIncrement;
        this.mLogTag = "QNS_" + AccessNetworkSelectionPolicy.class.getSimpleName() + "_" + andIncrement + "_" + QnsUtils.getNameOfNetCapability(i);
        this.mNetCapability = i;
        this.mTargetTransportType = i2;
        this.mPreCondition = preCondition;
        this.mPostCondition = new PostCondition(list);
    }

    public String toString() {
        return "[AnsPolicy" + this.mPolicyId + ":" + QnsUtils.getNameOfNetCapability(this.mNetCapability) + "]" + QnsConstants.transportTypeToString(this.mTargetTransportType) + "," + this.mPreCondition.toString() + this.mPostCondition.toString();
    }

    int getTargetTransportType() {
        return this.mTargetTransportType;
    }

    boolean satisfyPrecondition(PreCondition preCondition) {
        return this.mPreCondition.satisfied(preCondition);
    }

    boolean satisfiedByThreshold(QualityMonitor qualityMonitor, QualityMonitor qualityMonitor2, boolean z, boolean z2, int i) {
        if (qualityMonitor == null || qualityMonitor2 == null) {
            return false;
        }
        return this.mPostCondition.satisfiedByThreshold(qualityMonitor, qualityMonitor2, z, z2, i);
    }

    List findUnmatchedThresholds(QualityMonitor qualityMonitor, QualityMonitor qualityMonitor2) {
        if (qualityMonitor == null || qualityMonitor2 == null) {
            return null;
        }
        return this.mPostCondition.findUnmatchedThresholds(qualityMonitor, qualityMonitor2);
    }

    protected void log(String str) {
        Log.d(this.mLogTag, str);
    }

    boolean hasWifiThresholdWithoutCellularCondition() {
        return this.mPostCondition.hasWifiThresholdWithoutCellularCondition();
    }

    boolean satisfiedWithWifiLowSignalStrength() {
        List thresholds = this.mLastMatchedThresholdGroup.getThresholds(5);
        if (thresholds == null) {
            return false;
        }
        Iterator it = thresholds.iterator();
        while (it.hasNext()) {
            if (((Threshold) it.next()).getMatchType() == 2) {
                log("satisfiedWithWifiLowSignalStrength");
                return true;
            }
        }
        return false;
    }

    PreCondition getPreCondition() {
        return this.mPreCondition;
    }

    public class PreCondition {
        private final int mCallType;
        private final int mCoverage;
        private final int mPreference;

        protected PreCondition(int i, int i2, int i3) {
            this.mCallType = i;
            this.mCoverage = i3;
            this.mPreference = i2;
        }

        boolean satisfied(PreCondition preCondition) {
            return this.mCallType == preCondition.mCallType && this.mCoverage == preCondition.mCoverage && this.mPreference == preCondition.mPreference;
        }

        int getCallType() {
            return this.mCallType;
        }

        int getPreference() {
            return this.mPreference;
        }

        int getCoverage() {
            return this.mCoverage;
        }

        public String toString() {
            return QnsConstants.callTypeToString(this.mCallType) + "," + QnsConstants.preferenceToString(this.mPreference) + "," + QnsConstants.coverageToString(this.mCoverage) + ",";
        }

        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof PreCondition)) {
                return false;
            }
            PreCondition preCondition = (PreCondition) obj;
            return this.mCallType == preCondition.mCallType && this.mPreference == preCondition.mPreference && this.mCoverage == preCondition.mCoverage;
        }

        public int hashCode() {
            return Objects.hash(Integer.valueOf(this.mCallType), Integer.valueOf(this.mPreference), Integer.valueOf(this.mCoverage));
        }
    }

    public class GuardingPreCondition extends PreCondition {
        private final int mGuarding;

        protected GuardingPreCondition(int i, int i2, int i3, int i4) {
            super(i, i2, i3);
            this.mGuarding = i4;
        }

        @Override // com.android.telephony.qns.AccessNetworkSelectionPolicy.PreCondition
        boolean satisfied(PreCondition preCondition) {
            if (preCondition instanceof GuardingPreCondition) {
                return super.satisfied(preCondition) && this.mGuarding == ((GuardingPreCondition) preCondition).mGuarding;
            }
            return super.satisfied(preCondition);
        }

        int getGuarding() {
            return this.mGuarding;
        }

        @Override // com.android.telephony.qns.AccessNetworkSelectionPolicy.PreCondition
        public String toString() {
            return QnsConstants.guardingToString(this.mGuarding) + "," + super.toString();
        }

        @Override // com.android.telephony.qns.AccessNetworkSelectionPolicy.PreCondition
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            return (obj instanceof GuardingPreCondition) && super.equals(obj) && this.mGuarding == ((GuardingPreCondition) obj).mGuarding;
        }

        @Override // com.android.telephony.qns.AccessNetworkSelectionPolicy.PreCondition
        public int hashCode() {
            return Objects.hash(Integer.valueOf(super.hashCode()), Integer.valueOf(this.mGuarding));
        }
    }

    public class PostCondition {
        private final List mThresholdGroups;

        protected PostCondition(List list) {
            this.mThresholdGroups = list;
        }

        protected boolean satisfiedByThreshold(QualityMonitor qualityMonitor, QualityMonitor qualityMonitor2, boolean z, boolean z2, int i) {
            List<ThresholdGroup> list = this.mThresholdGroups;
            if (list == null) {
                return false;
            }
            for (ThresholdGroup thresholdGroup : list) {
                QualityMonitor qualityMonitor3 = qualityMonitor;
                QualityMonitor qualityMonitor4 = qualityMonitor2;
                boolean z3 = z;
                boolean z4 = z2;
                int i2 = i;
                if (thresholdGroup.satisfiedByThreshold(qualityMonitor3, qualityMonitor4, z3, z4, i2)) {
                    AccessNetworkSelectionPolicy.this.mLastMatchedThresholdGroup = thresholdGroup;
                    return true;
                }
                qualityMonitor = qualityMonitor3;
                qualityMonitor2 = qualityMonitor4;
                z = z3;
                z2 = z4;
                i = i2;
            }
            return false;
        }

        protected List findUnmatchedThresholds(QualityMonitor qualityMonitor, QualityMonitor qualityMonitor2) {
            ArrayList arrayList = new ArrayList();
            List list = this.mThresholdGroups;
            if (list != null) {
                Iterator it = list.iterator();
                while (it.hasNext()) {
                    arrayList.addAll(((ThresholdGroup) it.next()).findUnmatchedThresholds(qualityMonitor, qualityMonitor2));
                }
            }
            return arrayList;
        }

        boolean hasWifiThresholdWithoutCellularCondition() {
            List list = this.mThresholdGroups;
            if (list == null) {
                return false;
            }
            Iterator it = list.iterator();
            while (it.hasNext()) {
                if (((ThresholdGroup) it.next()).hasWifiThresholdWithoutCellularCondition()) {
                    return true;
                }
            }
            return false;
        }

        public String toString() {
            StringBuilder sb = new StringBuilder();
            List list = this.mThresholdGroups;
            if (list != null && list.size() > 0) {
                Iterator it = this.mThresholdGroups.iterator();
                while (it.hasNext()) {
                    sb.append(((ThresholdGroup) it.next()).toShortString());
                    sb.append(",");
                }
                sb.deleteCharAt(sb.lastIndexOf(","));
            }
            return sb.toString();
        }
    }
}
