package com.android.imsstack.enabler.ssc;

import com.android.imsstack.enabler.ssc.data.SscServiceData;
import com.android.imsstack.enabler.ssc.data.SscServiceQueryData;
import com.android.imsstack.util.ImsLog;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.HashMap;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

/* JADX INFO: loaded from: classes.dex */
public class SscXmlGov {
    protected static final HashMap sSscXmlGovs = new HashMap();
    protected Document mSimservDoc = null;
    protected Document mSimservDocForUpdate = null;
    private final int mSlotId;
    private final SscXmlCreator mSscXmlCreator;
    private final SscXmlParser mSscXmlParser;

    private SscXmlGov(int i) {
        ImsLog.d("");
        this.mSlotId = i;
        this.mSscXmlCreator = new SscXmlCreator();
        this.mSscXmlParser = new SscXmlParser();
    }

    protected static SscXmlGov getInstance(int i) {
        HashMap map = sSscXmlGovs;
        if (!map.containsKey(Integer.valueOf(i))) {
            map.put(Integer.valueOf(i), new SscXmlGov(i));
        }
        return (SscXmlGov) map.get(Integer.valueOf(i));
    }

    protected void init() {
        SscXmlFormat.init(this.mSlotId);
    }

    protected void clear() {
        SscXmlFormat.clear(this.mSlotId);
        cacheXmlData(null);
        this.mSimservDocForUpdate = null;
    }

    protected void syncCachedDataWithUpdatedData(int i) {
        if (i >= 200 && i < 300) {
            this.mSimservDoc = this.mSimservDocForUpdate;
        }
        this.mSimservDocForUpdate = null;
    }

    protected void updateTagsAndRules() {
        Document document = this.mSimservDoc;
        if (document == null) {
            return;
        }
        this.mSscXmlParser.updateTagsAndRules(this.mSlotId, document);
    }

    protected boolean isXmlDataPresent() {
        return this.mSimservDoc != null;
    }

    protected SscServiceData parseXmlStream(SscServiceQueryData sscServiceQueryData, Document document) {
        String stringFromDoc = getStringFromDoc(document.getDocumentElement());
        int slotId = sscServiceQueryData.getSlotId();
        if (SscConfig.isOmitNamespaceSs(slotId)) {
            ImsLog.d(slotId, "remove namespace ss");
            stringFromDoc = removeNamespace(stringFromDoc, "ss:");
            document = getDocFromString(stringFromDoc);
        }
        if (SscConfig.isOmitNamespaceCp(slotId)) {
            ImsLog.d(slotId, "remove namespace cp");
            stringFromDoc = removeNamespace(stringFromDoc, "cp:");
            document = getDocFromString(stringFromDoc);
        }
        if (sscServiceQueryData.getSsType() == ESsType.NONE && sscServiceQueryData.getResponseCode() == 200) {
            if (SscConfig.isOmitNamespaceOfDocumentElement(slotId)) {
                ImsLog.d(slotId, "remove namespace of root element");
                stringFromDoc = stringFromDoc.replace("ss:simservs", "simservs");
                document = getDocFromString(stringFromDoc);
            }
            cacheXmlData(document);
        }
        ImsLog.d(slotId, "\n" + stringFromDoc);
        return this.mSscXmlParser.getSscServiceFromDoc(sscServiceQueryData, document, this.mSimservDoc);
    }

    protected SscServiceData parseXmlStream(SscServiceData sscServiceData, Document document) {
        SscServiceQueryData sscServiceQueryData = new SscServiceQueryData(sscServiceData.getSlotId(), sscServiceData.getSsType(), sscServiceData.getEventNumber(), sscServiceData.getTransactionId(), sscServiceData.getServiceClass());
        sscServiceQueryData.setResponseCode(sscServiceData.getResponseCode());
        return parseXmlStream(sscServiceQueryData, document);
    }

    protected String createXmlStream(SscServiceData sscServiceData) {
        if (this.mSimservDoc == null) {
            ImsLog.e(sscServiceData.getSlotId(), "mSimservDoc is null");
            return null;
        }
        Document newDoc = getNewDoc();
        this.mSimservDocForUpdate = newDoc;
        if (newDoc == null) {
            return null;
        }
        this.mSimservDocForUpdate.appendChild((Element) newDoc.importNode(this.mSimservDoc.getDocumentElement(), true));
        return getStringFromDoc(this.mSscXmlCreator.createXml(this.mSimservDocForUpdate, sscServiceData));
    }

    private void cacheXmlData(Document document) {
        this.mSimservDoc = document;
    }

    private String removeNamespace(String str, String str2) {
        if (str != null) {
            return str.replace(str2, "");
        }
        return null;
    }

    private String getStringFromDoc(Element element) {
        if (element == null) {
            return null;
        }
        try {
            Transformer transformerNewTransformer = TransformerFactory.newInstance().newTransformer();
            transformerNewTransformer.setOutputProperty("omit-xml-declaration", "yes");
            transformerNewTransformer.setOutputProperty("indent", "yes");
            transformerNewTransformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
            StringWriter stringWriter = new StringWriter();
            transformerNewTransformer.transform(new DOMSource(element), new StreamResult(stringWriter));
            return stringWriter.getBuffer().toString();
        } catch (TransformerException e) {
            ImsLog.e(e.toString());
            return null;
        }
    }

    private Document getDocFromString(String str) {
        if (str == null) {
            return null;
        }
        try {
            DocumentBuilderFactory documentBuilderFactoryNewInstance = DocumentBuilderFactory.newInstance();
            documentBuilderFactoryNewInstance.setNamespaceAware(false);
            return documentBuilderFactoryNewInstance.newDocumentBuilder().parse(new InputSource(new StringReader(str)));
        } catch (Exception e) {
            ImsLog.e(this.mSlotId, e.toString(), e);
            return null;
        }
    }

    private Document getNewDoc() {
        try {
            Document documentNewDocument = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            documentNewDocument.setXmlStandalone(true);
            return documentNewDocument;
        } catch (Exception e) {
            ImsLog.e(this.mSlotId, e.toString(), e);
            return null;
        }
    }
}
