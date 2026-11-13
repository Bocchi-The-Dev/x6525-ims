package com.android.imsstack.enabler.ssc;

import android.text.TextUtils;
import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.util.ImsLog;
import java.util.HashMap;
import java.util.function.BiConsumer;

/* JADX INFO: loaded from: classes.dex */
public abstract class SscXmlFormat {
    static final HashMap sServerFormats = new HashMap();

    class XcapServerFormat {
        private final HashMap mAudioRuleIds;
        private final HashMap mCbMediaCapability;
        private final HashMap mCbProvisionStatus;
        private final HashMap mCfMediaCapability;
        private final HashMap mCfProvisionStatus;
        private boolean mIsCfnlExistInServer;
        private boolean mIsNoReplyTimerInRule;
        private boolean mIsNoReplyTimerOmitted;
        private String mNsCpPrefix;
        private String mNsSsPrefix;
        private final HashMap mTags;
        private final HashMap mVideoRuleIds;

        private XcapServerFormat() {
            this.mIsNoReplyTimerOmitted = false;
            this.mIsNoReplyTimerInRule = false;
            this.mIsCfnlExistInServer = false;
            this.mNsSsPrefix = "";
            this.mNsCpPrefix = "";
            this.mTags = new HashMap();
            this.mAudioRuleIds = new HashMap();
            this.mVideoRuleIds = new HashMap();
            HashMap map = new HashMap();
            this.mCfProvisionStatus = map;
            HashMap map2 = new HashMap();
            this.mCbProvisionStatus = map2;
            HashMap map3 = new HashMap();
            this.mCfMediaCapability = map3;
            HashMap map4 = new HashMap();
            this.mCbMediaCapability = map4;
            Boolean bool = Boolean.TRUE;
            map.put(0, bool);
            map.put(1, bool);
            map.put(2, bool);
            map.put(3, bool);
            map.put(6, bool);
            map2.put(1, bool);
            map2.put(2, bool);
            map2.put(3, bool);
            map2.put(4, bool);
            map2.put(5, bool);
            map2.put(6, bool);
            Boolean bool2 = Boolean.FALSE;
            map3.put(0, bool2);
            map3.put(1, bool2);
            map4.put(0, bool2);
            map4.put(1, bool2);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clear() {
            this.mTags.clear();
            this.mAudioRuleIds.clear();
            this.mVideoRuleIds.clear();
            this.mCfProvisionStatus.clear();
            this.mCbProvisionStatus.clear();
            this.mCfMediaCapability.clear();
            this.mCbMediaCapability.clear();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setIsNoReplyTimerOmitted(boolean z) {
            this.mIsNoReplyTimerOmitted = z;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setIsNoReplyTimerInRule(boolean z) {
            this.mIsNoReplyTimerInRule = z;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setIsCfnlExist(boolean z) {
            this.mIsCfnlExistInServer = z;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean getIsNoReplyTimerOmitted() {
            return this.mIsNoReplyTimerOmitted;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean getIsNoReplyTimerInRule() {
            return this.mIsNoReplyTimerInRule;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean getIsCfnlExist() {
            return this.mIsCfnlExistInServer;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public HashMap getTags() {
            return this.mTags;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public HashMap getAudioRuleIds() {
            return this.mAudioRuleIds;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public HashMap getVideoRuleIds() {
            return this.mVideoRuleIds;
        }
    }

    static void init(int i) {
        ImsLog.d(i, "");
        setXcapServerFormat(i, new XcapServerFormat());
    }

    static void clear(int i) {
        XcapServerFormat xcapServerFormat = getXcapServerFormat(i);
        if (xcapServerFormat != null) {
            xcapServerFormat.clear();
            sServerFormats.remove(Integer.valueOf(i));
        }
    }

    private static XcapServerFormat getXcapServerFormat(int i) {
        HashMap map = sServerFormats;
        if (!map.containsKey(Integer.valueOf(i))) {
            ImsLog.w("wrong slot - " + i);
            return null;
        }
        return (XcapServerFormat) map.get(Integer.valueOf(i));
    }

    private static void setXcapServerFormat(int i, XcapServerFormat xcapServerFormat) {
        clear(i);
        sServerFormats.put(Integer.valueOf(i), xcapServerFormat);
    }

    private static String getTag(XcapServerFormat xcapServerFormat, String str) {
        HashMap tags = xcapServerFormat.getTags();
        if (!tags.containsKey(str)) {
            return null;
        }
        String str2 = (String) tags.get(str);
        if (TextUtils.isEmpty(str2)) {
            return str;
        }
        return str2 + ":" + str;
    }

    static void setTag(int i, String str, String str2) {
        XcapServerFormat xcapServerFormat = getXcapServerFormat(i);
        if (xcapServerFormat == null) {
            return;
        }
        if (!TextUtils.isEmpty(str2) || TextUtils.isEmpty((CharSequence) xcapServerFormat.getTags().get(str))) {
            if ("ss:".equals(str2 + ":")) {
                xcapServerFormat.mNsSsPrefix = "ss:";
            }
            if ("cp:".equals(str2 + ":")) {
                xcapServerFormat.mNsCpPrefix = "cp:";
            }
            xcapServerFormat.getTags().put(str, str2);
        }
    }

    static String getSsElement(int i, String str) {
        if (SscConfig.isOmitNamespaceSs(i)) {
            return str;
        }
        XcapServerFormat xcapServerFormat = getXcapServerFormat(i);
        if (xcapServerFormat == null) {
            return "ss:" + str;
        }
        String tag = getTag(xcapServerFormat, str);
        if (tag != null) {
            return tag;
        }
        return xcapServerFormat.mNsSsPrefix + str;
    }

    static String getCpElement(int i, String str) {
        if (SscConfig.isOmitNamespaceCp(i)) {
            return str;
        }
        XcapServerFormat xcapServerFormat = getXcapServerFormat(i);
        if (xcapServerFormat == null) {
            return "cp:" + str;
        }
        String tag = getTag(xcapServerFormat, str);
        if (tag != null) {
            return tag;
        }
        return xcapServerFormat.mNsCpPrefix + str;
    }

    static void displayTags(final int i) {
        XcapServerFormat xcapServerFormat = getXcapServerFormat(i);
        if (xcapServerFormat == null) {
            ImsLog.d("wrong slot - " + i);
            return;
        }
        xcapServerFormat.getTags().forEach(new BiConsumer() { // from class: com.android.imsstack.enabler.ssc.SscXmlFormat$$ExternalSyntheticLambda0
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) {
                ImsLog.d(i, "Name:" + ((String) obj) + ", NS: " + ((String) obj2));
            }
        });
    }

    static void setRuleId(int i, int i2, String str, int i3, String str2) {
        HashMap videoRuleIds;
        XcapServerFormat xcapServerFormat = getXcapServerFormat(i);
        if (xcapServerFormat == null) {
            return;
        }
        if (i2 == 0) {
            videoRuleIds = xcapServerFormat.getAudioRuleIds();
        } else {
            videoRuleIds = xcapServerFormat.getVideoRuleIds();
        }
        if (!videoRuleIds.containsKey(str)) {
            videoRuleIds.put(str, new HashMap());
        }
        ((HashMap) videoRuleIds.get(str)).put(Integer.valueOf(i3), str2);
        ImsLog.d(i, "mediaType : " + i2 + ", service : " + str + ", condition : " + i3 + ", ruleId : " + str2);
    }

    static String getRuleId(int i, int i2, String str, int i3) {
        HashMap videoRuleIds;
        XcapServerFormat xcapServerFormat = getXcapServerFormat(i);
        if (xcapServerFormat == null) {
            return null;
        }
        if (i2 == 0) {
            videoRuleIds = xcapServerFormat.getAudioRuleIds();
        } else {
            videoRuleIds = xcapServerFormat.getVideoRuleIds();
        }
        if (!videoRuleIds.containsKey(str)) {
            ImsLog.e(i, "no ruleId");
            return null;
        }
        return (String) ((HashMap) videoRuleIds.get(str)).get(Integer.valueOf(i3));
    }

    /* JADX WARN: Code duplicated, block: B:35:0x0058  */
    static String getDefaultRuleId(int i, int i2, String str, int i3) {
        String strConcat;
        if ("communication-diversion".equals(str)) {
            if (i3 == 0) {
                strConcat = "call-diversion-unconditional";
            } else if (i3 == 1) {
                strConcat = "call-diversion-busy";
            } else if (i3 == 2) {
                strConcat = "call-diversion-no-reply";
            } else if (i3 == 3) {
                strConcat = "call-diversion-not-reachable";
            } else if (i3 != 6) {
                strConcat = null;
            } else {
                strConcat = "call-diversion-not-logged-in";
            }
        } else if ("incoming-communication-barring".equals(str)) {
            if (i3 == 1) {
                strConcat = "call-barring-all-incoming";
            } else if (i3 == 5) {
                strConcat = "call-barring-incoming-in-roaming";
            } else if (i3 != 6) {
                strConcat = null;
            } else {
                strConcat = "call-barring-anonymous-incoming";
            }
        } else if (!"outgoing-communication-barring".equals(str)) {
            strConcat = null;
        } else if (i3 == 2) {
            strConcat = "call-barring-all-outgoing";
        } else if (i3 == 3) {
            strConcat = "call-barring-outgoing-international";
        } else if (i3 != 4) {
            strConcat = null;
        } else {
            strConcat = "call-barring-outgoing-internationalExHC";
        }
        if (strConcat != null && i2 == 1) {
            strConcat = strConcat.concat("-video");
        }
        ImsLog.d(i, "default rule id is " + strConcat);
        return strConcat;
    }

    /* JADX WARN: Code duplicated, block: B:18:0x0025  */
    /* JADX WARN: Code duplicated, block: B:24:0x003a  */
    static String getRuleConditionTag(int i, String str, int i2) {
        String str2;
        if ("communication-diversion".equals(str)) {
            if (i2 == 0) {
                str2 = "";
            } else if (i2 == 1) {
                str2 = "busy";
            } else if (i2 == 2) {
                str2 = "no-answer";
            } else if (i2 == 3) {
                str2 = "not-reachable";
            } else if (i2 != 6) {
                str2 = null;
            } else {
                str2 = "not-registered";
            }
        } else if ("incoming-communication-barring".equals(str) || "outgoing-communication-barring".equals(str)) {
            switch (i2) {
                case 1:
                case 2:
                    str2 = "";
                    break;
                case 3:
                    str2 = "international";
                    break;
                case 4:
                    str2 = "international-exHC";
                    break;
                case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                    str2 = "roaming";
                    break;
                case 6:
                    str2 = "anonymous";
                    break;
                default:
                    str2 = null;
                    break;
            }
        } else {
            str2 = null;
        }
        return TextUtils.isEmpty(str2) ? "" : getSsElement(i, str2);
    }

    static boolean getIsNoReplyTimerOmitted(int i) {
        XcapServerFormat xcapServerFormat = getXcapServerFormat(i);
        if (xcapServerFormat == null) {
            return false;
        }
        return xcapServerFormat.getIsNoReplyTimerOmitted();
    }

    static void setIsNoReplyTimerOmitted(int i, boolean z) {
        XcapServerFormat xcapServerFormat = getXcapServerFormat(i);
        if (xcapServerFormat == null) {
            return;
        }
        xcapServerFormat.setIsNoReplyTimerOmitted(z);
    }

    static boolean getIsNoReplyTimerInRule(int i) {
        XcapServerFormat xcapServerFormat = getXcapServerFormat(i);
        if (xcapServerFormat == null) {
            return false;
        }
        return xcapServerFormat.getIsNoReplyTimerInRule();
    }

    static void setIsNoReplyTimerInRule(int i, boolean z) {
        XcapServerFormat xcapServerFormat = getXcapServerFormat(i);
        if (xcapServerFormat == null) {
            return;
        }
        xcapServerFormat.setIsNoReplyTimerInRule(z);
    }

    static boolean getCfnlExist(int i) {
        XcapServerFormat xcapServerFormat = getXcapServerFormat(i);
        if (xcapServerFormat == null) {
            return false;
        }
        return xcapServerFormat.getIsCfnlExist();
    }

    static void setCfnlExist(int i, boolean z) {
        XcapServerFormat xcapServerFormat = getXcapServerFormat(i);
        if (xcapServerFormat == null) {
            return;
        }
        xcapServerFormat.setIsCfnlExist(z);
    }

    static boolean getProvisionStatus(int i, String str, int i2) {
        XcapServerFormat xcapServerFormat = getXcapServerFormat(i);
        if (xcapServerFormat == null) {
            return false;
        }
        if ("communication-diversion-serv-cap".equals(str)) {
            if (xcapServerFormat.mCfProvisionStatus.containsKey(Integer.valueOf(i2))) {
                return ((Boolean) xcapServerFormat.mCfProvisionStatus.get(Integer.valueOf(i2))).booleanValue();
            }
        } else if ("communication-barring-serv-cap".equals(str) && xcapServerFormat.mCbProvisionStatus.containsKey(Integer.valueOf(i2))) {
            return ((Boolean) xcapServerFormat.mCbProvisionStatus.get(Integer.valueOf(i2))).booleanValue();
        }
        return false;
    }

    static void setProvisionStatus(int i, String str, int i2, boolean z) {
        XcapServerFormat xcapServerFormat = getXcapServerFormat(i);
        if (xcapServerFormat == null) {
            return;
        }
        if ("communication-diversion-serv-cap".equals(str)) {
            xcapServerFormat.mCfProvisionStatus.put(Integer.valueOf(i2), Boolean.valueOf(z));
        } else if ("communication-barring-serv-cap".equals(str)) {
            xcapServerFormat.mCbProvisionStatus.put(Integer.valueOf(i2), Boolean.valueOf(z));
        }
    }

    static boolean isNamespaceSsSupported(int i) {
        XcapServerFormat xcapServerFormat = getXcapServerFormat(i);
        if (xcapServerFormat == null) {
            return false;
        }
        return "ss:".equals(xcapServerFormat.mNsSsPrefix);
    }

    static boolean isNamespaceCpSupported(int i) {
        XcapServerFormat xcapServerFormat = getXcapServerFormat(i);
        if (xcapServerFormat == null) {
            return false;
        }
        return "cp:".equals(xcapServerFormat.mNsCpPrefix);
    }

    static boolean getMediaCapability(int i, String str, int i2) {
        XcapServerFormat xcapServerFormat = getXcapServerFormat(i);
        if (xcapServerFormat == null) {
            return false;
        }
        if ("communication-diversion-serv-cap".equals(str)) {
            if (xcapServerFormat.mCfMediaCapability.containsKey(Integer.valueOf(i2))) {
                return ((Boolean) xcapServerFormat.mCfMediaCapability.get(Integer.valueOf(i2))).booleanValue();
            }
        } else if ("communication-barring-serv-cap".equals(str) && xcapServerFormat.mCbMediaCapability.containsKey(Integer.valueOf(i2))) {
            return ((Boolean) xcapServerFormat.mCbMediaCapability.get(Integer.valueOf(i2))).booleanValue();
        }
        return false;
    }

    static void setMediaCapability(int i, String str, int i2, boolean z) {
        XcapServerFormat xcapServerFormat = getXcapServerFormat(i);
        if (xcapServerFormat == null) {
            return;
        }
        if ("communication-diversion-serv-cap".equals(str)) {
            xcapServerFormat.mCfMediaCapability.put(Integer.valueOf(i2), Boolean.valueOf(z));
        } else if ("communication-barring-serv-cap".equals(str)) {
            xcapServerFormat.mCbMediaCapability.put(Integer.valueOf(i2), Boolean.valueOf(z));
        }
    }
}
