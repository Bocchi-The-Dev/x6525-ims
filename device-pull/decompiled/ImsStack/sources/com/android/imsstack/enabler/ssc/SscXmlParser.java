package com.android.imsstack.enabler.ssc;

import android.text.TextUtils;
import android.util.SparseBooleanArray;
import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.enabler.ssc.data.CbServiceData;
import com.android.imsstack.enabler.ssc.data.CfServiceData;
import com.android.imsstack.enabler.ssc.data.CwServiceData;
import com.android.imsstack.enabler.ssc.data.ErrorResponseData;
import com.android.imsstack.enabler.ssc.data.OipServiceData;
import com.android.imsstack.enabler.ssc.data.OirServiceData;
import com.android.imsstack.enabler.ssc.data.SscRuleData;
import com.android.imsstack.enabler.ssc.data.SscRuleElement;
import com.android.imsstack.enabler.ssc.data.SscServiceData;
import com.android.imsstack.enabler.ssc.data.SscServiceQueryData;
import com.android.imsstack.enabler.ssc.data.TipServiceData;
import com.android.imsstack.enabler.ssc.data.TirServiceData;
import com.android.imsstack.util.ImsLog;
import java.util.ArrayList;
import java.util.function.Predicate;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/* JADX INFO: loaded from: classes.dex */
public class SscXmlParser {
    public SscXmlParser() {
        ImsLog.d("");
    }

    public SscServiceData getSscServiceFromDoc(SscServiceQueryData sscServiceQueryData, Document document, Document document2) {
        SscServiceData oipServiceData;
        int slotId = sscServiceQueryData.getSlotId();
        ImsLog.d(slotId, "");
        if (document == null) {
            ImsLog.e(slotId, "document is null");
            return null;
        }
        int responseCode = sscServiceQueryData.getResponseCode();
        if (responseCode < 200 || responseCode >= 300) {
            return getErrorData(sscServiceQueryData, document);
        }
        switch (AnonymousClass1.$SwitchMap$com$android$imsstack$enabler$ssc$ESsType[sscServiceQueryData.getSsType().ordinal()]) {
            case 1:
                oipServiceData = getOipServiceData(sscServiceQueryData, document);
                break;
            case 2:
                oipServiceData = getOirServiceData(sscServiceQueryData, document);
                break;
            case 3:
                oipServiceData = getTipServiceData(sscServiceQueryData, document);
                break;
            case 4:
                oipServiceData = getTirServiceData(sscServiceQueryData, document);
                break;
            case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                oipServiceData = getCfServiceData(sscServiceQueryData, document);
                break;
            case 6:
            case 7:
                oipServiceData = getCbServiceData(sscServiceQueryData, document);
                break;
            case 8:
                oipServiceData = getCwServiceData(sscServiceQueryData, document);
                break;
            case 9:
                updateTagsAndRules(slotId, document);
                if (SscConfig.insertNewRule(slotId)) {
                    updateCfProvisionStatusFromServiceCapability(slotId, document);
                    updateCbProvisionStatusFromServiceCapability(slotId, document);
                }
                oipServiceData = new SscServiceData(slotId, sscServiceQueryData.getSsType(), sscServiceQueryData.getEventNumber(), sscServiceQueryData.getTransactionId(), 1);
                break;
            default:
                ImsLog.e("Invalid SS Type");
                return null;
        }
        if (oipServiceData != null && sscServiceQueryData.getSsType() != ESsType.NONE) {
            updateCachedDoc(sscServiceQueryData, document, document2);
        }
        return oipServiceData;
    }

    /* JADX INFO: renamed from: com.android.imsstack.enabler.ssc.SscXmlParser$1, reason: invalid class name */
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
            try {
                $SwitchMap$com$android$imsstack$enabler$ssc$ESsType[ESsType.NONE.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
        }
    }

