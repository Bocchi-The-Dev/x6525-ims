package org.buffy.iwlanqns;

import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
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
    private static final long REQUEST_RETRY_MS = 60_000;
    private long mNextRequestAt;

    private Handler mHandler;
    private Provider mProvider;
    private String mLastState;
    private ConnectivityManager mConnectivityManager;
    private ConnectivityManager.NetworkCallback mImsCallback;
    private boolean mImsRequested;
    private volatile boolean mImsNetworkUp;

    @Override
    public void onCreate() {
        super.onCreate();
        mHandler = new Handler(Looper.getMainLooper());
        mConnectivityManager = getSystemService(ConnectivityManager.class);
        Log.i(TAG, "service created");
    }

    /**
     * Ask for an IMS network. Nothing in the framework requests one by itself: DataNetworkController
     * only creates INTERNET requests internally, and the vendor IMS app manages its own PDN outside
     * the data stack. With the IMS APN preferred on WLAN, this request is what makes telephony call
     * setupDataCall() on the vendor IwlanDataService and bring up the ePDG tunnel.
     */
    private void syncImsRequest(boolean wanted) {
        if (!wanted) {
            if (!mImsRequested) return;
        } else {
            if (mImsRequested) return;
            if (SystemClock.elapsedRealtime() < mNextRequestAt) return;
        }
        if (wanted) {
            // A WLAN IMS request is what makes the framework ask IwlanDataService for a network:
            // the vendor IMS app builds its own PDN and never creates a cellular IMS network for
            // the data stack to hand over, so requesting IMS on WIFI is the only way the ePDG
            // tunnel path gets exercised at all.
            NetworkRequest request = new NetworkRequest.Builder()
                    .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_IMS)
                    .build();
            mImsCallback = new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(Network network) {
                    Log.i(TAG, "IMS network available: " + network);
                    mImsNetworkUp = true;
                }

                @Override
                public void onLost(Network network) {
                    Log.i(TAG, "IMS network lost: " + network);
                    mImsNetworkUp = false;
                }

                @Override
                public void onUnavailable() {
                    Log.i(TAG, "IMS network unavailable, retrying in " + (REQUEST_RETRY_MS / 1000) + "s");
                    mImsNetworkUp = false;
                    // requestNetwork(timeout) unregisters the callback itself; drop our handle so
                    // the next attempt does not try to unregister it twice, and back off so a
                    // device without a cellular IMS network does not spin.
                    mImsCallback = null;
                    mImsRequested = false;
                    mNextRequestAt = SystemClock.elapsedRealtime() + REQUEST_RETRY_MS;
                }
            };
            try {
                mConnectivityManager.requestNetwork(request, mImsCallback, 60_000);
                mImsRequested = true;
                Log.i(TAG, "requested IMS network");
            } catch (RuntimeException e) {
                Log.e(TAG, "requestNetwork failed", e);
                mImsCallback = null;
                mNextRequestAt = SystemClock.elapsedRealtime() + REQUEST_RETRY_MS;
            }
        } else {
            if (mImsCallback != null) {
                try {
                    mConnectivityManager.unregisterNetworkCallback(mImsCallback);
                } catch (RuntimeException e) {
                    Log.e(TAG, "unregisterNetworkCallback failed", e);
                }
                mImsCallback = null;
            }
            mImsRequested = false;
            Log.i(TAG, "released IMS network request");
        }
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
            final boolean imsUp = mImsNetworkUp;
            final String state = "wifi=" + wifi + ",wfc=" + wfc + ",imsUp=" + imsUp;
            if (!state.equals(mLastState)) {
                Log.i(TAG, "evaluate: " + state);
                mLastState = state;
            }
            // Advertise IWLAN as soon as Wi-Fi and the WFC toggle agree. Waiting for a cellular
            // IMS network first does not work on this device: the vendor IMS app owns its own PDN
            // outside the data stack, so no NET_CAPABILITY_IMS cellular network is ever created,
            // and gating on it meant IWLAN was never advertised at all. EUTRAN stays second so
            // the framework still has a fallback if the tunnel cannot be built.
            List<Integer> networks = new ArrayList<>();
            if (wifi && wfc) {
                networks.add(AccessNetworkConstants.AccessNetworkType.IWLAN);
                networks.add(AccessNetworkConstants.AccessNetworkType.EUTRAN);
            }
            updateQualifiedNetworkTypes(ApnSetting.TYPE_IMS, networks);
            syncImsRequest(wifi && wfc);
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
