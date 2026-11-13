package com.spreadtrum.ims.acs;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Parcelable;
import com.android.ims.internal.ContactId;
import com.android.unisoc.telephony.RadioInteractorListener;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public final class AcsProvisioningMsisdnInput {
    static final String EXTRA_MSISDN = "msisdn";
    private static volatile AcsProvisioningMsisdnInput sInstance;
    private ContactId mMsisdn;

    private AcsProvisioningMsisdnInput() {
    }

    protected ContactId getMsisdn() {
        return this.mMsisdn;
    }

    public static AcsProvisioningMsisdnInput getInstance() {
        AcsProvisioningMsisdnInput acsProvisioningMsisdnInput;
        if (sInstance != null) {
            return sInstance;
        }
        synchronized (AcsProvisioningMsisdnInput.class) {
            if (sInstance == null) {
                sInstance = new AcsProvisioningMsisdnInput();
            }
            acsProvisioningMsisdnInput = sInstance;
        }
        return acsProvisioningMsisdnInput;
    }

    protected ContactId displayPopupAndWaitResponse(Context context, ContactId msisdn) {
        Intent intent = new Intent().setComponent(new ComponentName("com.unisoc.phone", "com.unisoc.phone.acs.AcsProvisioningAlertDialog")).putExtra(EXTRA_MSISDN, (Parcelable) msisdn).setFlags(RadioInteractorListener.LISTEN_UNSOL_EXCEPTION_EVENT);
        context.startActivity(intent);
        try {
            synchronized (sInstance) {
                super.wait();
            }
        } catch (InterruptedException e) {
        }
        return this.mMsisdn;
    }

    public void responseReceived(ContactId contact) {
        synchronized (sInstance) {
            this.mMsisdn = contact;
            super.notify();
        }
    }
}
