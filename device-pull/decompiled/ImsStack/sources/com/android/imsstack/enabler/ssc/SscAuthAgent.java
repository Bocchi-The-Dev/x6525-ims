package com.android.imsstack.enabler.ssc;

import android.text.TextUtils;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.SimInterface;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.ImsUtils;
import java.util.HashMap;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class SscAuthAgent implements ISscAuthAgent {
    public static HashMap sSscAuthAgent = new HashMap();
    private int mSlotId;
    private final SscAuthCredentials mSscAuthCredentials;
    private String mCipherSuite = "";
    private String mETag = "";
    private int mLastSuccessfulGbaMode = 0;
    private boolean mIsCredentialInfoUpdated = false;

    private SscAuthAgent(int i) {
        this.mSlotId = 0;
        ImsLog.d(i, "");
        this.mSlotId = i;
        this.mSscAuthCredentials = new SscAuthCredentials();
    }

    public static ISscAuthAgent getInstance(int i) {
        if (!sSscAuthAgent.containsKey(Integer.valueOf(i))) {
            sSscAuthAgent.put(Integer.valueOf(i), new SscAuthAgent(i));
        }
        return (ISscAuthAgent) sSscAuthAgent.get(Integer.valueOf(i));
    }

    @Override // com.android.imsstack.enabler.ssc.ISscAuthAgent
    public boolean calculateResponse(String str, String str2, String str3) {
        ImsLog.d("");
        this.mSscAuthCredentials.setUri(str2);
        return this.mSscAuthCredentials.calculateResponse(str, str3);
    }

    @Override // com.android.imsstack.enabler.ssc.ISscAuthAgent
    public String getCredentialInfoString() {
        return this.mSscAuthCredentials.getAuthInfoString();
    }

    @Override // com.android.imsstack.enabler.ssc.ISscAuthAgent
    public void setGbaKeys(String str, String str2) {
        this.mSscAuthCredentials.setUsername(str);
        this.mSscAuthCredentials.setPassword(str2);
    }

    @Override // com.android.imsstack.enabler.ssc.ISscAuthAgent
    public String getCipherSuite() {
        return this.mCipherSuite;
    }

    @Override // com.android.imsstack.enabler.ssc.ISscAuthAgent
    public void setCipherSuite(String str) {
        this.mCipherSuite = str;
    }

    @Override // com.android.imsstack.enabler.ssc.ISscAuthAgent
    public String getETag() {
        return this.mETag;
    }

    @Override // com.android.imsstack.enabler.ssc.ISscAuthAgent
    public void setETag(String str) {
        this.mETag = str;
    }

    @Override // com.android.imsstack.enabler.ssc.ISscAuthAgent
    public boolean isCredentialInfoUpdated() {
        return this.mIsCredentialInfoUpdated;
    }

    @Override // com.android.imsstack.enabler.ssc.ISscAuthAgent
    public void setIsCredentialInfoUpdated(boolean z) {
        ImsLog.d(this.mSlotId, "setIsCredentialInfoUpdated() " + z);
        this.mIsCredentialInfoUpdated = z;
        if (z) {
            return;
        }
        this.mCipherSuite = "";
        this.mSscAuthCredentials.clear();
    }

    @Override // com.android.imsstack.enabler.ssc.ISscAuthAgent
    public String getNafFqdnFromRealm() {
        String realm = this.mSscAuthCredentials.getRealm();
        if (TextUtils.isEmpty(realm)) {
            ImsLog.d("realm is invalid");
            return null;
        }
        String[] strArrSplit = realm.split("@");
        String str = strArrSplit.length > 1 ? strArrSplit[1] : strArrSplit[0];
        ImsLog.d("nafFqdn : " + str);
        return str;
    }

    @Override // com.android.imsstack.enabler.ssc.ISscAuthAgent
    public void parse(String str) {
        if (TextUtils.isEmpty(str)) {
            ImsLog.d("wwwAuthenticate is invalid.");
            return;
        }
        ImsLog.d("wwwAuthenticate : " + str);
        int iIndexOf = str.indexOf(32);
        if (iIndexOf != -1) {
            str = str.substring(iIndexOf);
        }
        for (String str2 : str.replaceAll("\\p{Space}", "").split(",")) {
            String[] strArrSplit = str2.split("=");
            if ("realm".equalsIgnoreCase(strArrSplit[0])) {
                String[] strArrSplit2 = strArrSplit[1].replaceAll("\"", "").split(";");
                for (String str3 : strArrSplit2) {
                    if (!TextUtils.isEmpty(str3) && str3.toLowerCase(Locale.US).startsWith("3gpp-bootstrapping@")) {
                        this.mSscAuthCredentials.setRealm(str3);
                        break;
                    }
                }
                if (TextUtils.isEmpty(this.mSscAuthCredentials.getRealm())) {
                    this.mSscAuthCredentials.setRealm(strArrSplit2[0]);
                }
                ImsLog.d("nameValue: " + strArrSplit[0] + " - " + strArrSplit[1] + ", getRealm() : " + this.mSscAuthCredentials.getRealm());
            } else if ("nonce".equalsIgnoreCase(strArrSplit[0])) {
                this.mSscAuthCredentials.setNonce(str2.replaceAll("(?i)nonce=", "").replaceAll("\"", ""));
                ImsLog.d("nameValue: " + strArrSplit[0] + " - " + strArrSplit[1] + ", getNonce() : " + this.mSscAuthCredentials.getNonce());
            } else if ("nextnonce".equalsIgnoreCase(strArrSplit[0])) {
                String strReplaceAll = str2.replaceAll(strArrSplit[0] + "=", "");
                strArrSplit[1] = strReplaceAll;
                this.mSscAuthCredentials.setNonce(strReplaceAll.replaceAll("\"", ""));
                ImsLog.d("nameValue: " + strArrSplit[0] + " - " + strArrSplit[1] + ", getNonce() : " + this.mSscAuthCredentials.getNonce());
            } else if ("qop".equalsIgnoreCase(strArrSplit[0])) {
                this.mSscAuthCredentials.setQop(strArrSplit[1].replaceAll("\"", ""));
                this.mSscAuthCredentials.setQopExist(true);
                ImsLog.d("nameValue: " + strArrSplit[0] + " - " + strArrSplit[1] + ", getQos() : " + this.mSscAuthCredentials.getQop() + ", isQopExist : " + this.mSscAuthCredentials.isQopExist());
            } else if ("opaque".equalsIgnoreCase(strArrSplit[0])) {
                String strReplaceAll2 = str2.replaceAll("opaque=", "");
                strArrSplit[1] = strReplaceAll2;
                this.mSscAuthCredentials.setOpaque(strReplaceAll2.replaceAll("\"", ""));
                ImsLog.d("nameValue: " + strArrSplit[0] + " - " + strArrSplit[1] + ", getOpaque() : " + this.mSscAuthCredentials.getOpaque());
            } else if ("algorithm".equalsIgnoreCase(strArrSplit[0])) {
                this.mSscAuthCredentials.setAlgorithm(strArrSplit[1].replaceAll("\"", ""));
                ImsLog.d("nameValue: " + strArrSplit[0] + "- " + strArrSplit[1] + ", getAlgorithm() : " + this.mSscAuthCredentials.getAlgorithm());
            }
        }
        setIsCredentialInfoUpdated(true);
    }

    @Override // com.android.imsstack.enabler.ssc.ISscAuthAgent
    public int getGbaMode(int i) {
        int gbaMode = SscConfig.getGbaMode(this.mSlotId);
        if (gbaMode == 2) {
            return isGbaValid(i) ? 2 : 1;
        }
        return gbaMode;
    }

    @Override // com.android.imsstack.enabler.ssc.ISscAuthAgent
    public int getLastSuccessfulGbaMode() {
        ImsLog.d("GBA type : " + this.mLastSuccessfulGbaMode);
        return this.mLastSuccessfulGbaMode;
    }

    @Override // com.android.imsstack.enabler.ssc.ISscAuthAgent
    public void setLastSuccessfulGbaMode(int i) {
        this.mLastSuccessfulGbaMode = i;
    }

    private boolean isGbaValid(int i) {
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, this.mSlotId);
        if (simInterface == null) {
            ImsLog.e("SimInterface is null!!");
            return false;
        }
        if (i == 5) {
            if (simInterface.getIsimServiceTable().length == 0) {
                ImsLog.e("IST is null!!");
                return true;
            }
            return simInterface.isGbaAvailable();
        }
        if (i != 2) {
            return false;
        }
        if (simInterface.getUsimServiceTable().length == 0) {
            ImsLog.e("UST is null!!");
        }
        return true;
    }

    class SscAuthCredentials {
        private String mAlgorithm;
        private String mCnonce;
        private int mNc;
        private String mNonce;
        private String mOpaque;
        private String mPassword;
        private String mQop;
        private boolean mQopExist;
        private String mRealm;
        private String mResponse;
        private String mUri;
        private String mUsername;

        private SscAuthCredentials() {
            this.mUsername = null;
            this.mPassword = null;
            this.mRealm = null;
            this.mNonce = null;
            this.mQop = null;
            this.mUri = null;
            this.mResponse = null;
            this.mCnonce = null;
            this.mOpaque = null;
            this.mAlgorithm = null;
            this.mNc = 0;
            this.mQopExist = false;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clear() {
            this.mUsername = null;
            this.mPassword = null;
            this.mRealm = null;
            this.mNonce = null;
            this.mQop = null;
            this.mUri = null;
            this.mResponse = null;
            this.mCnonce = null;
            this.mOpaque = null;
            this.mAlgorithm = null;
            this.mNc = 0;
            this.mQopExist = false;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean calculateResponse(String str, String str2) {
            if (TextUtils.isEmpty(this.mUsername)) {
                return false;
            }
            String strGenerateCnonce = generateCnonce();
            this.mCnonce = strGenerateCnonce;
            if (TextUtils.isEmpty(strGenerateCnonce)) {
                return false;
            }
            increaseNc();
            this.mResponse = calculateResponse(calculateHA1(this.mUsername, this.mRealm, this.mPassword, this.mAlgorithm, this.mNonce, this.mCnonce), this.mNonce, String.format(Locale.US, "%08d", Integer.valueOf(this.mNc)), this.mCnonce, this.mQop, str, this.mUri, str2);
            return true;
        }

        private String calculateHA1(String str, String str2, String str3, String str4, String str5, String str6) {
            ImsLog.d("\nusername : [" + str + "]\nrealm : [" + str2 + "]\npasswd : [" + str3 + "]\nalgorithm : [" + str4 + "]\nnonce : [" + str5 + "]\ncnonce : [" + str6 + "]");
            String strReplace = str.replace("\"", "");
            String strReplace2 = str2.replace("\"", "");
            StringBuilder sb = new StringBuilder();
            sb.append(strReplace);
            sb.append(":");
            sb.append(strReplace2);
            sb.append(":");
            sb.append(str3);
            String string = sb.toString();
            if ("MD5-sess".equalsIgnoreCase(str4)) {
                string = ImsUtils.calculateMessageDigest("MD5", string) + ":" + str5.replace("\"", "") + ":" + str6.replace("\"", "");
            }
            String strCalculateMessageDigest = ImsUtils.calculateMessageDigest("MD5", string);
            ImsLog.d("\nA1 : " + string + "\nHA1 : " + strCalculateMessageDigest);
            return strCalculateMessageDigest;
        }

        private String generateCnonce() {
            return ImsUtils.calculateMessageDigest("MD5", "" + System.currentTimeMillis());
        }

        private String calculateResponse(String str, String str2, String str3, String str4, String str5, String str6, String str7, String str8) {
            String str9;
            ImsLog.d("HA1 : [" + str + "], nonce : [" + str2 + "], nc : [" + str3 + "], cnonce : [" + str4 + "], qop : [" + str5 + "], method : [" + str6 + "], digestUri : [" + str7 + "], entity: [" + str8 + "]");
            StringBuilder sb = new StringBuilder();
            sb.append(str6);
            sb.append(":");
            sb.append(str7);
            String string = sb.toString();
            if ("auth-int".equalsIgnoreCase(str5)) {
                if (str8 == null) {
                    ImsLog.w("entity is null ");
                    str8 = "";
                }
                string = string + ":" + ImsUtils.calculateMessageDigest("MD5", str8);
            }
            String strCalculateMessageDigest = ImsUtils.calculateMessageDigest("MD5", string);
            ImsLog.d("A2 : " + string + ", HA2 : " + strCalculateMessageDigest);
            if ("auth".equalsIgnoreCase(str5) || "auth-int".equalsIgnoreCase(str5)) {
                str9 = str + ":" + str2 + ":" + str3 + ":" + str4 + ":" + str5.toLowerCase(Locale.ROOT) + ":" + strCalculateMessageDigest;
            } else {
                str9 = str + ":" + str2 + ":" + strCalculateMessageDigest;
            }
            String strCalculateMessageDigest2 = ImsUtils.calculateMessageDigest("MD5", str9);
            ImsLog.d("temp-response : " + str9 + ", requestDigest : " + strCalculateMessageDigest2);
            return strCalculateMessageDigest2;
        }

        public String getAuthInfoString() {
            String str = "Digest username=\"" + this.mUsername + "\"";
            if (this.mRealm != null) {
                str = str + ", realm=\"" + this.mRealm + "\"";
            }
            if (this.mNonce != null) {
                str = str + ", nonce=\"" + this.mNonce + "\"";
            }
            if (this.mUri != null) {
                str = str + ", uri=\"" + this.mUri + "\"";
            }
            if (this.mQop != null) {
                str = str + ", qop=" + this.mQop;
            }
            if (this.mNc > 0) {
                str = str + ", nc=" + String.format(Locale.US, "%08d", Integer.valueOf(this.mNc));
            }
            if (this.mCnonce != null) {
                str = str + ", cnonce=\"" + this.mCnonce + "\"";
            }
            if (this.mResponse != null) {
                str = str + ", response=\"" + this.mResponse + "\"";
            }
            if (this.mOpaque != null) {
                str = str + ", opaque=\"" + this.mOpaque + "\"";
            }
            if (this.mAlgorithm == null) {
                return str;
            }
            return str + ", algorithm=" + this.mAlgorithm;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public String getNonce() {
            return this.mNonce;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setNonce(String str) {
            this.mNonce = str;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public String getRealm() {
            return this.mRealm;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setRealm(String str) {
            this.mRealm = str;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public String getQop() {
            return this.mQop;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setQop(String str) {
            this.mQop = str;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setQopExist(boolean z) {
            this.mQopExist = z;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean isQopExist() {
            return this.mQopExist;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public String getOpaque() {
            return this.mOpaque;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setOpaque(String str) {
            this.mOpaque = str;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public String getAlgorithm() {
            return this.mAlgorithm;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setAlgorithm(String str) {
            this.mAlgorithm = str;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUsername(String str) {
            this.mUsername = str;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setPassword(String str) {
            this.mPassword = str;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUri(String str) {
            this.mUri = str;
        }

        private void increaseNc() {
            if (this.mNc == Integer.MAX_VALUE) {
                this.mNc = 1;
            }
            this.mNc++;
        }
    }
}
