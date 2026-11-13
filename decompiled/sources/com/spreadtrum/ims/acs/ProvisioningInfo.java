package com.spreadtrum.ims.acs;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ProvisioningInfo {
    private String mMessage;
    private String mTitle;
    private String mToken;
    private int mVersion;
    private long mValidity = 0;
    private long mTokenValidity = 0;
    private boolean mAcceptBtn = false;
    private boolean mRejectBtn = false;

    public enum Version {
        RESETED(0),
        RESETED_NOQUERY(-1),
        DISABLED_NOQUERY(-2),
        DISABLED_DORMANT(-3);

        private int mVers;

        Version(int vers) {
            this.mVers = vers;
        }

        public int toInt() {
            return this.mVers;
        }
    }

    public void setVersion(int version) {
        this.mVersion = version;
    }

    public void setValidity(long validity) {
        this.mValidity = validity;
    }

    public void setTitle(String title) {
        this.mTitle = title;
    }

    public void setMessage(String message) {
        this.mMessage = message;
    }

    public void setAcceptBtn(boolean acceptBtn) {
        this.mAcceptBtn = acceptBtn;
    }

    public void setRejectBtn(boolean rejectBtn) {
        this.mRejectBtn = rejectBtn;
    }

    public int getVersion() {
        return this.mVersion;
    }

    public long getValidity() {
        return this.mValidity;
    }

    public String getTitle() {
        return this.mTitle;
    }

    public String getMessage() {
        return this.mMessage;
    }

    public boolean getAcceptBtn() {
        return this.mAcceptBtn;
    }

    public boolean getRejectBtn() {
        return this.mRejectBtn;
    }

    public String getToken() {
        return this.mToken;
    }

    public void setToken(String token) {
        this.mToken = token;
    }

    public long getTokenValidity() {
        return this.mTokenValidity;
    }

    public void setTokenValidity(long tokenValidity) {
        this.mTokenValidity = tokenValidity;
    }
}
