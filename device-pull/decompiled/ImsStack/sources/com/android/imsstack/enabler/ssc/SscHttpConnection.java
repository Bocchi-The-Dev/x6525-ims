package com.android.imsstack.enabler.ssc;

import android.net.Network;
import android.text.TextUtils;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.WifiInterface;
import com.android.imsstack.core.agents.dcm.DcFactory;
import com.android.imsstack.core.agents.dcmif.EApnType;
import com.android.imsstack.core.agents.dcmif.IDcApn;
import com.android.imsstack.util.ImsLog;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;

/* JADX INFO: loaded from: classes.dex */
public class SscHttpConnection implements ISscHttpConnection {
    private final EApnType mApnType;
    protected HttpURLConnection mConnection = null;
    protected Document mDoc = null;
    protected final int mSlotId;

    protected String getCipherSuiteFromConn() {
        return null;
    }

    protected void setHostnameVerifier() {
    }

    protected void setSocketFactory() {
    }

    public SscHttpConnection(int i, EApnType eApnType) {
        ImsLog.d(i, "apnType : " + eApnType);
        this.mSlotId = i;
        this.mApnType = eApnType;
    }

    @Override // com.android.imsstack.enabler.ssc.ISscHttpConnection
    public void close() {
        ImsLog.w(this.mSlotId, "HttpConnection - close()");
    }

