package com.android.imsstack.base;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.hardware.TriggerEventListener;
import android.location.LastLocationRequest;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.location.LocationRequest;
import android.net.ConnectivityManager;
import android.net.IpSecManager;
import android.net.IpSecTransform;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkRequest;
import android.net.QosCallback;
import android.net.QosSocketInfo;
import android.net.Uri;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.PersistableBundle;
import android.telephony.CarrierConfigManager;
import android.telephony.SmsManager;
import android.telephony.SubscriptionManager;
import android.telephony.ims.ImsException;
import android.telephony.ims.ImsManager;
import android.telephony.ims.ImsMmTelManager;
import android.telephony.ims.ProvisioningManager;
import android.util.ArrayMap;
import androidx.savedstate.Recreator$$ExternalSyntheticBUOutline1;
import com.android.imsstack.util.Log;
import java.io.FileDescriptor;
import java.io.IOException;
import java.net.InetAddress;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes.dex */
public class SystemServiceProxyImpl implements SystemServiceProxy {
    private final Context mContext;
    private final Map mManagerProxies;

    SystemServiceProxyImpl(Context context) {
        ArrayMap arrayMap = new ArrayMap();
        this.mManagerProxies = arrayMap;
        this.mContext = context;
        arrayMap.put(TelephonyManagerProxy.class, new TelephonyManagerProxyImpl(context));
        arrayMap.put(SystemServiceProxy.CarrierConfigManagerProxy.class, new CarrierConfigManagerProxyImpl());
        arrayMap.put(SystemServiceProxy.SubscriptionManagerProxy.class, new SubscriptionManagerProxyImpl());
        arrayMap.put(SystemServiceProxy.ConnectivityManagerProxy.class, new ConnectivityManagerProxyImpl());
        arrayMap.put(SystemServiceProxy.IpSecManagerProxy.class, new IpSecManagerProxyImpl());
        arrayMap.put(SystemServiceProxy.LocationManagerProxy.class, new LocationManagerProxyImpl());
        arrayMap.put(SystemServiceProxy.SensorManagerProxy.class, new SensorManagerProxyImpl());
        arrayMap.put(SystemServiceProxy.SmsManagerProxy.class, new SmsManagerProxyImpl());
        arrayMap.put(SystemServiceProxy.ImsManagerProxy.class, new ImsManagerProxyImpl());
        arrayMap.put(SystemServiceProxy.TelecomManagerProxy.class, new TelecomManagerProxyImpl());
    }

    @Override // com.android.imsstack.base.SystemServiceProxy
    public Object getSystemService(Class cls) {
        Object obj = this.mManagerProxies.get(cls);
        if (obj != null) {
            return obj;
        }
        throw new IllegalArgumentException("Unknown system proxy: " + cls);
    }

