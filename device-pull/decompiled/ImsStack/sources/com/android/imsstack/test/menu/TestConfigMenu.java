package com.android.imsstack.test.menu;

import android.content.Intent;
import android.os.Bundle;
import android.os.Process;
import android.preference.CheckBoxPreference;
import android.preference.EditTextPreference;
import android.preference.ListPreference;
import android.preference.Preference;
import android.view.Window;
import android.widget.Toast;
import com.android.imsstack.R;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.ImsPrivateProperties;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.enabler.aos.AosFactory;
import com.android.imsstack.enabler.aos.IAosInfo;
import com.android.imsstack.test.DebugScreen;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.ImsUtils;

/* JADX INFO: loaded from: classes.dex */
public class TestConfigMenu extends AppCompatActivity {
    private ListPreference mClearTestConfig;
    private CheckBoxPreference mCrossSimEnabled;
    private CheckBoxPreference mDebugEnabled;
    private ListPreference mDebugScreen;
    private EditTextPreference mHomeDomainName;
    private EditTextPreference mImpi;
    private EditTextPreference mImpu;
    private ListPreference mImsDeregister;
    private CheckBoxPreference mImsDisabled;
    private EditTextPreference mLogOptions;
    private EditTextPreference mNrDuplexMode;
    private EditTextPreference mPcscfAddress;
    private ListPreference mRestartImsStack;
    private CheckBoxPreference mSimulatedImsHal;
    private int mSlotId = 0;
    private CheckBoxPreference mTestModeEnabled;
    private EditTextPreference mUaString;
    private CheckBoxPreference mUsePredefinedUaString;
    private CheckBoxPreference mWifiTestEnabled;

