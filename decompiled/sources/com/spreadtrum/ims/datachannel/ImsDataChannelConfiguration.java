package com.spreadtrum.ims.datachannel;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ImsDataChannelConfiguration {
    private int mAutoAcceptDcSetup;
    private String mContent;
    private String mDclabel;
    private int mOrdered;
    private String mQos_hint;
    private String mStreamId;
    private String mSubprotocol;
    private int mUseCase;
    private Integer mMaxretr = 0;
    private Integer mMaxtime = 0;
    private Integer mPriority = 0;
    private Integer mBandwidth = 0;
    private Integer mMaxMessageSize = 0;

    public String getStreamId() {
        return this.mStreamId;
    }

    public String getLabel() {
        return this.mDclabel;
    }

    public int getUseCase() {
        return this.mUseCase;
    }

    public String getSubprotocol() {
        return this.mSubprotocol;
    }

    public int getOrdered() {
        return this.mOrdered;
    }

    public Integer getMaxretr() {
        return this.mMaxretr;
    }

    public Integer getMaxtime() {
        return this.mMaxtime;
    }

    public Integer getPriority() {
        return this.mPriority;
    }

    public Integer getAutoAcceptDcSetup() {
        return Integer.valueOf(this.mAutoAcceptDcSetup);
    }

    public Integer getBandwidth() {
        return this.mBandwidth;
    }

    public Integer getMaxMessageSize() {
        return this.mMaxMessageSize;
    }

    public String getQos_hint() {
        return this.mQos_hint;
    }

    public String getContent() {
        return this.mContent;
    }

    public void setStreamId(String id) {
        this.mStreamId = id;
    }

    public void setLabel(String dclabel) {
        this.mDclabel = dclabel;
    }

    public void setUseCase(int usecase) {
        this.mUseCase = usecase;
    }

    public void setSubprotocol(String subprotocol) {
        this.mSubprotocol = subprotocol;
    }

    public void setOrdered(int ordered) {
        this.mOrdered = ordered;
    }

    public void setMaxretr(Integer maxretr) {
        this.mMaxretr = maxretr;
    }

    public void setMaxtime(Integer maxtime) {
        this.mMaxtime = maxtime;
    }

    public void setPriority(Integer priority) {
        this.mPriority = priority;
    }

    public void setAutoAcceptDcSetup(Integer autoacceptdcsetup) {
        this.mAutoAcceptDcSetup = autoacceptdcsetup.intValue();
    }

    public void setMaxMessageSize(Integer maxmessagesize) {
        this.mMaxMessageSize = maxmessagesize;
    }

    public void setBandwidth(Integer bandwidth) {
        this.mBandwidth = bandwidth;
    }

    public void setQos_hint(String qos_hint) {
        this.mQos_hint = qos_hint;
    }

    public void setContent(String content) {
        this.mContent = content;
    }

    public String toString() {
        StringBuilder out = new StringBuilder();
        out.append("ImsDataChannelConfiguration : mDclabel=" + this.mDclabel);
        out.append(" mUseCase=" + this.mUseCase);
        out.append(" mSubprotocol=" + this.mSubprotocol);
        out.append(" mOrdered=" + this.mOrdered);
        out.append(" mMaxretr=" + this.mMaxretr);
        out.append(" mMaxtime=" + this.mMaxtime);
        out.append(" mPriority=" + this.mPriority);
        out.append(" mAutoAcceptDcSetup=" + this.mAutoAcceptDcSetup);
        out.append(" mBandwidth=" + this.mBandwidth);
        out.append(" mMaxMessageSize=" + this.mMaxMessageSize);
        out.append(" mQos_hint=" + this.mQos_hint);
        out.append(" mContent=" + this.mContent);
        return out.toString();
    }
}