    /* JADX WARN: Code duplicated, block: B:31:0x009e  */
    @Override // com.android.imsstack.enabler.ssc.ISscHttpConnection
    public int sendRequest(int i, String str, String str2, String str3, int i2) {
        Network networkByCapability;
        HttpURLConnection httpURLConnection;
        int i3;
        ImsLog.d(this.mSlotId, "requestType : " + i + ", timeout=" + i2 + ", body : \n" + str3);
        if (TextUtils.isEmpty(str)) {
            ImsLog.e("requestUri or xui is invalid");
            return 1;
        }
        if (TextUtils.isEmpty(str2)) {
            ImsLog.e(this.mSlotId, "requestUri or xui is invalid");
            return 2;
        }
        URL connectionUrl = getSscUrl().getConnectionUrl(this.mSlotId, str);
        if (connectionUrl == null) {
            ImsLog.e(this.mSlotId, "URL is null");
            return 3;
        }
        try {
            try {
                if (this.mApnType.getType() == EApnType.WIFI.getType()) {
                    WifiInterface wifiInterface = (WifiInterface) AgentFactory.getInstance().getAgent(WifiInterface.class);
                    if (wifiInterface != null) {
                        networkByCapability = wifiInterface.getNetwork();
                    } else {
                        networkByCapability = null;
                    }
                } else {
                    IDcApn iDcApn = (IDcApn) DcFactory.getDcAgent(IDcApn.class, this.mSlotId);
                    if (iDcApn != null) {
                        networkByCapability = iDcApn.getNetworkByCapability(this.mApnType.getType());
                    } else {
                        networkByCapability = null;
                    }
                }
                if (networkByCapability == null) {
                    ImsLog.e(this.mSlotId, "Network is null; apnType=" + this.mApnType);
                    httpURLConnection = this.mConnection;
                    i3 = 4;
                    if (httpURLConnection != null) {
                    }
                    return i3;
                }
                HttpURLConnection httpURLConnection2 = (HttpURLConnection) networkByCapability.openConnection(connectionUrl);
                this.mConnection = httpURLConnection2;
                if (httpURLConnection2 != null) {
                    setSocketFactory();
                    setHostnameVerifier();
                    this.mConnection.setConnectTimeout(i2);
                    this.mConnection.setReadTimeout(i2);
                    setAuthorizationHeader(i, str, str3);
                    setExtraHeaders(connectionUrl, str2, !TextUtils.isEmpty(str3) ? str3.getBytes().length : 0);
                    ISscAuthAgent sscAuthAgent = getSscAuthAgent();
                    HttpURLConnection httpURLConnection3 = this.mConnection;
                    if (i == 10000) {
                        httpURLConnection3.setRequestMethod("GET");
                        this.mConnection.setRequestProperty("Connection", "Keep-Alive");
                        this.mConnection.setDoInput(true);
                        displayHeaders(connectionUrl, true, str3);
                        this.mConnection.connect();
                    } else {
                        httpURLConnection3.setRequestMethod("PUT");
                        this.mConnection.setDoOutput(true);
                        if (!TextUtils.isEmpty(sscAuthAgent.getETag())) {
                            this.mConnection.setRequestProperty("If-Match", sscAuthAgent.getETag());
                        }
                        displayHeaders(connectionUrl, true, str3);
                        writeContentAndConnect(str3);
                    }
                    ImsLog.i(this.mSlotId, "Connect");
                    int responseCode = this.mConnection.getResponseCode();
                    ImsLog.i(this.mSlotId, "Response Code : " + responseCode);
                    if (!TextUtils.isEmpty(this.mConnection.getHeaderField("ETag"))) {
                        sscAuthAgent.setETag(this.mConnection.getHeaderField("ETag"));
                    }
                    sscAuthAgent.setCipherSuite(getCipherSuiteFromConn());
                    String headerField = this.mConnection.getHeaderField("WWW-Authenticate");
                    if (headerField != null) {
                        sscAuthAgent.parse(headerField);
                    } else {
                        String headerField2 = this.mConnection.getHeaderField("Authentication-Info");
                        if (headerField2 != null) {
                            sscAuthAgent.parse(headerField2);
                        }
                    }
                    if (this.mConnection.getContentLength() > 0) {
                        ImsLog.d(this.mSlotId, "getContentLength > 0");
                        if (responseCode < 200 || responseCode >= 300) {
                            this.mDoc = readInputStream(this.mConnection.getErrorStream());
                        } else {
                            this.mDoc = readInputStream(this.mConnection.getInputStream());
                        }
                    } else if ("chunked".equalsIgnoreCase(this.mConnection.getHeaderField("Transfer-Encoding"))) {
                        ImsLog.d(this.mSlotId, "Transfer Encoding : chunked");
                        if (responseCode < 200 || responseCode >= 300) {
                            this.mDoc = readInputStream(this.mConnection.getErrorStream());
                        } else {
                            this.mDoc = readInputStream(this.mConnection.getInputStream());
                        }
                    } else {
                        this.mDoc = null;
                    }
                    displayHeaders(connectionUrl, false, "");
                    HttpURLConnection httpURLConnection4 = this.mConnection;
                    if (httpURLConnection4 != null) {
                        httpURLConnection4.disconnect();
                        this.mConnection = null;
                    }
                    return responseCode;
                }
                ImsLog.e(this.mSlotId, "HTTP URL Connection is null");
                httpURLConnection = this.mConnection;
                i3 = 5;
                if (httpURLConnection == null) {
                    return 5;
                }
                httpURLConnection.disconnect();
                this.mConnection = null;
                return i3;
            } catch (SocketTimeoutException e) {
                ImsLog.e(this.mSlotId, e.toString());
                HttpURLConnection httpURLConnection5 = this.mConnection;
                if (httpURLConnection5 == null) {
                    return 6;
                }
                httpURLConnection5.disconnect();
                this.mConnection = null;
                return 6;
            } catch (UnknownHostException e2) {
                ImsLog.e(this.mSlotId, e2.toString());
                HttpURLConnection httpURLConnection6 = this.mConnection;
                if (httpURLConnection6 == null) {
                    return 7;
                }
                httpURLConnection6.disconnect();
                this.mConnection = null;
                return 7;
            } catch (Exception e3) {
                ImsLog.e(this.mSlotId, e3.toString(), e3);
                HttpURLConnection httpURLConnection7 = this.mConnection;
                if (httpURLConnection7 != null) {
                    httpURLConnection7.disconnect();
                    this.mConnection = null;
                }
                return 0;
            }
        } catch (Throwable th) {
            HttpURLConnection httpURLConnection8 = this.mConnection;
            if (httpURLConnection8 != null) {
                httpURLConnection8.disconnect();
                this.mConnection = null;
            }
            throw th;
        }
    }

    @Override // com.android.imsstack.enabler.ssc.ISscHttpConnection
    public Document getInputStream() {
        return this.mDoc;
    }

    protected SscUrl getSscUrl() {
        return SscUrl.getInstance();
    }

    protected ISscAuthAgent getSscAuthAgent() {
        return SscAuthAgent.getInstance(this.mSlotId);
    }

