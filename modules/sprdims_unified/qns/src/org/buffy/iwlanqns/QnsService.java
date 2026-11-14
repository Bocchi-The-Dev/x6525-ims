package org.buffy.iwlanqns;

import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.telephony.AccessNetworkConstants;
import android.telephony.data.ApnSetting;
import android.telephony.data.QualifiedNetworksService;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

/**
 * Stand-in for the vendor qualified networks service.
 *
 * The Unisoc IMS app never reports qualified networks on a GSI because its SRMI channel is not
 * ready, so AccessNetworksManager keeps preferred transport at WWAN for every APN type and
 * DataNetworkController never asks IwlanDataService for a WLAN IMS PDN. This service reports
 * IWLAN first for the IMS APN type whenever Wi-Fi is connected and Wi-Fi Calling is on, which is
 * the only thing the framework needs to place an IMS network request on the WLAN transport.
 */
public class QnsService extends QualifiedNetworksService {
    private static final String TAG = "BuffyQns";
    private static final long POLL_INTERVAL_MS = 5000;

    private Handler mHandler;
    private Provider mProvider;
    private String mLastState;

    @Override
    public void onCreate() {
        super.onCreate();
        mHandler = new Handler(Looper.getMainLooper());
        Log.i(TAG, "service created");
    }

    @Override
    public NetworkAvailabilityProvider onCreateNetworkAvailabilityProvider(int slotIndex) {
        Log.i(TAG, "create provider for slot " + slotIndex);
        mProvider = new Provider(slotIndex);
        mHandler.removeCallbacksAndMessages(null);
        mHandler.post(mProvider::evaluate);
        return mProvider;
    }

    private final class Provider extends NetworkAvailabilityProvider {
        Provider(int slotIndex) {
            super(slotIndex);
        }

        @Override
        public void close() {
            Log.i(TAG, "provider closed");
            mHandler.removeCallbacksAndMessages(null);
            mProvider = null;
        }

        void evaluate() {
            final boolean wifi = isWifiConnected();
            final boolean wfc = isWfcEnabled();
            final String state = "wifi=" + wifi + ",wfc=" + wfc;
            if (!state.equals(mLastState)) {
                Log.i(TAG, "evaluate: " + state);
                mLastState = state;
            }
            List<Integer> networks = new ArrayList<>();
            if (wifi && wfc) {
                // IWLAN first, cellular as the handover fallback.
                networks.add(AccessNetworkConstants.AccessNetworkType.IWLAN);
                networks.add(AccessNetworkConstants.AccessNetworkType.EUTRAN);
            }
            updateQualifiedNetworkTypes(ApnSetting.TYPE_IMS, networks);
            mHandler.postDelayed(this::evaluate, POLL_INTERVAL_MS);
        }
    }

    private boolean isWifiConnected() {
        ConnectivityManager cm = getSystemService(ConnectivityManager.class);
        if (cm == null) return false;
        Network network = cm.getActiveNetwork();
        NetworkCapabilities caps = cm.getNetworkCapabilities(network);
        return caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
    }

    private boolean isWfcEnabled() {
        return Settings.Global.getInt(getContentResolver(), "wfc_ims_enabled", 0) == 1;
    }
}
