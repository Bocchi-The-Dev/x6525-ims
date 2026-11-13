package com.android.imsstack.enabler.ssc;

import com.android.imsstack.core.agents.dcmif.EApnType;
import com.android.imsstack.util.ImsLog;
import java.net.InetAddress;
import java.net.Socket;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

/* JADX INFO: loaded from: classes.dex */
public class SscHttpsConnection extends SscHttpConnection {
    final SscSslSocketFactory mSscSocketFactory;
    public static final String[] PROTOCOLS = {"TLSv1.2", "TLSv1.3"};
    static final HostnameVerifier DO_NOT_VERIFY = new HostnameVerifier() { // from class: com.android.imsstack.enabler.ssc.SscHttpsConnection$$ExternalSyntheticLambda0
        @Override // javax.net.ssl.HostnameVerifier
        public final boolean verify(String str, SSLSession sSLSession) {
            return SscHttpsConnection.$r8$lambda$4lfk4w8YBeqnQsfQxgiBVjBbsvM(str, sSLSession);
        }
    };

    public SscHttpsConnection(int i, EApnType eApnType) {
        super(i, eApnType);
        this.mSscSocketFactory = new SscSslSocketFactory();
    }

    @Override // com.android.imsstack.enabler.ssc.SscHttpConnection
    protected void setSocketFactory() {
        ((HttpsURLConnection) this.mConnection).setSSLSocketFactory(this.mSscSocketFactory);
    }

    @Override // com.android.imsstack.enabler.ssc.SscHttpConnection
    protected void setHostnameVerifier() {
        ((HttpsURLConnection) this.mConnection).setHostnameVerifier(DO_NOT_VERIFY);
    }

    @Override // com.android.imsstack.enabler.ssc.SscHttpConnection
    protected String getCipherSuiteFromConn() {
        String cipherSuite = ((HttpsURLConnection) this.mConnection).getCipherSuite();
        ImsLog.d("cipherSuite = " + cipherSuite);
        return cipherSuite;
    }

    public static /* synthetic */ boolean $r8$lambda$4lfk4w8YBeqnQsfQxgiBVjBbsvM(String str, SSLSession sSLSession) {
        return true;
    }

    final class SscSslSocketFactory extends SSLSocketFactory {
        SSLSocketFactory mSocketFactory;

        private SscSslSocketFactory() {
            this.mSocketFactory = null;
            init();
        }

        @Override // javax.net.ssl.SSLSocketFactory
        public String[] getDefaultCipherSuites() {
            return this.mSocketFactory.getDefaultCipherSuites();
        }

        @Override // javax.net.ssl.SSLSocketFactory
        public String[] getSupportedCipherSuites() {
            return this.mSocketFactory.getSupportedCipherSuites();
        }

        @Override // javax.net.SocketFactory
        public Socket createSocket(String str, int i) {
            return configureSocket((SSLSocket) this.mSocketFactory.createSocket(str, i));
        }

        @Override // javax.net.SocketFactory
        public Socket createSocket(InetAddress inetAddress, int i) {
            return configureSocket((SSLSocket) this.mSocketFactory.createSocket(inetAddress, i));
        }

        @Override // javax.net.SocketFactory
        public Socket createSocket(String str, int i, InetAddress inetAddress, int i2) {
            return configureSocket((SSLSocket) this.mSocketFactory.createSocket(str, i, inetAddress, i2));
        }

        @Override // javax.net.SocketFactory
        public Socket createSocket(InetAddress inetAddress, int i, InetAddress inetAddress2, int i2) {
            return configureSocket((SSLSocket) this.mSocketFactory.createSocket(inetAddress, i, inetAddress2, i2));
        }

        @Override // javax.net.ssl.SSLSocketFactory
        public Socket createSocket(Socket socket, String str, int i, boolean z) {
            return configureSocket((SSLSocket) this.mSocketFactory.createSocket(socket, str, i, z));
        }

        private void init() {
            TrustManager[] trustManagerArr = {new X509TrustManager(this) { // from class: com.android.imsstack.enabler.ssc.SscHttpsConnection.SscSslSocketFactory.1
                @Override // javax.net.ssl.X509TrustManager
                public void checkClientTrusted(X509Certificate[] x509CertificateArr, String str) {
                }

                @Override // javax.net.ssl.X509TrustManager
                public void checkServerTrusted(X509Certificate[] x509CertificateArr, String str) {
                }

                @Override // javax.net.ssl.X509TrustManager
                public X509Certificate[] getAcceptedIssuers() {
                    return new X509Certificate[0];
                }
            }};
            try {
                SSLContext sSLContext = SSLContext.getInstance("TLS");
                sSLContext.init(null, trustManagerArr, new SecureRandom());
                this.mSocketFactory = sSLContext.getSocketFactory();
            } catch (Exception e) {
                ImsLog.e(e.toString(), e);
            }
        }

        private Socket configureSocket(SSLSocket sSLSocket) {
            sSLSocket.setEnabledProtocols(SscHttpsConnection.PROTOCOLS);
            return sSLSocket;
        }
    }
}
