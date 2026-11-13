package com.android.imsstack.base;

import android.content.Context;
import android.net.Uri;
import android.os.OutcomeReceiver;
import android.telephony.NetworkRegistrationInfo;
import android.telephony.ServiceState;
import android.telephony.TelephonyCallback;
import android.telephony.TelephonyManager;
import android.telephony.gba.UaSecurityProtocolIdentifier;
import androidx.savedstate.Recreator$$ExternalSyntheticBUOutline1;
import com.android.imsstack.util.MessageExecutor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: classes.dex */
public class TelephonyManagerProxyImpl implements TelephonyManagerProxy {
    private final Context mContext;
    private final TelephonyManager mTelephonyManager;

    abstract class ExecutorHolder {
        static final MessageExecutor sExecutor = new MessageExecutor(TelephonyManagerProxyImpl.class.getSimpleName());
    }

    TelephonyManagerProxyImpl(Context context) {
        this.mContext = context;
        this.mTelephonyManager = (TelephonyManager) context.getSystemService(TelephonyManager.class);
    }

    TelephonyManagerProxyImpl(Context context, int i) {
        this.mContext = context;
        TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService(TelephonyManager.class);
        if (telephonyManager != null) {
            this.mTelephonyManager = telephonyManager.createForSubscriptionId(i);
        } else {
            this.mTelephonyManager = null;
            Recreator$$ExternalSyntheticBUOutline1.m("TelephonyManager unavailable.");
            throw null;
        }
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public TelephonyManagerProxy createForSubscriptionId(int i) {
        return new TelephonyManagerProxyImpl(this.mContext, i);
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public void registerTelephonyCallback(Executor executor, TelephonyCallback telephonyCallback) {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            telephonyManager.registerTelephonyCallback(executor, telephonyCallback);
        } else {
            Recreator$$ExternalSyntheticBUOutline1.m("TelephonyManager unavailable.");
        }
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public void unregisterTelephonyCallback(TelephonyCallback telephonyCallback) {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            telephonyManager.unregisterTelephonyCallback(telephonyCallback);
        }
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public int getActiveModemCount() {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.getActiveModemCount();
        }
        return 1;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public int getSupportedModemCount() {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.getSupportedModemCount();
        }
        return 1;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public String getImei(int i) {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.getImei(i);
        }
        return null;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public String getDeviceSoftwareVersion(int i) {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.getDeviceSoftwareVersion(i);
        }
        return null;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public boolean isEmergencyNumber(String str) {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.isEmergencyNumber(str);
        }
        return false;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public boolean isApplicationOnUicc(int i) {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.isApplicationOnUicc(i);
        }
        return false;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public int getSimApplicationState() {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.getSimApplicationState();
        }
        return 0;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public int getSimState(int i) {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.getSimState(i);
        }
        return 0;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public int getSimCardState() {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.getSimCardState();
        }
        return 0;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public int getSimCarrierId() {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.getSimCarrierId();
        }
        return -1;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public int getSimSpecificCarrierId() {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.getSimSpecificCarrierId();
        }
        return -1;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public int getCarrierIdFromSimMccMnc() {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.getCarrierIdFromSimMccMnc();
        }
        return -1;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public String getSubscriberId() {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.getSubscriberId();
        }
        return null;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public String getSimOperator() {
        TelephonyManager telephonyManager = getTelephonyManager();
        return telephonyManager != null ? telephonyManager.getSimOperator() : "";
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public String getSimCountryIso() {
        TelephonyManager telephonyManager = getTelephonyManager();
        return telephonyManager != null ? telephonyManager.getSimCountryIso() : "";
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public String getSimSerialNumber() {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.getSimSerialNumber();
        }
        return null;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public String getGroupIdLevel1() {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.getGroupIdLevel1();
        }
        return null;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public String getSimOperatorName() {
        TelephonyManager telephonyManager = getTelephonyManager();
        return telephonyManager != null ? telephonyManager.getSimOperatorName() : "";
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public byte[] getSimServiceTable(int i) {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager == null) {
            return new byte[0];
        }
        final CompletableFuture completableFuture = new CompletableFuture();
        telephonyManager.getSimServiceTable(i, ExecutorHolder.sExecutor, new OutcomeReceiver(this) { // from class: com.android.imsstack.base.TelephonyManagerProxyImpl.1
            @Override // android.os.OutcomeReceiver
            public void onResult(byte[] bArr) {
                completableFuture.complete(bArr);
            }

            @Override // android.os.OutcomeReceiver
            public void onError(Exception exc) {
                completableFuture.complete(new byte[0]);
            }
        });
        try {
            return (byte[]) completableFuture.get(1L, TimeUnit.SECONDS);
        } catch (Exception unused) {
            return new byte[0];
        }
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public String getIsimDomain() {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.getIsimDomain();
        }
        return null;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public String getImsPrivateUserIdentity() {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.getImsPrivateUserIdentity();
        }
        Recreator$$ExternalSyntheticBUOutline1.m("TelephonyManager unavailable.");
        return null;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public List getImsPublicUserIdentities() {
        TelephonyManager telephonyManager = getTelephonyManager();
        return telephonyManager != null ? telephonyManager.getImsPublicUserIdentities() : Collections.EMPTY_LIST;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public List getImsPcscfAddresses() {
        TelephonyManager telephonyManager = getTelephonyManager();
        return telephonyManager != null ? telephonyManager.getImsPcscfAddresses() : Collections.EMPTY_LIST;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public Set requestUiccIari() {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager == null) {
            return Collections.EMPTY_SET;
        }
        final CompletableFuture completableFuture = new CompletableFuture();
        telephonyManager.requestUiccIari(ExecutorHolder.sExecutor, new OutcomeReceiver(this) { // from class: com.android.imsstack.base.TelephonyManagerProxyImpl.2
            @Override // android.os.OutcomeReceiver
            public void onResult(Set set) {
                completableFuture.complete(set);
            }

            @Override // android.os.OutcomeReceiver
            public void onError(Exception exc) {
                completableFuture.complete(Collections.EMPTY_SET);
            }
        });
        try {
            return (Set) completableFuture.get(1L, TimeUnit.SECONDS);
        } catch (Exception unused) {
            return Collections.EMPTY_SET;
        }
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public String getIccAuthentication(int i, int i2, String str) {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.getIccAuthentication(i, i2, str);
        }
        return null;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public String sendEnvelopeWithStatus(String str) {
        TelephonyManager telephonyManager = getTelephonyManager();
        return telephonyManager != null ? telephonyManager.sendEnvelopeWithStatus(str) : "";
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public boolean isDataEnabled() {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.isDataEnabled();
        }
        return false;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public boolean isDataRoamingEnabled() {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.isDataRoamingEnabled();
        }
        return false;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public ServiceState getServiceState(int i) {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.getServiceStateForSlot(i);
        }
        return null;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public int getDataNetworkType(int i) {
        ServiceState serviceState = getServiceState(i);
        if (serviceState != null) {
            return getDataNetworkType(serviceState);
        }
        return 0;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public int getVoiceNetworkType(int i) {
        ServiceState serviceState = getServiceState(i);
        if (serviceState != null) {
            return getVoiceNetworkType(serviceState);
        }
        return 0;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public String getNetworkOperator() {
        TelephonyManager telephonyManager = getTelephonyManager();
        return telephonyManager != null ? telephonyManager.getNetworkOperator() : "";
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public String getNetworkCountryIso() {
        TelephonyManager telephonyManager = getTelephonyManager();
        return telephonyManager != null ? telephonyManager.getNetworkCountryIso() : "";
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public List getAllCellInfo() {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            return telephonyManager.getAllCellInfo();
        }
        return null;
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public void requestCellInfoUpdate(Executor executor, final TelephonyManager.CellInfoCallback cellInfoCallback) {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            telephonyManager.requestCellInfoUpdate(executor, cellInfoCallback);
        } else {
            executor.execute(new Runnable() { // from class: com.android.imsstack.base.TelephonyManagerProxyImpl$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    cellInfoCallback.onCellInfo(new ArrayList());
                }
            });
        }
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public void bootstrapAuthenticationRequest(int i, Uri uri, UaSecurityProtocolIdentifier uaSecurityProtocolIdentifier, boolean z, Executor executor, final TelephonyManager.BootstrapAuthenticationCallback bootstrapAuthenticationCallback) {
        TelephonyManager telephonyManager = getTelephonyManager();
        if (telephonyManager != null) {
            telephonyManager.bootstrapAuthenticationRequest(i, uri, uaSecurityProtocolIdentifier, z, executor, bootstrapAuthenticationCallback);
        } else {
            executor.execute(new Runnable() { // from class: com.android.imsstack.base.TelephonyManagerProxyImpl$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    bootstrapAuthenticationCallback.onAuthenticationFailure(2);
                }
            });
        }
    }

    @Override // com.android.imsstack.base.TelephonyManagerProxy
    public Map getEmergencyNumberList() {
        TelephonyManager telephonyManager = getTelephonyManager();
        try {
            return telephonyManager != null ? telephonyManager.getEmergencyNumberList() : Collections.EMPTY_MAP;
        } catch (IllegalStateException | UnsupportedOperationException unused) {
            return Collections.EMPTY_MAP;
        }
    }

    private TelephonyManager getTelephonyManager() {
        TelephonyManager telephonyManager = this.mTelephonyManager;
        return telephonyManager != null ? telephonyManager : (TelephonyManager) this.mContext.getSystemService(TelephonyManager.class);
    }

    private static int getDataNetworkType(ServiceState serviceState) {
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(2, 1);
        if (networkRegistrationInfo != null) {
            return networkRegistrationInfo.getAccessNetworkTechnology();
        }
        return 0;
    }

    private static int getVoiceNetworkType(ServiceState serviceState) {
        NetworkRegistrationInfo networkRegistrationInfo = serviceState.getNetworkRegistrationInfo(1, 1);
        if (networkRegistrationInfo != null) {
            return networkRegistrationInfo.getAccessNetworkTechnology();
        }
        return 0;
    }
}
