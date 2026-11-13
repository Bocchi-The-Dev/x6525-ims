package com.android.imsstack.core.agents;

import android.content.Context;
import android.net.Uri;
import android.telephony.TelephonyManager;
import android.telephony.gba.UaSecurityProtocolIdentifier;
import android.text.TextUtils;
import android.util.Base64;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.util.ImsLog;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/* JADX INFO: loaded from: classes.dex */
public class GbaAgent implements GbaInterface {
    private ExecutorService mExecutorService = null;
    private final int mSlotId;

    public GbaAgent(int i) {
        this.mSlotId = i;
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void init(Context context) {
        ImsLog.d(this, this.mSlotId, "init");
    }

    @Override // com.android.imsstack.core.agents.IAgent
    public void cleanup() {
        ImsLog.d(this, this.mSlotId, "clean up");
        ExecutorService executorService = this.mExecutorService;
        if (executorService != null) {
            executorService.shutdown();
            this.mExecutorService = null;
        }
    }

    @Override // com.android.imsstack.core.agents.GbaInterface
    public GbaInterface.GbaCredentials getGbaKey(int i, int i2, boolean z, String str, String str2, boolean z2, int i3) {
        ImsLog.d(this, this.mSlotId, "appType: " + i + ", gbaMode: " + i2 + ", isTls: " + z + ", nafFqdn: " + str + ", protocol: " + str2 + ", forceBootStrapping: " + z2 + ", timeoutSeconds: " + i3);
        try {
            return (GbaInterface.GbaCredentials) requestTelephonyGbaAuthentication(i, getNafUri(i2, z, str), str2, z2).get(i3, TimeUnit.SECONDS);
        } catch (IllegalArgumentException unused) {
            ImsLog.e(this, this.mSlotId, "IllegalArgumentException: securityProtocol is not supported");
            return new GbaInterface.GbaCredentials(1003);
        } catch (InterruptedException unused2) {
            ImsLog.e(this, this.mSlotId, "InterruptedException");
            return new GbaInterface.GbaCredentials(1006);
        } catch (CancellationException unused3) {
            ImsLog.e(this, this.mSlotId, "CancellationException");
            return new GbaInterface.GbaCredentials(1004);
        } catch (ExecutionException unused4) {
            ImsLog.e(this, this.mSlotId, "ExecutionException");
            return new GbaInterface.GbaCredentials(1005);
        } catch (TimeoutException unused5) {
            ImsLog.e(this, this.mSlotId, "TimeoutException");
            return new GbaInterface.GbaCredentials(1002);
        }
    }

    private CompletableFuture requestTelephonyGbaAuthentication(int i, Uri uri, String str, boolean z) {
        UaSecurityProtocolIdentifier.Builder protocol = new UaSecurityProtocolIdentifier.Builder().setOrg(1).setProtocol(!TextUtils.isEmpty(str) ? 65536 : 2);
        if (!TextUtils.isEmpty(str)) {
            protocol.setTlsCipherSuite(UaCipherSuite.getInstance().getCipherSuiteValue(str));
        }
        final CompletableFuture completableFuture = new CompletableFuture();
        AppContext.getTelephonyManagerProxy(MSimUtils.getSubId(this.mSlotId)).bootstrapAuthenticationRequest(i, uri, protocol.build(), z, getExecutor(), new TelephonyManager.BootstrapAuthenticationCallback() { // from class: com.android.imsstack.core.agents.GbaAgent.1
            public void onKeysAvailable(byte[] bArr, String str2) {
                if (bArr == null || TextUtils.isEmpty(str2)) {
                    ImsLog.e(this, GbaAgent.this.mSlotId, "onKeysAvailable with wrong value");
                    completableFuture.complete(new GbaInterface.GbaCredentials(1001));
                } else {
                    completableFuture.complete(new GbaInterface.GbaCredentials(str2, Base64.encodeToString(bArr, 2)));
                }
            }

            public void onAuthenticationFailure(int i2) {
                ImsLog.e(this, GbaAgent.this.mSlotId, "onAuthenticationFailure: " + i2);
                completableFuture.complete(new GbaInterface.GbaCredentials(i2));
            }
        });
        return completableFuture;
    }

    private ExecutorService getExecutor() {
        if (this.mExecutorService == null) {
            this.mExecutorService = Executors.newSingleThreadExecutor();
        }
        return this.mExecutorService;
    }

    private Uri getNafUri(int i, boolean z, String str) {
        String str2;
        if (i == 2) {
            str2 = "3GPP-bootstrapping-uicc";
        } else if (i == 3) {
            str2 = "3GPP-bootstrapping-digest";
        } else {
            str2 = "3GPP-bootstrapping";
        }
        return new Uri.Builder().scheme(z ? "https" : "http").encodedAuthority(str2 + "@" + str).build();
    }
}