    protected void updateTagsAndRules(int i, Document document) {
        Element documentElement = document.getDocumentElement();
        updateTags(i, documentElement);
        updateRuleIds(i, documentElement);
        checkCfnrTimerPosition(i, documentElement);
        checkCfnlRuleExist(i, documentElement);
        SscXmlFormat.displayTags(i);
    }

    private void updateCachedDoc(SscServiceQueryData sscServiceQueryData, Document document, Document document2) {
        Node nodeItem;
        if (document2 == null) {
            return;
        }
        NodeList elementsByTagName = document2.getElementsByTagName(SscXmlFormat.getSsElement(sscServiceQueryData.getSlotId(), sscServiceQueryData.getSsType().getSsName()));
        if (elementsByTagName.getLength() == 0 || (nodeItem = elementsByTagName.item(0)) == null) {
            return;
        }
        nodeItem.getParentNode().replaceChild(document2.importNode(document.getDocumentElement(), true), nodeItem);
    }

    private void updateTags(int i, Node node) {
        if (node != null && node.getNodeType() == 1) {
            String nodeName = node.getNodeName();
            if (TextUtils.isEmpty(nodeName)) {
                return;
            }
            String[] strArrSplit = nodeName.split(":");
            if (strArrSplit.length > 1) {
                if (isNamespaceValid(strArrSplit[0])) {
                    SscXmlFormat.setTag(i, strArrSplit[1], strArrSplit[0]);
                } else {
                    ImsLog.d(i, "Invalid namespace : " + strArrSplit[0]);
                }
            } else {
                SscXmlFormat.setTag(i, strArrSplit[0], "");
            }
            if (node.hasChildNodes()) {
                NodeList childNodes = node.getChildNodes();
                for (int i2 = 0; i2 < childNodes.getLength(); i2++) {
                    updateTags(i, childNodes.item(i2));
                }
            }
        }
    }

    private void updateRuleIdForService(int i, ESsType eSsType, Element element) {
        Element elementByName = SscUtils.getElementByName(element, eSsType.getSsName());
        if (elementByName == null) {
            ImsLog.d(i, eSsType.getSsName() + " is null");
            return;
        }
        ArrayList ruleSetData = getRuleSetData(new SscServiceQueryData(i, eSsType, 13201, 0, 81), elementByName);
        if (ruleSetData == null) {
            return;
        }
        SparseBooleanArray sparseBooleanArray = new SparseBooleanArray();
        int size = ruleSetData.size();
        int i2 = 0;
        while (i2 < size) {
            Object obj = ruleSetData.get(i2);
            i2++;
            SscRuleData sscRuleData = (SscRuleData) obj;
            if (sscRuleData.getSsCondition() != -1) {
                int serviceClass = sscRuleData.getServiceClass();
                int ssCondition = sscRuleData.getSsCondition();
                if (SscServiceClassUtil.hasVideo(serviceClass)) {
                    SscXmlFormat.setRuleId(i, 1, eSsType.getSsName(), sscRuleData.getSsCondition(), sscRuleData.getRuleId());
                } else if (!sparseBooleanArray.get(ssCondition)) {
                    if (SscServiceClassUtil.hasVoice(serviceClass)) {
                        sparseBooleanArray.put(ssCondition, true);
                    }
                    SscXmlFormat.setRuleId(i, 0, eSsType.getSsName(), sscRuleData.getSsCondition(), sscRuleData.getRuleId());
                }
            }
        }
    }

    private void updateRuleIds(int i, Element element) {
        ImsLog.d(i, "");
        if (element == null) {
            return;
        }
        updateRuleIdForService(i, ESsType.CF, element);
        updateRuleIdForService(i, ESsType.ICB, element);
        updateRuleIdForService(i, ESsType.OCB, element);
    }

