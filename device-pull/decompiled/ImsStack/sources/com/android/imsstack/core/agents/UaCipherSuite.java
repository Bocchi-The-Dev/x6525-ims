package com.android.imsstack.core.agents;

import com.android.imsstack.util.ImsLog;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class UaCipherSuite {
    private static UaCipherSuite sUaCipherSuite = new UaCipherSuite();
    private HashMap mUaSecurityProtocolIds = new HashMap();

    private UaCipherSuite() {
        init();
    }

    public static UaCipherSuite getInstance() {
        return sUaCipherSuite;
    }

    protected int getCipherSuiteValue(String str) {
        if (this.mUaSecurityProtocolIds.containsKey(str)) {
            return ((Integer) this.mUaSecurityProtocolIds.get(str)).intValue();
        }
        ImsLog.e(this, "Unsupported cipher suite: " + str);
        return ((Integer) this.mUaSecurityProtocolIds.get("TLS_NULL_WITH_NULL_NULL")).intValue();
    }

    private void init() {
        this.mUaSecurityProtocolIds.put("TLS_NULL_WITH_NULL_NULL", 0);
        this.mUaSecurityProtocolIds.put("TLS_RSA_WITH_NULL_MD5", 1);
        this.mUaSecurityProtocolIds.put("TLS_RSA_WITH_NULL_SHA", 2);
        this.mUaSecurityProtocolIds.put("TLS_RSA_WITH_RC4_128_MD5", 4);
        this.mUaSecurityProtocolIds.put("TLS_RSA_WITH_RC4_128_SHA", 5);
        this.mUaSecurityProtocolIds.put("TLS_RSA_WITH_3DES_EDE_CBC_SHA", 10);
        this.mUaSecurityProtocolIds.put("TLS_DH_DSS_WITH_3DES_EDE_CBC_SHA", 13);
        this.mUaSecurityProtocolIds.put("TLS_DH_RSA_WITH_3DES_EDE_CBC_SHA", 16);
        this.mUaSecurityProtocolIds.put("TLS_DHE_DSS_WITH_3DES_EDE_CBC_SHA", 19);
        this.mUaSecurityProtocolIds.put("TLS_DHE_RSA_WITH_3DES_EDE_CBC_SHA", 22);
        this.mUaSecurityProtocolIds.put("TLS_RSA_WITH_AES_128_CBC_SHA", 47);
        this.mUaSecurityProtocolIds.put("TLS_DH_DSS_WITH_AES_128_CBC_SHA", 48);
        this.mUaSecurityProtocolIds.put("TLS_DH_RSA_WITH_AES_128_CBC_SHA", 49);
        this.mUaSecurityProtocolIds.put("TLS_DHE_DSS_WITH_AES_128_CBC_SHA", 50);
        this.mUaSecurityProtocolIds.put("TLS_DHE_RSA_WITH_AES_128_CBC_SHA", 51);
        this.mUaSecurityProtocolIds.put("TLS_DH_anon_WITH_AES_128_CBC_SHA", 52);
        this.mUaSecurityProtocolIds.put("TLS_RSA_WITH_AES_256_CBC_SHA", 53);
        this.mUaSecurityProtocolIds.put("TLS_DH_DSS_WITH_AES_256_CBC_SHA", 54);
        this.mUaSecurityProtocolIds.put("TLS_DH_RSA_WITH_AES_256_CBC_SHA", 55);
        this.mUaSecurityProtocolIds.put("TLS_DHE_DSS_WITH_AES_256_CBC_SHA", 56);
        this.mUaSecurityProtocolIds.put("TLS_DHE_RSA_WITH_AES_256_CBC_SHA", 57);
        this.mUaSecurityProtocolIds.put("TLS_DH_ANON_WITH_AES_256_CBC_SHA", 58);
        this.mUaSecurityProtocolIds.put("TLS_RSA_WITH_NULL_SHA256", 59);
        this.mUaSecurityProtocolIds.put("TLS_RSA_WITH_AES_128_CBC_SHA256", 60);
        this.mUaSecurityProtocolIds.put("TLS_RSA_WITH_AES_256_CBC_SHA256", 61);
        this.mUaSecurityProtocolIds.put("TLS_DH_DSS_WITH_AES_128_CBC_SHA256", 62);
        this.mUaSecurityProtocolIds.put("TLS_DH_RSA_WITH_AES_128_CBC_SHA256", 63);
        this.mUaSecurityProtocolIds.put("TLS_DHE_DSS_WITH_AES_128_CBC_SHA256", 64);
        this.mUaSecurityProtocolIds.put("TLS_DHE_RSA_WITH_AES_128_CBC_SHA256", 103);
        this.mUaSecurityProtocolIds.put("TLS_DH_DSS_WITH_AES_256_CBC_SHA256", 104);
        this.mUaSecurityProtocolIds.put("TLS_DH_RSA_WITH_AES_256_CBC_SHA256", 105);
        this.mUaSecurityProtocolIds.put("TLS_DHE_DSS_WITH_AES_256_CBC_SHA256", 106);
        this.mUaSecurityProtocolIds.put("TLS_DHE_RSA_WITH_AES_256_CBC_SHA256", 107);
        this.mUaSecurityProtocolIds.put("TLS_DH_ANON_WITH_RC4_128_MD5", 24);
        this.mUaSecurityProtocolIds.put("TLS_DH_ANON_WITH_3DES_EDE_CBC_SHA", 27);
        this.mUaSecurityProtocolIds.put("TLS_DH_ANON_WITH_AES_128_CBC_SHA256", 108);
        this.mUaSecurityProtocolIds.put("TLS_DH_ANON_WITH_AES_256_CBC_SHA256", 109);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_ECDSA_WITH_NULL_SHA", 49153);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_ECDSA_WITH_RC4_128_SHA", 49154);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_ECDSA_WITH_3DES_EDE_CBC_SHA", 49155);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_ECDSA_WITH_AES_128_CBC_SHA", 49156);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_ECDSA_WITH_AES_256_CBC_SHA", 49157);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_ECDSA_WITH_NULL_SHA", 49158);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_ECDSA_WITH_RC4_128_SHA", 49159);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_ECDSA_WITH_3DES_EDE_CBC_SHA", 49160);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_ECDSA_WITH_AES_128_CBC_SHA", 49161);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_ECDSA_WITH_AES_256_CBC_SHA", 49162);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_RSA_WITH_NULL_SHA", 49163);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_RSA_WITH_RC4_128_SHA", 49164);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_RSA_WITH_3DES_EDE_CBC_SHA", 49165);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_RSA_WITH_AES_128_CBC_SHA", 49166);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_RSA_WITH_AES_256_CBC_SHA", 49167);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_RSA_WITH_NULL_SHA", 49168);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_RSA_WITH_RC4_128_SHA", 49169);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_RSA_WITH_3DES_EDE_CBC_SHA", 49170);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_RSA_WITH_AES_128_CBC_SHA", 49171);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_RSA_WITH_AES_256_CBC_SHA", 49172);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_anon_WITH_NULL_SHA", 49173);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_anon_WITH_RC4_128_SHA", 49174);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_anon_WITH_3DES_EDE_CBC_SHA", 49175);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_anon_WITH_AES_128_CBC_SHA", 49176);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_anon_WITH_AES_256_CBC_SHA", 49177);
        this.mUaSecurityProtocolIds.put("SSL_RSA_WITH_NULL_MD5", 1);
        this.mUaSecurityProtocolIds.put("SSL_RSA_WITH_NULL_SHA", 2);
        this.mUaSecurityProtocolIds.put("SSL_RSA_EXPORT_WITH_RC4_40_MD5", 3);
        this.mUaSecurityProtocolIds.put("SSL_RSA_WITH_RC4_128_MD5", 4);
        this.mUaSecurityProtocolIds.put("SSL_RSA_WITH_RC4_128_SHA", 5);
        this.mUaSecurityProtocolIds.put("SSL_RSA_EXPORT_WITH_DES40_CBC_SHA", 8);
        this.mUaSecurityProtocolIds.put("SSL_RSA_WITH_DES_CBC_SHA", 9);
        this.mUaSecurityProtocolIds.put("SSL_RSA_WITH_3DES_EDE_CBC_SHA", 10);
        this.mUaSecurityProtocolIds.put("SSL_DHE_DSS_EXPORT_WITH_DES40_CBC_SHA", 17);
        this.mUaSecurityProtocolIds.put("SSL_DHE_DSS_WITH_DES_CBC_SHA", 18);
        this.mUaSecurityProtocolIds.put("SSL_DHE_DSS_WITH_3DES_EDE_CBC_SHA", 19);
        this.mUaSecurityProtocolIds.put("SSL_DHE_RSA_EXPORT_WITH_DES40_CBC_SHA", 20);
        this.mUaSecurityProtocolIds.put("SSL_DHE_RSA_WITH_DES_CBC_SHA", 21);
        this.mUaSecurityProtocolIds.put("SSL_DH_anon_EXPORT_WITH_RC4_40_MD5", 23);
        this.mUaSecurityProtocolIds.put("SSL_DH_anon_WITH_RC4_128_MD5", 24);
        this.mUaSecurityProtocolIds.put("SSL_DH_anon_EXPORT_WITH_DES40_CBC_SHA", 25);
        this.mUaSecurityProtocolIds.put("SSL_DH_anon_WITH_DES_CBC_SHA", 26);
        this.mUaSecurityProtocolIds.put("SSL_DH_anon_WITH_3DES_EDE_CBC_SHA", 27);
        this.mUaSecurityProtocolIds.put("TLS_RSA_EXPORT_WITH_DES40_CBC_SHA", 8);
        this.mUaSecurityProtocolIds.put("TLS_DH_DSS_EXPORT_WITH_DES40_CBC_SHA", 11);
        this.mUaSecurityProtocolIds.put("TLS_DH_RSA_EXPORT_WITH_DES40_CBC_SHA", 14);
        this.mUaSecurityProtocolIds.put("TLS_DHE_DSS_EXPORT_WITH_DES40_CBC_SHA", 17);
        this.mUaSecurityProtocolIds.put("TLS_DHE_RSA_EXPORT_WITH_DES40_CBC_SHA", 20);
        this.mUaSecurityProtocolIds.put("TLS_DH_anon_EXPORT_WITH_DES40_CBC_SHA", 25);
        this.mUaSecurityProtocolIds.put("TLS_EMPTY_RENEGOTIATION_INFO_SCSV", 49407);
        this.mUaSecurityProtocolIds.put("TLS_FALLBACK_SCSV", 22016);
        this.mUaSecurityProtocolIds.put("TLS_PSK_WITH_RC4_128_SHA", 138);
        this.mUaSecurityProtocolIds.put("TLS_PSK_WITH_3DES_EDE_CBC_SHA", 139);
        this.mUaSecurityProtocolIds.put("TLS_PSK_WITH_AES_128_CBC_SHA", 140);
        this.mUaSecurityProtocolIds.put("TLS_PSK_WITH_AES_256_CBC_SHA", 141);
        this.mUaSecurityProtocolIds.put("TLS_DHE_RSA_WITH_DES_CBC_SHA", 21);
        this.mUaSecurityProtocolIds.put("TLS_RSA_WITH_AES_128_GCM_SHA256", 156);
        this.mUaSecurityProtocolIds.put("TLS_RSA_WITH_AES_256_GCM_SHA384", 157);
        this.mUaSecurityProtocolIds.put("TLS_DHE_RSA_WITH_AES_128_GCM_SHA256", 158);
        this.mUaSecurityProtocolIds.put("TLS_DHE_RSA_WITH_AES_256_GCM_SHA384", 159);
        this.mUaSecurityProtocolIds.put("TLS_DHE_DSS_WITH_AES_128_GCM_SHA256", 162);
        this.mUaSecurityProtocolIds.put("TLS_DHE_DSS_WITH_AES_256_GCM_SHA384", 163);
        this.mUaSecurityProtocolIds.put("TLS_DH_anon_WITH_AES_128_GCM_SHA256", 166);
        this.mUaSecurityProtocolIds.put("TLS_DH_anon_WITH_AES_256_GCM_SHA384", 167);
        this.mUaSecurityProtocolIds.put("TLS_DHE_PSK_WITH_AES_128_GCM_SHA256", 170);
        this.mUaSecurityProtocolIds.put("TLS_DHE_PSK_WITH_AES_256_GCM_SHA384", 171);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_ECDSA_WITH_AES_128_CBC_SHA256", 49187);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_ECDSA_WITH_AES_256_CBC_SHA384", 49188);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_ECDSA_WITH_AES_128_CBC_SHA256", 49189);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_ECDSA_WITH_AES_256_CBC_SHA384", 49190);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_RSA_WITH_AES_128_CBC_SHA256", 49191);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_RSA_WITH_AES_256_CBC_SHA384", 49192);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_RSA_WITH_AES_128_CBC_SHA256", 49193);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_RSA_WITH_AES_256_CBC_SHA384", 49194);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256", 49195);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384", 49196);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_ECDSA_WITH_AES_128_GCM_SHA256", 49197);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_ECDSA_WITH_AES_256_GCM_SHA384", 49198);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", 49199);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", 49200);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_RSA_WITH_AES_128_GCM_SHA256", 49201);
        this.mUaSecurityProtocolIds.put("TLS_ECDH_RSA_WITH_AES_256_GCM_SHA384", 49202);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_PSK_WITH_AES_128_CBC_SHA", 49205);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_PSK_WITH_AES_256_CBC_SHA", 49206);
        this.mUaSecurityProtocolIds.put("TLS_RSA_WITH_DES_CBC_SHA", 9);
        this.mUaSecurityProtocolIds.put("TLS_DHE_DSS_WITH_DES_CBC_SHA", 18);
        this.mUaSecurityProtocolIds.put("TLS_DH_anon_WITH_DES_CBC_SHA", 167);
        this.mUaSecurityProtocolIds.put("TLS_DH_DSS_WITH_DES_CBC_SHA", 12);
        this.mUaSecurityProtocolIds.put("TLS_DHE_RSA_WITH_AES_128_CCM", 49310);
        this.mUaSecurityProtocolIds.put("TLS_DHE_RSA_WITH_AES_256_CCM", 49311);
        this.mUaSecurityProtocolIds.put("TLS_DHE_PSK_WITH_AES_128_CCM", 49318);
        this.mUaSecurityProtocolIds.put("TLS_DHE_PSK_WITH_AES_256_CCM", 49319);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_RSA_WITH_CHACHA20_POLY1305_SHA256", 52392);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_ECDSA_WITH_CHACHA20_POLY1305_SHA256", 52393);
        this.mUaSecurityProtocolIds.put("TLS_DHE_RSA_WITH_CHACHA20_POLY1305_SHA256", 52394);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_PSK_WITH_CHACHA20_POLY1305_SHA256", 52396);
        this.mUaSecurityProtocolIds.put("TLS_DHE_PSK_WITH_CHACHA20_POLY1305_SHA256", 52397);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_PSK_WITH_AES_128_GCM_SHA256", 53249);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_PSK_WITH_AES_256_GCM_SHA384", 53250);
        this.mUaSecurityProtocolIds.put("TLS_ECDHE_PSK_WITH_AES_128_CCM_SHA256", 53253);
        this.mUaSecurityProtocolIds.put("TLS_AES_128_GCM_SHA256", 4865);
        this.mUaSecurityProtocolIds.put("TLS_AES_256_GCM_SHA384", 4866);
        this.mUaSecurityProtocolIds.put("TLS_CHACHA20_POLY1305_SHA256", 4867);
        this.mUaSecurityProtocolIds.put("TLS_AES_128_CCM_SHA256", 4868);
        this.mUaSecurityProtocolIds.put("TLS_AES_128_CCM_8_SHA256", 4869);
        this.mUaSecurityProtocolIds.put("SIG_RSA_PKCS1_SHA1", 513);
        this.mUaSecurityProtocolIds.put("SIG_ECDSA_SHA1", 515);
        this.mUaSecurityProtocolIds.put("SIG_RSA_PKCS1_SHA256", 1025);
        this.mUaSecurityProtocolIds.put("SIG_ECDSA_SECP256R1_SHA256", 1027);
        this.mUaSecurityProtocolIds.put("SIG_RSA_PKCS1_SHA256_LEGACY", 1056);
        this.mUaSecurityProtocolIds.put("SIG_RSA_PKCS1_SHA384", 1281);
        this.mUaSecurityProtocolIds.put("SIG_ECDSA_SECP384R1_SHA384", 1283);
        this.mUaSecurityProtocolIds.put("SIG_RSA_PKCS1_SHA384_LEGACY", 1312);
        this.mUaSecurityProtocolIds.put("SIG_RSA_PKCS1_SHA512", 1537);
        this.mUaSecurityProtocolIds.put("SIG_ECDSA_SECP521R1_SHA512", 1539);
        this.mUaSecurityProtocolIds.put("SIG_RSA_PKCS1_SHA512_LEGACY", 1568);
        this.mUaSecurityProtocolIds.put("SIG_RSA_PSS_RSAE_SHA256", 2052);
        this.mUaSecurityProtocolIds.put("SIG_RSA_PSS_RSAE_SHA384", 2053);
        this.mUaSecurityProtocolIds.put("SIG_RSA_PSS_RSAE_SHA512", 2054);
        this.mUaSecurityProtocolIds.put("SIG_ECDSA_BRAINPOOLP256R1TLS13_SHA256", 2074);
        this.mUaSecurityProtocolIds.put("SIG_ECDSA_BRAINPOOLP384R1TLS13_SHA384", 2075);
        this.mUaSecurityProtocolIds.put("SIG_ECDSA_BRAINPOOLP512R1TLS13_SHA512", 2076);
    }
}
