package com.google.android.iwlan;

import java.net.InetAddress;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public abstract class TunnelMetricsInterface$TunnelMetricsData {
    private final String mApnName;
    private final String mEpdgServerAddress;
    private final int mEpdgServerSelectionDuration;
    private final int mIkeTunnelEstablishmentDuration;
    private final boolean mIsNetworkValidated;

    protected TunnelMetricsInterface$TunnelMetricsData(Builder builder) {
        this.mApnName = builder.mApnName;
        this.mEpdgServerAddress = builder.mEpdgServerAddress;
        this.mEpdgServerSelectionDuration = builder.mEpdgServerSelectionDuration;
        this.mIkeTunnelEstablishmentDuration = builder.mIkeTunnelEstablishmentDuration;
        this.mIsNetworkValidated = builder.mIsNetworkValidated;
    }

    public String getApnName() {
        return this.mApnName;
    }

    public String getEpdgServerAddress() {
        return this.mEpdgServerAddress;
    }

    public int getEpdgServerSelectionDuration() {
        return this.mEpdgServerSelectionDuration;
    }

    public int getIkeTunnelEstablishmentDuration() {
        return this.mIkeTunnelEstablishmentDuration;
    }

    public boolean isNetworkValidated() {
        return this.mIsNetworkValidated;
    }

    public abstract class Builder {
        private String mApnName = null;
        private String mEpdgServerAddress = null;
        private int mEpdgServerSelectionDuration = 0;
        private int mIkeTunnelEstablishmentDuration = 0;
        private boolean mIsNetworkValidated = false;

        public Builder setApnName(String str) {
            Objects.requireNonNull(str, "apnName must not be null");
            this.mApnName = str;
            return this;
        }

        public Builder setEpdgServerAddress(InetAddress inetAddress) {
            this.mEpdgServerAddress = inetAddress == null ? null : inetAddress.getHostAddress();
            return this;
        }

        public Builder setEpdgServerSelectionDuration(int i) {
            this.mEpdgServerSelectionDuration = i;
            return this;
        }

        public Builder setIkeTunnelEstablishmentDuration(int i) {
            this.mIkeTunnelEstablishmentDuration = i;
            return this;
        }

        public Builder setIsNetworkValidated(boolean z) {
            this.mIsNetworkValidated = z;
            return this;
        }
    }
}