    @Override // com.android.imsstack.test.menu.AppCompatActivity, android.preference.PreferenceActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (ImsUtils.IS_USER) {
            finish();
            return;
        }
        ImsLog.d("");
        Window window = getWindow();
        if (window != null) {
            window.setAttributes(window.getAttributes());
        }
        this.mSlotId = getIntent().getIntExtra("SLOT_ID", -1);
        addPreferencesFromResource(R.xml.test_config_menu);
        initPreferences();
    }

    private void initPreferences() {
        CheckBoxPreference checkBoxPreference = (CheckBoxPreference) findPreference("test_ims_disabled");
        this.mImsDisabled = checkBoxPreference;
        if (checkBoxPreference != null) {
            this.mImsDisabled.setChecked(ImsPrivateProperties.Persistent.getBoolean("test_ims_disabled", this.mSlotId));
            this.mImsDisabled.setOnPreferenceChangeListener(new CheckBoxItemChangeListener());
        }
        CheckBoxPreference checkBoxPreference2 = (CheckBoxPreference) findPreference("test_debug_enabled");
        this.mDebugEnabled = checkBoxPreference2;
        if (checkBoxPreference2 != null) {
            this.mDebugEnabled.setChecked(ImsPrivateProperties.Persistent.getBoolean("test_debug_enabled", this.mSlotId));
            this.mDebugEnabled.setOnPreferenceChangeListener(new CheckBoxItemChangeListener());
        }
        CheckBoxPreference checkBoxPreference3 = (CheckBoxPreference) findPreference("test_testmode_enabled");
        this.mTestModeEnabled = checkBoxPreference3;
        if (checkBoxPreference3 != null) {
            this.mTestModeEnabled.setChecked(ImsPrivateProperties.Persistent.getBoolean("test_testmode_enabled", this.mSlotId));
            this.mTestModeEnabled.setOnPreferenceChangeListener(new CheckBoxItemChangeListener());
        }
        CheckBoxPreference checkBoxPreference4 = (CheckBoxPreference) findPreference("test_wifi_test_enabled");
        this.mWifiTestEnabled = checkBoxPreference4;
        if (checkBoxPreference4 != null) {
            this.mWifiTestEnabled.setChecked(ImsPrivateProperties.Persistent.getInt("wifi_test", 0, this.mSlotId) == 1);
            this.mWifiTestEnabled.setOnPreferenceChangeListener(new CheckBoxItemChangeListener());
        }
        CheckBoxPreference checkBoxPreference5 = (CheckBoxPreference) findPreference("test_simulated_ims_hal");
        this.mSimulatedImsHal = checkBoxPreference5;
        if (checkBoxPreference5 != null) {
            this.mSimulatedImsHal.setChecked(ImsPrivateProperties.Persistent.getBoolean("test_simulated_ims_hal", false, this.mSlotId));
            this.mSimulatedImsHal.setOnPreferenceChangeListener(new CheckBoxItemChangeListener());
        }
        CheckBoxPreference checkBoxPreference6 = (CheckBoxPreference) findPreference("test_cross_sim_enabled");
        this.mCrossSimEnabled = checkBoxPreference6;
        if (checkBoxPreference6 != null) {
            SystemServiceProxy.ImsMmTelManagerProxy imsMmTelManagerProxy = getImsMmTelManagerProxy();
            this.mCrossSimEnabled.setChecked(imsMmTelManagerProxy != null ? imsMmTelManagerProxy.isCrossSimCallingEnabled() : false);
            this.mCrossSimEnabled.setOnPreferenceChangeListener(new CheckBoxItemChangeListener());
        }
        EditTextPreference editTextPreference = (EditTextPreference) findPreference("subscriber_home_domain_name");
        this.mHomeDomainName = editTextPreference;
        if (editTextPreference != null) {
            String str = ImsPrivateProperties.Persistent.get("config_home_domain_name", this.mSlotId);
            this.mHomeDomainName.setText(str);
            this.mHomeDomainName.setSummary(str);
            this.mHomeDomainName.setOnPreferenceChangeListener(new EditTextItemChangeListener());
        }
        EditTextPreference editTextPreference2 = (EditTextPreference) findPreference("subscriber_impi");
        this.mImpi = editTextPreference2;
        if (editTextPreference2 != null) {
            String str2 = ImsPrivateProperties.Persistent.get("config_impi", this.mSlotId);
            this.mImpi.setText(str2);
            this.mImpi.setSummary(str2);
            this.mImpi.setOnPreferenceChangeListener(new EditTextItemChangeListener());
        }
        EditTextPreference editTextPreference3 = (EditTextPreference) findPreference("subscriber_impu");
        this.mImpu = editTextPreference3;
        if (editTextPreference3 != null) {
            String str3 = ImsPrivateProperties.Persistent.get("config_impu_list", this.mSlotId);
            this.mImpu.setText(str3);
            this.mImpu.setSummary(str3);
            this.mImpu.setOnPreferenceChangeListener(new EditTextItemChangeListener());
        }
        EditTextPreference editTextPreference4 = (EditTextPreference) findPreference("test_pcscf_address");
        this.mPcscfAddress = editTextPreference4;
        if (editTextPreference4 != null) {
            String str4 = ImsPrivateProperties.Persistent.get("config_pcscf_address_list", this.mSlotId);
            this.mPcscfAddress.setText(str4);
            this.mPcscfAddress.setSummary(str4);
            this.mPcscfAddress.setOnPreferenceChangeListener(new EditTextItemChangeListener());
        }
        CheckBoxPreference checkBoxPreference7 = (CheckBoxPreference) findPreference("user_agent_use_predefined_ua_string");
        this.mUsePredefinedUaString = checkBoxPreference7;
        if (checkBoxPreference7 != null) {
            this.mUsePredefinedUaString.setChecked(ImsPrivateProperties.Persistent.getBoolean("use_predefined_ua_string", this.mSlotId));
            this.mUsePredefinedUaString.setOnPreferenceChangeListener(new CheckBoxItemChangeListener());
        }
        EditTextPreference editTextPreference5 = (EditTextPreference) findPreference("user_agent_ua_string");
        this.mUaString = editTextPreference5;
        if (editTextPreference5 != null) {
            String str5 = ImsPrivateProperties.Persistent.get("config_ua_string", this.mSlotId);
            this.mUaString.setText(str5);
            this.mUaString.setSummary(str5);
            this.mUaString.setOnPreferenceChangeListener(new EditTextItemChangeListener());
        }
        EditTextPreference editTextPreference6 = (EditTextPreference) findPreference("nr_duplex_mode");
        this.mNrDuplexMode = editTextPreference6;
        if (editTextPreference6 != null) {
            String str6 = ImsPrivateProperties.Persistent.get("config_nr_duplex_mode", this.mSlotId);
            this.mNrDuplexMode.setText(str6);
            this.mNrDuplexMode.setSummary(str6);
            this.mNrDuplexMode.setOnPreferenceChangeListener(new EditTextItemChangeListener());
        }
        ListPreference listPreference = (ListPreference) findPreference("test_ims_deregister");
        this.mImsDeregister = listPreference;
        if (listPreference != null) {
            String str7 = ImsPrivateProperties.Persistent.get("test_ims_deregister", "NO", this.mSlotId);
            this.mImsDeregister.setValue(str7);
            this.mImsDeregister.setSummary(getImsDeregisterSummary(str7));
            this.mImsDeregister.setOnPreferenceChangeListener(new ListItemChangeListener());
        }
        EditTextPreference editTextPreference7 = (EditTextPreference) findPreference("test_log_options");
        this.mLogOptions = editTextPreference7;
        if (editTextPreference7 != null) {
            String str8 = ImsPrivateProperties.Persistent.get("test_log_options", "0x0001000F", this.mSlotId);
            this.mLogOptions.setText(str8);
            this.mLogOptions.setSummary(str8);
            this.mLogOptions.setOnPreferenceChangeListener(new EditTextItemChangeListener());
        }
        ListPreference listPreference2 = (ListPreference) findPreference("test_restart_imsstack");
        this.mRestartImsStack = listPreference2;
        if (listPreference2 != null) {
            listPreference2.setValue("");
            this.mRestartImsStack.setOnPreferenceChangeListener(new ListItemChangeListener());
        }
        ListPreference listPreference3 = (ListPreference) findPreference("test_clear_config");
        this.mClearTestConfig = listPreference3;
        if (listPreference3 != null) {
            listPreference3.setValue("");
            this.mClearTestConfig.setOnPreferenceChangeListener(new ListItemChangeListener());
        }
        ListPreference listPreference4 = (ListPreference) findPreference("test_debug_screen");
        this.mDebugScreen = listPreference4;
        if (listPreference4 != null) {
            listPreference4.setValue("");
            this.mDebugScreen.setOnPreferenceChangeListener(new ListItemChangeListener());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public SystemServiceProxy.ImsMmTelManagerProxy getImsMmTelManagerProxy() {
        return ((SystemServiceProxy.ImsManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.ImsManagerProxy.class)).getImsMmTelManagerProxy(MSimUtils.getSubId(this.mSlotId));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getImsDeregisterSummary(String str) {
        if ("YES".equals(str)) {
            return "YES : The IMS service is blocked";
        }
        return "NO : The IMS service is unblocked";
    }

    final class CheckBoxItemChangeListener implements Preference.OnPreferenceChangeListener {
        private CheckBoxItemChangeListener() {
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.preference.Preference.OnPreferenceChangeListener
        public boolean onPreferenceChange(Preference preference, Object obj) {
            boolean zBooleanValue = Boolean.valueOf(obj.toString()).booleanValue();
            String key = preference.getKey();
            key.hashCode();
            String str = "test_debug_enabled";
            boolean z = false;
            switch (key) {
                case "test_cross_sim_enabled":
                    SystemServiceProxy.ImsMmTelManagerProxy imsMmTelManagerProxy = TestConfigMenu.this.getImsMmTelManagerProxy();
                    if (imsMmTelManagerProxy != null) {
                        imsMmTelManagerProxy.setCrossSimCallingEnabled(zBooleanValue);
                    }
                    str = null;
                    break;
                case "test_testmode_enabled":
                    str = "test_testmode_enabled";
                    break;
                case "test_simulated_ims_hal":
                    str = "test_simulated_ims_hal";
                    break;
                case "test_ims_disabled":
                    str = "test_ims_disabled";
                    break;
                case "test_wifi_test_enabled":
                    str = "wifi_test";
                    z = true;
                    break;
                case "test_debug_enabled":
                    break;
                case "user_agent_use_predefined_ua_string":
                    str = "use_predefined_ua_string";
                    break;
                default:
                    str = null;
                    break;
            }
            if (str != null) {
                ImsLog.d(TestConfigMenu.this.mSlotId, "TestConfig: " + preference.getKey() + "=" + zBooleanValue);
                TestConfigMenu testConfigMenu = TestConfigMenu.this;
                if (z) {
                    ImsPrivateProperties.Persistent.setInt(str, zBooleanValue ? 1 : 0, testConfigMenu.mSlotId);
                } else {
                    ImsPrivateProperties.Persistent.setBoolean(str, zBooleanValue, testConfigMenu.mSlotId);
                }
            }
            return true;
        }
    }

    final class EditTextItemChangeListener implements Preference.OnPreferenceChangeListener {
        private EditTextItemChangeListener() {
        }

        @Override // android.preference.Preference.OnPreferenceChangeListener
        public boolean onPreferenceChange(Preference preference, Object obj) {
            String string = obj.toString();
            String key = preference.getKey();
            key.hashCode();
            String str = "test_log_options";
            switch (key) {
                case "test_log_options":
                    if (string != null && !string.startsWith("0x")) {
                        string = "0x".concat(string);
                    }
                    if (ImsUtils.hexStringToInt(string) < 0 || string.length() > 10) {
                        ImsLog.d(TestConfigMenu.this.mSlotId, "TestConfig: invalid log-options - " + string);
                        return false;
                    }
                    break;
                case "test_pcscf_address":
                    str = "config_pcscf_address_list";
                    break;
                case "subscriber_impi":
                    str = "config_impi";
                    break;
                case "subscriber_impu":
                    str = "config_impu_list";
                    break;
                case "subscriber_home_domain_name":
                    str = "config_home_domain_name";
                    break;
                case "nr_duplex_mode":
                    str = "config_nr_duplex_mode";
                    break;
                case "user_agent_ua_string":
                    str = "config_ua_string";
                    break;
                default:
                    str = null;
                    break;
            }
            if (str != null) {
                ImsLog.d(TestConfigMenu.this.mSlotId, "TestConfig: " + preference.getKey() + "=" + string);
                ImsPrivateProperties.Persistent.set(str, string, TestConfigMenu.this.mSlotId);
                preference.setSummary(string);
            }
            return true;
        }
    }

    final class ListItemChangeListener implements Preference.OnPreferenceChangeListener {
        private ListItemChangeListener() {
        }

        @Override // android.preference.Preference.OnPreferenceChangeListener
        public boolean onPreferenceChange(Preference preference, Object obj) {
            String string = obj.toString();
            if ("test_restart_imsstack".equals(preference.getKey())) {
                if (!"1".equals(string)) {
                    return true;
                }
                ImsLog.d(TestConfigMenu.this.mSlotId, "TestConfig: restart ImsStack.");
                Toast.makeText(TestConfigMenu.this, "ImsStack restarted...", 0).show();
                Process.killProcess(Process.myPid());
                return true;
            }
            if ("test_clear_config".equals(preference.getKey())) {
                if (!"1".equals(string)) {
                    return true;
                }
                ImsPrivateProperties.Persistent.removeTestProperties(TestConfigMenu.this.mSlotId);
                ImsLog.d(TestConfigMenu.this.mSlotId, "TestConfig: test config cleared.");
                return true;
            }
            if ("test_debug_screen".equals(preference.getKey())) {
                if (!"1".equals(string)) {
                    return true;
                }
                Intent intent = new Intent(AppContext.getInstance(), (Class<?>) DebugScreen.class);
                intent.setFlags(67108864);
                intent.putExtra("SLOT_ID", TestConfigMenu.this.mSlotId);
                TestConfigMenu.this.startActivity(intent);
                return true;
            }
            if (!"test_ims_deregister".equals(preference.getKey())) {
                return true;
            }
            ImsLog.d(TestConfigMenu.this.mSlotId, "TestConfig: " + preference.getKey() + "=" + string);
            ImsPrivateProperties.Persistent.set("test_ims_deregister", string, TestConfigMenu.this.mSlotId);
            preference.setSummary(TestConfigMenu.this.getImsDeregisterSummary(string));
            IAosInfo aosInfo = AosFactory.getInstance().getAosInfo(TestConfigMenu.this.mSlotId);
            if (aosInfo == null) {
                return true;
            }
            if ("YES".equals(string)) {
                aosInfo.notifyServiceSetting(IAosInfo.ServiceSetting.OFF, -1);
                Toast.makeText(TestConfigMenu.this, "Send IMS deregister message!", 0).show();
                return true;
            }
            aosInfo.notifyServiceSetting(IAosInfo.ServiceSetting.ON, -1);
            return true;
        }
    }
}
