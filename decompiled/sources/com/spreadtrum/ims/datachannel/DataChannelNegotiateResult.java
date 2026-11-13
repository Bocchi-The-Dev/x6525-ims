package com.spreadtrum.ims.datachannel;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class DataChannelNegotiateResult {
    private String mCallSessionId;
    private String mDclabel;
    private Integer mIpType;
    private String mLocalIp;
    private Integer mLocalPort;
    private Integer mLocalSctpPort;
    private String mLocalSetupRole;
    private String mLocalTlsId;
    private Integer mMaxMessageSize;
    private int mNegotiateResult;
    private String mRemoteFingerprint;
    private String mRemoteIp;
    private Integer mRemotePort;
    private Integer mRemoteSctpPort;
    private String mRemoteSetupRole;
    private String mRemoteTlsId;
    private int mSlotId;
    private String mStreamids;
    private String mSubprotocol;

    public int getNegotiateResult() {
        return this.mNegotiateResult;
    }

    public String getStreamid() {
        return this.mStreamids;
    }

    public String getCallSessionId() {
        return this.mCallSessionId;
    }

    public int getSlotId() {
        return this.mSlotId;
    }

    public String getDclabel() {
        return this.mDclabel;
    }

    public String getSubprotocol() {
        return this.mSubprotocol;
    }

    public String getRemoteFingerprint() {
        return this.mRemoteFingerprint;
    }

    public Integer getIpType() {
        return this.mIpType;
    }

    public String getLocalIp() {
        return this.mLocalIp;
    }

    public String getRemoteIp() {
        return this.mRemoteIp;
    }

    public Integer getLocalPort() {
        return this.mLocalPort;
    }

    public Integer getRemotePort() {
        return this.mRemotePort;
    }

    public Integer getMaxMessageSize() {
        return this.mMaxMessageSize;
    }

    public Integer getLocalSctpPort() {
        return this.mLocalSctpPort;
    }

    public Integer getRemoteSctpPort() {
        return this.mRemoteSctpPort;
    }

    public String getLocalTlsId() {
        return this.mLocalTlsId;
    }

    public String getRemoteTlsId() {
        return this.mRemoteTlsId;
    }

    public String getLocalSetupRole() {
        return this.mLocalSetupRole;
    }

    public String getRemoteSetupRole() {
        return this.mRemoteSetupRole;
    }

    public void setNegotiateResult(int result) {
        this.mNegotiateResult = result;
    }

    public void setStreamid(String streamids) {
        this.mStreamids = streamids;
    }

    public void setCallSessionId(String callsessionid) {
        this.mCallSessionId = callsessionid;
    }

    public void setSlotId(int slotId) {
        this.mSlotId = slotId;
    }

    public void setDclabel(String Dclabel) {
        this.mDclabel = Dclabel;
    }

    public void setSubprotocol(String Subprotocol) {
        this.mSubprotocol = Subprotocol;
    }

    public void setRemoteFingerprint(String RemoteFingerprint) {
        this.mRemoteFingerprint = RemoteFingerprint;
    }

    public void setIpType(Integer ipType) {
        this.mIpType = ipType;
    }

    public void setLocalIp(String localIp) {
        this.mLocalIp = localIp;
    }

    public void setRemoteIp(String remoteIp) {
        this.mRemoteIp = remoteIp;
    }

    public void setLocalPort(Integer localport) {
        this.mLocalPort = localport;
    }

    public void setRemotePort(Integer remoteport) {
        this.mRemotePort = remoteport;
    }

    public void setMaxMessageSize(Integer maxmessagesize) {
        this.mMaxMessageSize = maxmessagesize;
    }

    public void setLocalSctpPort(Integer localsctpport) {
        this.mLocalSctpPort = localsctpport;
    }

    public void setRemoteSctpPort(Integer remotesctpport) {
        this.mRemoteSctpPort = remotesctpport;
    }

    public void setLocalTlsId(String localtlsid) {
        this.mLocalTlsId = localtlsid;
    }

    public void setRemoteTlsId(String remotetlsid) {
        this.mRemoteTlsId = remotetlsid;
    }

    public void setLocalSetupRole(String localsetuprole) {
        this.mLocalSetupRole = localsetuprole;
    }

    public void setRemoteSetupRole(String remotesetuprole) {
        this.mRemoteSetupRole = remotesetuprole;
    }

    public String toString() {
        StringBuilder out = new StringBuilder();
        out.append("DataChannelNegotiateResult : mIpType=" + this.mIpType);
        out.append(" mSlotId=" + this.mSlotId);
        out.append(" mNegotiateResult=" + this.mNegotiateResult);
        out.append(" mStreamids=" + this.mStreamids);
        out.append(" mCallSessionId=" + this.mCallSessionId);
        out.append(" mDclabel=" + this.mDclabel);
        out.append(" mSubprotocol=" + this.mSubprotocol);
        out.append(" mRemoteFingerprint=" + this.mRemoteFingerprint);
        out.append(" mIpType=" + this.mIpType);
        out.append(" mLocalIp=" + this.mLocalIp);
        out.append(" mRemoteIp=" + this.mRemoteIp);
        out.append(" mLocalPort=" + this.mLocalPort);
        out.append(" mRemotePort=" + this.mRemotePort);
        out.append(" mMaxMessageSize=" + this.mMaxMessageSize);
        out.append(" mLocalSctpPort=" + this.mLocalSctpPort);
        out.append(" mRemoteSctpPort=" + this.mRemoteSctpPort);
        out.append(" mLocalTlsId=" + this.mLocalTlsId);
        out.append(" mRemoteTlsId=" + this.mRemoteTlsId);
        out.append(" mLocalSetupRole=" + this.mLocalSetupRole);
        out.append(" mRemoteSetupRole=" + this.mRemoteSetupRole);
        return out.toString();
    }
}