    class CarrierConfigManagerProxyImpl implements SystemServiceProxy.CarrierConfigManagerProxy {
        CarrierConfigManagerProxyImpl() {
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.CarrierConfigManagerProxy
        public boolean isConfigForIdentifiedCarrier(PersistableBundle persistableBundle) {
            return CarrierConfigManager.isConfigForIdentifiedCarrier(persistableBundle);
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.CarrierConfigManagerProxy
        public PersistableBundle getConfigForSubId(int i, String... strArr) {
            CarrierConfigManager carrierConfigManager = (CarrierConfigManager) SystemServiceProxyImpl.this.mContext.getSystemService(CarrierConfigManager.class);
            try {
                return carrierConfigManager != null ? carrierConfigManager.getConfigForSubId(i, strArr) : new PersistableBundle();
            } catch (Exception e) {
                Log.w(this, "getConfigForSubId: " + e + " for " + Arrays.toString(strArr));
                return new PersistableBundle();
            }
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.CarrierConfigManagerProxy
        public void registerCarrierConfigChangeListener(Executor executor, CarrierConfigManager.CarrierConfigChangeListener carrierConfigChangeListener) {
            CarrierConfigManager carrierConfigManager = (CarrierConfigManager) SystemServiceProxyImpl.this.mContext.getSystemService(CarrierConfigManager.class);
            if (carrierConfigManager != null) {
                carrierConfigManager.registerCarrierConfigChangeListener(executor, carrierConfigChangeListener);
            }
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.CarrierConfigManagerProxy
        public void unregisterCarrierConfigChangeListener(CarrierConfigManager.CarrierConfigChangeListener carrierConfigChangeListener) {
            CarrierConfigManager carrierConfigManager = (CarrierConfigManager) SystemServiceProxyImpl.this.mContext.getSystemService(CarrierConfigManager.class);
            if (carrierConfigManager != null) {
                carrierConfigManager.unregisterCarrierConfigChangeListener(carrierConfigChangeListener);
            }
        }
    }

    class SubscriptionManagerProxyImpl implements SystemServiceProxy.SubscriptionManagerProxy {
        SubscriptionManagerProxyImpl() {
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.SubscriptionManagerProxy
        public boolean isUsableSubscriptionId(int i) {
            return SubscriptionManager.isUsableSubscriptionId(i);
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.SubscriptionManagerProxy
        public boolean isValidSubscriptionId(int i) {
            return SubscriptionManager.isValidSubscriptionId(i);
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.SubscriptionManagerProxy
        public int getDefaultVoiceSubscriptionId() {
            return SubscriptionManager.getDefaultVoiceSubscriptionId();
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.SubscriptionManagerProxy
        public int getSlotIndex(int i) {
            return SubscriptionManager.getSlotIndex(i);
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.SubscriptionManagerProxy
        public int getSubscriptionId(int i) {
            return SubscriptionManager.getSubscriptionId(i);
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.SubscriptionManagerProxy
        public String getPhoneNumber(int i, int i2) {
            SubscriptionManager subscriptionManager = (SubscriptionManager) SystemServiceProxyImpl.this.mContext.getSystemService(SubscriptionManager.class);
            if (subscriptionManager != null) {
                return subscriptionManager.getPhoneNumber(i, i2);
            }
            Recreator$$ExternalSyntheticBUOutline1.m("SubscriptionManager unavailable.");
            return null;
        }
    }

    class ConnectivityManagerProxyImpl implements SystemServiceProxy.ConnectivityManagerProxy {
        ConnectivityManagerProxyImpl() {
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ConnectivityManagerProxy
        public void registerQosCallback(QosSocketInfo qosSocketInfo, Executor executor, QosCallback qosCallback) {
            ConnectivityManager connectivityManager = (ConnectivityManager) SystemServiceProxyImpl.this.mContext.getSystemService(ConnectivityManager.class);
            if (connectivityManager != null) {
                connectivityManager.registerQosCallback(qosSocketInfo, executor, qosCallback);
            } else {
                Recreator$$ExternalSyntheticBUOutline1.m("ConnectivityManager unavailable.");
            }
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ConnectivityManagerProxy
        public void unregisterQosCallback(QosCallback qosCallback) {
            ConnectivityManager connectivityManager = (ConnectivityManager) SystemServiceProxyImpl.this.mContext.getSystemService(ConnectivityManager.class);
            if (connectivityManager != null) {
                connectivityManager.unregisterQosCallback(qosCallback);
            }
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ConnectivityManagerProxy
        public void registerNetworkCallback(NetworkRequest networkRequest, ConnectivityManager.NetworkCallback networkCallback, Handler handler) {
            ConnectivityManager connectivityManager = (ConnectivityManager) SystemServiceProxyImpl.this.mContext.getSystemService(ConnectivityManager.class);
            if (connectivityManager != null) {
                connectivityManager.registerNetworkCallback(networkRequest, networkCallback, handler);
            } else {
                Recreator$$ExternalSyntheticBUOutline1.m("ConnectivityManager unavailable.");
            }
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ConnectivityManagerProxy
        public void unregisterNetworkCallback(ConnectivityManager.NetworkCallback networkCallback) {
            ConnectivityManager connectivityManager = (ConnectivityManager) SystemServiceProxyImpl.this.mContext.getSystemService(ConnectivityManager.class);
            if (connectivityManager != null) {
                connectivityManager.unregisterNetworkCallback(networkCallback);
            }
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ConnectivityManagerProxy
        public LinkProperties getLinkProperties(Network network) {
            ConnectivityManager connectivityManager = (ConnectivityManager) SystemServiceProxyImpl.this.mContext.getSystemService(ConnectivityManager.class);
            if (connectivityManager != null) {
                return connectivityManager.getLinkProperties(network);
            }
            return null;
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ConnectivityManagerProxy
        public void requestNetwork(NetworkRequest networkRequest, ConnectivityManager.NetworkCallback networkCallback, Handler handler) {
            ConnectivityManager connectivityManager = (ConnectivityManager) SystemServiceProxyImpl.this.mContext.getSystemService(ConnectivityManager.class);
            if (connectivityManager != null) {
                connectivityManager.requestNetwork(networkRequest, networkCallback, handler);
            } else {
                Recreator$$ExternalSyntheticBUOutline1.m("ConnectivityManager unavailable.");
            }
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ConnectivityManagerProxy
        public void registerSystemDefaultNetworkCallback(ConnectivityManager.NetworkCallback networkCallback, Handler handler) {
            ConnectivityManager connectivityManager = (ConnectivityManager) SystemServiceProxyImpl.this.mContext.getSystemService(ConnectivityManager.class);
            if (connectivityManager != null) {
                connectivityManager.registerSystemDefaultNetworkCallback(networkCallback, handler);
            } else {
                Recreator$$ExternalSyntheticBUOutline1.m("ConnectivityManager unavailable.");
            }
        }
    }

    class IpSecManagerProxyImpl implements SystemServiceProxy.IpSecManagerProxy {
        IpSecManagerProxyImpl() {
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.IpSecManagerProxy
        public IpSecManager.SecurityParameterIndex allocateSecurityParameterIndex(InetAddress inetAddress, int i) {
            IpSecManager ipSecManager = (IpSecManager) SystemServiceProxyImpl.this.mContext.getSystemService(IpSecManager.class);
            if (ipSecManager != null) {
                return ipSecManager.allocateSecurityParameterIndex(inetAddress, i);
            }
            Recreator$$ExternalSyntheticBUOutline1.m("IpSecManager unavailable.");
            return null;
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.IpSecManagerProxy
        public void applyTransportModeTransform(FileDescriptor fileDescriptor, int i, IpSecTransform ipSecTransform) throws IOException {
            IpSecManager ipSecManager = (IpSecManager) SystemServiceProxyImpl.this.mContext.getSystemService(IpSecManager.class);
            if (ipSecManager != null) {
                ipSecManager.applyTransportModeTransform(fileDescriptor, i, ipSecTransform);
            } else {
                Recreator$$ExternalSyntheticBUOutline1.m("IpSecManager unavailable.");
            }
        }
    }

    class LocationManagerProxyImpl implements SystemServiceProxy.LocationManagerProxy {
        LocationManagerProxyImpl() {
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.LocationManagerProxy
        public boolean isProviderEnabled(String str) {
            LocationManager locationManager = (LocationManager) SystemServiceProxyImpl.this.mContext.getSystemService(LocationManager.class);
            if (locationManager != null) {
                return locationManager.isProviderEnabled(str);
            }
            return false;
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.LocationManagerProxy
        public void getCurrentLocation(String str, LocationRequest locationRequest, CancellationSignal cancellationSignal, Executor executor, final Consumer consumer) {
            LocationManager locationManager = (LocationManager) SystemServiceProxyImpl.this.mContext.getSystemService(LocationManager.class);
            if (locationManager != null) {
                try {
                    locationManager.getCurrentLocation(str, locationRequest, cancellationSignal, executor, consumer);
                    return;
                } catch (IllegalArgumentException | SecurityException e) {
                    Log.e(this, "getCurrentLocation: " + e);
                    executor.execute(new Runnable() { // from class: com.android.imsstack.base.SystemServiceProxyImpl$LocationManagerProxyImpl$$ExternalSyntheticLambda0
                        @Override // java.lang.Runnable
                        public final void run() {
                            consumer.accept(null);
                        }
                    });
                    return;
                } catch (Exception e2) {
                    Log.e(this, "getCurrentLocation: unknown exception=" + e2);
                    executor.execute(new Runnable() { // from class: com.android.imsstack.base.SystemServiceProxyImpl$LocationManagerProxyImpl$$ExternalSyntheticLambda1
                        @Override // java.lang.Runnable
                        public final void run() {
                            consumer.accept(null);
                        }
                    });
                    return;
                }
            }
            executor.execute(new Runnable() { // from class: com.android.imsstack.base.SystemServiceProxyImpl$LocationManagerProxyImpl$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    consumer.accept(null);
                }
            });
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.LocationManagerProxy
        public Location getLastKnownLocation(String str, LastLocationRequest lastLocationRequest) {
            LocationManager locationManager = (LocationManager) SystemServiceProxyImpl.this.mContext.getSystemService(LocationManager.class);
            if (locationManager != null) {
                return locationManager.getLastKnownLocation(str, lastLocationRequest);
            }
            return null;
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.LocationManagerProxy
        public void requestLocationUpdates(String str, LocationRequest locationRequest, Executor executor, LocationListener locationListener) {
            LocationManager locationManager = (LocationManager) SystemServiceProxyImpl.this.mContext.getSystemService(LocationManager.class);
            if (locationManager != null) {
                locationManager.requestLocationUpdates(str, locationRequest, executor, locationListener);
            }
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.LocationManagerProxy
        public void removeUpdates(LocationListener locationListener) {
            LocationManager locationManager = (LocationManager) SystemServiceProxyImpl.this.mContext.getSystemService(LocationManager.class);
            if (locationManager != null) {
                locationManager.removeUpdates(locationListener);
            }
        }
    }

    class SensorManagerProxyImpl implements SystemServiceProxy.SensorManagerProxy {
        SensorManagerProxyImpl() {
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.SensorManagerProxy
        public Sensor getDefaultSensor(int i) {
            SensorManager sensorManager = (SensorManager) SystemServiceProxyImpl.this.mContext.getSystemService(SensorManager.class);
            if (sensorManager != null) {
                return sensorManager.getDefaultSensor(i);
            }
            return null;
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.SensorManagerProxy
        public boolean requestTriggerSensor(TriggerEventListener triggerEventListener, Sensor sensor) {
            SensorManager sensorManager = (SensorManager) SystemServiceProxyImpl.this.mContext.getSystemService(SensorManager.class);
            if (sensorManager != null) {
                return sensorManager.requestTriggerSensor(triggerEventListener, sensor);
            }
            return false;
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.SensorManagerProxy
        public boolean cancelTriggerSensor(TriggerEventListener triggerEventListener, Sensor sensor) {
            SensorManager sensorManager = (SensorManager) SystemServiceProxyImpl.this.mContext.getSystemService(SensorManager.class);
            if (sensorManager != null) {
                return sensorManager.cancelTriggerSensor(triggerEventListener, sensor);
            }
            return false;
        }
    }

    class SmsManagerProxyImpl implements SystemServiceProxy.SmsManagerProxy {
        private final SmsManager mSmsManager;

        SmsManagerProxyImpl() {
            this.mSmsManager = (SmsManager) SystemServiceProxyImpl.this.mContext.getSystemService(SmsManager.class);
        }

        SmsManagerProxyImpl(int i) {
            SmsManager smsManager = (SmsManager) SystemServiceProxyImpl.this.mContext.getSystemService(SmsManager.class);
            if (smsManager != null) {
                this.mSmsManager = smsManager.createForSubscriptionId(i);
            } else {
                this.mSmsManager = null;
                Recreator$$ExternalSyntheticBUOutline1.m("SmsManager unavailable.");
                throw null;
            }
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.SmsManagerProxy
        public SystemServiceProxy.SmsManagerProxy createForSubscriptionId(int i) {
            return SystemServiceProxyImpl.this.new SmsManagerProxyImpl(i);
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.SmsManagerProxy
        public String getSmscAddress() {
            SmsManager smsManager = this.mSmsManager;
            if (smsManager != null) {
                return smsManager.getSmscAddress();
            }
            return null;
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.SmsManagerProxy
        public Uri getSmscIdentity() {
            SmsManager smsManager = this.mSmsManager;
            return smsManager != null ? smsManager.getSmscIdentity() : Uri.EMPTY;
        }
    }

    class ImsManagerProxyImpl implements SystemServiceProxy.ImsManagerProxy {
        ImsManagerProxyImpl() {
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ImsManagerProxy
        public SystemServiceProxy.ImsMmTelManagerProxy getImsMmTelManagerProxy(int i) {
            try {
                return new ImsMmTelManagerProxyImpl(SystemServiceProxyImpl.this, i);
            } catch (IllegalArgumentException | IllegalStateException unused) {
                return null;
            }
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ImsManagerProxy
        public SystemServiceProxy.ProvisioningManagerProxy getProvisioningManagerProxy(int i) {
            try {
                return new ProvisioningManagerProxyImpl(SystemServiceProxyImpl.this, i);
            } catch (IllegalArgumentException | IllegalStateException unused) {
                return null;
            }
        }
    }

    class ImsMmTelManagerProxyImpl implements SystemServiceProxy.ImsMmTelManagerProxy {
        private final ImsMmTelManager mMmTelManager;

        ImsMmTelManagerProxyImpl(SystemServiceProxyImpl systemServiceProxyImpl, int i) {
            ImsManager imsManager = (ImsManager) systemServiceProxyImpl.mContext.getSystemService(ImsManager.class);
            if (imsManager != null) {
                this.mMmTelManager = imsManager.getImsMmTelManager(i);
            } else {
                this.mMmTelManager = null;
                Recreator$$ExternalSyntheticBUOutline1.m("ImsManager unavailable.");
                throw null;
            }
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ImsMmTelManagerProxy
        public boolean isAdvancedCallingSettingEnabled() {
            return this.mMmTelManager.isAdvancedCallingSettingEnabled();
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ImsMmTelManagerProxy
        public boolean isVtSettingEnabled() {
            return this.mMmTelManager.isVtSettingEnabled();
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ImsMmTelManagerProxy
        public boolean isVoWiFiSettingEnabled() {
            return this.mMmTelManager.isVoWiFiSettingEnabled();
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ImsMmTelManagerProxy
        public int getVoWiFiModeSetting() {
            return this.mMmTelManager.getVoWiFiModeSetting();
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ImsMmTelManagerProxy
        public boolean isVoWiFiRoamingSettingEnabled() {
            return this.mMmTelManager.isVoWiFiRoamingSettingEnabled();
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ImsMmTelManagerProxy
        public int getVoWiFiRoamingModeSetting() {
            return this.mMmTelManager.getVoWiFiRoamingModeSetting();
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ImsMmTelManagerProxy
        public boolean isCrossSimCallingEnabled() {
            try {
                return this.mMmTelManager.isCrossSimCallingEnabled();
            } catch (ImsException e) {
                Log.d(this, "isCrossSimCallingEnabled: " + e);
                return false;
            }
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ImsMmTelManagerProxy
        public void setCrossSimCallingEnabled(boolean z) {
            try {
                this.mMmTelManager.setCrossSimCallingEnabled(z);
            } catch (ImsException e) {
                Log.d(this, "setCrossSimCallingEnabled: " + e);
            }
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ImsMmTelManagerProxy
        public void isSupported(int i, int i2, Executor executor, Consumer consumer) {
            try {
                this.mMmTelManager.isSupported(i, i2, executor, consumer);
            } catch (ImsException e) {
                Log.d(this, "isSupported: " + e);
            }
        }
    }

    class ProvisioningManagerProxyImpl implements SystemServiceProxy.ProvisioningManagerProxy {
        private final ProvisioningManager mProvisioningManager;

        ProvisioningManagerProxyImpl(SystemServiceProxyImpl systemServiceProxyImpl, int i) {
            ImsManager imsManager = (ImsManager) systemServiceProxyImpl.mContext.getSystemService(ImsManager.class);
            if (imsManager != null) {
                this.mProvisioningManager = imsManager.getProvisioningManager(i);
            } else {
                this.mProvisioningManager = null;
                Recreator$$ExternalSyntheticBUOutline1.m("ImsManager unavailable.");
                throw null;
            }
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ProvisioningManagerProxy
        public void registerFeatureProvisioningChangedCallback(Executor executor, ProvisioningManager.FeatureProvisioningCallback featureProvisioningCallback) {
            Objects.requireNonNull(executor, "executor must not be null");
            Objects.requireNonNull(featureProvisioningCallback, "callback must not be null");
            try {
                this.mProvisioningManager.registerFeatureProvisioningChangedCallback(executor, featureProvisioningCallback);
            } catch (ImsException e) {
                Log.d(this, "registerFeatureProvisioningChangedCallback: " + e);
            }
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ProvisioningManagerProxy
        public void unregisterFeatureProvisioningChangedCallback(ProvisioningManager.FeatureProvisioningCallback featureProvisioningCallback) {
            Objects.requireNonNull(featureProvisioningCallback, "callback must not be null");
            try {
                this.mProvisioningManager.unregisterFeatureProvisioningChangedCallback(featureProvisioningCallback);
            } catch (RuntimeException e) {
                Log.d(this, "unregisterFeatureProvisioningChangedCallback: " + e);
            }
        }

        @Override // com.android.imsstack.base.SystemServiceProxy.ProvisioningManagerProxy
        public int setProvisioningIntValue(int i, int i2) {
            return this.mProvisioningManager.setProvisioningIntValue(i, i2);
        }
    }

    class TelecomManagerProxyImpl implements SystemServiceProxy.TelecomManagerProxy {
        TelecomManagerProxyImpl() {
        }
    }
}
