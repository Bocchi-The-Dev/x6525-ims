package com.android.imsstack.test;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import com.android.imsstack.R;
import com.android.imsstack.base.ImsPrivateProperties;
import com.android.imsstack.core.carrier.CarrierInfo;
import com.android.imsstack.core.carrier.ImsCarrierResolver;
import com.android.imsstack.core.carrier.SimCarrierId;
import com.android.imsstack.enabler.aos.AosFactory;
import com.android.imsstack.enabler.aos.IAosDebug;
import com.android.imsstack.test.menu.ImsConfigMenu;
import com.android.imsstack.util.ImsUtils;
import java.util.Timer;
import java.util.TimerTask;

/* JADX INFO: loaded from: classes.dex */
public class DebugScreen extends Activity {
    private IAosDebug mAosDebug;
    private Button mButton;
    private Handler mHandler;
    private int mSlotId = -1;
    private Switch mSwitch;
    private TextView mTextView;
    private Timer mTimer;

    private static boolean isSystemKeyToConsume(int i) {
        return i == 5 || i == 6 || i == 79 || i == 85;
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        handleCreate();
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        handleResume();
    }

    @Override // android.app.Activity
    public void onPause() {
        super.onPause();
        handlePause();
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (isSystemKeyToConsume(i)) {
            return true;
        }
        return super.onKeyDown(i, keyEvent);
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyUp(int i, KeyEvent keyEvent) {
        if (isSystemKeyToConsume(i)) {
            return true;
        }
        return super.onKeyUp(i, keyEvent);
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        handlePermissionsResult(i, strArr, iArr);
    }

    private void handleCreate() {
        int intExtra = getIntent().getIntExtra("SLOT_ID", -1);
        this.mSlotId = intExtra;
        if (intExtra < 0 || ImsUtils.IS_USER) {
            showToast("Not support Debug Screen!");
            finish();
            return;
        }
        setContentView(R.xml.debug_screen);
        this.mButton = (Button) findViewById(R.id.button);
        this.mSwitch = (Switch) findViewById(R.id.enableSwitch);
        this.mTextView = (TextView) findViewById(R.id.textView);
        boolean zIsEnabledDebugScreen = isEnabledDebugScreen();
        this.mSwitch.setChecked(zIsEnabledDebugScreen);
        init(zIsEnabledDebugScreen);
        updateText(zIsEnabledDebugScreen);
        this.mButton.setOnClickListener(new View.OnClickListener() { // from class: com.android.imsstack.test.DebugScreen$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$handleCreate$0(view);
            }
        });
        this.mSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.android.imsstack.test.DebugScreen$$ExternalSyntheticLambda1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                this.f$0.restartOnSwitchChanged(compoundButton, z);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleCreate$0(View view) {
        startImsConfigMenuActivity();
    }

    private void handleResume() {
        updateText(isEnabledDebugScreen());
    }

    private void handlePause() {
        clearTimer();
    }

    private void handlePermissionsResult(int i, String[] strArr, int[] iArr) {
        this.mAosDebug.notifyPermissionsResult(i, strArr, iArr, this);
    }

    private void startImsConfigMenuActivity() {
        startActivity(new Intent(this, (Class<?>) ImsConfigMenu.class));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void restartOnSwitchChanged(CompoundButton compoundButton, boolean z) {
        ImsPrivateProperties.Persistent.setBoolean("test_debug_screen_enabled", z, this.mSlotId);
        showOrDismissNotification();
        showToast("ImsStack restarted...");
        Process.killProcess(Process.myPid());
    }

    private void updateText(boolean z) {
        String str;
        clearTimer();
        String carrierInfo = getCarrierInfo();
        if (!z) {
            str = carrierInfo + " Debug screen is disabled.\nTo use, please turn on the switch.";
        } else if (this.mAosDebug == null) {
            str = carrierInfo + " Debug screen is not available.";
        } else {
            Timer timer = new Timer();
            this.mTimer = timer;
            timer.schedule(new AnonymousClass1(), 0L, 1000L);
            return;
        }
        this.mTextView.setText(str);
    }

    /* JADX INFO: renamed from: com.android.imsstack.test.DebugScreen$1, reason: invalid class name */
    class AnonymousClass1 extends TimerTask {
        AnonymousClass1() {
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            final String debugMessage = DebugScreen.this.mAosDebug.getDebugMessage();
            DebugScreen.this.mHandler.post(new Runnable() { // from class: com.android.imsstack.test.DebugScreen$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$run$0(debugMessage);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$run$0(String str) {
            DebugScreen.this.updateTextView(str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTextView(String str) {
        TextView textView = this.mTextView;
        if (textView != null) {
            textView.setText(str);
        }
    }

    private boolean isEnabledDebugScreen() {
        return ImsPrivateProperties.Persistent.getBoolean("test_debug_screen_enabled", false, this.mSlotId);
    }

    private void init(boolean z) {
        if (z) {
            this.mHandler = new Handler(Looper.getMainLooper());
            this.mAosDebug = AosFactory.getInstance().getAosDebug(this.mSlotId);
        }
    }

    private void clearTimer() {
        Timer timer = this.mTimer;
        if (timer != null) {
            timer.cancel();
            this.mTimer = null;
        }
    }

    private void showOrDismissNotification() {
        IAosDebug iAosDebug = this.mAosDebug;
        if (iAosDebug != null) {
            iAosDebug.showOrDismissNotification(this);
        }
    }

    private String getCarrierInfo() {
        SimCarrierId carrierId = CarrierInfo.getInstance().getCarrierId(this.mSlotId);
        if (carrierId != null) {
            ImsCarrierResolver.Carrier carrierFromCarrierId = ImsCarrierResolver.getCarrierFromCarrierId(carrierId);
            return "[" + carrierFromCarrierId.getOperator() + "/" + carrierFromCarrierId.getCountry() + "]";
        }
        return "_";
    }

    private void showToast(String str) {
        Toast.makeText(this, str, 0).show();
    }
}