    private void checkCfnrTimerPosition(int i, Element element) {
        Element elementByName = SscUtils.getElementByName(element, "NoReplyTimer");
        if (elementByName == null) {
            SscXmlFormat.setIsNoReplyTimerOmitted(i, true);
            if (SscConfig.getCfnrTimerUpdateMethod(i) == 1) {
                SscXmlFormat.setIsNoReplyTimerInRule(i, false);
                return;
            } else {
                if (SscConfig.getCfnrTimerUpdateMethod(i) == 2) {
                    SscXmlFormat.setIsNoReplyTimerInRule(i, true);
                    return;
                }
                return;
            }
        }
        if (!elementByName.getParentNode().getParentNode().isEqualNode(element)) {
            SscXmlFormat.setIsNoReplyTimerInRule(i, true);
        } else {
            SscXmlFormat.setIsNoReplyTimerInRule(i, false);
        }
    }

    private void checkCfnlRuleExist(int i, Element element) {
        if (SscUtils.getElementByName(element, "not-registered") != null) {
            SscXmlFormat.setCfnlExist(i, true);
        } else {
            SscXmlFormat.setCfnlExist(i, false);
        }
    }

    private SscServiceData getErrorData(SscServiceQueryData sscServiceQueryData, Document document) {
        ErrorResponseData errorResponseData = new ErrorResponseData(sscServiceQueryData.getSlotId(), sscServiceQueryData.getSsType(), sscServiceQueryData.getEventNumber(), sscServiceQueryData.getTransactionId(), 0, sscServiceQueryData.getResponseCode(), getErrorPhrase(document.getDocumentElement()));
        ImsLog.d(errorResponseData.toString());
        return errorResponseData;
    }

    private OipServiceData getOipServiceData(SscServiceQueryData sscServiceQueryData, Document document) {
        int slotId = sscServiceQueryData.getSlotId();
        Element elementByName = SscUtils.getElementByName(document.getDocumentElement(), "originating-identity-presentation");
        if (elementByName == null) {
            ImsLog.e(slotId, "originating-identity-presentation element is null");
            return null;
        }
        OipServiceData oipServiceData = new OipServiceData(slotId, sscServiceQueryData.getSsType(), sscServiceQueryData.getEventNumber(), sscServiceQueryData.getTransactionId(), getActiveAttribute(elementByName));
        ImsLog.d(slotId, oipServiceData.toString());
        return oipServiceData;
    }

    private OirServiceData getOirServiceData(SscServiceQueryData sscServiceQueryData, Document document) {
        int i;
        int i2;
        int slotId = sscServiceQueryData.getSlotId();
        Element elementByName = SscUtils.getElementByName(document.getDocumentElement(), "originating-identity-presentation-restriction");
        if (elementByName == null) {
            ImsLog.e(slotId, "originating-identity-presentation-restriction element is null");
            return null;
        }
        if (getActiveAttribute(elementByName) == 1) {
            Element elementByName2 = SscUtils.getElementByName(document.getDocumentElement(), "default-behaviour");
            if (elementByName2 == null || !"presentation-not-restricted".equalsIgnoreCase(elementByName2.getTextContent().trim())) {
                i2 = 3;
                i = 1;
            } else {
                i2 = 4;
                i = 2;
            }
        } else {
            i = 2;
            i2 = 0;
        }
        OirServiceData oirServiceData = new OirServiceData(slotId, sscServiceQueryData.getSsType(), sscServiceQueryData.getEventNumber(), sscServiceQueryData.getTransactionId(), i2 == 3 ? 1 : 0, i2, i);
        ImsLog.d(slotId, oirServiceData.toString());
        return oirServiceData;
    }

    private TipServiceData getTipServiceData(SscServiceQueryData sscServiceQueryData, Document document) {
        int slotId = sscServiceQueryData.getSlotId();
        Element elementByName = SscUtils.getElementByName(document.getDocumentElement(), "terminating-identity-presentation");
        if (elementByName == null) {
            ImsLog.e(slotId, "terminating-identity-presentation element is null");
            return null;
        }
        TipServiceData tipServiceData = new TipServiceData(slotId, sscServiceQueryData.getSsType(), sscServiceQueryData.getEventNumber(), sscServiceQueryData.getTransactionId(), getActiveAttribute(elementByName));
        ImsLog.d(slotId, tipServiceData.toString());
        return tipServiceData;
    }

