package com.android.imsstack.core.agents.dcm;

import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkSpecifier;
import android.net.TelephonyNetworkSpecifier;
import android.os.Handler;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.util.ImsLog;

/* JADX INFO: loaded from: classes.dex */
public class DefaultNetworkCallback extends ConnectivityManager.NetworkCallback {
    protected final Handler mHandler;
    protected boolean mIsOtherSimCellularAvailable = false;
    protected final int mSlotId;

    DefaultNetworkCallback(int i, Handler handler) {
        this.mSlotId = i;
        this.mHandler = handler;
    }

    @Override // android.net.ConnectivityManager.NetworkCallback
    public void onLost(Network network) {
        ImsLog.i(this.mSlotId, "DefaultNetworkCallback::onLost=" + network);
        if (this.mIsOtherSimCellularAvailable) {
            sendDefaultNetworkStatusChangedMessage(false);
        }
    }

    @Override // android.net.ConnectivityManager.NetworkCallback
    public void onCapabilitiesChanged(Network network, NetworkCapabilities networkCapabilities) {
        ImsLog.i(this.mSlotId, "DefaultNetworkCallback::onCapabilitiesChanged=" + network + ", capabilities=" + networkCapabilities);
        boolean zIsOtherSimCellularAvailable = isOtherSimCellularAvailable(networkCapabilities);
        if (this.mIsOtherSimCellularAvailable != zIsOtherSimCellularAvailable) {
            sendDefaultNetworkStatusChangedMessage(zIsOtherSimCellularAvailable);
        }
    }

    protected void sendDefaultNetworkStatusChangedMessage(boolean z) {
        this.mIsOtherSimCellularAvailable = z;
        this.mHandler.removeMessages(1007);
        this.mHandler.sendMessageDelayed(this.mHandler.obtainMessage(1007, Boolean.valueOf(z)), 500L);
        ImsLog.i(this.mSlotId, "sendDefaultNetworkStatusChangedMessage::isAvailable=" + z);
    }

    protected boolean isOtherSimCellularAvailable(NetworkCapabilities networkCapabilities) {
        if (!networkCapabilities.hasTransport(0)) {
            return false;
        }
        NetworkSpecifier networkSpecifier = networkCapabilities.getNetworkSpecifier();
        if (!(networkSpecifier instanceof TelephonyNetworkSpecifier) || ((TelephonyNetworkSpecifier) networkSpecifier).getSubscriptionId() == MSimUtils.getSubId(this.mSlotId)) {
            return false;
        }
        ImsLog.i(this.mSlotId, "Cellular network of other SIM is available");
        return true;
    }
}
