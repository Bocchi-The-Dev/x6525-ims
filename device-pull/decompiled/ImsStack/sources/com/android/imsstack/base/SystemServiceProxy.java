package com.android.imsstack.base;

import android.hardware.Sensor;
import android.hardware.TriggerEventListener;
import android.location.LastLocationRequest;
import android.location.Location;
import android.location.LocationListener;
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
import android.telephony.ims.ProvisioningManager;
import java.io.FileDescriptor;
import java.net.InetAddress;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes.dex */
public interface SystemServiceProxy {

    public interface CarrierConfigManagerProxy {
        PersistableBundle getConfigForSubId(int i, String... strArr);

        boolean isConfigForIdentifiedCarrier(PersistableBundle persistableBundle);

        void registerCarrierConfigChangeListener(Executor executor, CarrierConfigManager.CarrierConfigChangeListener carrierConfigChangeListener);

        void unregisterCarrierConfigChangeListener(CarrierConfigManager.CarrierConfigChangeListener carrierConfigChangeListener);
    }

    public interface ConnectivityManagerProxy {
        LinkProperties getLinkProperties(Network network);

        void registerNetworkCallback(NetworkRequest networkRequest, ConnectivityManager.NetworkCallback networkCallback, Handler handler);

        void registerQosCallback(QosSocketInfo qosSocketInfo, Executor executor, QosCallback qosCallback);

        void registerSystemDefaultNetworkCallback(ConnectivityManager.NetworkCallback networkCallback, Handler handler);

        void requestNetwork(NetworkRequest networkRequest, ConnectivityManager.NetworkCallback networkCallback, Handler handler);

        void unregisterNetworkCallback(ConnectivityManager.NetworkCallback networkCallback);

        void unregisterQosCallback(QosCallback qosCallback);
    }

    public interface ImsManagerProxy {
        ImsMmTelManagerProxy getImsMmTelManagerProxy(int i);

        ProvisioningManagerProxy getProvisioningManagerProxy(int i);
    }

    public interface ImsMmTelManagerProxy {
        int getVoWiFiModeSetting();

        int getVoWiFiRoamingModeSetting();

        boolean isAdvancedCallingSettingEnabled();

        boolean isCrossSimCallingEnabled();

        void isSupported(int i, int i2, Executor executor, Consumer consumer);

        boolean isVoWiFiRoamingSettingEnabled();

        boolean isVoWiFiSettingEnabled();

        boolean isVtSettingEnabled();

        void setCrossSimCallingEnabled(boolean z);
    }

    public interface IpSecManagerProxy {
        IpSecManager.SecurityParameterIndex allocateSecurityParameterIndex(InetAddress inetAddress, int i);

        void applyTransportModeTransform(FileDescriptor fileDescriptor, int i, IpSecTransform ipSecTransform);
    }

    public interface LocationManagerProxy {
        void getCurrentLocation(String str, LocationRequest locationRequest, CancellationSignal cancellationSignal, Executor executor, Consumer consumer);

        Location getLastKnownLocation(String str, LastLocationRequest lastLocationRequest);

        boolean isProviderEnabled(String str);

        void removeUpdates(LocationListener locationListener);

        void requestLocationUpdates(String str, LocationRequest locationRequest, Executor executor, LocationListener locationListener);
    }

    public interface ProvisioningManagerProxy {
        void registerFeatureProvisioningChangedCallback(Executor executor, ProvisioningManager.FeatureProvisioningCallback featureProvisioningCallback);

        int setProvisioningIntValue(int i, int i2);

        void unregisterFeatureProvisioningChangedCallback(ProvisioningManager.FeatureProvisioningCallback featureProvisioningCallback);
    }

    public interface SensorManagerProxy {
        boolean cancelTriggerSensor(TriggerEventListener triggerEventListener, Sensor sensor);

        Sensor getDefaultSensor(int i);

        boolean requestTriggerSensor(TriggerEventListener triggerEventListener, Sensor sensor);
    }

    public interface SmsManagerProxy {
        SmsManagerProxy createForSubscriptionId(int i);

        String getSmscAddress();

        Uri getSmscIdentity();
    }

    public interface SubscriptionManagerProxy {
        int getDefaultVoiceSubscriptionId();

        String getPhoneNumber(int i, int i2);

        int getSlotIndex(int i);

        int getSubscriptionId(int i);

        boolean isUsableSubscriptionId(int i);

        boolean isValidSubscriptionId(int i);
    }

    public interface TelecomManagerProxy {
    }

    Object getSystemService(Class cls);
}
