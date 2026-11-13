package com.android.imsstack.enabler.ssc;

import android.text.TextUtils;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.core.agents.SimInterface;
import com.android.imsstack.core.agents.SubsInfoInterface;
import com.android.imsstack.core.agents.TelephonyInterface;
import com.android.imsstack.util.ImsLog;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/* JADX INFO: loaded from: classes.dex */
public class SscUtils {
    private static final SscUtils sSscUtils = new SscUtils();

    protected static int convertToAccessNetworkType(int i) {
        if (i != 1 && i != 2) {
            if (i != 3) {
                if (i == 13) {
                    return 3;
                }
                if (i == 20) {
                    return 6;
                }
                switch (i) {
                    default:
                        switch (i) {
                            case 15:
                            case 17:
                                break;
                            case 16:
                                break;
                            case 18:
                                return 5;
                            default:
                                return 0;
                        }
                    case 8:
                    case 9:
                    case 10:
                        return 2;
                }
            }
            return 2;
        }
        return 1;
    }

    protected static int convertToImsRadioNetworkType(int i) {
        if (i == 3) {
            return 1;
        }
        if (i == 13) {
            return 2;
        }
        if (i == 15) {
            return 1;
        }
        if (i == 20) {
            return 3;
        }
        if (i == 17) {
            return 1;
        }
        if (i == 18) {
            return 4;
        }
        switch (i) {
            case 8:
            case 9:
            case 10:
                return 1;
            default:
                return 0;
        }
    }

    protected static int getConditionFromSsType(int i) {
        if (i == 2) {
            return 0;
        }
        if (i == 4) {
            return 1;
        }
        if (i == 5) {
            return 2;
        }
        if (i == 6) {
            return 3;
        }
        if (i == 7) {
            return 6;
        }
        switch (i) {
            case 14:
                return 2;
            case 15:
                return 3;
            case 16:
                return 4;
            default:
                switch (i) {
                    case 18:
                        return 1;
                    case 19:
                        return 5;
                    case 20:
                        return 6;
                    default:
                        return -1;
                }
        }
    }

    protected static boolean isHttpPutEvent(int i) {
        return i >= 13211 && i <= 13222;
    }

    protected static SscUtils getInstance() {
        return sSscUtils;
    }

    protected int getTelephonySimType(int i) {
        SubsInfoInterface subsInfoInterface = getSubsInfoInterface(i);
        return (subsInfoInterface == null || subsInfoInterface.isIsimEnabled()) ? 5 : 2;
    }

    protected String getImpi(int i) {
        SimInterface simInterface = getSimInterface(i);
        String isimImpi = simInterface != null ? simInterface.getIsimImpi() : null;
        if (!TextUtils.isEmpty(isimImpi)) {
            return isimImpi;
        }
        ImsLog.w("wrong IMPI");
        return null;
    }

    protected String getImpu(int i) {
        SimInterface simInterface = getSimInterface(i);
        List isimImpu = simInterface != null ? simInterface.getIsimImpu() : null;
        if (isimImpu == null || isimImpu.isEmpty()) {
            ImsLog.w("wrong IMPU");
            return null;
        }
        return (String) isimImpu.get(0);
    }

