package com.android.telephony.qns.wfc;

import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import android.view.ContextThemeWrapper;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts$StartActivityForResult;
import androidx.browser.customtabs.CustomTabsClient;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.browser.customtabs.CustomTabsServiceConnection;
import androidx.browser.customtabs.CustomTabsSession;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentActivity;
import com.android.telephony.qns.R;

/* JADX INFO: loaded from: classes.dex */
public class WfcActivationActivity extends FragmentActivity {
    private CustomTabsSession mCustomTabsSession;
    ProgressDialog mProgressDialog;
    CustomTabsServiceConnection mServiceConnection;
    private Handler mUiHandler;
    private WfcActivationHelper mWfcActivationHelper;
    private ActivityResultLauncher mWebviewResultsLauncher = registerForActivityResult(new ActivityResultContracts$StartActivityForResult(), new ActivityResultCallback() { // from class: com.android.telephony.qns.wfc.WfcActivationActivity$$ExternalSyntheticLambda1
        @Override // androidx.activity.result.ActivityResultCallback
        public final void onActivityResult(Object obj) {
            this.f$0.lambda$new$0((ActivityResult) obj);
        }
    });
    private boolean mSafeToUpdateUi = false;

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$0(ActivityResult activityResult) {
        if (activityResult.getResultCode() == 0) {
            Log.d("QNS-WfcActivationActivity", "Webview Activity Result CANCEL");
            finish();
        } else {
            Log.d("QNS-WfcActivationActivity", "Webview Activity Result OK");
            finish();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        createDependencies();
        createUiHandler();
        setContentView(R.layout.activity_wfc_activation);
        boolean zIsActivationFlow = WfcUtils.isActivationFlow(getIntent());
        Handler handler = this.mUiHandler;
        if (zIsActivationFlow) {
            handler.sendEmptyMessage(1);
        } else {
            handler.sendEmptyMessage(5);
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        this.mSafeToUpdateUi = true;
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        super.onPause();
        this.mSafeToUpdateUi = false;
    }

    private void createUiHandler() {
        this.mUiHandler = new Handler(new Handler.Callback() { // from class: com.android.telephony.qns.wfc.WfcActivationActivity$$ExternalSyntheticLambda0
            @Override // android.os.Handler.Callback
            public final boolean handleMessage(Message message) {
                return this.f$0.lambda$createUiHandler$1(message);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$createUiHandler$1(Message message) {
        Log.d("QNS-WfcActivationActivity", "UiHandler received: " + message);
        int i = message.what;
        if (i == 1) {
            this.mWfcActivationHelper.checkWiFi(this.mUiHandler.obtainMessage(2));
        } else if (i != 2) {
            if (i == 3) {
                showProgressDialog();
                Log.d("QNS-WfcActivationActivity", "Show progress dialog - tryEpdgConnectionOverWiFi");
                this.mWfcActivationHelper.tryEpdgConnectionOverWiFi(this.mUiHandler.obtainMessage(4), this.mWfcActivationHelper.getVowifiRegistrationTimerForVowifiActivation());
            } else if (i == 4) {
                dismissProgressDialog();
                Log.d("QNS-WfcActivationActivity", "Dismiss progress dialog - tryEpdgConnectionOverWiFi");
                if (message.arg1 == 0) {
                    Log.d("QNS-WfcActivationActivity", "VoWiFi activated");
                    setResultAndFinish(-1);
                } else {
                    this.mUiHandler.sendEmptyMessage(5);
                }
            } else if (i == 5) {
                startWebPortal();
            } else {
                Log.e("QNS-WfcActivationActivity", "UiHandler received unknown message: " + message);
                return false;
            }
        } else if (message.arg1 == 0) {
            this.mUiHandler.sendEmptyMessage(3);
        } else {
            showWiFiUnavailableDialog();
        }
        return true;
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        CustomTabsServiceConnection customTabsServiceConnection = this.mServiceConnection;
        if (customTabsServiceConnection != null) {
            unbindService(customTabsServiceConnection);
        }
        super.onDestroy();
    }

    private void startWebPortal() {
        Log.d("QNS-WfcActivationActivity", "starting web portal ..");
        if (!this.mSafeToUpdateUi) {
            Log.d("QNS-WfcActivationActivity", "Not safe to update UI. Stopping.");
            return;
        }
        String webPortalUrl = this.mWfcActivationHelper.getWebPortalUrl();
        if (TextUtils.isEmpty(webPortalUrl)) {
            Log.d("QNS-WfcActivationActivity", "No web portal url!");
        } else if (!this.mWfcActivationHelper.supportJsCallbackForVowifiPortal()) {
            startCustomTab(webPortalUrl);
        } else {
            startWebPortalActivity();
        }
    }

    private void startCustomTab(final String str) {
        this.mServiceConnection = new CustomTabsServiceConnection() { // from class: com.android.telephony.qns.wfc.WfcActivationActivity.1
            @Override // androidx.browser.customtabs.CustomTabsServiceConnection
            public void onCustomTabsServiceConnected(ComponentName componentName, CustomTabsClient customTabsClient) {
                customTabsClient.warmup(0L);
                WfcActivationActivity.this.mCustomTabsSession = customTabsClient.newSession(null);
                WfcActivationActivity.this.mCustomTabsSession.mayLaunchUrl(Uri.parse(str), null, null);
            }

            @Override // android.content.ServiceConnection
            public void onServiceDisconnected(ComponentName componentName) {
                WfcActivationActivity.this.mCustomTabsSession = null;
            }
        };
        CustomTabsClient.bindCustomTabsService(this, getResources().getString(R.string.custom_tabs_service_package_name), this.mServiceConnection);
        new CustomTabsIntent.Builder(this.mCustomTabsSession).build().launchUrl(this, Uri.parse(str));
        if (WfcUtils.isActivationFlow(getIntent())) {
            setResultAndFinish(0);
        } else {
            setResultAndFinish(-1);
        }
    }

    private void startWebPortalActivity() {
        ComponentName componentNameUnflattenFromString = ComponentName.unflattenFromString(getResources().getString(R.string.webview_component));
        String webPortalUrl = this.mWfcActivationHelper.getWebPortalUrl();
        Log.d("QNS-WfcActivationActivity", "startWebPortalActivity componentName: " + componentNameUnflattenFromString);
        Intent intent = new Intent();
        intent.setComponent(componentNameUnflattenFromString);
        intent.putExtra("EXTRA_URL", webPortalUrl);
        this.mWebviewResultsLauncher.launch(intent);
    }

    private void showProgressDialog() {
        if (this.mSafeToUpdateUi) {
            ProgressDialog progressDialog = this.mProgressDialog;
            if (progressDialog == null || !progressDialog.isShowing()) {
                ProgressDialog progressDialog2 = new ProgressDialog(new ContextThemeWrapper(this, android.R.style.Theme.DeviceDefault.Light.Dialog));
                this.mProgressDialog = progressDialog2;
                progressDialog2.setCancelable(false);
                this.mProgressDialog.setCanceledOnTouchOutside(false);
                this.mProgressDialog.setMessage(getText(R.string.progress_text));
                this.mProgressDialog.show();
                getWindow().addFlags(128);
            }
        }
    }

    private void dismissProgressDialog() {
        ProgressDialog progressDialog;
        if (this.mSafeToUpdateUi && (progressDialog = this.mProgressDialog) != null) {
            progressDialog.dismiss();
            this.mProgressDialog = null;
            getWindow().clearFlags(128);
        }
    }

    private void showWiFiUnavailableDialog() {
        if (this.mSafeToUpdateUi) {
            AlertDialogFragment.newInstance(R.string.connect_to_wifi_or_web_portal_title, R.string.connect_to_wifi_or_web_portal_message).show(getSupportFragmentManager(), "Wifi_unavailable_dialog");
        }
    }

    public class AlertDialogFragment extends DialogFragment {
        public static AlertDialogFragment newInstance(int i, int i2) {
            AlertDialogFragment alertDialogFragment = new AlertDialogFragment();
            alertDialogFragment.setCancelable(false);
            Bundle bundle = new Bundle();
            bundle.putInt("TITLE_KEY", i);
            bundle.putInt("MESSAGE_KEY", i2);
            alertDialogFragment.setArguments(bundle);
            return alertDialogFragment;
        }

        @Override // androidx.fragment.app.DialogFragment
        public Dialog onCreateDialog(Bundle bundle) {
            Bundle arguments = getArguments();
            int i = arguments.getInt("TITLE_KEY");
            int i2 = arguments.getInt("MESSAGE_KEY");
            final WfcActivationActivity wfcActivationActivity = (WfcActivationActivity) getActivity();
            return new AlertDialog.Builder(new ContextThemeWrapper(getActivity(), android.R.style.Theme.DeviceDefault.Light.Dialog)).setTitle(i).setMessage(i2).setPositiveButton(R.string.button_setup_web_portal, new DialogInterface.OnClickListener() { // from class: com.android.telephony.qns.wfc.WfcActivationActivity$AlertDialogFragment$$ExternalSyntheticLambda0
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i3) {
                    wfcActivationActivity.mUiHandler.sendEmptyMessage(5);
                }
            }).setNegativeButton(R.string.button_turn_on_wifi, new DialogInterface.OnClickListener() { // from class: com.android.telephony.qns.wfc.WfcActivationActivity$AlertDialogFragment$$ExternalSyntheticLambda1
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i3) {
                    WfcActivationActivity.AlertDialogFragment.m179$r8$lambda$efR2VlIQw10S8CHpyVC3t4i7xg(wfcActivationActivity, dialogInterface, i3);
                }
            }).create();
        }

        /* JADX INFO: renamed from: $r8$lambda$efR2VlIQw10S-8CHpyVC3t4i7xg, reason: not valid java name */
        public static /* synthetic */ void m179$r8$lambda$efR2VlIQw10S8CHpyVC3t4i7xg(WfcActivationActivity wfcActivationActivity, DialogInterface dialogInterface, int i) {
            wfcActivationActivity.startActivity(new Intent("android.settings.WIFI_SETTINGS"));
            wfcActivationActivity.setResultAndFinish(0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setResultAndFinish(int i) {
        setResult(i);
        finish();
    }

    private void createDependencies() {
        int subId = WfcUtils.getSubId(getIntent());
        if (WfcUtils.getWfcActivationHelper() != null) {
            this.mWfcActivationHelper = WfcUtils.getWfcActivationHelper();
            Log.v("QNS-WfcActivationActivity", "WfcActivationHelper injected: " + this.mWfcActivationHelper);
        } else {
            this.mWfcActivationHelper = new WfcActivationHelper(this, subId);
        }
        if (WfcUtils.getWebviewResultLauncher() != null) {
            this.mWebviewResultsLauncher = WfcUtils.getWebviewResultLauncher();
            Log.v("QNS-WfcActivationActivity", "getWebviewResultLauncher injected: " + this.mWebviewResultsLauncher);
        }
    }
}