    private TirServiceData getTirServiceData(SscServiceQueryData sscServiceQueryData, Document document) {
        Element elementByName;
        int slotId = sscServiceQueryData.getSlotId();
        Element elementByName2 = SscUtils.getElementByName(document.getDocumentElement(), "terminating-identity-presentation-restriction");
        if (elementByName2 == null) {
            ImsLog.e(slotId, "terminating-identity-presentation-restriction element is null");
            return null;
        }
        int i = (getActiveAttribute(elementByName2) != 1 || ((elementByName = SscUtils.getElementByName(document.getDocumentElement(), "default-behaviour")) != null && "presentation-not-restricted".equalsIgnoreCase(elementByName.getTextContent().trim()))) ? 0 : 1;
        TirServiceData tirServiceData = new TirServiceData(slotId, sscServiceQueryData.getSsType(), sscServiceQueryData.getEventNumber(), sscServiceQueryData.getTransactionId(), i == 1 ? 1 : 0, i);
        ImsLog.d(slotId, tirServiceData.toString());
        return tirServiceData;
    }

    private SscServiceData getCfServiceData(SscServiceQueryData sscServiceQueryData, Document document) {
        int slotId = sscServiceQueryData.getSlotId();
        Element elementByName = SscUtils.getElementByName(document.getDocumentElement(), "communication-diversion");
        if (elementByName == null) {
            ImsLog.e(slotId, "communication-diversion element is null");
            return null;
        }
        CfServiceData cfServiceData = new CfServiceData(slotId, sscServiceQueryData.getSsType(), sscServiceQueryData.getEventNumber(), sscServiceQueryData.getTransactionId(), getActiveAttribute(elementByName), sscServiceQueryData.getCondition(), getNoPeplyTimer(slotId, elementByName), getRuleSetData(sscServiceQueryData, elementByName));
        ImsLog.d(slotId, cfServiceData.toString());
        return cfServiceData;
    }

    private void updateCfProvisionStatusFromServiceCapability(int i, Document document) {
        Element elementByName = SscUtils.getElementByName(document.getDocumentElement(), "communication-diversion-serv-cap");
        if (elementByName == null) {
            ImsLog.e(i, "communication-diversion-serv-cap element is null");
            return;
        }
        if (getActiveAttribute(elementByName) == 0) {
            return;
        }
        Element elementByName2 = SscUtils.getElementByName(elementByName, "serv-cap-conditions");
        if (elementByName2 == null) {
            ImsLog.e(i, "serv-cap-conditions element is null");
            return;
        }
        Element elementByName3 = SscUtils.getElementByName(elementByName2, "serv-cap-unconditional");
        if (elementByName3 != null) {
            SscXmlFormat.setProvisionStatus(i, "communication-diversion-serv-cap", 0, getProvisionedAttribute(elementByName3));
        }
        Element elementByName4 = SscUtils.getElementByName(elementByName2, "serv-cap-busy");
        if (elementByName4 != null) {
            SscXmlFormat.setProvisionStatus(i, "communication-diversion-serv-cap", 1, getProvisionedAttribute(elementByName4));
        }
        Element elementByName5 = SscUtils.getElementByName(elementByName2, "serv-cap-no-answer");
        if (elementByName5 != null) {
            SscXmlFormat.setProvisionStatus(i, "communication-diversion-serv-cap", 2, getProvisionedAttribute(elementByName5));
        }
        Element elementByName6 = SscUtils.getElementByName(elementByName2, "serv-cap-not-reachable");
        if (elementByName6 != null) {
            SscXmlFormat.setProvisionStatus(i, "communication-diversion-serv-cap", 3, getProvisionedAttribute(elementByName6));
        }
        Element elementByName7 = SscUtils.getElementByName(elementByName2, "serv-cap-not-registered");
        if (elementByName7 != null) {
            SscXmlFormat.setProvisionStatus(i, "communication-diversion-serv-cap", 6, getProvisionedAttribute(elementByName7));
        }
        Element elementByName8 = SscUtils.getElementByName(elementByName2, "serv-cap-media");
        if (elementByName8 != null) {
            NodeList nodeListByName = SscUtils.getNodeListByName(elementByName8, "media");
            for (int i2 = 0; i2 < nodeListByName.getLength(); i2++) {
                String strTrim = nodeListByName.item(i2).getTextContent().trim();
                if ("audio".equalsIgnoreCase(strTrim)) {
                    SscXmlFormat.setMediaCapability(i, "communication-diversion-serv-cap", 0, true);
                } else if ("video".equalsIgnoreCase(strTrim)) {
                    SscXmlFormat.setMediaCapability(i, "communication-diversion-serv-cap", 1, true);
                }
            }
        }
    }