    private void displayHeaders(URL url, boolean z, String str) {
        ImsLog.d(this.mSlotId, "TEXT_HTTP_START\n\n");
        if (z) {
            StringBuilder sb = new StringBuilder();
            sb.append(this.mConnection.getRequestMethod());
            sb.append(" ");
            sb.append(this.mConnection.getURL().toString().replace("http://" + url.getHost() + ":" + url.getPort(), ""));
            sb.append(" HTTP/1.1");
            ImsLog.d(sb.toString());
            Map<String, List<String>> requestProperties = this.mConnection.getRequestProperties();
            for (String str2 : requestProperties.keySet()) {
                List<String> list = requestProperties.get(str2);
                if (list != null) {
                    Iterator<String> it = list.iterator();
                    while (it.hasNext()) {
                        ImsLog.d(str2 + ": " + it.next());
                    }
                }
            }
        } else {
            try {
                ImsLog.d("HTTP/1.1 " + this.mConnection.getResponseCode() + " " + this.mConnection.getResponseMessage());
                int i = 0;
                while (true) {
                    String headerFieldKey = this.mConnection.getHeaderFieldKey(i);
                    if (headerFieldKey == null) {
                        break;
                    }
                    String headerField = this.mConnection.getHeaderField(i);
                    StringBuilder sb2 = new StringBuilder();
                    sb2.append(headerFieldKey);
                    sb2.append(": ");
                    if (TextUtils.isEmpty(headerField)) {
                        headerField = "";
                    }
                    sb2.append(headerField);
                    ImsLog.d(sb2.toString());
                    i++;
                }
            } catch (IOException e) {
                ImsLog.e(this.mSlotId, e.toString());
                return;
            }
        }
        if (!TextUtils.isEmpty(str)) {
            ImsLog.d(this.mSlotId, "\n" + str);
        }
        ImsLog.d(this.mSlotId, "\nTEXT_HTTP_END\n\n");
    }

    private void writeContentAndConnect(String str) throws IOException {
        ImsLog.d(this.mSlotId, "");
        if (TextUtils.isEmpty(str)) {
            return;
        }
        OutputStream outputStream = this.mConnection.getOutputStream();
        outputStream.write(str.getBytes(StandardCharsets.UTF_8));
        outputStream.flush();
        outputStream.close();
    }

    private void setAuthorizationHeader(int i, String str, String str2) {
        ISscAuthAgent sscAuthAgent = getSscAuthAgent();
        if (sscAuthAgent.isCredentialInfoUpdated()) {
            if (sscAuthAgent.calculateResponse(i == 10000 ? "GET" : "PUT", str, str2)) {
                ImsLog.d(this.mSlotId, "Credentials :: " + sscAuthAgent.getCredentialInfoString());
                this.mConnection.setRequestProperty("Authorization", sscAuthAgent.getCredentialInfoString());
            }
        }
    }

    private void setExtraHeaders(URL url, String str, int i) {
        ImsLog.d(this.mSlotId, "");
        this.mConnection.setRequestProperty("X-3GPP-Intended-Identity", "\"" + str + "\"");
        this.mConnection.setRequestProperty("Host", url.getHost());
        String sscUserAgent = SscUtils.getInstance().getSscUserAgent(this.mSlotId);
        if (!TextUtils.isEmpty(sscUserAgent)) {
            this.mConnection.setRequestProperty("User-Agent", sscUserAgent);
        }
        this.mConnection.setRequestProperty("Accept-Encoding", "");
        if (i > 0) {
            this.mConnection.setRequestProperty("Content-Type", "application/xcap-el+xml");
            this.mConnection.setRequestProperty("Accept-Charset", "utf-8");
        }
        this.mConnection.setRequestProperty("Content-Length", Integer.toString(i));
    }

    private Document readInputStream(InputStream inputStream) {
        try {
            if (inputStream == null) {
                ImsLog.d(this.mSlotId, "InputStream is null");
                return null;
            }
            Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(inputStream);
            try {
                return document;
            } catch (IOException e) {
                return document;
            }
        } catch (Exception e2) {
            ImsLog.e(this.mSlotId, e2.toString(), e2);
            return null;
        } finally {
            try {
                inputStream.close();
            } catch (IOException e3) {
                ImsLog.e(this.mSlotId, e3.toString());
            }
        }
    }
}
