package com.android.imsstack.core.agents;

import android.content.Context;
import android.hardware.TriggerEvent;
import android.hardware.TriggerEventListener;
import android.location.Address;
import android.location.Location;
import android.location.LocationRequest;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Parcel;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.SparseArray;
import androidx.emoji2.text.ConcurrencyHelpers$$ExternalSyntheticLambda0;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.ImsPrivateProperties;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.core.agents.dcm.DcFactory;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.core.config.CarrierConfig;
import com.android.imsstack.core.config.ServiceCaps;
import com.android.imsstack.system.ISystem;
import com.android.imsstack.system.SystemInterface;
import com.android.imsstack.util.GeocoderProxy;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.ImsUtils;
import com.android.imsstack.util.MessageExecutor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes.dex */
public class LocationAgent implements LocationInterface {
    private final AddressResolver mAddressResolver;
    private boolean mCachedLocationLoaded;
    private final MessageExecutor mGeocoderExecutor;
    private final GeocoderProxy mGeocoderProxy;
    private final Handler mHandler;
    private boolean mLocationUpdateRequestedForPidfLo;
    private final LocationUpdater mLocationUpdater;
    private boolean mPidfLoRequiredOnEmergencyCall;
    private boolean mPidfLoRequiredOnVoWifiCall;
    private final int mSlotId;
    private WifiInterface.Listener mWifiListener;
    private final Object mLock = new Object();
    private final LocationPolicy mPolicy = new LocationPolicy();
    private final Location[] mLocations = {new Location("gps"), new Location("network"), new Location("fused")};
    private EReqState mLocationRequestState = EReqState.STATE_IDLE;
    private boolean mLocationInfoStarted = false;
    private boolean mInstantLocationInfoRequested = false;
    private Location mNetworkLocation = null;
    private Location mGpsLocation = null;
    private Location mFusedLocation = null;
    private boolean mIsAleadyUpdatedFromNetwork = false;
    private Address mResolvedAddress = null;
    private long mTimerIdAsyncStart = -1;
    private long mTimerIdUpdateInterval = -1;
    private long mTimerIdSearchDuration = -1;
    private int mUpdateInterval = 600;
    private boolean mGpsLocationRequested = false;
    private boolean mIsSmdRequested = false;
    private boolean mIsLocationUpdatedAfterMotionDetected = false;
    private long mCachedTimeMotionDetected = 0;
    private String mLastKnownCountryCode = "ZZ";
    private LocationApi.Listener mLocationListener = new LocationApi.Listener() { // from class: com.android.imsstack.core.agents.LocationAgent.1
        @Override // android.location.LocationListener
        public void onLocationChanged(Location location) {
            ImsLog.d(this, LocationAgent.this.mSlotId, "onLocationChanged: " + LocationApi.getProvider(location));
            if (LocationApi.isLocationFromNetwork(location)) {
                boolean z = LocationAgent.this.mIsAleadyUpdatedFromNetwork;
                LocationAgent locationAgent = LocationAgent.this;
                if (z) {
                    ImsLog.d(this, locationAgent.mSlotId, "Already update from network provider");
                    return;
                }
                locationAgent.mIsAleadyUpdatedFromNetwork = true;
            }
            if (LocationAgent.this.mGpsLocationRequested && LocationAgent.this.mLocationApi.isProviderEnabled("gps")) {
                boolean zIsLocationFromGps = LocationApi.isLocationFromGps(location);
                LocationAgent locationAgent2 = LocationAgent.this;
                if (zIsLocationFromGps) {
                    ImsLog.d(this, locationAgent2.mSlotId, "gps location is updated");
                    LocationAgent.this.removeLocationUpdates();
                    if (location != null) {
                        LocationAgent.this.requestSmd();
                    }
                } else {
                    ImsLog.d(this, locationAgent2.mSlotId, "Wait for gps update");
                    if (LocationAgent.this.mPolicy.hasPolicy(65536) && location != null) {
                        LocationAgent.this.mIsLocationUpdatedAfterMotionDetected = true;
                    }
                }
            } else {
                ImsLog.d(this, LocationAgent.this.mSlotId, "No waiting for gps");
                LocationAgent.this.removeLocationUpdates();
                if (location != null) {
                    LocationAgent.this.requestSmd();
                }
            }
            LocationAgent.this.updateLocation(location, true);
            if (LocationAgent.this.mPolicy.hasPolicy(512)) {
                LocationAgent.this.notifyEventOnLocationFixedForInstantRequest();
            }
        }

        @Override // com.android.imsstack.core.agents.LocationApi.Listener
        public void onServiceDisconnected() {
            ImsLog.d(this, LocationAgent.this.mSlotId, "onServiceDisconnected");
            LocationAgent.this.removeLocationUpdates();
        }
    };
    private final TriggerEventListener mSmdListener = new TriggerEventListener() { // from class: com.android.imsstack.core.agents.LocationAgent.2
        @Override // android.hardware.TriggerEventListener
        public void onTrigger(TriggerEvent triggerEvent) {
            ImsLog.d(this, LocationAgent.this.mSlotId, "onTrigger");
            boolean z = LocationAgent.this.mIsSmdRequested;
            LocationAgent locationAgent = LocationAgent.this;
            if (!z) {
                ImsLog.d(this, locationAgent.mSlotId, "Ignore, because SMD is not requested");
                return;
            }
            locationAgent.mIsSmdRequested = false;
            boolean zHasPolicy = LocationAgent.this.mPolicy.hasPolicy(131072);
            LocationAgent locationAgent2 = LocationAgent.this;
            if (zHasPolicy) {
                ImsLog.d(this, locationAgent2.mSlotId, "Ignore, because periodic location polling is not allowed");
            } else {
                locationAgent2.startTimer(ETimerType.TIMER_LOCATION_UPDATE_INTERVAL, locationAgent2.getUpdateInterval() * SimAgent.IsimLoadedState.MAX_DELAY_MS);
            }
            LocationAgent.this.mLocationRequestState = EReqState.STATE_ACTIVE;
            LocationAgent.this.mIsLocationUpdatedAfterMotionDetected = false;
            LocationAgent.this.mCachedTimeMotionDetected = System.currentTimeMillis();
        }
    };
    private final TimerInterface.Listener mTimerListener = new AnonymousClass3();
    private final ConfigInterface.Listener mConfigListener = new ConfigInterface.Listener() { // from class: com.android.imsstack.core.agents.LocationAgent.4
        @Override // com.android.imsstack.core.agents.ConfigInterface.Listener
        public void onCarrierConfigChanged(int i, int i2) {
            ImsLog.d(this, LocationAgent.this.mSlotId, "onCarrierConfigChanged: subId=" + i2);
            boolean zInitPolicy = LocationAgent.this.initPolicy();
            LocationAgent.this.readPidfLoConfig();
            LocationAgent.this.startLocationUpdateForEmergencyCall(zInitPolicy);
            LocationAgent.this.startLocationUpdateForVoWifiCall();
        }
    };
    private final Set mListeners = new CopyOnWriteArraySet();
    private final AtomicInteger mLocationUpdateRequestNextId = new AtomicInteger(1);
    private final SparseArray mLocationUpdateRequests = new SparseArray();
    private final LocationApi mLocationApi = LocationApi.getInstance();

    enum EReqState {
        STATE_IDLE,
        STATE_ACTIVE
    }

    enum ETimerType {
        TIMER_ASYNC_START,
        TIMER_LOCATION_UPDATE_INTERVAL,
        TIMER_SEARCH_DURATION
    }

    /* JADX INFO: renamed from: com.android.imsstack.core.agents.LocationAgent$3, reason: invalid class name */
    class AnonymousClass3 implements TimerInterface.Listener {
        AnonymousClass3() {
        }