    private SscServiceData getCbServiceData(SscServiceQueryData sscServiceQueryData, Document document) {
        Element elementByName;
        int slotId = sscServiceQueryData.getSlotId();
        if (sscServiceQueryData.getSsType() == ESsType.ICB) {
            elementByName = SscUtils.getElementByName(document.getDocumentElement(), "incoming-communication-barring");
        } else {
            elementByName = SscUtils.getElementByName(document.getDocumentElement(), "outgoing-communication-barring");
        }
        if (elementByName == null) {
            ImsLog.e(slotId, "cb element is null");
            return null;
        }
        CbServiceData cbServiceData = new CbServiceData(slotId, sscServiceQueryData.getSsType(), sscServiceQueryData.getEventNumber(), sscServiceQueryData.getTransactionId(), getActiveAttribute(elementByName), sscServiceQueryData.getCondition(), getRuleSetData(sscServiceQueryData, elementByName));
        ImsLog.d(slotId, cbServiceData.toString());
        return cbServiceData;
    }

    private void updateCbProvisionStatusFromServiceCapability(int i, Document document) {
        Element elementByName = SscUtils.getElementByName(document.getDocumentElement(), "communication-barring-serv-cap");
        if (elementByName == null) {
            ImsLog.e(i, "communication-barring-serv-cap element is null");
            return;
        }
        if (getActiveAttribute(elementByName) == 0) {
            return;
        }
        Element elementByName2 = SscUtils.getElementByName(elementByName, "serv-cap-conditions");
        if (elementByName2 == null) {
            ImsLog.e(i, "serv-cap-conditions element is null");
            return;
        }
        Element elementByName3 = SscUtils.getElementByName(elementByName2, "serv-cap-unconditional");
        if (elementByName3 != null) {
            SscXmlFormat.setProvisionStatus(i, "communication-barring-serv-cap", 1, getProvisionedAttribute(elementByName3));
            SscXmlFormat.setProvisionStatus(i, "communication-barring-serv-cap", 2, getProvisionedAttribute(elementByName3));
        }
        Element elementByName4 = SscUtils.getElementByName(elementByName2, "serv-cap-international");
        if (elementByName4 != null) {
            SscXmlFormat.setProvisionStatus(i, "communication-barring-serv-cap", 3, getProvisionedAttribute(elementByName4));
        }
        Element elementByName5 = SscUtils.getElementByName(elementByName2, "serv-cap-international-exHC");
        if (elementByName5 != null) {
            SscXmlFormat.setProvisionStatus(i, "communication-barring-serv-cap", 4, getProvisionedAttribute(elementByName5));
        }
        Element elementByName6 = SscUtils.getElementByName(elementByName2, "serv-cap-roaming");
        if (elementByName6 != null) {
            SscXmlFormat.setProvisionStatus(i, "communication-barring-serv-cap", 5, getProvisionedAttribute(elementByName6));
        }
        Element elementByName7 = SscUtils.getElementByName(elementByName2, "serv-cap-anonymous");
        if (elementByName7 != null) {
            SscXmlFormat.setProvisionStatus(i, "communication-barring-serv-cap", 6, getProvisionedAttribute(elementByName7));
        }
        Element elementByName8 = SscUtils.getElementByName(elementByName2, "serv-cap-media");
        if (elementByName8 != null) {
            NodeList nodeListByName = SscUtils.getNodeListByName(elementByName8, "media");
            for (int i2 = 0; i2 < nodeListByName.getLength(); i2++) {
                String strTrim = nodeListByName.item(i2).getTextContent().trim();
                if ("audio".equalsIgnoreCase(strTrim)) {
                    SscXmlFormat.setMediaCapability(i, "communication-barring-serv-cap", 0, true);
                } else if ("video".equalsIgnoreCase(strTrim)) {
                    SscXmlFormat.setMediaCapability(i, "communication-barring-serv-cap", 1, true);
                }
            }
        }
    }

