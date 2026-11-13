package com.android.imsstack.enabler.ssc;

import android.text.TextUtils;
import com.android.imsstack.enabler.ssc.data.CfServiceUpdateData;
import com.android.imsstack.enabler.ssc.data.SscServiceData;
import com.android.imsstack.util.ImsLog;
import java.util.LinkedHashMap;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/* JADX INFO: loaded from: classes.dex */
public class SscXmlCreator {
    private final LinkedHashMap mXmlCreatorTable;

    public interface IXmlCreator {
        Element createXmlElement(Document document, SscServiceData sscServiceData);
    }

    public SscXmlCreator() {
        ImsLog.d("");
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        this.mXmlCreatorTable = linkedHashMap;
        linkedHashMap.put(ESsType.OIP, new XmlCreatorOip());
        linkedHashMap.put(ESsType.OIR, new XmlCreatorOir());
        linkedHashMap.put(ESsType.TIP, new XmlCreatorTip());
        linkedHashMap.put(ESsType.TIR, new XmlCreatorTir());
        linkedHashMap.put(ESsType.CF, new XmlCreatorCf());
        linkedHashMap.put(ESsType.OCB, new XmlCreatorCb());
        linkedHashMap.put(ESsType.ICB, new XmlCreatorCb());
        linkedHashMap.put(ESsType.CW, new XmlCreatorCw());
    }