    /* JADX WARN: Code duplicated, block: B:12:0x002b  */
    protected String getDomain(int i, boolean z) {
        String strSubstring;
        SubsInfoInterface subsInfoInterface = getSubsInfoInterface(i);
        if (subsInfoInterface == null) {
            return null;
        }
        if (subsInfoInterface.isIsimEnabled()) {
            String impi = getImpi(i);
            if (TextUtils.isEmpty(impi) || !impi.contains("@")) {
                strSubstring = null;
            } else {
                strSubstring = impi.substring(impi.lastIndexOf("@") + 1);
            }
        } else {
            strSubstring = null;
        }
        if (TextUtils.isEmpty(strSubstring)) {
            TelephonyInterface telephonyInterface = getTelephonyInterface(i);
            if (telephonyInterface == null) {
                return null;
            }
            String simMnc = telephonyInterface.getSimMnc();
            String simMcc = telephonyInterface.getSimMcc();
            if (TextUtils.isEmpty(simMnc) || TextUtils.isEmpty(simMcc)) {
                ImsLog.e("Wrong MNC : " + simMnc + " or MCC : " + simMcc);
                return null;
            }
            try {
                strSubstring = String.format(Locale.US, "ims.mnc%03d.mcc%03d.3gppnetwork.org", Integer.valueOf(Integer.parseInt(simMnc)), Integer.valueOf(Integer.parseInt(simMcc)));
            } catch (NumberFormatException e) {
                ImsLog.e(e.toString());
                return null;
            }
        }
        if (!z) {
            return strSubstring;
        }
        String str = "xcap." + strSubstring;
        return str.contains("3gppnetwork.org") ? str.replace("3gppnetwork.org", "pub.3gppnetwork.org") : str;
    }

    protected String getSscUserAgent(int i) {
        String imsUserAgent = SscConfig.getImsUserAgent(i);
        if (!TextUtils.isEmpty(imsUserAgent)) {
            return imsUserAgent + " 3gpp-gba";
        }
        return "3gpp-gba";
    }

    protected String getNumberFromUri(int i, String str) {
        if (TextUtils.isEmpty(str)) {
            return null;
        }
        if (str.startsWith("tel:") || str.startsWith("sip:") || str.startsWith("sips:")) {
            String strSubstring = str.substring(str.indexOf(":") + 1);
            if (strSubstring.contains(";")) {
                strSubstring = strSubstring.substring(0, strSubstring.indexOf(";"));
            }
            str = strSubstring;
            if (str.contains("@")) {
                str = str.substring(0, str.indexOf("@"));
            }
        }
        String countryCodeToReplaceZeroWithCountryCode = SscConfig.getCountryCodeToReplaceZeroWithCountryCode(i);
        if (!TextUtils.isEmpty(countryCodeToReplaceZeroWithCountryCode) && str.startsWith("0")) {
            str = countryCodeToReplaceZeroWithCountryCode + str.substring(1);
        }
        String countryCodeToReplaceCountryCodeWithZero = SscConfig.getCountryCodeToReplaceCountryCodeWithZero(i);
        if (!TextUtils.isEmpty(countryCodeToReplaceCountryCodeWithZero) && str.startsWith(countryCodeToReplaceCountryCodeWithZero)) {
            str = "0".concat(str.substring(countryCodeToReplaceCountryCodeWithZero.length()));
        }
        ImsLog.d("number is ".concat(str));
        return str;
    }

    protected String getUriFromNumber(int i, String str) {
        String str2;
        if (TextUtils.isEmpty(str)) {
            return "";
        }
        String phoneContextForTargetAddress = SscConfig.getPhoneContextForTargetAddress(i);
        if (TextUtils.isEmpty(phoneContextForTargetAddress)) {
            phoneContextForTargetAddress = getDomain(i, false);
        }
        if (phoneContextForTargetAddress == null) {
            ImsLog.w("Domain is null !!!");
            return str;
        }
        String countryCodeToReplaceZeroWithCountryCode = SscConfig.getCountryCodeToReplaceZeroWithCountryCode(i);
        if (!TextUtils.isEmpty(countryCodeToReplaceZeroWithCountryCode) && str.startsWith("0")) {
            str = countryCodeToReplaceZeroWithCountryCode + str.substring(1);
        }
        String countryCodeToReplaceCountryCodeWithZero = SscConfig.getCountryCodeToReplaceCountryCodeWithZero(i);
        if (!TextUtils.isEmpty(countryCodeToReplaceCountryCodeWithZero) && str.startsWith(countryCodeToReplaceCountryCodeWithZero)) {
            str = "0".concat(str.substring(countryCodeToReplaceCountryCodeWithZero.length()));
        }
        int uriTypeForCfTargetNumber = SscConfig.getUriTypeForCfTargetNumber(i);
        ImsLog.d("number : " + str + ", uriType : " + uriTypeForCfTargetNumber + ", domain : " + phoneContextForTargetAddress);
        if (uriTypeForCfTargetNumber == 0) {
            str2 = "tel:" + str;
            if (!str.startsWith("+")) {
                str2 = str2 + ";phone-context=" + phoneContextForTargetAddress;
            }
        } else if (uriTypeForCfTargetNumber == 1) {
            String str3 = "sip:" + str;
            if (!str.startsWith("+")) {
                str3 = str3 + ";phone-context=" + phoneContextForTargetAddress;
            }
            str2 = str3 + "@" + phoneContextForTargetAddress + ";user=phone";
        } else {
            ImsLog.w("Uri type is wrong");
            return str;
        }
        ImsLog.d("uri is ".concat(str2));
        return str2;
    }