    private SscServiceData getCwServiceData(SscServiceQueryData sscServiceQueryData, Document document) {
        int slotId = sscServiceQueryData.getSlotId();
        Element elementByName = SscUtils.getElementByName(document.getDocumentElement(), "communication-waiting");
        if (elementByName == null) {
            ImsLog.e(slotId, "communication-waiting element is null");
            return null;
        }
        CwServiceData cwServiceData = new CwServiceData(slotId, sscServiceQueryData.getSsType(), sscServiceQueryData.getEventNumber(), sscServiceQueryData.getTransactionId(), getActiveAttribute(elementByName));
        ImsLog.d(slotId, cwServiceData.toString());
        return cwServiceData;
    }

    private String getErrorPhrase(Node node) {
        if (node.getNodeType() != 1) {
            return null;
        }
        Element element = (Element) node;
        String attribute = element.getAttribute("phrase");
        if (!TextUtils.isEmpty(attribute)) {
            return attribute;
        }
        if (!element.hasChildNodes()) {
            return null;
        }
        for (int i = 0; i < element.getChildNodes().getLength(); i++) {
            String errorPhrase = getErrorPhrase(element.getChildNodes().item(i));
            if (!TextUtils.isEmpty(errorPhrase)) {
                return errorPhrase;
            }
        }
        return null;
    }

    private ArrayList getRuleSetData(SscServiceQueryData sscServiceQueryData, Element element) {
        SscRuleData ruleData;
        int slotId = sscServiceQueryData.getSlotId();
        NodeList nodeListByName = SscUtils.getNodeListByName(element, "rule");
        ArrayList arrayList = null;
        if (nodeListByName.getLength() == 0) {
            ImsLog.d(slotId, "No rules");
            return null;
        }
        int i = 0;
        for (int i2 = 0; i2 < nodeListByName.getLength(); i2++) {
            Element element2 = (Element) nodeListByName.item(i2);
            String attribute = element2.getAttribute("id");
            ImsLog.d(slotId, "RuleId : " + attribute);
            if (!TextUtils.isEmpty(attribute) && (ruleData = getRuleData(sscServiceQueryData, element2)) != null && ruleData.getSsCondition() != -1 && isRequestedData(sscServiceQueryData, ruleData)) {
                ruleData.setRuleId(attribute);
                if (arrayList == null) {
                    arrayList = new ArrayList();
                }
                arrayList.add(ruleData);
            }
        }
        if (arrayList != null && arrayList.size() > 1 && sscServiceQueryData.getServiceClass() == 1) {
            final SparseBooleanArray sparseBooleanArray = new SparseBooleanArray();
            int size = arrayList.size();
            while (i < size) {
                Object obj = arrayList.get(i);
                i++;
                SscRuleData sscRuleData = (SscRuleData) obj;
                if (sscRuleData.getServiceClass() == 1) {
                    sparseBooleanArray.put(sscRuleData.getSsCondition(), true);
                }
            }
            arrayList.iterator();
            arrayList.removeIf(new Predicate() { // from class: com.android.imsstack.enabler.ssc.SscXmlParser$$ExternalSyntheticLambda0
                @Override // java.util.function.Predicate
                public final boolean test(Object obj2) {
                    return SscXmlParser.m580$r8$lambda$f3TNkjI0puOqBZjo5MQfUBsVJI(sparseBooleanArray, (SscRuleData) obj2);
                }
            });
        }
        return arrayList;
    }

