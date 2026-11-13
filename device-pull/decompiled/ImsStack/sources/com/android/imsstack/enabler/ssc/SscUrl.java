package com.android.imsstack.enabler.ssc;

import android.text.TextUtils;
import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.enabler.ssc.data.SscServiceData;
import com.android.imsstack.enabler.ssc.data.SscServiceQueryData;
import com.android.imsstack.util.ImsLog;
import java.net.MalformedURLException;
import java.net.URL;

/* JADX INFO: loaded from: classes.dex */
public class SscUrl {
    private static final SscUrl sSscUrl = new SscUrl();

    protected static SscUrl getInstance() {
        return sSscUrl;
    }

    protected URL getConnectionUrl(int i, String str) {
        String xcapRootUri = getXcapRootUri(i);
        if (TextUtils.isEmpty(xcapRootUri)) {
            ImsLog.e(i, "urlAddr is null");
            return null;
        }
        try {
            return new URL(xcapRootUri + str);
        } catch (MalformedURLException e) {
            ImsLog.e(e.toString());
            return null;
        }
    }

    protected String getQueryUri(SscServiceQueryData sscServiceQueryData, String str) {
        int slotId = sscServiceQueryData.getSlotId();
        String strConcat = getUriPrefixFromConfig(slotId) + "/simservs.ngn.etsi.org/users/" + str + "/simservs.xml";
        if (sscServiceQueryData.getSsType() == ESsType.NONE) {
            if (SscConfig.useRootElementWhenDocQuery(slotId)) {
                strConcat = strConcat.concat("/~~/simservs");
            }
        } else {
            strConcat = strConcat + "/~~/" + SscXmlFormat.getSsElement(slotId, "simservs") + "/" + SscXmlFormat.getSsElement(slotId, sscServiceQueryData.getSsType().getSsName());
            if (SscXmlFormat.isNamespaceSsSupported(slotId) || SscXmlFormat.isNamespaceCpSupported(slotId)) {
                strConcat = strConcat.concat("?");
                if (SscXmlFormat.isNamespaceSsSupported(slotId)) {
                    strConcat = strConcat.concat("xmlns(ss=http://uri.etsi.org/ngn/params/xml/simservs/xcap)");
                }
                if (SscXmlFormat.isNamespaceCpSupported(slotId)) {
                    strConcat = strConcat.concat("xmlns(cp=urn:ietf:params:xml:ns:common-policy)");
                }
            }
        }
        ImsLog.d("queryUri : ".concat(strConcat));
        return strConcat;
    }

    protected String getUpdateUri(SscServiceData sscServiceData, String str) {
        int slotId = sscServiceData.getSlotId();
        String strConcat = getUriPrefixFromConfig(slotId) + "/simservs.ngn.etsi.org/users/" + str + "/simservs.xml/~~";
        switch (AnonymousClass1.$SwitchMap$com$android$imsstack$enabler$ssc$ESsType[sscServiceData.getSsType().ordinal()]) {
            case 1:
                if (sscServiceData.getEventNumber() == 13222) {
                    strConcat = strConcat + getServiceUri(sscServiceData);
                } else if (sscServiceData.getCondition() == 10) {
                    strConcat = SscXmlFormat.getIsNoReplyTimerOmitted(slotId) ? strConcat + getServiceUri(sscServiceData) : strConcat + getCfnrTimerUri(sscServiceData);
                } else if (sscServiceData.getState() == 1 || sscServiceData.getState() == 0) {
                    strConcat = strConcat + getRuleConditionUri(sscServiceData);
                } else {
                    strConcat = strConcat + getRuleUri(sscServiceData);
                }
                break;
            case 2:
            case 3:
                if (sscServiceData.getEventNumber() == 13221) {
                    strConcat = strConcat + getServiceUri(sscServiceData);
                } else if (SscConfig.isUpdateCbWithConditionsElement(slotId)) {
                    strConcat = strConcat + getRuleConditionUri(sscServiceData);
                } else {
                    strConcat = strConcat + getRuleUri(sscServiceData);
                }
                break;
            case 4:
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
            case 6:
            case 7:
            case 8:
                strConcat = strConcat + getServiceUri(sscServiceData);
                break;
        }
        if (SscXmlFormat.isNamespaceSsSupported(slotId) || SscXmlFormat.isNamespaceCpSupported(slotId)) {
            String strConcat2 = strConcat.concat("?");
            if (SscXmlFormat.isNamespaceSsSupported(slotId)) {
                strConcat2 = strConcat2.concat("xmlns(ss=http://uri.etsi.org/ngn/params/xml/simservs/xcap)");
            }
            strConcat = strConcat2;
            if (SscXmlFormat.isNamespaceCpSupported(slotId)) {
                strConcat = strConcat.concat("xmlns(cp=urn:ietf:params:xml:ns:common-policy)");
            }
        }
        ImsLog.d("updateUri : ".concat(strConcat));
        return strConcat;
    }

