package com.google.android.iwlan.epdg;

import com.google.android.iwlan.IwlanError;
import com.google.android.iwlan.TunnelMetricsInterface$OnClosedMetrics;
import com.google.android.iwlan.TunnelMetricsInterface$OnOpenedMetrics;

/* JADX INFO: loaded from: classes.dex */
public interface EpdgTunnelCallback {
    void onClosed(String str, IwlanError iwlanError, TunnelMetricsInterface$OnClosedMetrics tunnelMetricsInterface$OnClosedMetrics);

    void onNetworkValidationStatusChanged(String str, int i);

    void onOpened(String str, TunnelLinkProperties tunnelLinkProperties, TunnelMetricsInterface$OnOpenedMetrics tunnelMetricsInterface$OnOpenedMetrics);

    void onTunnelLinkPropertiesChanged(String str, TunnelLinkProperties tunnelLinkProperties);
}