    protected Element createXml(Document document, SscServiceData sscServiceData) {
        if (document == null) {
            ImsLog.e("doc is null");
            return null;
        }
        if (sscServiceData == null) {
            ImsLog.e("input value is null");
            return null;
        }
        IXmlCreator iXmlCreator = (IXmlCreator) this.mXmlCreatorTable.get(sscServiceData.getSsType());
        if (iXmlCreator == null) {
            ImsLog.e("XML creator is null");
            return null;
        }
        return iXmlCreator.createXmlElement(document, sscServiceData);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Element updateServiceElement(Document document, int i, String str, int i2) {
        Element elementByName = SscUtils.getElementByName(document.getDocumentElement(), str);
        if (elementByName == null) {
            ImsLog.d(str + " is null");
            return null;
        }
        elementByName.setAttribute("active", i2 == 0 ? "false" : "true");
        return elementByName;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Element updateRuleElement(Document document, int i, String str, int i2) {
        Element elementById = document.getElementById(str);
        if (elementById == null) {
            ImsLog.d(str + " is null");
            return null;
        }
        Element elementByName = SscUtils.getElementByName(elementById, "conditions");
        if (elementByName == null) {
            ImsLog.d("condition is null");
            return null;
        }
        Element elementByName2 = SscUtils.getElementByName(elementByName, "rule-deactivated");
        if (i2 == 1 && elementByName2 != null) {
            removeEmptyTextNode(elementByName);
            elementByName.removeChild(elementByName2);
            return elementById;
        }
        if (i2 == 0 && elementByName2 == null) {
            elementByName.appendChild(document.createElement(SscXmlFormat.getSsElement(i, "rule-deactivated")));
        }
        return elementById;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void removeEmptyTextNode(Element element) {
        try {
            NodeList nodeList = (NodeList) XPathFactory.newInstance().newXPath().evaluate("./text()[normalize-space(.)='']", element, XPathConstants.NODESET);
            for (int length = nodeList.getLength() - 1; length >= 0; length--) {
                Node nodeItem = nodeList.item(length);
                nodeItem.getParentNode().removeChild(nodeItem);
            }
        } catch (Exception unused) {
            ImsLog.e("Failed to evaluate XPath expression while cleaning element " + element.getTagName());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Element createRuleAndRuleSet(Document document, SscServiceData sscServiceData) {
        int slotId = sscServiceData.getSlotId();
        ImsLog.d(slotId, "");
        String ssName = sscServiceData.getSsType().getSsName();
        Element elementUpdateServiceElement = updateServiceElement(document, slotId, ssName, 1);
        if (elementUpdateServiceElement == null) {
            return null;
        }
        Element elementByName = SscUtils.getElementByName(elementUpdateServiceElement, "ruleset");
        if (elementByName == null) {
            elementByName = document.createElement(SscXmlFormat.getCpElement(slotId, "ruleset"));
            elementUpdateServiceElement.appendChild(elementByName);
        }
        Element elementCreateElement = document.createElement(SscXmlFormat.getCpElement(slotId, "rule"));
        elementByName.appendChild(elementCreateElement);
        int i = sscServiceData.getServiceClass() == 80 ? 1 : 0;
        String defaultRuleId = SscXmlFormat.getDefaultRuleId(slotId, i, ssName, sscServiceData.getCondition());
        if (TextUtils.isEmpty(defaultRuleId)) {
            return null;
        }
        Attr attrCreateAttribute = document.createAttribute("id");
        attrCreateAttribute.setValue(defaultRuleId);
        elementCreateElement.setAttributeNode(attrCreateAttribute);
        Element elementCreateElement2 = document.createElement(SscXmlFormat.getCpElement(slotId, "conditions"));
        elementCreateElement.appendChild(elementCreateElement2);
        String ruleConditionTag = SscXmlFormat.getRuleConditionTag(slotId, ssName, sscServiceData.getCondition());
        if (!TextUtils.isEmpty(ruleConditionTag)) {
            elementCreateElement2.appendChild(document.createElement(ruleConditionTag));
        }
        String str = ("incoming-communication-barring".equals(ssName) || "outgoing-communication-barring".equals(ssName)) ? "communication-barring-serv-cap" : "communication-diversion-serv-cap";
        if (i == 0) {
            if (SscXmlFormat.getMediaCapability(slotId, str, 0)) {
                Element elementCreateElement3 = document.createElement(SscXmlFormat.getSsElement(slotId, "media"));
                elementCreateElement3.setTextContent("audio");
                elementCreateElement2.appendChild(elementCreateElement3);
                return elementUpdateServiceElement;
            }
        } else if (i == 1 && SscXmlFormat.getMediaCapability(slotId, str, 1)) {
            Element elementCreateElement4 = document.createElement(SscXmlFormat.getSsElement(slotId, "media"));
            elementCreateElement4.setTextContent("video");
            elementCreateElement2.appendChild(elementCreateElement4);
        }
        return elementUpdateServiceElement;
    }

    class XmlCreatorOip implements IXmlCreator {
        private XmlCreatorOip() {
        }

        @Override // com.android.imsstack.enabler.ssc.SscXmlCreator.IXmlCreator
        public Element createXmlElement(Document document, SscServiceData sscServiceData) {
            int slotId = sscServiceData.getSlotId();
            ImsLog.d(slotId, "");
            return SscXmlCreator.this.updateServiceElement(document, slotId, sscServiceData.getSsType().getSsName(), sscServiceData.getState());
        }
    }

    class XmlCreatorOir implements IXmlCreator {
        private XmlCreatorOir() {
        }

        @Override // com.android.imsstack.enabler.ssc.SscXmlCreator.IXmlCreator
        public Element createXmlElement(Document document, SscServiceData sscServiceData) {
            int slotId = sscServiceData.getSlotId();
            ImsLog.d(slotId, "");
            int state = sscServiceData.getState();
            int i = 0;
            if (state == 0) {
                int oirNetworkDefaultOperation = SscConfig.getOirNetworkDefaultOperation(slotId);
                if (oirNetworkDefaultOperation == 0) {
                    state = 2;
                } else if (oirNetworkDefaultOperation == 2) {
                    state = 1;
                    i = 1;
                } else {
                    if (oirNetworkDefaultOperation == 3) {
                        state = 2;
                    } else if (oirNetworkDefaultOperation == 1) {
                    }
                    i = 1;
                }
            } else if (state == 1 || (state == 2 && SscConfig.isOirTirAlwaysTemporaryMode(slotId))) {
                i = 1;
            }
            Element elementUpdateServiceElement = SscXmlCreator.this.updateServiceElement(document, slotId, sscServiceData.getSsType().getSsName(), i);
            String str = null;
            if (elementUpdateServiceElement == null) {
                return null;
            }
            if (state == 1) {
                str = "presentation-restricted";
            } else if (state == 2) {
                str = "presentation-not-restricted";
            }
            Element elementByName = SscUtils.getElementByName(elementUpdateServiceElement, "default-behaviour");
            if (elementByName == null) {
                if (str != null) {
                    Element elementCreateElement = document.createElement(SscXmlFormat.getSsElement(slotId, "default-behaviour"));
                    elementCreateElement.setTextContent(str);
                    elementUpdateServiceElement.appendChild(elementCreateElement);
                }
                return elementUpdateServiceElement;
            }
            if (str == null) {
                SscXmlCreator.removeEmptyTextNode(elementUpdateServiceElement);
                elementByName.getParentNode().removeChild(elementByName);
                return elementUpdateServiceElement;
            }
            elementByName.setTextContent(str);
            return elementUpdateServiceElement;
        }
    }

    class XmlCreatorTip implements IXmlCreator {
        private XmlCreatorTip() {
        }

        @Override // com.android.imsstack.enabler.ssc.SscXmlCreator.IXmlCreator
        public Element createXmlElement(Document document, SscServiceData sscServiceData) {
            int slotId = sscServiceData.getSlotId();
            ImsLog.d(slotId, "");
            return SscXmlCreator.this.updateServiceElement(document, slotId, sscServiceData.getSsType().getSsName(), sscServiceData.getState());
        }
    }

    class XmlCreatorTir implements IXmlCreator {
        private XmlCreatorTir() {
        }

        @Override // com.android.imsstack.enabler.ssc.SscXmlCreator.IXmlCreator
        public Element createXmlElement(Document document, SscServiceData sscServiceData) {
            String str;
            int slotId = sscServiceData.getSlotId();
            ImsLog.d(slotId, "");
            int i = 0;
            if (sscServiceData.getState() != 0 ? sscServiceData.getState() == 1 : SscConfig.isOirTirAlwaysTemporaryMode(slotId)) {
                i = 1;
            }
            Element elementUpdateServiceElement = SscXmlCreator.this.updateServiceElement(document, slotId, sscServiceData.getSsType().getSsName(), i);
            if (elementUpdateServiceElement == null) {
                return null;
            }
            if (sscServiceData.getState() == 1) {
                str = "presentation-restricted";
            } else {
                str = "presentation-not-restricted";
            }
            Element elementByName = SscUtils.getElementByName(elementUpdateServiceElement, "default-behaviour");
            if (elementByName != null) {
                elementByName.setTextContent(str);
                return elementUpdateServiceElement;
            }
            Element elementCreateElement = document.createElement(SscXmlFormat.getSsElement(slotId, "default-behaviour"));
            elementCreateElement.setTextContent(str);
            elementUpdateServiceElement.appendChild(elementCreateElement);
            return elementUpdateServiceElement;
        }
    }

    class XmlCreatorCf implements IXmlCreator {
        private XmlCreatorCf() {
        }

        @Override // com.android.imsstack.enabler.ssc.SscXmlCreator.IXmlCreator
        public Element createXmlElement(Document document, SscServiceData sscServiceData) {
            if (sscServiceData.getEventNumber() == 13222) {
                return createCfRuleAndRuleSet(document, sscServiceData);
            }
            if (sscServiceData.getCondition() == 10) {
                if (SscXmlFormat.getIsNoReplyTimerOmitted(sscServiceData.getSlotId())) {
                    return createNoReplyTimer(document, sscServiceData);
                }
                return updateNoReplyTimer(document, sscServiceData);
            }
            if (sscServiceData.getState() == 1 || sscServiceData.getState() == 0) {
                return updateCfCondition(document, sscServiceData);
            }
            return updateCfRule(document, sscServiceData);
        }

        private Element updateCfRule(Document document, SscServiceData sscServiceData) {
            String ruleId;
            int slotId = sscServiceData.getSlotId();
            ImsLog.d(slotId, "");
            int i = 1;
            int i2 = sscServiceData.getServiceClass() == 80 ? 1 : 0;
            if (sscServiceData.getEventNumber() == 13222) {
                ruleId = SscXmlFormat.getDefaultRuleId(slotId, i2, sscServiceData.getSsType().getSsName(), sscServiceData.getCondition());
            } else {
                ruleId = SscXmlFormat.getRuleId(slotId, i2, sscServiceData.getSsType().getSsName(), sscServiceData.getCondition());
            }
            if (ruleId == null) {
                return null;
            }
            if (sscServiceData.getState() != 1 && sscServiceData.getState() != 3) {
                i = 0;
            }
            Element elementUpdateRuleElement = SscXmlCreator.this.updateRuleElement(document, slotId, ruleId, i);
            if (elementUpdateRuleElement == null) {
                return null;
            }
            CfServiceUpdateData cfServiceUpdateData = (CfServiceUpdateData) sscServiceData;
            if (sscServiceData.getState() == 3 || sscServiceData.getState() == 4) {
                Element elementByName = SscUtils.getElementByName(elementUpdateRuleElement, "target");
                if (elementByName == null) {
                    elementByName = document.createElement(SscXmlFormat.getSsElement(slotId, "target"));
                    Element elementByName2 = SscUtils.getElementByName(elementUpdateRuleElement, "forward-to");
                    String ssElement = SscXmlFormat.getSsElement(slotId, "forward-to");
                    if (elementByName2 == null) {
                        elementByName2 = document.createElement(ssElement);
                        Element elementByName3 = SscUtils.getElementByName(elementUpdateRuleElement, "actions");
                        String cpElement = SscXmlFormat.getCpElement(slotId, "actions");
                        if (elementByName3 == null) {
                            elementByName3 = document.createElement(cpElement);
                            elementUpdateRuleElement.appendChild(elementByName3);
                        }
                        elementByName3.appendChild(elementByName2);
                    }
                    elementByName2.appendChild(elementByName);
                }
                elementByName.setTextContent(SscXmlCreator.this.getSscUtils().getUriFromNumber(slotId, cfServiceUpdateData.getForwardToNumber()));
            }
            if (cfServiceUpdateData.getReplyTimer() > 0 && cfServiceUpdateData.getCondition() == 2 && SscXmlFormat.getIsNoReplyTimerInRule(slotId)) {
                if (SscXmlFormat.getIsNoReplyTimerOmitted(slotId)) {
                    if (SscUtils.getElementByName(elementUpdateRuleElement, "NoReplyTimer") != null) {
                        ImsLog.d(slotId, "noReplyTimer is already inserted. Don't create it again");
                        SscXmlFormat.setIsNoReplyTimerOmitted(slotId, false);
                    } else {
                        Element elementByName4 = SscUtils.getElementByName(elementUpdateRuleElement, "actions");
                        if (elementByName4 != null) {
                            elementByName4.appendChild(document.createElement(SscXmlFormat.getSsElement(slotId, "NoReplyTimer")));
                        }
                    }
                }
                updateNoReplyTimer(document, sscServiceData);
            }
            return elementUpdateRuleElement;
        }

        private Element updateCfCondition(Document document, SscServiceData sscServiceData) {
            ImsLog.d(sscServiceData.getSlotId(), "");
            Element elementUpdateCfRule = updateCfRule(document, sscServiceData);
            if (elementUpdateCfRule == null) {
                return null;
            }
            return SscUtils.getElementByName(elementUpdateCfRule, "conditions");
        }

        private Element updateNoReplyTimer(Document document, SscServiceData sscServiceData) {
            ImsLog.d(sscServiceData.getSlotId(), "");
            Element elementByName = SscUtils.getElementByName(document.getDocumentElement(), "NoReplyTimer");
            if (elementByName == null) {
                ImsLog.d("NoReplyTimer is null");
                return null;
            }
            elementByName.setTextContent(Integer.toString(((CfServiceUpdateData) sscServiceData).getReplyTimer()));
            return elementByName;
        }

        private Element createCfRuleAndRuleSet(Document document, SscServiceData sscServiceData) {
            int slotId = sscServiceData.getSlotId();
            ImsLog.d(slotId, "");
            if (!SscXmlFormat.getProvisionStatus(slotId, "communication-diversion-serv-cap", sscServiceData.getCondition())) {
                ImsLog.d(slotId, "Not provisioned condition " + sscServiceData.getCondition());
                return null;
            }
            Element elementCreateRuleAndRuleSet = SscXmlCreator.this.createRuleAndRuleSet(document, sscServiceData);
            if (elementCreateRuleAndRuleSet == null || updateCfRule(document, sscServiceData) == null) {
                return null;
            }
            return elementCreateRuleAndRuleSet;
        }

        private Element createNoReplyTimer(Document document, SscServiceData sscServiceData) {
            int slotId = sscServiceData.getSlotId();
            ImsLog.d(slotId, "");
            Element documentElement = document.getDocumentElement();
            Element elementByName = SscUtils.getElementByName(documentElement, "communication-diversion");
            if (elementByName == null) {
                ImsLog.d("communication-diversion is null");
                return null;
            }
            if (SscUtils.getElementByName(documentElement, "NoReplyTimer") != null) {
                ImsLog.d("noReplyTimer is already inserted. Don't create it again");
                SscXmlFormat.setIsNoReplyTimerOmitted(slotId, false);
                return updateNoReplyTimer(document, sscServiceData);
            }
            Element elementCreateElement = document.createElement(SscXmlFormat.getSsElement(slotId, "NoReplyTimer"));
            elementByName.insertBefore(elementCreateElement, elementByName.getFirstChild());
            elementCreateElement.setTextContent(Integer.toString(((CfServiceUpdateData) sscServiceData).getReplyTimer()));
            return elementByName;
        }
    }

    class XmlCreatorCb implements IXmlCreator {
        private XmlCreatorCb() {
        }

        @Override // com.android.imsstack.enabler.ssc.SscXmlCreator.IXmlCreator
        public Element createXmlElement(Document document, SscServiceData sscServiceData) {
            if (sscServiceData.getEventNumber() == 13221) {
                return createCbRuleAndRuleSet(document, sscServiceData);
            }
            if (SscConfig.isUpdateCbWithConditionsElement(sscServiceData.getSlotId())) {
                return updateCbCondition(document, sscServiceData);
            }
            return updateCbRule(document, sscServiceData);
        }

        private Element updateCbRule(Document document, SscServiceData sscServiceData) {
            String ruleId;
            Element elementUpdateRuleElement;
            int slotId = sscServiceData.getSlotId();
            ImsLog.d(slotId, "");
            int i = sscServiceData.getServiceClass() == 80 ? 1 : 0;
            if (sscServiceData.getEventNumber() == 13221) {
                ruleId = SscXmlFormat.getDefaultRuleId(slotId, i, sscServiceData.getSsType().getSsName(), sscServiceData.getCondition());
            } else {
                ruleId = SscXmlFormat.getRuleId(slotId, i, sscServiceData.getSsType().getSsName(), sscServiceData.getCondition());
            }
            if (ruleId == null || (elementUpdateRuleElement = SscXmlCreator.this.updateRuleElement(document, slotId, ruleId, sscServiceData.getState())) == null) {
                return null;
            }
            Element elementByName = SscUtils.getElementByName(elementUpdateRuleElement, "allow");
            if (elementByName == null) {
                elementByName = document.createElement(SscXmlFormat.getSsElement(slotId, "allow"));
                Element elementByName2 = SscUtils.getElementByName(elementUpdateRuleElement, "actions");
                if (elementByName2 == null) {
                    elementByName2 = document.createElement(SscXmlFormat.getCpElement(slotId, "actions"));
                    elementUpdateRuleElement.appendChild(elementByName2);
                }
                elementByName2.appendChild(elementByName);
            }
            elementByName.setTextContent("false");
            return elementUpdateRuleElement;
        }

        private Element updateCbCondition(Document document, SscServiceData sscServiceData) {
            ImsLog.d(sscServiceData.getSlotId(), "");
            Element elementUpdateCbRule = updateCbRule(document, sscServiceData);
            if (elementUpdateCbRule == null) {
                return null;
            }
            return SscUtils.getElementByName(elementUpdateCbRule, "conditions");
        }

        private Element createCbRuleAndRuleSet(Document document, SscServiceData sscServiceData) {
            int slotId = sscServiceData.getSlotId();
            ImsLog.d(slotId, "");
            if (!SscXmlFormat.getProvisionStatus(slotId, "communication-barring-serv-cap", sscServiceData.getCondition())) {
                ImsLog.d(slotId, "Not provisioned condition " + sscServiceData.getCondition());
                return null;
            }
            Element elementCreateRuleAndRuleSet = SscXmlCreator.this.createRuleAndRuleSet(document, sscServiceData);
            if (elementCreateRuleAndRuleSet == null || updateCbRule(document, sscServiceData) == null) {
                return null;
            }
            return elementCreateRuleAndRuleSet;
        }
    }

    class XmlCreatorCw implements IXmlCreator {
        private XmlCreatorCw() {
        }

        @Override // com.android.imsstack.enabler.ssc.SscXmlCreator.IXmlCreator
        public Element createXmlElement(Document document, SscServiceData sscServiceData) {
            int slotId = sscServiceData.getSlotId();
            ImsLog.d(slotId, "");
            return SscXmlCreator.this.updateServiceElement(document, slotId, sscServiceData.getSsType().getSsName(), sscServiceData.getState());
        }
    }

    protected SscUtils getSscUtils() {
        return SscUtils.getInstance();
    }
}
