package com.google.android.iwlan.epdg;

import android.net.Network;
import android.telephony.data.NetworkSliceInfo;
import android.util.Log;
import com.google.android.iwlan.IwlanDataService$IwlanDataServiceProvider$$ExternalSyntheticLambda2;
import com.google.android.iwlan.IwlanDataService$IwlanDataServiceProvider$$ExternalSyntheticLambda3;
import java.util.List;
import java.util.Optional;

/* JADX INFO: loaded from: classes.dex */
public abstract class TunnelLinkProperties {
    private static final String TAG = "TunnelLinkProperties";

    public abstract List dnsAddresses();

    public abstract String ifaceName();

    public abstract List internalAddresses();

    public abstract List pcscfAddresses();

    public abstract Optional sliceInfo();

    public abstract Network underlyingNetwork();

    public int getProtocolType() {
        if (!internalAddresses().isEmpty()) {
            boolean zAnyMatch = internalAddresses().stream().anyMatch(new IwlanDataService$IwlanDataServiceProvider$$ExternalSyntheticLambda2());
            boolean zAnyMatch2 = internalAddresses().stream().anyMatch(new IwlanDataService$IwlanDataServiceProvider$$ExternalSyntheticLambda3());
            if (zAnyMatch && zAnyMatch2) {
                return 2;
            }
            if (zAnyMatch) {
                return 0;
            }
            if (zAnyMatch2) {
                return 1;
            }
            Log.w(TAG, "Internal Addresses do not contain IPv4 or IPv6 addresses, set protocol type as: -1");
            return -1;
        }
        Log.w(TAG, "Internal Addresses is empty, set protocol type as: -1");
        return -1;
    }

    public static Builder builder() {
        return new AutoValue_TunnelLinkProperties.Builder().setSliceInfo(Optional.empty());
    }

    public abstract class Builder {
        public abstract TunnelLinkProperties build();

        public abstract Builder setDnsAddresses(List list);

        public abstract Builder setIfaceName(String str);

        public abstract Builder setInternalAddresses(List list);

        public abstract Builder setPcscfAddresses(List list);

        public abstract Builder setSliceInfo(Optional optional);

        public abstract Builder setUnderlyingNetwork(Network network);

        public Builder setSliceInfo(NetworkSliceInfo networkSliceInfo) {
            return setSliceInfo(Optional.ofNullable(networkSliceInfo));
        }
    }
}