    /* JADX INFO: renamed from: $r8$lambda$f3TNkjI0puO-qBZjo5MQfUBsVJI, reason: not valid java name */
    public static /* synthetic */ boolean m580$r8$lambda$f3TNkjI0puOqBZjo5MQfUBsVJI(SparseBooleanArray sparseBooleanArray, SscRuleData sscRuleData) {
        return sscRuleData.getServiceClass() == 0 && sparseBooleanArray.get(sscRuleData.getSsCondition());
    }

    private SscRuleData getRuleData(SscServiceQueryData sscServiceQueryData, Element element) {
        int slotId = sscServiceQueryData.getSlotId();
        Element elementByName = SscUtils.getElementByName(element, "conditions");
        if (elementByName == null) {
            ImsLog.e(slotId, "conditions element is null");
            return null;
        }
        SscRuleData sscRuleData = new SscRuleData();
        setConditionData(slotId, sscServiceQueryData.getSsType(), elementByName, sscRuleData);
        Element elementByName2 = SscUtils.getElementByName(element, "actions");
        if (elementByName2 != null) {
            setActionData(slotId, elementByName2, sscRuleData);
        }
        return sscRuleData;
    }

    private void setConditionData(int i, ESsType eSsType, Element element, SscRuleData sscRuleData) {
        ArrayList arrayList = new ArrayList();
        String str = null;
        int i2 = 1;
        if (element.hasChildNodes()) {
            NodeList childNodes = element.getChildNodes();
            int i3 = 1;
            for (int i4 = 0; i4 < childNodes.getLength(); i4++) {
                Node nodeItem = childNodes.item(i4);
                if (nodeItem != null && nodeItem.getNodeType() == 1) {
                    String nodeName = nodeItem.getNodeName();
                    if (!TextUtils.isEmpty(nodeName)) {
                        ImsLog.d(i, "conditionName : " + nodeName);
                        if (isRuleCondition(nodeName)) {
                            arrayList.add(new SscRuleElement("conditions", nodeName));
                            str = nodeName;
                        } else if (nodeName.endsWith("rule-deactivated")) {
                            i3 = 0;
                        } else if (nodeName.endsWith("media")) {
                            String textContent = nodeItem.getTextContent();
                            ImsLog.d(i, "Media Tag : " + textContent);
                            if ("audio".equalsIgnoreCase(textContent)) {
                                sscRuleData.addServiceClass(1);
                            } else if ("video".equalsIgnoreCase(textContent)) {
                                sscRuleData.addServiceClass(80);
                            }
                        }
                    }
                }
            }
            i2 = i3;
        }
        sscRuleData.setSsCondition(getIntCondition(eSsType, str));
        sscRuleData.setState(i2);
        sscRuleData.setConditionList(arrayList);
    }

    private void setActionData(int i, Element element, SscRuleData sscRuleData) {
        if (element.hasChildNodes()) {
            ArrayList arrayList = new ArrayList();
            NodeList childNodes = element.getChildNodes();
            for (int i2 = 0; i2 < childNodes.getLength(); i2++) {
                Node nodeItem = childNodes.item(i2);
                if (nodeItem != null && nodeItem.getNodeType() == 1) {
                    String nodeName = nodeItem.getNodeName();
                    if (!TextUtils.isEmpty(nodeName)) {
                        ImsLog.d(i, "actionName : " + nodeName);
                        if (nodeName.endsWith("forward-to")) {
                            String targetNumberInForwardTo = getTargetNumberInForwardTo(i, (Element) nodeItem);
                            if (!TextUtils.isEmpty(targetNumberInForwardTo)) {
                                sscRuleData.setForwardToNumber(targetNumberInForwardTo);
                            }
                        } else if (nodeItem.getTextContent() != null) {
                            arrayList.add(new SscRuleElement(nodeName, nodeItem.getTextContent()));
                        }
                    }
                }
            }
            sscRuleData.setActionList(arrayList);
        }
    }

