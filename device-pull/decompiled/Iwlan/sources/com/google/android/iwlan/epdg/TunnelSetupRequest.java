package com.google.android.iwlan.epdg;

import java.net.InetAddress;
import java.util.Optional;

/* JADX INFO: loaded from: classes.dex */
public abstract class TunnelSetupRequest {
    abstract int apnIpProtocol();

    abstract String apnName();

    abstract boolean isEmergency();

    abstract boolean isRoaming();

    abstract int pduSessionId();

    abstract boolean requestPcscf();

    abstract Optional srcIpv4Address();

    abstract Optional srcIpv6Address();

    abstract int srcIpv6AddressPrefixLength();

    public int getPduSessionId() {
        return pduSessionId();
    }

    public static Builder builder() {
        return new AutoValue_TunnelSetupRequest.Builder().setSrcIpv4Address(Optional.empty()).setSrcIpv6Address(Optional.empty()).setSrcIpv6AddressPrefixLength(0);
    }

    public abstract class Builder {
        public abstract TunnelSetupRequest build();

        public abstract Builder setApnIpProtocol(int i);

        public abstract Builder setApnName(String str);

        public abstract Builder setIsEmergency(boolean z);

        public abstract Builder setIsRoaming(boolean z);

        public abstract Builder setPduSessionId(int i);

        public abstract Builder setRequestPcscf(boolean z);

        public abstract Builder setSrcIpv4Address(Optional optional);

        public abstract Builder setSrcIpv6Address(Optional optional);

        public abstract Builder setSrcIpv6AddressPrefixLength(int i);

        public Builder setSrcIpv4Address(InetAddress inetAddress) {
            return setSrcIpv4Address(Optional.ofNullable(inetAddress));
        }

        public Builder setSrcIpv6Address(InetAddress inetAddress) {
            return setSrcIpv6Address(Optional.ofNullable(inetAddress));
        }
    }
}
