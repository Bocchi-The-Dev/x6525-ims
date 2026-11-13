package com.google.android.iwlan.epdg;

import android.net.Network;
import java.util.List;
import java.util.Optional;

/* JADX INFO: loaded from: classes.dex */
final class AutoValue_TunnelLinkProperties extends TunnelLinkProperties {
    private final List dnsAddresses;
    private final String ifaceName;
    private final List internalAddresses;
    private final List pcscfAddresses;
    private final Optional sliceInfo;
    private final Network underlyingNetwork;

    private AutoValue_TunnelLinkProperties(Network network, List list, List list2, List list3, String str, Optional optional) {
        this.underlyingNetwork = network;
        this.internalAddresses = list;
        this.dnsAddresses = list2;
        this.pcscfAddresses = list3;
        this.ifaceName = str;
        this.sliceInfo = optional;
    }

    @Override // com.google.android.iwlan.epdg.TunnelLinkProperties
    public Network underlyingNetwork() {
        return this.underlyingNetwork;
    }

    @Override // com.google.android.iwlan.epdg.TunnelLinkProperties
    public List internalAddresses() {
        return this.internalAddresses;
    }

    @Override // com.google.android.iwlan.epdg.TunnelLinkProperties
    public List dnsAddresses() {
        return this.dnsAddresses;
    }

    @Override // com.google.android.iwlan.epdg.TunnelLinkProperties
    public List pcscfAddresses() {
        return this.pcscfAddresses;
    }

    @Override // com.google.android.iwlan.epdg.TunnelLinkProperties
    public String ifaceName() {
        return this.ifaceName;
    }

    @Override // com.google.android.iwlan.epdg.TunnelLinkProperties
    public Optional sliceInfo() {
        return this.sliceInfo;
    }

    public String toString() {
        return "TunnelLinkProperties{underlyingNetwork=" + this.underlyingNetwork + ", internalAddresses=" + this.internalAddresses + ", dnsAddresses=" + this.dnsAddresses + ", pcscfAddresses=" + this.pcscfAddresses + ", ifaceName=" + this.ifaceName + ", sliceInfo=" + this.sliceInfo + "}";
    }

    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj instanceof TunnelLinkProperties) {
            TunnelLinkProperties tunnelLinkProperties = (TunnelLinkProperties) obj;
            Network network = this.underlyingNetwork;
            if (network != null ? network.equals(tunnelLinkProperties.underlyingNetwork()) : tunnelLinkProperties.underlyingNetwork() == null) {
                if (this.internalAddresses.equals(tunnelLinkProperties.internalAddresses()) && this.dnsAddresses.equals(tunnelLinkProperties.dnsAddresses()) && this.pcscfAddresses.equals(tunnelLinkProperties.pcscfAddresses()) && this.ifaceName.equals(tunnelLinkProperties.ifaceName()) && this.sliceInfo.equals(tunnelLinkProperties.sliceInfo())) {
                    return true;
                }
            }
        }
        return false;
    }

    public int hashCode() {
        Network network = this.underlyingNetwork;
        return this.sliceInfo.hashCode() ^ (((((((((((network == null ? 0 : network.hashCode()) ^ 1000003) * 1000003) ^ this.internalAddresses.hashCode()) * 1000003) ^ this.dnsAddresses.hashCode()) * 1000003) ^ this.pcscfAddresses.hashCode()) * 1000003) ^ this.ifaceName.hashCode()) * 1000003);
    }

    final class Builder extends TunnelLinkProperties.Builder {
        private List dnsAddresses;
        private String ifaceName;
        private List internalAddresses;
        private List pcscfAddresses;
        private Optional sliceInfo = Optional.empty();
        private Network underlyingNetwork;

        Builder() {
        }

        @Override // com.google.android.iwlan.epdg.TunnelLinkProperties.Builder
        public TunnelLinkProperties.Builder setUnderlyingNetwork(Network network) {
            this.underlyingNetwork = network;
            return this;
        }

        @Override // com.google.android.iwlan.epdg.TunnelLinkProperties.Builder
        public TunnelLinkProperties.Builder setInternalAddresses(List list) {
            if (list == null) {
                throw new NullPointerException("Null internalAddresses");
            }
            this.internalAddresses = list;
            return this;
        }

        @Override // com.google.android.iwlan.epdg.TunnelLinkProperties.Builder
        public TunnelLinkProperties.Builder setDnsAddresses(List list) {
            if (list == null) {
                throw new NullPointerException("Null dnsAddresses");
            }
            this.dnsAddresses = list;
            return this;
        }

        @Override // com.google.android.iwlan.epdg.TunnelLinkProperties.Builder
        public TunnelLinkProperties.Builder setPcscfAddresses(List list) {
            if (list == null) {
                throw new NullPointerException("Null pcscfAddresses");
            }
            this.pcscfAddresses = list;
            return this;
        }

        @Override // com.google.android.iwlan.epdg.TunnelLinkProperties.Builder
        public TunnelLinkProperties.Builder setIfaceName(String str) {
            if (str == null) {
                throw new NullPointerException("Null ifaceName");
            }
            this.ifaceName = str;
            return this;
        }

        @Override // com.google.android.iwlan.epdg.TunnelLinkProperties.Builder
        public TunnelLinkProperties.Builder setSliceInfo(Optional optional) {
            if (optional == null) {
                throw new NullPointerException("Null sliceInfo");
            }
            this.sliceInfo = optional;
            return this;
        }

        @Override // com.google.android.iwlan.epdg.TunnelLinkProperties.Builder
        public TunnelLinkProperties build() {
            if (this.internalAddresses == null || this.dnsAddresses == null || this.pcscfAddresses == null || this.ifaceName == null) {
                StringBuilder sb = new StringBuilder();
                if (this.internalAddresses == null) {
                    sb.append(" internalAddresses");
                }
                if (this.dnsAddresses == null) {
                    sb.append(" dnsAddresses");
                }
                if (this.pcscfAddresses == null) {
                    sb.append(" pcscfAddresses");
                }
                if (this.ifaceName == null) {
                    sb.append(" ifaceName");
                }
                throw new IllegalStateException("Missing required properties:" + ((Object) sb));
            }
            return new AutoValue_TunnelLinkProperties(this.underlyingNetwork, this.internalAddresses, this.dnsAddresses, this.pcscfAddresses, this.ifaceName, this.sliceInfo);
        }
    }
}