        @Override // com.android.imsstack.core.agents.TimerInterface.Listener
        public void onTimerExpired(final long j) {
            LocationAgent.this.mHandler.post(new Runnable() { // from class: com.android.imsstack.core.agents.LocationAgent$3$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onTimerExpired$0(j);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onTimerExpired$0(long j) {
            long j2 = LocationAgent.this.mTimerIdAsyncStart;
            LocationAgent locationAgent = LocationAgent.this;
            if (j == j2) {
                locationAgent.stopTimer(ETimerType.TIMER_ASYNC_START);
                if (LocationAgent.this.mLocationInfoStarted || LocationAgent.this.mInstantLocationInfoRequested) {
                    if (LocationAgent.this.mInstantLocationInfoRequested) {
                        LocationAgent.this.mLocationRequestState = EReqState.STATE_IDLE;
                    }
                    LocationAgent.this.requestLocationUpdates();
                    return;
                }
                return;
            }
            long j3 = locationAgent.mTimerIdUpdateInterval;
            LocationAgent locationAgent2 = LocationAgent.this;
            if (j != j3) {
                if (j == locationAgent2.mTimerIdSearchDuration) {
                    LocationAgent.this.stopTimer(ETimerType.TIMER_SEARCH_DURATION);
                    LocationAgent.this.removeLocationUpdates();
                    if (LocationAgent.this.mIsLocationUpdatedAfterMotionDetected) {
                        LocationAgent.this.requestSmd();
                        return;
                    }
                    return;
                }
                return;
            }
            locationAgent2.stopTimer(ETimerType.TIMER_LOCATION_UPDATE_INTERVAL);
            LocationAgent.this.mLocationRequestState = EReqState.STATE_IDLE;
            boolean z = LocationAgent.this.mLocationInfoStarted;
            LocationAgent locationAgent3 = LocationAgent.this;
            if (z) {
                locationAgent3.requestLocationUpdates();
            } else {
                ImsLog.d(this, locationAgent3.mSlotId, "Location is not required - stop location update.");
            }
        }
    }

    public LocationAgent(int i) {
        this.mSlotId = i;
        Handler handler = new Handler(AppContext.getInstance().getMainLooper());
        this.mHandler = handler;
        MessageExecutor messageExecutor = new MessageExecutor(GeocoderProxy.class.getSimpleName());
        this.mGeocoderExecutor = messageExecutor;
        this.mGeocoderProxy = new GeocoderProxy(AppContext.getInstance(), messageExecutor);
        this.mAddressResolver = new AddressResolver();
        this.mLocationUpdater = new LocationUpdater(handler);
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void init(Context context) {
        ConfigInterface configInterface = getConfigInterface();
        if (configInterface != null) {
            configInterface.addListener(this.mConfigListener);
        }
        initPolicy();
        this.mLocationApi.start();
        readPidfLoConfig();
        startLocationUpdateForEmergencyCall(false);
        startLocationUpdateForVoWifiCall();
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void cleanup() {
        SparseArray sparseArray;
        int i = 0;
        while (true) {
            int size = this.mLocationUpdateRequests.size();
            sparseArray = this.mLocationUpdateRequests;
            if (i >= size) {
                break;
            }
            LocationUpdateRequest locationUpdateRequest = (LocationUpdateRequest) sparseArray.valueAt(i);
            if (locationUpdateRequest != null) {
                locationUpdateRequest.cancel();
            }
            i++;
        }
        sparseArray.clear();
        this.mLocationUpdateRequestNextId.set(1);
        stopLocationUpdateForVoWifiCall();
        stopLocationUpdateForEmergencyCall();
        this.mLocationApi.stop();
        stopListeningForLocation();
        removeLocationUpdates();
        this.mHandler.removeCallbacksAndMessages(null);
        stopTimer(ETimerType.TIMER_SEARCH_DURATION);
        stopTimer(ETimerType.TIMER_ASYNC_START);
        stopTimer(ETimerType.TIMER_LOCATION_UPDATE_INTERVAL);
        ConfigInterface configInterface = getConfigInterface();
        if (configInterface != null) {
            configInterface.removeListener(this.mConfigListener);
        }
        this.mLocationRequestState = EReqState.STATE_IDLE;
        this.mGpsLocationRequested = false;
        this.mNetworkLocation = null;
        this.mGpsLocation = null;
        this.mFusedLocation = null;
        this.mResolvedAddress = null;
        this.mUpdateInterval = 600;
        this.mLastKnownCountryCode = "ZZ";
        this.mCachedTimeMotionDetected = 0L;
    }

    public LocationPolicy getLocationPolicy() {
        LocationPolicy locationPolicy;
        synchronized (this.mLock) {
            locationPolicy = this.mPolicy;
        }
        return locationPolicy;
    }

    public void setLocationPolicy(LocationPolicy locationPolicy) {
        synchronized (this.mLock) {
            LocationPolicy locationPolicy2 = this.mPolicy;
            try {
                if (locationPolicy != null) {
                    locationPolicy2.set(locationPolicy);
                    if (this.mPolicy.hasPolicy(8)) {
                        this.mUpdateInterval = this.mPolicy.getFixedUpdateInterval();
                    }
                } else {
                    locationPolicy2.reset();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.android.imsstack.core.agents.LocationInterface
    public Location[] getCachedLocations() {
        Location[] locationArr;
        synchronized (this.mLock) {
            Location[] locationArr2 = this.mLocations;
            locationArr = (Location[]) Arrays.copyOf(locationArr2, locationArr2.length);
        }
        return locationArr;
    }

    public String getLastKnownCountryCode() {
        String str;
        synchronized (this.mLock) {
            str = this.mLastKnownCountryCode;
        }
        return str;
    }

    @Override // com.android.imsstack.core.agents.LocationInterface
    public String[] getLastKnownLocation(int i) {
        String countryCodeViaOtherScheme;
        String str;
        try {
            initLocationIfRequired();
            StringBuilder sb = new StringBuilder("Last known location ::");
            if (this.mLocationApi.isProviderEnabled("fused")) {
                sb.append(" FLP enabled");
                Location lastKnownLocation = this.mLocationApi.getLastKnownLocation("fused");
                updateLocation(lastKnownLocation, false);
                if (lastKnownLocation == null) {
                    sb.append("(null)");
                }
            }
            if (this.mLocationApi.isProviderEnabled("gps")) {
                sb.append(" GPS enabled");
                Location lastKnownLocation2 = this.mLocationApi.getLastKnownLocation("gps");
                updateLocation(lastKnownLocation2, false);
                if (lastKnownLocation2 == null) {
                    sb.append("(null)");
                }
            }
            if (this.mLocationApi.isProviderEnabled("network")) {
                sb.append(" NLP enabled");
                Location lastKnownLocation3 = this.mLocationApi.getLastKnownLocation("network");
                updateLocation(lastKnownLocation3, false);
                if (lastKnownLocation3 == null) {
                    sb.append("(null)");
                }
            }
            ImsLog.w(this, this.mSlotId, sb.toString());
            if (this.mIsSmdRequested) {
                this.mCachedTimeMotionDetected = System.currentTimeMillis();
            }
            String[] locationInfo = parseLocationInfo(getBestLocation(), i);
            if ((locationInfo == null || (str = locationInfo[7]) == null || "".equals(str.trim())) && (countryCodeViaOtherScheme = getCountryCodeViaOtherScheme()) != null) {
                if (locationInfo == null) {
                    locationInfo = new String[13];
                }
                locationInfo[7] = countryCodeViaOtherScheme;
            }
            return locationInfo;
        } catch (Exception e) {
            ImsLog.d(this, this.mSlotId, "getLastKnownLocation: " + e.toString());
            return null;
        }
    }

    @Override // com.android.imsstack.core.agents.LocationInterface
    public void startListeningForLocation(int i) {
        synchronized (this.mLock) {
            try {
                if (i < this.mPolicy.getDefaultUpdateInterval()) {
                    ImsLog.w(this, this.mSlotId, "Update interval is very short. Use a default interval.");
                    i = this.mPolicy.getDefaultUpdateInterval();
                }
                ImsLog.d(this, this.mSlotId, "startListeningForLocation: interval(s)=" + i);
                if (this.mPolicy.hasPolicy(8)) {
                    this.mUpdateInterval = this.mPolicy.getFixedUpdateInterval();
                    ImsLog.d(this, this.mSlotId, "Forced to " + this.mUpdateInterval);
                } else {
                    this.mUpdateInterval = i;
                }
                if (this.mLocationInfoStarted) {
                    ImsLog.d(this, this.mSlotId, "Location listening is already started.");
                } else {
                    this.mLocationInfoStarted = true;
                    startTimer(ETimerType.TIMER_ASYNC_START, 100);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.android.imsstack.core.agents.LocationInterface
    public void stopListeningForLocation() {
        synchronized (this.mLock) {
            ImsLog.d(this, this.mSlotId, "stopListeningForLocation");
            this.mLocationInfoStarted = false;
            cancelSmd();
            this.mIsLocationUpdatedAfterMotionDetected = false;
            this.mCachedTimeMotionDetected = 0L;
        }
    }

    @Override // com.android.imsstack.core.agents.LocationInterface
    public int requestLocationUpdate(int i) {
        String preferredProvider = this.mLocationApi.getPreferredProvider(true);
        if (preferredProvider == null) {
            return 0;
        }
        int andIncrement = this.mLocationUpdateRequestNextId.getAndIncrement();
        LocationUpdateRequest locationUpdateRequest = new LocationUpdateRequest(andIncrement, this.mHandler);
        this.mLocationUpdateRequests.put(andIncrement, locationUpdateRequest);
        locationUpdateRequest.getCurrentLocation(preferredProvider, i, true);
        return andIncrement;
    }

    @Override // com.android.imsstack.core.agents.LocationInterface
    public void cancelLocationUpdate(int i) {
        LocationUpdateRequest locationUpdateRequestRemoveLocationUpdateRequest = removeLocationUpdateRequest(i);
        if (locationUpdateRequestRemoveLocationUpdateRequest != null) {
            locationUpdateRequestRemoveLocationUpdateRequest.cancel();
        }
    }

    @Override // com.android.imsstack.core.agents.LocationInterface
    public void addListener(LocationInterface.Listener listener) {
        this.mListeners.add(listener);
    }

    @Override // com.android.imsstack.core.agents.LocationInterface
    public void removeListener(LocationInterface.Listener listener) {
        this.mListeners.remove(listener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean requestLocationUpdates() {
        int iMax;
        EReqState eReqState = this.mLocationRequestState;
        EReqState eReqState2 = EReqState.STATE_ACTIVE;
        if (eReqState == eReqState2) {
            ImsLog.d(this, this.mSlotId, "Location update is already running");
            return false;
        }
        cancelSmd();
        this.mGpsLocationRequested = false;
        if (isGpsLocationUpdatedRecently().booleanValue()) {
            processLocationUpdateDone();
            return true;
        }
        boolean zIsProviderEnabled = this.mLocationApi.isProviderEnabled("gps");
        boolean zIsProviderEnabled2 = this.mLocationApi.isProviderEnabled("network");
        boolean zIsProviderEnabled3 = this.mLocationApi.isProviderEnabled("fused");
        ImsLog.d(this, this.mSlotId, "LocationProvider: gps=" + zIsProviderEnabled + ", network=" + zIsProviderEnabled2 + ", fused=" + zIsProviderEnabled3);
        if (zIsProviderEnabled3 && this.mPolicy.hasPolicy(524288)) {
            LocationRequest locationRequestBuild = new LocationRequest.Builder(0L).setMinUpdateIntervalMillis(0L).setQuality(100).setLocationSettingsIgnored(true).build();
            LocationApi locationApi = this.mLocationApi;
            LocationApi.Listener listener = this.mLocationListener;
            Handler handler = this.mHandler;
            Objects.requireNonNull(handler);
            locationApi.requestLocationUpdates("fused", locationRequestBuild, listener, new ConcurrencyHelpers$$ExternalSyntheticLambda0(handler));
            iMax = this.mPolicy.getSearchDurationForFlp();
        } else {
            if (zIsProviderEnabled) {
                LocationRequest locationRequestBuild2 = new LocationRequest.Builder(0L).setMinUpdateIntervalMillis(0L).setQuality(100).build();
                LocationApi locationApi2 = this.mLocationApi;
                LocationApi.Listener listener2 = this.mLocationListener;
                Handler handler2 = this.mHandler;
                Objects.requireNonNull(handler2);
                locationApi2.requestLocationUpdates("gps", locationRequestBuild2, listener2, new ConcurrencyHelpers$$ExternalSyntheticLambda0(handler2));
                this.mGpsLocationRequested = true;
            }
            if (zIsProviderEnabled2) {
                LocationRequest locationRequestBuild3 = new LocationRequest.Builder(0L).setMinUpdateIntervalMillis(0L).setQuality(102).build();
                LocationApi locationApi3 = this.mLocationApi;
                LocationApi.Listener listener3 = this.mLocationListener;
                Handler handler3 = this.mHandler;
                Objects.requireNonNull(handler3);
                locationApi3.requestLocationUpdates("network", locationRequestBuild3, listener3, new ConcurrencyHelpers$$ExternalSyntheticLambda0(handler3));
            }
            iMax = Math.max(zIsProviderEnabled ? this.mPolicy.getSearchDurationForGps() : 0, zIsProviderEnabled2 ? this.mPolicy.getSearchDurationForNlp() : 0);
        }
        if (iMax <= 0) {
            return false;
        }
        ETimerType eTimerType = ETimerType.TIMER_SEARCH_DURATION;
        stopTimer(eTimerType);
        int i = iMax * SimAgent.IsimLoadedState.MAX_DELAY_MS;
        startTimer(eTimerType, i);
        if (this.mPolicy.hasPolicy(131072)) {
            ImsLog.d(this, this.mSlotId, "Blocked: periodic location polling is not allowed");
        } else {
            ETimerType eTimerType2 = ETimerType.TIMER_LOCATION_UPDATE_INTERVAL;
            stopTimer(eTimerType2);
            startTimer(eTimerType2, (getUpdateInterval() * SimAgent.IsimLoadedState.MAX_DELAY_MS) + i);
        }
        this.mLocationRequestState = eReqState2;
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeLocationUpdates() {
        ImsLog.d(this, this.mSlotId, "removeLocationUpdates");
        this.mLocationApi.removeUpdates(this.mLocationListener);
        this.mIsAleadyUpdatedFromNetwork = false;
        this.mInstantLocationInfoRequested = false;
        stopTimer(ETimerType.TIMER_SEARCH_DURATION);
    }

    /* JADX WARN: Code duplicated, block: B:21:0x004a  */
    private Location findLatestLocation(Location... locationArr) {
        StringBuilder sb = new StringBuilder("Most recent location:");
        Location location = null;
        for (Location location2 : locationArr) {
            if (location2 != null) {
                sb.append(" ");
                sb.append(location2.getProvider());
                sb.append("=");
                sb.append(location2.getElapsedRealtimeNanos());
                if (location == null) {
                    location = location2;
                } else {
                    long elapsedRealtimeNanos = location2.getElapsedRealtimeNanos();
                    long elapsedRealtimeNanos2 = location.getElapsedRealtimeNanos();
                    if ((elapsedRealtimeNanos2 == 0 && elapsedRealtimeNanos < 0) || ((elapsedRealtimeNanos != 0 || elapsedRealtimeNanos2 >= 0) && elapsedRealtimeNanos > elapsedRealtimeNanos2)) {
                        location = location2;
                    }
                }
            }
        }
        sb.append(" >> ");
        sb.append(LocationApi.getProvider(location));
        ImsLog.d(this, this.mSlotId, sb.toString());
        return location;
    }

    private String[] parseLocationInfo(Location location, int i) {
        String str;
        IDcNetWatcher iDcNetWatcher;
        Address addressTranslateLocationIntoAddress;
        String countryCodeFromNetwork;
        if (location == null) {
            ImsLog.w(this, this.mSlotId, "Location is null");
            return null;
        }
        if (LocationApi.isLocationFromGps(location)) {
            str = "GPS";
        } else if (LocationApi.isLocationFromNetwork(location)) {
            WifiInterface wifiInterface = (WifiInterface) AgentFactory.getInstance().getAgent(WifiInterface.class);
            str = (wifiInterface == null || (iDcNetWatcher = (IDcNetWatcher) DcFactory.getDcAgent(IDcNetWatcher.class, this.mSlotId)) == null || iDcNetWatcher.getDataServiceState() == 0 || !wifiInterface.isWifiConnected()) ? "Cell" : "802.11";
        } else {
            str = LocationApi.isLocationFromFlp(location) ? "Hybrid_A-GPS" : "";
        }
        if (TextUtils.isEmpty(str)) {
            return null;
        }
        if (i != 2) {
            if (i != 1 || (countryCodeFromNetwork = getCountryCodeFromNetwork()) == null) {
                addressTranslateLocationIntoAddress = null;
            } else {
                addressTranslateLocationIntoAddress = new Address(Locale.US);
                addressTranslateLocationIntoAddress.setCountryCode(countryCodeFromNetwork);
            }
            if (addressTranslateLocationIntoAddress == null) {
                if (this.mPolicy.hasPolicy(4096)) {
                    addressTranslateLocationIntoAddress = getCachedAddress(location);
                    if (addressTranslateLocationIntoAddress == null && (!this.mPolicy.hasPolicy(8192) || !this.mPolicy.hasPolicy(262144))) {
                        addressTranslateLocationIntoAddress = translateLocationIntoAddress(location);
                    }
                } else {
                    addressTranslateLocationIntoAddress = translateLocationIntoAddress(location);
                }
            }
        } else {
            addressTranslateLocationIntoAddress = null;
        }
        if (addressTranslateLocationIntoAddress == null) {
            if (Double.compare(location.getLatitude(), 0.0d) == 0 || Double.compare(location.getLongitude(), 0.0d) == 0) {
                ImsLog.d(this, this.mSlotId, "Address is null and no location information");
                return null;
            }
        } else {
            cacheAddress(addressTranslateLocationIntoAddress, location);
        }
        float accuracy = location.getAccuracy() * 1.42155f;
        float verticalAccuracyMeters = location.getVerticalAccuracyMeters() * 1.645f;
        ImsLog.d(this, this.mSlotId, str + ": original h_accuracy=" + location.getAccuracy() + ": scaled h_accuracy=" + accuracy + ", category=" + i);
        ImsLog.d(this, this.mSlotId, str + ": original v_accuracy=" + location.getVerticalAccuracyMeters() + ": scaled v_accuracy=" + verticalAccuracyMeters + ", category=" + i);
        String[] strArr = new String[13];
        strArr[0] = Double.toString(location.getLatitude());
        strArr[1] = Double.toString(location.getLongitude());
        strArr[2] = Float.toString(accuracy);
        if (!location.hasAltitude() && "Ellipsoid".equals(this.mPolicy.getShape())) {
            ImsLog.d(this, this.mSlotId, "Altitude is invalid");
            strArr[3] = "Circle";
        } else {
            strArr[3] = this.mPolicy.getShape();
        }
        strArr[4] = Integer.toString(90);
        strArr[5] = ImsUtils.getUtcTimeFormat(location.getTime());
        strArr[6] = str;
        strArr[11] = Double.toString(location.getAltitude());
        strArr[12] = Float.toString(verticalAccuracyMeters);
        if (addressTranslateLocationIntoAddress == null) {
            ImsLog.d(this, this.mSlotId, "Address is null");
            strArr[7] = getCountryCodeViaOtherScheme();
        } else {
            strArr[7] = addressTranslateLocationIntoAddress.getCountryCode();
            strArr[8] = addressTranslateLocationIntoAddress.getAdminArea();
            strArr[9] = addressTranslateLocationIntoAddress.getLocality();
            strArr[10] = addressTranslateLocationIntoAddress.getPostalCode();
            if (!location.isMock()) {
                setLastKnownCountryCode(addressTranslateLocationIntoAddress.getCountryCode());
            }
        }
        ImsLog.d(this, this.mSlotId, fromLocationInfo(strArr));
        return strArr;
    }

    private Address translateLocationIntoAddress(Location location) {
        List addresses;
        if (location == null) {
            return null;
        }
        try {
            this.mGeocoderProxy.setLatAndLong(location.getLatitude(), location.getLongitude());
            int defaultAddressResolutionTime = this.mPolicy.getDefaultAddressResolutionTime();
            ImsLog.w(this, this.mSlotId, "Waits for address resolution for " + defaultAddressResolutionTime + "ms");
            this.mGeocoderProxy.findAddressFromLocation((long) defaultAddressResolutionTime);
            addresses = this.mGeocoderProxy.getAddresses();
        } catch (Exception unused) {
            ImsLog.d(this, this.mSlotId, "Failed while trying to get address from GeoCode");
            addresses = null;
        }
        if (addresses == null || addresses.size() == 0) {
            return null;
        }
        return (Address) addresses.get(0);
    }

    private Address getCachedAddress(Location location) {
        if (this.mPolicy.hasPolicy(16384) && isValidAddressPerDistance(location)) {
            return this.mResolvedAddress;
        }
        if (this.mPolicy.hasPolicy(32768) && isValidAddressPerTime()) {
            return this.mResolvedAddress;
        }
        return null;
    }

    private boolean isValidAddressPerDistance(Location location) {
        if (location == null || this.mResolvedAddress == null) {
            return false;
        }
        float[] fArr = {0.0f, 0.0f};
        try {
            Location.distanceBetween(location.getLatitude(), location.getLongitude(), this.mResolvedAddress.getLatitude(), this.mResolvedAddress.getLongitude(), fArr);
            if (this.mPolicy.getAddressTolerableDistance() > fArr[0]) {
                ImsLog.d(this, this.mSlotId, "Cached address is valid considering distance");
                return true;
            }
        } catch (IllegalArgumentException unused) {
        }
        return false;
    }

    private boolean isValidAddressPerTime() {
        if (this.mResolvedAddress == null) {
            return false;
        }
        long addressValidityPeriod = this.mPolicy.getAddressValidityPeriod();
        if (addressValidityPeriod > 0) {
            long j = this.mResolvedAddress.getExtras().getLong("cachedTime");
            long jElapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos();
            long j2 = jElapsedRealtimeNanos - j;
            boolean zIsDebuggable = ImsLog.isDebuggable();
            int i = this.mSlotId;
            if (zIsDebuggable) {
                ImsLog.d(this, i, "Location: timeLag=" + j2 + "; " + j + "(" + ImsUtils.getUtcTimeFormat(j / 1000000) + ") >> " + jElapsedRealtimeNanos + "(" + ImsUtils.getUtcTimeFormat(jElapsedRealtimeNanos / 1000000) + ")");
            } else {
                ImsLog.d(this, i, "Location: timeLag=" + j2 + "; " + j + " >> " + jElapsedRealtimeNanos);
            }
            if (j2 > 0 && j2 <= addressValidityPeriod) {
                ImsLog.d(this, this.mSlotId, "Cached address is valid considering time");
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cacheAddress(Address address, Location location) {
        if (this.mResolvedAddress == address) {
            return;
        }
        ImsLog.d(this, this.mSlotId, "Address cached");
        this.mResolvedAddress = address;
        address.setLatitude(location.getLatitude());
        this.mResolvedAddress.setLongitude(location.getLongitude());
        Bundle bundle = new Bundle();
        bundle.putLong("cachedTime", SystemClock.elapsedRealtimeNanos());
        this.mResolvedAddress.setExtras(bundle);
        writeAddress(this.mResolvedAddress);
    }

    private boolean updateLocationByType(Location location) {
        if (LocationApi.isLocationFromGps(location)) {
            updateGpsLocation(location);
        } else if (LocationApi.isLocationFromNetwork(location)) {
            updateNetworkLocation(location);
        } else {
            if (!LocationApi.isLocationFromFlp(location)) {
                return false;
            }
            updateFusedLocation(location);
        }
        int i = this.mSlotId;
        StringBuilder sb = new StringBuilder("Location updated: ");
        sb.append(LocationApi.getProvider(location));
        sb.append(", time-ns=");
        sb.append(location != null ? Long.valueOf(location.getElapsedRealtimeNanos()) : "0");
        ImsLog.i(this, i, sb.toString());
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateLocation(Location location, boolean z) {
        Location locationFindLatestLocation;
        if (updateLocationByType(location)) {
            synchronized (this.mLock) {
                locationFindLatestLocation = findLatestLocation(this.mFusedLocation, this.mGpsLocation, this.mNetworkLocation);
            }
            if (locationFindLatestLocation == null) {
                return;
            }
            if (this.mPolicy.hasPolicy(1)) {
                writeLocation(locationFindLatestLocation);
            }
            if (z) {
                if (this.mResolvedAddress == null || this.mPolicy.hasPolicy(262144)) {
                    ImsLog.i(this, this.mSlotId, "Location: resolving address...");
                    this.mAddressResolver.updateLocationDetails(new Location(locationFindLatestLocation));
                }
            }
        }
    }

    private boolean isValidLocation(Location location) {
        if (this.mPolicy.getValidityPeriod() <= 0) {
            return true;
        }
        long elapsedRealtimeNanos = location.getElapsedRealtimeNanos();
        long jElapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos();
        long j = jElapsedRealtimeNanos - elapsedRealtimeNanos;
        boolean zIsDebuggable = ImsLog.isDebuggable();
        int i = this.mSlotId;
        if (zIsDebuggable) {
            ImsLog.d(this, i, "Location: timeLag=" + j + "; " + elapsedRealtimeNanos + "(" + ImsUtils.getUtcTimeFormat(elapsedRealtimeNanos / 1000000) + ") >> " + jElapsedRealtimeNanos + "(" + ImsUtils.getUtcTimeFormat(jElapsedRealtimeNanos / 1000000) + ")");
        } else {
            ImsLog.d(this, i, "Location: timeLag=" + j + "; " + elapsedRealtimeNanos + " >> " + jElapsedRealtimeNanos);
        }
        if (j <= 0 || j <= this.mPolicy.getValidityPeriod()) {
            return true;
        }
        ImsLog.i(this, this.mSlotId, location.getProvider() + ": Location is already expired");
        return false;
    }

    private long getElapsedTimeMs(Location location) {
        long time = location.getTime();
        long jCurrentTimeMillis = System.currentTimeMillis();
        long j = jCurrentTimeMillis - time;
        boolean zIsDebuggable = ImsLog.isDebuggable();
        int i = this.mSlotId;
        if (zIsDebuggable) {
            ImsLog.d(this, i, "Location: elapsedTime=" + j + "; " + time + "(" + ImsUtils.getUtcTimeFormat(time) + ") >> " + jCurrentTimeMillis + "(" + ImsUtils.getUtcTimeFormat(jCurrentTimeMillis) + ")");
            return j;
        }
        ImsLog.d(this, i, "Location: elapsedTime=" + j + "; " + time + " >> " + jCurrentTimeMillis);
        return j;
    }

    public int getUpdateInterval() {
        return this.mUpdateInterval;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startTimer(ETimerType eTimerType, int i) {
        ETimerType eTimerType2 = ETimerType.TIMER_LOCATION_UPDATE_INTERVAL;
        if (eTimerType == eTimerType2) {
            if (this.mTimerIdUpdateInterval != -1) {
                ImsLog.w(this, this.mSlotId, "LocationUpdate timer already running");
                return;
            }
        } else if (eTimerType == ETimerType.TIMER_SEARCH_DURATION) {
            if (this.mTimerIdSearchDuration != -1) {
                ImsLog.w(this, this.mSlotId, "Search timer already running");
                return;
            }
        } else if (eTimerType == ETimerType.TIMER_ASYNC_START && this.mTimerIdAsyncStart != -1) {
            ImsLog.w(this, this.mSlotId, "AsyncStart timer already running");
            return;
        }
        TimerInterface timerInterface = (TimerInterface) AgentFactory.getInstance().getAgent(TimerInterface.class);
        if (timerInterface == null) {
            return;
        }
        long jStartTimer = timerInterface.startTimer(i, this.mTimerListener);
        if (jStartTimer == -1) {
            ImsLog.e(this, this.mSlotId, "Starting a timer failed.");
            return;
        }
        if (eTimerType == eTimerType2) {
            this.mTimerIdUpdateInterval = jStartTimer;
        } else if (eTimerType == ETimerType.TIMER_SEARCH_DURATION) {
            this.mTimerIdSearchDuration = jStartTimer;
        } else if (eTimerType == ETimerType.TIMER_ASYNC_START) {
            this.mTimerIdAsyncStart = jStartTimer;
        }
        ImsLog.i(this, this.mSlotId, "LocationAgent#startTimer: tid=" + jStartTimer + ", duration=" + i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopTimer(ETimerType eTimerType) {
        long j;
        TimerInterface timerInterface;
        if (eTimerType == ETimerType.TIMER_LOCATION_UPDATE_INTERVAL) {
            j = this.mTimerIdUpdateInterval;
            this.mTimerIdUpdateInterval = -1L;
        } else if (eTimerType == ETimerType.TIMER_SEARCH_DURATION) {
            j = this.mTimerIdSearchDuration;
            this.mTimerIdSearchDuration = -1L;
        } else if (eTimerType == ETimerType.TIMER_ASYNC_START) {
            j = this.mTimerIdAsyncStart;
            this.mTimerIdAsyncStart = -1L;
        } else {
            j = -1;
        }
        if (j == -1 || (timerInterface = (TimerInterface) AgentFactory.getInstance().getAgent(TimerInterface.class)) == null) {
            return;
        }
        timerInterface.stopTimer(j);
    }

    private String getCountryCodeViaOtherScheme() {
        if (!this.mPolicy.hasPolicy(16)) {
            return null;
        }
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mSlotId);
        String upperCase = "";
        String upperCase2 = telephonyInterface != null ? telephonyInterface.getNetworkCountryIso().toUpperCase(Locale.US) : "";
        if (!TextUtils.isEmpty(upperCase2) && !"ZZ".equals(upperCase2)) {
            return upperCase2;
        }
        String lastKnownCountryCode = getLastKnownCountryCode();
        if (!TextUtils.isEmpty(lastKnownCountryCode) && !"ZZ".equals(lastKnownCountryCode)) {
            return lastKnownCountryCode;
        }
        if (this.mPolicy.hasPolicy(32)) {
            if (telephonyInterface != null) {
                upperCase = telephonyInterface.getSimCountryIso().toUpperCase(Locale.US);
            }
            if (!TextUtils.isEmpty(upperCase) && !"ZZ".equals(upperCase)) {
                return upperCase;
            }
        }
        return null;
    }

    private String getCountryCodeFromNetwork() {
        TelephonyInterface telephonyInterface = (TelephonyInterface) AgentFactory.getInstance().getAgent(TelephonyInterface.class, this.mSlotId);
        String upperCase = telephonyInterface != null ? telephonyInterface.getNetworkCountryIso().toUpperCase(Locale.US) : "";
        if (TextUtils.isEmpty(upperCase) || "ZZ".equals(upperCase)) {
            return null;
        }
        ImsLog.d(this, this.mSlotId, "getCountryCodeFromNetwork: " + upperCase);
        return upperCase;
    }

    protected void notifyEventOnLastKnownCountryChanged(String str, String str2) {
        if (!this.mPolicy.hasPolicy(128) || "ZZ".equals(str) || "ZZ".equals(str2)) {
            return;
        }
        Iterator it = this.mListeners.iterator();
        while (it.hasNext()) {
            ((LocationInterface.Listener) it.next()).onLastKnownCountryUpdated();
        }
    }

    protected void notifyEventOnLocationFixedForInstantRequest() {
        synchronized (this.mLock) {
            if (this.mInstantLocationInfoRequested) {
                this.mInstantLocationInfoRequested = false;
                Iterator it = this.mListeners.iterator();
                while (it.hasNext()) {
                    ((LocationInterface.Listener) it.next()).onInstantRequestedLocationUpdated();
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setLastKnownCountryCode(String str) {
        boolean z;
        if (TextUtils.isEmpty(str)) {
            return;
        }
        String str2 = "ZZ";
        synchronized (this.mLock) {
            try {
                if (this.mLastKnownCountryCode.equals(str)) {
                    z = false;
                } else {
                    ImsLog.d(this, this.mSlotId, "LastKnownCountryCode: " + this.mLastKnownCountryCode + " >> " + str);
                    str2 = this.mLastKnownCountryCode;
                    this.mLastKnownCountryCode = str;
                    z = true;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        if (z) {
            notifyEventOnLastKnownCountryChanged(str2, str);
        }
    }

    /* JADX WARN: Code duplicated, block: B:26:0x0060  */
    private Location getBestLocation() {
        Location locationFindLatestLocation;
        Location locationFindLatestLocation2;
        Location location;
        synchronized (this.mLock) {
            try {
                locationFindLatestLocation = findLatestLocation(this.mFusedLocation, this.mGpsLocation, this.mNetworkLocation);
                if (locationFindLatestLocation != null && this.mPolicy.hasPolicy(2)) {
                    adjustLocationFixTime(locationFindLatestLocation);
                    if (!isValidLocation(locationFindLatestLocation)) {
                        locationFindLatestLocation = null;
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        if (locationFindLatestLocation != null || !this.mPolicy.hasPolicy(2)) {
            return locationFindLatestLocation;
        }
        synchronized (this.mLock) {
            Location[] locationArr = this.mLocations;
            locationFindLatestLocation2 = findLatestLocation(locationArr[0], locationArr[1], locationArr[2]);
        }
        if (locationFindLatestLocation2 != null) {
            adjustLocationFixTime(locationFindLatestLocation2);
            location = isValidLocation(locationFindLatestLocation2) ? locationFindLatestLocation2 : null;
        }
        ImsLog.d(this, this.mSlotId, "Cached location: " + LocationApi.getProvider(location));
        return location;
    }

    private void initLocationIfRequired() {
        synchronized (this.mLock) {
            try {
                if (this.mPolicy.hasPolicy(256)) {
                    ImsLog.d(this, this.mSlotId, "Clear cached location");
                    this.mGpsLocation = null;
                    this.mNetworkLocation = null;
                    this.mFusedLocation = null;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private void updateGpsLocation(Location location) {
        synchronized (this.mLock) {
            try {
                if (this.mPolicy.hasPolicy(64) || location == null || !location.isMock()) {
                    if (!this.mPolicy.hasPolicy(1) || location != null) {
                        this.mGpsLocation = location;
                    }
                    updateCachedLocation(location, 0);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private void updateNetworkLocation(Location location) {
        synchronized (this.mLock) {
            try {
                if (this.mPolicy.hasPolicy(64) || location == null || !location.isMock()) {
                    if (!this.mPolicy.hasPolicy(1) || location != null) {
                        this.mNetworkLocation = location;
                    }
                    updateCachedLocation(location, 1);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private void updateFusedLocation(Location location) {
        synchronized (this.mLock) {
            try {
                if (this.mPolicy.hasPolicy(64) || location == null || !location.isMock()) {
                    if (!this.mPolicy.hasPolicy(1) || location != null) {
                        this.mFusedLocation = location;
                    }
                    updateCachedLocation(location, 2);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private void updateCachedLocation(Location location, int i) {
        if (location == null || location.isMock() || Double.compare(location.getLatitude(), 0.0d) == 0 || Double.compare(location.getLongitude(), 0.0d) == 0) {
            return;
        }
        synchronized (this.mLock) {
            if (i >= 0) {
                try {
                    Location[] locationArr = this.mLocations;
                    if (i < locationArr.length) {
                        locationArr[i].set(location);
                        return;
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
            ImsLog.e(this, this.mSlotId, "Invalid location type: " + i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String displayLocationDetails(Location location, Address address, String str) {
        StringBuilder sb = new StringBuilder();
        if (str != null) {
            sb.append(str.concat(" :: "));
        }
        sb.append("Location(lat|lon|accu|conf|ts|method|country|state|city|postal|alt|vaccu)=[");
        if (location != null) {
            sb.append(location.getLatitude());
            sb.append(", ");
            sb.append(location.getLongitude());
            sb.append(", ");
            sb.append(location.getAccuracy() * 1.42155f);
            sb.append(", 90, ");
            sb.append(ImsUtils.getUtcTimeFormat(location.getTime()));
            sb.append(", NA, ");
            sb.append(location.getAltitude());
            sb.append(", ");
            sb.append(location.getVerticalAccuracyMeters() * 1.645f);
            sb.append(", ");
        } else {
            sb.append("null, null, null, 90, null, NA, null, null, ");
        }
        if (address != null) {
            sb.append(address.getCountryCode());
            sb.append(", ");
            sb.append(address.getAdminArea());
            sb.append(", ");
            sb.append(address.getLocality());
            sb.append(", ");
            sb.append(address.getPostalCode());
        } else {
            sb.append("null, null, null, null");
        }
        sb.append("]");
        return sb.toString();
    }

    private static String fromLocationInfo(String[] strArr) {
        if (strArr == null) {
            return "No location information";
        }
        return "Location(lat|lon|accu|shape|conf|ts|method|country|state|city|postal|alt|vaccu)=" + Arrays.toString(strArr);
    }

    class AddressResolver {
        private final List mLocations = new ArrayList();
        private MessageExecutor mExecutor = new MessageExecutor(AddressResolver.class.getSimpleName());
        private Runner mRunner = new Runner();

        public AddressResolver() {
        }

        public void updateLocationDetails(Location location) {
            synchronized (this.mLocations) {
                this.mLocations.add(location);
            }
            this.mExecutor.execute(this.mRunner);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public Location getLocation() {
            Location location;
            synchronized (this.mLocations) {
                try {
                    location = !this.mLocations.isEmpty() ? (Location) this.mLocations.remove(0) : null;
                } catch (Throwable th) {
                    throw th;
                }
            }
            return location;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void updateLocationDetailsInternal(Location location, Address address) {
            if (address == null) {
                ImsLog.d(this, LocationAgent.this.mSlotId, "Address is null");
                return;
            }
            if (ImsLog.isDebuggable()) {
                ImsLog.d(this, LocationAgent.this.mSlotId, LocationAgent.displayLocationDetails(location, address, null));
            }
            if (location.isMock()) {
                return;
            }
            LocationAgent.this.setLastKnownCountryCode(address.getCountryCode());
            LocationAgent.this.cacheAddress(address, location);
        }

        final class Runner implements Runnable {
            private Runner() {
            }

            @Override // java.lang.Runnable
            public void run() {
                List addressesFromLocation;
                Location location = AddressResolver.this.getLocation();
                if (location == null || (addressesFromLocation = LocationAgent.this.mGeocoderProxy.getAddressesFromLocation(location.getLatitude(), location.getLongitude(), 1)) == null || addressesFromLocation.isEmpty()) {
                    return;
                }
                AddressResolver.this.updateLocationDetailsInternal(location, (Address) addressesFromLocation.get(0));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean requestSmd() {
        if (!this.mPolicy.hasPolicy(65536)) {
            this.mCachedTimeMotionDetected = 0L;
            return false;
        }
        boolean z = this.mIsSmdRequested;
        int i = this.mSlotId;
        if (z) {
            ImsLog.d(this, i, "SMD is already requested");
            return true;
        }
        ImsLog.d(this, i, "requestSmd");
        try {
            SystemServiceProxy.SensorManagerProxy sensorManagerProxy = (SystemServiceProxy.SensorManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.SensorManagerProxy.class);
            sensorManagerProxy.requestTriggerSensor(this.mSmdListener, sensorManagerProxy.getDefaultSensor(17));
            this.mIsSmdRequested = true;
            stopTimer(ETimerType.TIMER_LOCATION_UPDATE_INTERVAL);
            this.mLocationRequestState = EReqState.STATE_IDLE;
            return true;
        } catch (Throwable th) {
            th.printStackTrace();
            return false;
        }
    }

    private void cancelSmd() {
        if (this.mIsSmdRequested) {
            ImsLog.d(this, this.mSlotId, "cancelSmd");
            this.mIsSmdRequested = false;
            SystemServiceProxy.SensorManagerProxy sensorManagerProxy = (SystemServiceProxy.SensorManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.SensorManagerProxy.class);
            sensorManagerProxy.cancelTriggerSensor(this.mSmdListener, sensorManagerProxy.getDefaultSensor(17));
        }
    }

    private void adjustLocationFixTime(Location location) {
        long j = this.mCachedTimeMotionDetected;
        if (j == 0 || j <= location.getTime()) {
            return;
        }
        ImsLog.i(this, this.mSlotId, "adjustLocationFixTime: " + this.mCachedTimeMotionDetected);
        location.setTime(this.mCachedTimeMotionDetected);
    }

    private Boolean isGpsLocationUpdatedRecently() {
        if (this.mInstantLocationInfoRequested) {
            return Boolean.FALSE;
        }
        Location lastKnownLocation = this.mLocationApi.getLastKnownLocation("gps");
        if (lastKnownLocation != null) {
            long jElapsedRealtimeNanos = (SystemClock.elapsedRealtimeNanos() - lastKnownLocation.getElapsedRealtimeNanos()) / 1000000000;
            if (jElapsedRealtimeNanos < this.mPolicy.getRecentLocationValidPeriod()) {
                ImsLog.d(this, this.mSlotId, "There is last known location acquired within " + jElapsedRealtimeNanos + " seconds");
                return Boolean.TRUE;
            }
        }
        ImsLog.d(this, this.mSlotId, "There is no recent location");
        return Boolean.FALSE;
    }

    private void processLocationUpdateDone() {
        if (!requestSmd()) {
            if (this.mPolicy.hasPolicy(131072)) {
                ImsLog.d(this, this.mSlotId, "Blocked: periodic location polling is not allowed");
            } else {
                ETimerType eTimerType = ETimerType.TIMER_LOCATION_UPDATE_INTERVAL;
                stopTimer(eTimerType);
                startTimer(eTimerType, getUpdateInterval() * SimAgent.IsimLoadedState.MAX_DELAY_MS);
            }
        }
        updateLocation(this.mLocationApi.getLastKnownLocation("gps"), true);
        if (this.mPolicy.hasPolicy(512)) {
            notifyEventOnLocationFixedForInstantRequest();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean initPolicy() {
        int i;
        SubsInfoInterface subsInfoInterface;
        LocationPolicy locationPolicy = new LocationPolicy(this.mPolicy);
        ConfigInterface configInterface = getConfigInterface();
        LocationPolicy locationPolicy2 = null;
        CarrierConfig carrierConfig = configInterface != null ? configInterface.getCarrierConfig() : null;
        int i2 = 3;
        if (carrierConfig != null && ((1 == (i = carrierConfig.getInt("ims.location_policy_update_type_int", 0)) && ServiceCaps.isWfcEnabledByPlatform(this.mSlotId)) || 2 == i)) {
            locationPolicy2 = getLocationPolicy();
            int i3 = carrierConfig.getInt("ims.location_acquisition_policy_int", 0);
            i2 = 3 | i3;
            if (carrierConfig.getBoolean("ims.location_allow_mock_location_update_bool") && (subsInfoInterface = (SubsInfoInterface) AgentFactory.getInstance().getAgent(SubsInfoInterface.class, this.mSlotId)) != null && subsInfoInterface.isTestModeEnabled()) {
                i2 = i3 | 67;
            }
            locationPolicy2.setDefaultAddressResolutionTime(carrierConfig.getInt("ims.location_address_resolution_time_millis_int", 2000));
            locationPolicy2.setValidityPeriod(((long) carrierConfig.getInt("ims.location_validity_period_min_int", 0)) * 60000000000L);
            locationPolicy2.setAddressValidityPeriod(((long) carrierConfig.getInt("ims.location_address_validity_period_min_int", 0)) * 60000000000L);
            locationPolicy2.setAddressTolerableDistance(carrierConfig.getInt("ims.location_tolerable_distance_int", 0));
            locationPolicy2.setSearchDurationForGps(carrierConfig.getInt("ims.location_gps_searching_duration_sec_int", 30));
            locationPolicy2.setShape(1 == carrierConfig.getInt("ims.location_geodetic_shape_int") ? "Ellipsoid" : "Circle");
        }
        if (locationPolicy2 == null && ServiceCaps.isWfcEnabledByPlatform(this.mSlotId)) {
            locationPolicy2 = getLocationPolicy();
            i2 |= 114960;
            locationPolicy2.setAddressTolerableDistance(3000);
            locationPolicy2.setDefaultUpdateInterval(3600);
            locationPolicy2.setAddressValidityPeriod(600000000000L);
        }
        if (locationPolicy2 != null) {
            locationPolicy2.setPolicy(i2);
            ImsLog.d(this, this.mSlotId, locationPolicy2.toString());
            setLocationPolicy(locationPolicy2);
        }
        return !locationPolicy.equals(locationPolicy2);
    }

    private ConfigInterface getConfigInterface() {
        return (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, this.mSlotId);
    }

    private void loadCachedLocation() {
        Location location = readLocation();
        if (location == null) {
            return;
        }
        long jElapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos();
        if (this.mPolicy.getValidityPeriod() > 0) {
            long nanos = TimeUnit.MILLISECONDS.toNanos(getElapsedTimeMs(location));
            if (nanos >= this.mPolicy.getValidityPeriod()) {
                ImsLog.i(this, this.mSlotId, location.getProvider() + ": Location is already expired");
                return;
            }
            jElapsedRealtimeNanos -= nanos;
        }
        location.setElapsedRealtimeNanos(jElapsedRealtimeNanos);
        updateLocationByType(location);
        Address address = readAddress();
        if (address != null && address.hasLatitude() && address.hasLongitude() && Double.compare(address.getLatitude(), location.getLatitude()) == 0 && Double.compare(address.getLongitude(), location.getLongitude()) == 0 && this.mResolvedAddress == null) {
            ImsLog.d(this, this.mSlotId, "Cached address loaded");
            this.mResolvedAddress = address;
        }
    }

    private Address readAddress() {
        String str = ImsPrivateProperties.Persistent.get("pidf_address", "", this.mSlotId);
        if (str.isEmpty()) {
            return null;
        }
        Parcel parcelObtain = Parcel.obtain();
        try {
            byte[] bArrDecode = Base64.getDecoder().decode(str);
            parcelObtain.unmarshall(bArrDecode, 0, bArrDecode.length);
            parcelObtain.setDataPosition(0);
            return (Address) Address.CREATOR.createFromParcel(parcelObtain);
        } catch (Exception e) {
            ImsLog.d(this, this.mSlotId, "readAddress: " + e.toString());
            return null;
        } finally {
            parcelObtain.recycle();
        }
    }

    private void writeAddress(Address address) {
        String strEncodeToString;
        Parcel parcelObtain = Parcel.obtain();
        try {
            try {
                address.writeToParcel(parcelObtain, 0);
                strEncodeToString = Base64.getEncoder().encodeToString(parcelObtain.marshall());
                parcelObtain.recycle();
            } catch (Exception e) {
                ImsLog.d(this, this.mSlotId, "writeAddress: " + e.toString());
                parcelObtain.recycle();
                strEncodeToString = null;
            }
            if (strEncodeToString != null) {
                ImsPrivateProperties.Persistent.set("pidf_address", strEncodeToString, this.mSlotId);
            }
        } catch (Throwable th) {
            parcelObtain.recycle();
            throw th;
        }
    }

    private Location readLocation() {
        String str = ImsPrivateProperties.Persistent.get("pidf_location", "", this.mSlotId);
        if (str.isEmpty()) {
            return null;
        }
        Parcel parcelObtain = Parcel.obtain();
        try {
            byte[] bArrDecode = Base64.getDecoder().decode(str);
            parcelObtain.unmarshall(bArrDecode, 0, bArrDecode.length);
            parcelObtain.setDataPosition(0);
            return (Location) Location.CREATOR.createFromParcel(parcelObtain);
        } catch (Exception e) {
            ImsLog.d(this, this.mSlotId, "readLocation: " + e.toString());
            return null;
        } finally {
            parcelObtain.recycle();
        }
    }

    private void writeLocation(Location location) {
        String strEncodeToString;
        Parcel parcelObtain = Parcel.obtain();
        try {
            try {
                location.writeToParcel(parcelObtain, 0);
                strEncodeToString = Base64.getEncoder().encodeToString(parcelObtain.marshall());
                parcelObtain.recycle();
            } catch (Exception e) {
                ImsLog.d(this, this.mSlotId, "writeLocation: " + e.toString());
                parcelObtain.recycle();
                strEncodeToString = null;
            }
            if (strEncodeToString != null) {
                ImsPrivateProperties.Persistent.set("pidf_location", strEncodeToString, this.mSlotId);
            }
        } catch (Throwable th) {
            parcelObtain.recycle();
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void readPidfLoConfig() {
        this.mPidfLoRequiredOnEmergencyCall = false;
        this.mPidfLoRequiredOnVoWifiCall = false;
        ConfigInterface configInterface = getConfigInterface();
        CarrierConfig carrierConfig = configInterface != null ? configInterface.getCarrierConfig() : null;
        if (carrierConfig == null) {
            return;
        }
        boolean zIsConfigForIdentifiedCarrier = ((SystemServiceProxy.CarrierConfigManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.CarrierConfigManagerProxy.class)).isConfigForIdentifiedCarrier(carrierConfig.getConfig());
        int[] intArray = carrierConfig.getIntArray("ims.geolocation_pidf_in_sip_invite_support_int_array");
        if (intArray == null) {
            return;
        }
        for (int i : intArray) {
            if ((i == 2 || i == 5) && zIsConfigForIdentifiedCarrier) {
                this.mPidfLoRequiredOnEmergencyCall = true;
                this.mPidfLoRequiredOnVoWifiCall = true;
            } else if (i == 4 || i == 6) {
                this.mPidfLoRequiredOnEmergencyCall = true;
            } else if (i == 1 && zIsConfigForIdentifiedCarrier) {
                this.mPidfLoRequiredOnVoWifiCall = true;
            }
        }
        ImsLog.d(this, this.mSlotId, "readPidfLoConfig: requiredOnEmergencyCall=" + this.mPidfLoRequiredOnEmergencyCall + ", requiredOnVoWifiCall=" + this.mPidfLoRequiredOnVoWifiCall);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startLocationUpdateForVoWifiCall() {
        if (!this.mPidfLoRequiredOnVoWifiCall) {
            stopLocationUpdateForVoWifiCall();
            return;
        }
        ImsLog.d(this, this.mSlotId, "startLocationUpdateForVoWifiCall");
        WifiInterface wifiInterface = (WifiInterface) AgentFactory.getInstance().getAgent(WifiInterface.class);
        if (wifiInterface == null || this.mWifiListener != null) {
            return;
        }
        WifiInterface.Listener listener = new WifiInterface.Listener() { // from class: com.android.imsstack.core.agents.LocationAgent.5
            @Override // com.android.imsstack.core.agents.WifiInterface.Listener
            public void onWifiStateChanged() {
                WifiInterface wifiInterface2 = (WifiInterface) AgentFactory.getInstance().getAgent(WifiInterface.class);
                if (wifiInterface2 == null || !wifiInterface2.isWifiEnabled()) {
                    return;
                }
                if (LocationAgent.this.mLocationUpdater.isInProgress()) {
                    LocationAgent.this.mLocationUpdater.cancel();
                }
                boolean z = LocationAgent.this.mPidfLoRequiredOnEmergencyCall;
                String preferredProvider = LocationAgent.this.mLocationApi.getPreferredProvider(z);
                if (preferredProvider != null) {
                    LocationAgent.this.mLocationUpdater.getCurrentLocation(preferredProvider, 10000, z);
                }
            }
        };
        this.mWifiListener = listener;
        wifiInterface.addListener(listener);
    }

    private void stopLocationUpdateForVoWifiCall() {
        if (this.mWifiListener != null) {
            ImsLog.d(this, this.mSlotId, "stopLocationUpdateForVoWifiCall");
            WifiInterface wifiInterface = (WifiInterface) AgentFactory.getInstance().getAgent(WifiInterface.class);
            if (wifiInterface != null) {
                wifiInterface.removeListener(this.mWifiListener);
            }
            this.mWifiListener = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startLocationUpdateForEmergencyCall(boolean z) {
        if (!this.mPidfLoRequiredOnEmergencyCall) {
            stopLocationUpdateForEmergencyCall();
            return;
        }
        ImsLog.d(this, this.mSlotId, "startLocationUpdateForEmergencyCall: locationPolicyChanged=" + z);
        if ((!this.mCachedLocationLoaded || z) && this.mPolicy.hasPolicy(1)) {
            this.mCachedLocationLoaded = true;
            loadCachedLocation();
        }
        if (!this.mLocationUpdateRequestedForPidfLo || z) {
            this.mLocationUpdateRequestedForPidfLo = true;
            if (this.mLocationUpdater.isInProgress()) {
                this.mLocationUpdater.cancel();
            }
            String preferredProvider = this.mLocationApi.getPreferredProvider(true);
            if (preferredProvider != null) {
                this.mLocationUpdater.getCurrentLocation(preferredProvider, 10000, true);
            }
        }
    }

    private void stopLocationUpdateForEmergencyCall() {
        ImsLog.d(this, this.mSlotId, "stopLocationUpdateForEmergencyCall");
        this.mLocationUpdateRequestedForPidfLo = false;
        this.mCachedLocationLoaded = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyLocationUpdateCompleted(int i) {
        ISystem system = SystemInterface.getInstance().getSystem(this.mSlotId);
        if (system != null) {
            system.notifyLocationUpdateCompleted(i);
        }
        removeLocationUpdateRequest(i);
    }

    private LocationUpdateRequest removeLocationUpdateRequest(int i) {
        LocationUpdateRequest locationUpdateRequest = (LocationUpdateRequest) this.mLocationUpdateRequests.get(i);
        if (locationUpdateRequest != null) {
            this.mLocationUpdateRequests.remove(i);
            ImsLog.i(this, this.mSlotId, "LUR-count: " + this.mLocationUpdateRequests.size());
            if (this.mLocationUpdateRequests.size() == 0 && this.mLocationUpdateRequestNextId.get() > 1000) {
                this.mLocationUpdateRequestNextId.set(1);
            }
        }
        return locationUpdateRequest;
    }

    class LocationUpdater implements Consumer {
        protected CancellationSignal mCancellationSignal;
        protected final Handler mHandler;
        protected final Runnable mTimeoutHandler = new Runnable() { // from class: com.android.imsstack.core.agents.LocationAgent$LocationUpdater$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.timeout();
            }
        };

        LocationUpdater(Handler handler) {
            this.mHandler = handler;
        }

        public final void cancel() {
            markAsCompleted();
        }

        public final boolean isInProgress() {
            return this.mCancellationSignal != null;
        }

        @Override // java.util.function.Consumer
        public void accept(Location location) {
            this.mCancellationSignal = null;
            markAsCompleted();
            if (location != null) {
                LocationAgent.this.updateLocation(location, true);
            }
        }

        public void timeout() {
            markAsCompleted();
        }

        public void getCurrentLocation(String str, int i, boolean z) {
            ImsLog.i(this, LocationAgent.this.mSlotId, "getCurrentLocation: provider=" + str + ", waitTimeMs=" + i + ", forEmergency=" + z);
            this.mHandler.postDelayed(this.mTimeoutHandler, (long) i);
            this.mCancellationSignal = new CancellationSignal();
            LocationRequest locationRequestBuild = new LocationRequest.Builder(0L).setMinUpdateIntervalMillis(0L).setMaxUpdates(1).setQuality("network".equals(str) ? 102 : 100).setLocationSettingsIgnored(z).build();
            LocationApi locationApi = LocationAgent.this.mLocationApi;
            CancellationSignal cancellationSignal = this.mCancellationSignal;
            Handler handler = this.mHandler;
            Objects.requireNonNull(handler);
            locationApi.getCurrentLocation(str, locationRequestBuild, cancellationSignal, new ConcurrencyHelpers$$ExternalSyntheticLambda0(handler), this);
        }

        private void markAsCompleted() {
            CancellationSignal cancellationSignal = this.mCancellationSignal;
            if (cancellationSignal != null) {
                cancellationSignal.cancel();
                this.mCancellationSignal = null;
            }
            this.mHandler.removeCallbacks(this.mTimeoutHandler);
        }
    }

    final class LocationUpdateRequest extends LocationUpdater {
        private final int mId;

        LocationUpdateRequest(int i, Handler handler) {
            super(handler);
            this.mId = i;
        }

        @Override // com.android.imsstack.core.agents.LocationAgent.LocationUpdater, java.util.function.Consumer
        public void accept(Location location) {
            ImsLog.d(this, LocationAgent.this.mSlotId, "LUR-complete: " + this.mId);
            super.accept(location);
            LocationAgent.this.notifyLocationUpdateCompleted(this.mId);
        }

        @Override // com.android.imsstack.core.agents.LocationAgent.LocationUpdater
        public void timeout() {
            ImsLog.d(this, LocationAgent.this.mSlotId, "LUR-timeout: " + this.mId);
            super.timeout();
            LocationAgent.this.notifyLocationUpdateCompleted(this.mId);
        }

        @Override // com.android.imsstack.core.agents.LocationAgent.LocationUpdater
        public void getCurrentLocation(String str, int i, boolean z) {
            ImsLog.d(this, LocationAgent.this.mSlotId, "LUR-request: " + this.mId);
            super.getCurrentLocation(str, i, z);
        }
    }
}