    /* JADX INFO: renamed from: com.android.imsstack.enabler.ssc.SscUrl$1, reason: invalid class name */
    abstract /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$android$imsstack$enabler$ssc$ESsType;

        static {
            int[] iArr = new int[ESsType.values().length];
            $SwitchMap$com$android$imsstack$enabler$ssc$ESsType = iArr;
            try {
                iArr[ESsType.CF.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.ICB.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.OCB.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.CW.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.OIR.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.OIP.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.TIR.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.TIP.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
        }
    }

    private String getServiceUri(SscServiceData sscServiceData) {
        return "/" + SscXmlFormat.getSsElement(sscServiceData.getSlotId(), "simservs") + "/" + SscXmlFormat.getSsElement(sscServiceData.getSlotId(), sscServiceData.getSsType().getSsName());
    }

    private String getRuleUri(SscServiceData sscServiceData) {
        String ruleId = SscXmlFormat.getRuleId(sscServiceData.getSlotId(), sscServiceData.getServiceClass() == 80 ? 1 : 0, sscServiceData.getSsType().getSsName(), sscServiceData.getCondition());
        return getServiceUri(sscServiceData) + "/" + SscXmlFormat.getCpElement(sscServiceData.getSlotId(), "ruleset") + "/" + SscXmlFormat.getCpElement(sscServiceData.getSlotId(), "rule") + "%5B@id=%22" + ruleId + "%22%5D";
    }

    private String getRuleConditionUri(SscServiceData sscServiceData) {
        return getRuleUri(sscServiceData) + "/" + SscXmlFormat.getCpElement(sscServiceData.getSlotId(), "conditions");
    }

    private String getCfnrTimerUri(SscServiceData sscServiceData) {
        return getServiceUri(sscServiceData) + "/" + SscXmlFormat.getSsElement(sscServiceData.getSlotId(), "NoReplyTimer");
    }

    private String getXcapRootUri(int i) {
        String utServerFqdn = SscConfig.getUtServerFqdn(i);
        if (TextUtils.isEmpty(utServerFqdn)) {
            utServerFqdn = getSscUtils().getDomain(i, true);
            if (TextUtils.isEmpty(utServerFqdn)) {
                ImsLog.e("uriAddr is null");
                return null;
            }
        }
        int utServerPort = SscConfig.getUtServerPort(i);
        if (utServerPort <= 0) {
            utServerPort = SscConfig.isTls(i) ? 443 : 80;
        }
        String str = (SscConfig.isTls(i) ? "https://" : "http://") + utServerFqdn + ":" + utServerPort;
        ImsLog.d("uriAddr : ".concat(str));
        return str;
    }

    private String getUriPrefixFromConfig(int i) {
        String auidPrefix = SscConfig.getAuidPrefix(i);
        if (TextUtils.isEmpty(auidPrefix)) {
            return "";
        }
        return auidPrefix.startsWith("/") ? auidPrefix : "/".concat(auidPrefix);
    }

    protected SscUrl() {
    }

    protected SscUtils getSscUtils() {
        return SscUtils.getInstance();
    }
}