    public static Element getElementByName(Element element, String str) {
        NodeList nodeListByName = getNodeListByName(element, str);
        if (nodeListByName.getLength() == 0) {
            return null;
        }
        return (Element) nodeListByName.item(0);
    }

    public static NodeList getNodeListByName(Element element, String str) {
        SscNodeListImpl sscNodeListImpl = new SscNodeListImpl();
        getAllNodesByName(sscNodeListImpl, element, str);
        return sscNodeListImpl;
    }

    private static void getAllNodesByName(SscNodeListImpl sscNodeListImpl, Element element, String str) {
        String nodeName = element.getNodeName();
        if (nodeName.contains(":")) {
            nodeName = nodeName.split(":")[1];
        }
        if (str.equals(nodeName)) {
            sscNodeListImpl.add(element);
        }
        NodeList childNodes = element.getChildNodes();
        for (int i = 0; i < childNodes.getLength(); i++) {
            Node nodeItem = childNodes.item(i);
            if (nodeItem.getNodeType() == 1) {
                getAllNodesByName(sscNodeListImpl, (Element) nodeItem, str);
            }
        }
    }

    /* JADX INFO: renamed from: com.android.imsstack.enabler.ssc.SscUtils$1, reason: invalid class name */
    abstract /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$android$imsstack$enabler$ssc$ESsType;

        static {
            int[] iArr = new int[ESsType.values().length];
            $SwitchMap$com$android$imsstack$enabler$ssc$ESsType = iArr;
            try {
                iArr[ESsType.OIP.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.OIR.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.TIP.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.TIR.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.CF.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.OCB.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.ICB.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.CW.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
        }
    }

    protected static int getSupplementaryServiceTypeForCarrierConfig(ESsType eSsType, int i) {
        switch (AnonymousClass1.$SwitchMap$com$android$imsstack$enabler$ssc$ESsType[eSsType.ordinal()]) {
            case 1:
                return 8;
            case 2:
                return 10;
            case 3:
                return 9;
            case 4:
                return 11;
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                if (i == 0) {
                    return 2;
                }
                if (i == 1) {
                    return 4;
                }
                if (i == 2) {
                    return 5;
                }
                if (i == 3) {
                    return 6;
                }
                if (i == 4) {
                    return 1;
                }
                if (i == 5) {
                    return 3;
                }
                return i == 6 ? 7 : -1;
            case 6:
            case 7:
                if (i == 2) {
                    return 14;
                }
                if (i == 3) {
                    return 15;
                }
                if (i == 4) {
                    return 16;
                }
                if (i == 1) {
                    return 18;
                }
                if (i == 5) {
                    return 19;
                }
                return i == 6 ? 20 : -1;
            case 8:
                return 0;
            default:
                return -1;
        }
    }

    protected long getCurrentUtcTimeEpochMs() {
        return Instant.now().toEpochMilli();
    }

    protected SscUtils() {
    }

    protected SimInterface getSimInterface(int i) {
        return (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, i);
    }

    protected SubsInfoInterface getSubsInfoInterface(int i) {
        return (SubsInfoInterface) AgentFactory.getInstance().getAgent(SubsInfoInterface.class, i);
    }

    protected TelephonyInterface getTelephonyInterface(int i) {
        return (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, i);
    }
}