    private int getIntCondition(ESsType eSsType, String str) {
        if (eSsType == ESsType.CF) {
            if (str == null) {
                return 0;
            }
            if (str.endsWith("busy")) {
                return 1;
            }
            if (str.endsWith("no-answer")) {
                return 2;
            }
            if (str.endsWith("not-reachable")) {
                return 3;
            }
            return str.endsWith("not-registered") ? 6 : 0;
        }
        if (eSsType == ESsType.OCB) {
            if (str == null) {
                return 2;
            }
            if (str.endsWith("international")) {
                return 3;
            }
            return str.endsWith("international-exHC") ? 4 : 2;
        }
        if (eSsType != ESsType.ICB) {
            return -1;
        }
        if (str == null) {
            return 1;
        }
        if (str.endsWith("roaming")) {
            return 5;
        }
        return str.endsWith("anonymous") ? 6 : 1;
    }

    private boolean isRuleCondition(String str) {
        return str.endsWith("busy") || str.endsWith("no-answer") || str.endsWith("not-reachable") || str.endsWith("not-registered") || str.endsWith("international") || str.endsWith("international-exHC") || str.endsWith("roaming") || str.endsWith("anonymous");
    }

    private boolean isRequestedData(SscServiceQueryData sscServiceQueryData, SscRuleData sscRuleData) {
        if (sscServiceQueryData != null && sscRuleData != null) {
            if (sscServiceQueryData.getEventNumber() == 13201) {
                return true;
            }
            if (sscServiceQueryData.getServiceClass() == 1 && SscServiceClassUtil.hasVideo(sscRuleData.getServiceClass())) {
                return false;
            }
            if (sscServiceQueryData.getServiceClass() == 80 && !SscServiceClassUtil.hasVideo(sscRuleData.getServiceClass())) {
                return false;
            }
            int condition = sscServiceQueryData.getCondition();
            int ssCondition = sscRuleData.getSsCondition();
            if (sscServiceQueryData.getSsType() == ESsType.CF) {
                if (condition == 4) {
                    return true;
                }
                if (condition == 5 && ssCondition != 0) {
                    return true;
                }
            }
            if (condition == ssCondition) {
                return true;
            }
        }
        return false;
    }

    private String getTargetNumberInForwardTo(int i, Element element) {
        Element elementByName = SscUtils.getElementByName(element, "target");
        if (elementByName != null) {
            return SscUtils.getInstance().getNumberFromUri(i, elementByName.getTextContent().trim());
        }
        return null;
    }

    private int getActiveAttribute(Element element) {
        return !"false".equalsIgnoreCase(element.getAttribute("active")) ? 1 : 0;
    }

    private boolean getProvisionedAttribute(Element element) {
        return !"false".equalsIgnoreCase(element.getAttribute("provisioned"));
    }

    private int getNoPeplyTimer(int i, Element element) {
        Element elementByName = SscUtils.getElementByName(element, "NoReplyTimer");
        int i2 = elementByName != null ? Integer.parseInt(elementByName.getTextContent().trim()) : -1;
        ImsLog.d("noReplyTimer is " + i2);
        return i2;
    }

    private static boolean isNamespaceValid(String str) {
        if ("ss:".equals(str + ":")) {
            return true;
        }
        if ("cp:".equals(str + ":")) {
            return true;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(str);
        sb.append(":");
        return "xe:".equals(sb.toString());
    }
}
