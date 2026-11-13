package com.android.imsstack.test.menu;

import android.os.Bundle;
import android.os.PersistableBundle;
import android.preference.EditTextPreference;
import android.preference.ListPreference;
import android.preference.Preference;
import android.text.TextUtils;
import android.util.SparseArray;
import android.view.Window;
import com.android.imsstack.R;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.ImsPrivateProperties;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.core.config.CarrierConfig;
import com.android.imsstack.core.config.ConfigXmlUtils;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.ImsUtils;
import com.android.imsstack.util.Log;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

/* JADX INFO: loaded from: classes.dex */
public class CarrierConfigMenu extends AppCompatActivity {
    private ListPreference mClearTestConfig;
    private ListPreference mTestCarrierId;
    private PersistableBundle mTestConfig;
    private EditTextPreference mTestEnteredCarrierId;
    private EditTextPreference mTestSpecificCarrierId;
    private ListPreference mVoLteProvisioning;
    private static final Map KEY_LIST_PREFERENCES = Map.ofEntries(Map.entry(0, "config_boolean_items"), Map.entry(1, "config_int_items"), Map.entry(2, "config_string_items"), Map.entry(3, "config_int_array_items"), Map.entry(4, "config_string_array_items"), Map.entry(5, "assets_config_boolean_items"), Map.entry(6, "assets_config_int_items"), Map.entry(7, "assets_config_string_items"), Map.entry(8, "assets_config_int_array_items"), Map.entry(9, "assets_config_string_array_items"));
    private static final Map KEY_EDIT_TEXT_PREFERENCES = Map.ofEntries(Map.entry(0, "config_boolean_value"), Map.entry(1, "config_int_value"), Map.entry(2, "config_string_value"), Map.entry(3, "config_int_array_value"), Map.entry(4, "config_string_array_value"), Map.entry(5, "assets_config_boolean_value"), Map.entry(6, "assets_config_int_value"), Map.entry(7, "assets_config_string_value"), Map.entry(8, "assets_config_int_array_value"), Map.entry(9, "assets_config_string_array_value"));
    private static final Map KEY_BUNDLE_KEY_LIST_PREFERENCES = Map.of(0, "config_bundle_keys", 1, "assets_config_bundle_keys");
    private static final Map KEY_BUNDLE_LIST_PREFERENCES = Map.of(0, "config_bundle_items", 1, "assets_config_bundle_items");
    private static final Map KEY_BUNDLE_EDIT_TEXT_PREFERENCES = Map.of(0, "config_bundle_value", 1, "assets_config_bundle_value");
    private static final List ASSETS_BUNDLE_KEYS = Arrays.asList("ims.extra_reg_err_bundle", "ims.notify_terminated_for_init_reg_bundle", "ims.pcscf_recovery_conditions_bundle", "ims.reg_err_code_with_ra_time_bundle", "ims.reg_retry_interval_bundle", "ims.sub_err_code_for_init_reg_bundle", "ims.sub_err_code_for_terminated_bundle", "imswfc.wfc_err_message_bundle");
    private static final Map BUNDLE_ITEMS_MAP = Map.ofEntries(Map.entry("imsvoice.audio_codec_capability_payload_types_bundle", Arrays.asList("imsvoice.evs_payload_type_int_array", "imsvoice.amrwb_payload_type_int_array", "imsvoice.amrnb_payload_type_int_array", "imsvoice.dtmfwb_payload_type_int_array", "imsvoice.dtmfnb_payload_type_int_array")), Map.entry("imsvt.video_codec_capability_payload_types_bundle", Arrays.asList("imsvt.hevc_payload_type_int_array", "imsvt.h264_payload_type_int_array")), Map.entry("imsrtt.text_codec_capability_payload_types_bundle", Arrays.asList("imsrtt.t140_payload_type_int", "imsrtt.red_payload_type_int")), Map.entry("imsvoice.evs_payload_description_bundle", Arrays.asList("imsvoice.evs_codec_attribute_bandwidth_int", "imsvoice.evs_codec_attribute_bitrate_int_array", "imsvoice.evs_codec_attribute_ch_aw_recv_int", "imsvoice.evs_codec_attribute_hf_only_int", "imsvoice.evs_codec_attribute_dtx_bool", "imsvoice.evs_codec_attribute_dtx_recv_bool", "imsvoice.evs_codec_attribute_mode_switch_int", "imsvoice.codec_attribute_cmr_int", "imsvoice.evs_codec_attribute_channels_int", "imsvoice.codec_attribute_mode_change_period_int", "imsvoice.codec_attribute_mode_change_capability_int", "imsvoice.codec_attribute_mode_change_neighbor_int")), Map.entry("imsvoice.amrwb_payload_description_bundle", Arrays.asList("imsvoice.amr_codec_attribute_payload_format_int", "imsvoice.amr_codec_attribute_modeset_int_array", "imsvoice.codec_attribute_mode_change_period_int", "imsvoice.codec_attribute_mode_change_capability_int", "imsvoice.codec_attribute_mode_change_neighbor_int")), Map.entry("imsvoice.amrnb_payload_description_bundle", Arrays.asList("imsvoice.amr_codec_attribute_payload_format_int", "imsvoice.amr_codec_attribute_modeset_int_array", "imsvoice.codec_attribute_mode_change_period_int", "imsvoice.codec_attribute_mode_change_capability_int", "imsvoice.codec_attribute_mode_change_neighbor_int")), Map.entry("imsvt.h264_payload_description_bundle", Arrays.asList("imsvt.h264_video_codec_attribute_profile_level_id_string", "imsvt.video_codec_attribute_packetization_mode_int", "imsvt.video_codec_attribute_frame_rate_int", "imsvt.video_codec_attribute_resolution_int_array")), Map.entry("imsvt.hevc_payload_description_bundle", Arrays.asList("imsvt.video_codec_attribute_packetization_mode_int", "imsvt.video_codec_attribute_frame_rate_int", "imsvt.video_codec_attribute_resolution_int_array", "imsvt.hevc_sprop_parameter_sets_string", "imsvt.hevc_profile_int", "imsvt.hevc_level_int")), Map.entry("ims.extra_reg_err_bundle", Arrays.asList("ims.extra_reg_err_code_as_failure_in_roaming_for_update_bool", "ims.extra_reg_err_code_for_update_int_array", "ims.extra_reg_err_code_int_array", "ims.extra_reg_err_final_type_int", "ims.extra_reg_err_max_cnt_int", "ims.extra_reg_err_pcscfs_repeated_cnt_for_eps_5gs_only_attached_int", "ims.extra_reg_err_pcscfs_repeated_cnt_for_lte_combined_attached_int", "ims.extra_reg_err_policy_int", "ims.extra_reg_err_retry_cnt_shared_for_reg_and_sub_bool", "ims.extra_reg_err_wait_time_sec_int_array")), Map.entry("ims.notify_terminated_for_init_reg_bundle", Arrays.asList("ims.notify_terminated_for_init_reg_used_event_int_array", "ims.notify_terminated_for_init_reg_used_event_with_wait_time_int_array", "ims.notify_terminated_for_init_reg_with_wait_time_int")), Map.entry("ims.pcscf_recovery_conditions_bundle", Arrays.asList("ims.pcscf_recovery_max_cnt_int", "ims.pcscf_recovery_wait_time_sec_int", "ims.pcscf_recovery_base_time_sec_int", "ims.pcscf_recovery_max_time_sec_int")), Map.entry("ims.reg_err_code_with_ra_time_bundle", Arrays.asList("ims.reg_err_code_with_ra_time_for_update_int_array", "ims.reg_err_code_with_ra_time_int_array", "ims.reg_err_code_with_ra_time_only_defined_bool")), Map.entry("ims.reg_retry_interval_bundle", Arrays.asList("ims.reg_retry_interval_random_upper_value_sec_int_array", "ims.reg_retry_interval_sec_int_array", "ims.reg_retry_interval_used_for_sub_bool")), Map.entry("ims.sub_err_code_for_init_reg_bundle", Arrays.asList("ims.sub_err_code_for_init_reg_int_array", "ims.sub_err_code_for_init_reg_with_retry_max_cnt_int")), Map.entry("ims.sub_err_code_for_terminated_bundle", Arrays.asList("ims.sub_err_code_for_terminated_int_array", "ims.sub_err_code_for_terminated_with_retry_max_cnt_int")), Map.entry("imswfc.wfc_err_message_bundle", Arrays.asList("imswfc.wfc_err_reg_403_string", "imswfc.wfc_err_reg_500_string", "imswfc.wfc_err_not_supported_country_string", "imswfc.wfc_err_sub_403_string", "imswfc.wfc_err_notify_terminated_string", "imswfc.wfc_err_other_failures_string")));
    private static final List KEYS_OF_VALUE_USED_AS_BUNDLE_KEY = List.of("imsvoice.evs_payload_type_int_array", "imsvoice.amrwb_payload_type_int_array", "imsvoice.amrnb_payload_type_int_array", "imsvt.hevc_payload_type_int_array", "imsvt.h264_payload_type_int_array");
    private static SparseArray sConfigKeys = null;
    private int mSlotId = 0;
    private final SparseArray mConfigItems = new SparseArray(10);
    private final SparseArray mConfigValues = new SparseArray(10);
    private final SparseArray mConfigBundleKeys = new SparseArray(2);
    private final SparseArray mConfigBundleItems = new SparseArray(2);
    private final SparseArray mConfigBundleValues = new SparseArray(2);
    private final List mBundleKeys = new ArrayList();
    private boolean mConfigChanged = false;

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
        int intExtra = getIntent().getIntExtra("SLOT_ID", -1);
        this.mSlotId = intExtra;
        if (intExtra < 0) {
            ImsLog.d("Invalid slot-id=" + this.mSlotId);
        }
        addPreferencesFromResource(R.xml.carrier_config_menu);
        initTestConfig();
        initPreferences();
    }

    @Override // android.app.Activity
    protected void onPause() {
        ConfigInterface configInterface;
        super.onPause();
        ImsLog.d(this.mSlotId, "CarrierConfigMenu: onPause");
        boolean zIsConfigChanged = isConfigChanged();
        storeTestConfig();
        if (!zIsConfigChanged || (configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, this.mSlotId)) == null) {
            return;
        }
        configInterface.notifyCarrierConfigChangedForNative();
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        ImsLog.d(this.mSlotId, "CarrierConfigMenu: onResume");
        initTestConfig();
    }

    protected void setConfigChanged(boolean z) {
        this.mConfigChanged = z;
    }

    protected boolean isConfigChanged() {
        return this.mConfigChanged;
    }

    protected PersistableBundle getTestConfig() {
        return this.mTestConfig;
    }

    private void initTestConfig() {
        if (this.mTestConfig != null) {
            return;
        }
        ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, this.mSlotId);
        if (configInterface != null) {
            this.mTestConfig = configInterface.readTestConfig();
        } else {
            this.mTestConfig = new PersistableBundle();
        }
        createBundleKeys(false);
    }

    private void storeTestConfig() {
        ConfigInterface configInterface;
        if (isConfigChanged() && (configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, this.mSlotId)) != null && configInterface.writeTestConfig(this.mTestConfig)) {
            setConfigChanged(false);
            ImsLog.d(this.mSlotId, "storeTestConfig: success.");
        }
    }

    private void initPreferences() {
        for (int i = 0; i < 10; i++) {
            String str = (String) KEY_LIST_PREFERENCES.get(Integer.valueOf(i));
            if (str != null) {
                SearchableListPreference searchableListPreference = (SearchableListPreference) findPreference(str);
                this.mConfigItems.put(i, searchableListPreference);
                if (searchableListPreference != null) {
                    searchableListPreference.setValue("");
                    searchableListPreference.setOnPreferenceChangeListener(new ConfigItemChangeListener(i));
                }
            }
        }
        initConfigItems();
        for (int i2 = 0; i2 < 10; i2++) {
            String str2 = (String) KEY_EDIT_TEXT_PREFERENCES.get(Integer.valueOf(i2));
            if (str2 != null) {
                EditTextPreference editTextPreference = (EditTextPreference) findPreference(str2);
                this.mConfigValues.put(i2, editTextPreference);
                if (editTextPreference != null) {
                    editTextPreference.setText("");
                    editTextPreference.setOnPreferenceChangeListener(new ConfigValueChangeListener(i2));
                }
            }
        }
        for (int i3 = 0; i3 < 2; i3++) {
            String str3 = (String) KEY_BUNDLE_KEY_LIST_PREFERENCES.get(Integer.valueOf(i3));
            if (str3 != null) {
                SearchableListPreference searchableListPreference2 = (SearchableListPreference) findPreference(str3);
                this.mConfigBundleKeys.put(i3, searchableListPreference2);
                if (searchableListPreference2 != null) {
                    searchableListPreference2.setValue("");
                    searchableListPreference2.setOnPreferenceChangeListener(new ConfigBundleKeyChangeListener(i3));
                }
            }
        }
        initBundleKeys();
        for (int i4 = 0; i4 < 2; i4++) {
            String str4 = (String) KEY_BUNDLE_LIST_PREFERENCES.get(Integer.valueOf(i4));
            if (str4 != null) {
                ListPreference listPreference = (ListPreference) findPreference(str4);
                this.mConfigBundleItems.put(i4, listPreference);
                if (listPreference != null) {
                    listPreference.setValue("");
                    listPreference.setOnPreferenceChangeListener(new ConfigBundleItemChangeListener(i4));
                }
            }
        }
        for (int i5 = 0; i5 < 2; i5++) {
            String str5 = (String) KEY_BUNDLE_EDIT_TEXT_PREFERENCES.get(Integer.valueOf(i5));
            if (str5 != null) {
                EditTextPreference editTextPreference2 = (EditTextPreference) findPreference(str5);
                this.mConfigBundleValues.put(i5, editTextPreference2);
                if (editTextPreference2 != null) {
                    editTextPreference2.setText("");
                    editTextPreference2.setOnPreferenceChangeListener(new ConfigBundleValueChangeListener(i5));
                }
            }
        }
        Preference preferenceFindPreference = findPreference("dump_config");
        if (preferenceFindPreference != null) {
            preferenceFindPreference.setOnPreferenceClickListener(new PreferenceClickListener());
        }
        ListPreference listPreference2 = (ListPreference) findPreference("clear_test_config");
        this.mClearTestConfig = listPreference2;
        if (listPreference2 != null) {
            listPreference2.setValue("");
            this.mClearTestConfig.setOnPreferenceChangeListener(new ListItemChangeListener());
        }
        ListPreference listPreference3 = (ListPreference) findPreference("test_carrier_id");
        this.mTestCarrierId = listPreference3;
        if (listPreference3 != null) {
            this.mTestCarrierId.setValue(String.valueOf(ImsPrivateProperties.Persistent.getInt("test_carrier_id", this.mSlotId)));
            ListPreference listPreference4 = this.mTestCarrierId;
            listPreference4.setSummary(listPreference4.getEntry());
            this.mTestCarrierId.setOnPreferenceChangeListener(new ListItemChangeListener());
        }
        EditTextPreference editTextPreference3 = (EditTextPreference) findPreference("test_entered_carrier_id");
        this.mTestEnteredCarrierId = editTextPreference3;
        if (editTextPreference3 != null) {
            int i6 = ImsPrivateProperties.Persistent.getInt("test_carrier_id", this.mSlotId);
            EditTextPreference editTextPreference4 = this.mTestEnteredCarrierId;
            if (i6 > 0) {
                editTextPreference4.setText(String.valueOf(i6));
                this.mTestEnteredCarrierId.setSummary(String.valueOf(i6));
            } else {
                editTextPreference4.setText("0");
                this.mTestEnteredCarrierId.setSummary("0");
            }
            this.mTestEnteredCarrierId.setOnPreferenceChangeListener(new EditTextItemChangeListener());
        }
        EditTextPreference editTextPreference5 = (EditTextPreference) findPreference("test_specific_carrier_id");
        this.mTestSpecificCarrierId = editTextPreference5;
        if (editTextPreference5 != null) {
            int i7 = ImsPrivateProperties.Persistent.getInt("test_specific_carrier_id", this.mSlotId);
            EditTextPreference editTextPreference6 = this.mTestSpecificCarrierId;
            if (i7 > 0) {
                editTextPreference6.setText(String.valueOf(i7));
                this.mTestSpecificCarrierId.setSummary(String.valueOf(i7));
            } else {
                editTextPreference6.setText("0");
                this.mTestSpecificCarrierId.setSummary("0");
            }
            this.mTestSpecificCarrierId.setOnPreferenceChangeListener(new EditTextItemChangeListener());
        }
        ListPreference listPreference5 = (ListPreference) findPreference("volte_provisioning");
        this.mVoLteProvisioning = listPreference5;
        if (listPreference5 != null) {
            listPreference5.setValue("-1");
            this.mVoLteProvisioning.setOnPreferenceChangeListener(new ListItemChangeListener());
        }
    }

    final class PreferenceClickListener implements Preference.OnPreferenceClickListener {
        private PreferenceClickListener() {
        }

        @Override // android.preference.Preference.OnPreferenceClickListener
        public boolean onPreferenceClick(Preference preference) {
            if (!"dump_config".equals(preference.getKey())) {
                return true;
            }
            ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, CarrierConfigMenu.this.mSlotId);
            CarrierConfig carrierConfig = configInterface != null ? configInterface.getCarrierConfig() : null;
            PersistableBundle config = carrierConfig != null ? carrierConfig.getConfig() : null;
            if (config == null) {
                return true;
            }
            Set<String> setKeySet = config.keySet();
            Log.i(this, "CarrierConfig(" + CarrierConfigMenu.this.mSlotId + ") - starts");
            for (String str : setKeySet) {
                Log.i(this, "CarrierConfig: " + str + "=" + CarrierConfig.getValue(config, str));
            }
            Log.i(this, "CarrierConfig(" + CarrierConfigMenu.this.mSlotId + ") - ends");
            return true;
        }
    }

    final class EditTextItemChangeListener implements Preference.OnPreferenceChangeListener {
        private EditTextItemChangeListener() {
        }

        @Override // android.preference.Preference.OnPreferenceChangeListener
        public boolean onPreferenceChange(Preference preference, Object obj) {
            String string = obj.toString();
            if ("test_specific_carrier_id".equals(preference.getKey())) {
                if (TextUtils.isEmpty(string)) {
                    string = "0";
                }
                CarrierConfigMenu.this.mTestSpecificCarrierId.setText(string);
                CarrierConfigMenu.this.mTestSpecificCarrierId.setSummary(string);
                int i = ImsPrivateProperties.Persistent.getInt("test_specific_carrier_id", CarrierConfigMenu.this.mSlotId);
                int i2 = CarrierConfigMenu.parseInt(string, 0);
                if (i2 == i) {
                    return true;
                }
                ImsLog.d(CarrierConfigMenu.this.mSlotId, "TestSpecificCarrierId: " + i + " >> " + i2);
                ImsPrivateProperties.Persistent.setInt("test_specific_carrier_id", i2, CarrierConfigMenu.this.mSlotId);
                return true;
            }
            if (!"test_entered_carrier_id".equals(preference.getKey())) {
                return true;
            }
            if (TextUtils.isEmpty(string)) {
                string = "0";
            }
            CarrierConfigMenu.this.mTestEnteredCarrierId.setText(string);
            CarrierConfigMenu.this.mTestEnteredCarrierId.setSummary(string);
            CarrierConfigMenu.this.mTestCarrierId.setValue(string);
            CarrierConfigMenu.this.mTestCarrierId.setSummary(CarrierConfigMenu.this.mTestCarrierId.getEntry());
            int i3 = ImsPrivateProperties.Persistent.getInt("test_carrier_id", CarrierConfigMenu.this.mSlotId);
            int i4 = CarrierConfigMenu.parseInt(string, 0);
            if (i4 == i3) {
                return true;
            }
            ImsLog.d(CarrierConfigMenu.this.mSlotId, "TestEnteredCarrierId: " + i3 + " >> " + i4);
            ImsPrivateProperties.Persistent.setInt("test_carrier_id", i4, CarrierConfigMenu.this.mSlotId);
            return true;
        }
    }

    final class ListItemChangeListener implements Preference.OnPreferenceChangeListener {
        private ListItemChangeListener() {
        }

        @Override // android.preference.Preference.OnPreferenceChangeListener
        public boolean onPreferenceChange(Preference preference, Object obj) {
            String string = obj.toString();
            if ("clear_test_config".equals(preference.getKey())) {
                if (!"1".equals(string)) {
                    return true;
                }
                CarrierConfigMenu.this.setConfigChanged(false);
                CarrierConfigMenu.this.mTestConfig.clear();
                ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, CarrierConfigMenu.this.mSlotId);
                if (configInterface != null) {
                    configInterface.writeTestConfig(CarrierConfigMenu.this.mTestConfig);
                }
                ImsLog.d(CarrierConfigMenu.this.mSlotId, "CarrierConfig: test config cleared.");
                return true;
            }
            if ("test_carrier_id".equals(preference.getKey())) {
                CarrierConfigMenu.this.mTestCarrierId.setValue(string);
                CarrierConfigMenu.this.mTestCarrierId.setSummary(CarrierConfigMenu.this.mTestCarrierId.getEntry());
                CarrierConfigMenu.this.mTestEnteredCarrierId.setText(string);
                CarrierConfigMenu.this.mTestEnteredCarrierId.setSummary(string);
                int i = ImsPrivateProperties.Persistent.getInt("test_carrier_id", CarrierConfigMenu.this.mSlotId);
                int i2 = CarrierConfigMenu.parseInt(string, 0);
                if (i2 == i) {
                    return true;
                }
                ImsLog.d(CarrierConfigMenu.this.mSlotId, "TestCarrierId: " + i + " >> " + i2);
                ImsPrivateProperties.Persistent.setInt("test_carrier_id", i2, CarrierConfigMenu.this.mSlotId);
                return true;
            }
            if (!"volte_provisioning".equals(preference.getKey())) {
                return true;
            }
            CarrierConfigMenu.this.mVoLteProvisioning.setValue(string);
            CarrierConfigMenu.this.mVoLteProvisioning.setSummary(CarrierConfigMenu.this.mVoLteProvisioning.getEntry());
            int i3 = CarrierConfigMenu.parseInt(string, 0);
            int subId = MSimUtils.getSubId(CarrierConfigMenu.this.mSlotId);
            ConfigInterface configInterface2 = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, CarrierConfigMenu.this.mSlotId);
            CarrierConfig carrierConfig = configInterface2 != null ? configInterface2.getCarrierConfig() : null;
            if (carrierConfig == null || !carrierConfig.isVoLteProvisioningRequired()) {
                return true;
            }
            ImsLog.d(CarrierConfigMenu.this.mSlotId, "VoLte-Provisioning-Required: subId=" + subId + ", status=" + i3);
            try {
                SystemServiceProxy.ProvisioningManagerProxy provisioningManagerProxy = ((SystemServiceProxy.ImsManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.ImsManagerProxy.class)).getProvisioningManagerProxy(subId);
                if (provisioningManagerProxy == null) {
                    return true;
                }
                provisioningManagerProxy.setProvisioningIntValue(10, i3);
                provisioningManagerProxy.setProvisioningIntValue(11, i3);
                provisioningManagerProxy.setProvisioningIntValue(28, i3);
                return true;
            } catch (Throwable th) {
                ImsLog.e(CarrierConfigMenu.this.mSlotId, "setProvisioningValue: " + th);
                return true;
            }
        }
    }

    abstract class ConfigListener {
        protected final int mConfigType;

        ConfigListener(int i) {
            this.mConfigType = i;
        }
    }

    final class ConfigItemChangeListener extends ConfigListener implements Preference.OnPreferenceChangeListener {
        ConfigItemChangeListener(int i) {
            super(i);
        }

        @Override // android.preference.Preference.OnPreferenceChangeListener
        public boolean onPreferenceChange(Preference preference, Object obj) {
            String strValueOf;
            String string = obj.toString();
            ImsLog.d(CarrierConfigMenu.this.mSlotId, "onConfigItemChanged: key=" + string);
            ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, CarrierConfigMenu.this.mSlotId);
            CarrierConfig carrierConfig = configInterface != null ? configInterface.getCarrierConfig() : null;
            if (carrierConfig == null) {
                strValueOf = "";
            } else {
                switch (this.mConfigType) {
                    case 0:
                    case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                        strValueOf = String.valueOf(carrierConfig.getBoolean(string));
                        break;
                    case 1:
                    case 6:
                        int i = carrierConfig.getInt(string);
                        strValueOf = i < 0 ? "" : String.valueOf(i);
                        break;
                    case 2:
                    case 7:
                        strValueOf = carrierConfig.getString(string);
                        if (strValueOf == null) {
                            strValueOf = "";
                        }
                        break;
                    case 3:
                    case 8:
                        int[] intArray = carrierConfig.getIntArray(string);
                        strValueOf = intArray == null ? "" : Arrays.toString(intArray);
                        break;
                    case 4:
                    case 9:
                        String[] stringArray = carrierConfig.getStringArray(string);
                        strValueOf = stringArray == null ? "" : Arrays.toString(stringArray);
                        break;
                    default:
                        strValueOf = "";
                        break;
                }
            }
            ListPreference listPreference = (ListPreference) CarrierConfigMenu.this.mConfigItems.valueAt(this.mConfigType);
            if (listPreference != null) {
                listPreference.setSummary(string);
            }
            EditTextPreference editTextPreference = (EditTextPreference) CarrierConfigMenu.this.mConfigValues.valueAt(this.mConfigType);
            if (editTextPreference != null) {
                editTextPreference.setDialogMessage(string);
                editTextPreference.setSummary(strValueOf);
                if (strValueOf.equals("[]")) {
                    editTextPreference.setText("");
                } else if (strValueOf.startsWith("[") && strValueOf.endsWith("]")) {
                    editTextPreference.setText(strValueOf.substring(1, strValueOf.length() - 1));
                } else {
                    editTextPreference.setText(strValueOf);
                }
            }
            return true;
        }
    }

    final class ConfigValueChangeListener extends ConfigListener implements Preference.OnPreferenceChangeListener {
        ConfigValueChangeListener(int i) {
            super(i);
        }

        @Override // android.preference.Preference.OnPreferenceChangeListener
        public boolean onPreferenceChange(Preference preference, Object obj) {
            ListPreference listPreference = (ListPreference) CarrierConfigMenu.this.mConfigItems.valueAt(this.mConfigType);
            String value = listPreference != null ? listPreference.getValue() : null;
            String string = obj.toString();
            ImsLog.d(CarrierConfigMenu.this.mSlotId, "onConfigValueChanged: value=" + string + ", key=" + value);
            if (value == null) {
                ImsLog.w(CarrierConfigMenu.this.mSlotId, "CarrierConfig: key is invalid.");
                return false;
            }
            ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, CarrierConfigMenu.this.mSlotId);
            CarrierConfig carrierConfig = configInterface != null ? configInterface.getCarrierConfig() : null;
            if (carrierConfig != null) {
                switch (this.mConfigType) {
                    case 0:
                    case SimAgent.IsimLoadedState.MAX_RETRY_COUNTER /* 5 */:
                        boolean zBooleanValue = Boolean.valueOf(string).booleanValue();
                        carrierConfig.getConfig().putBoolean(value, zBooleanValue);
                        CarrierConfigMenu.this.mTestConfig.putBoolean(value, zBooleanValue);
                        break;
                    case 1:
                    case 6:
                        int i = CarrierConfigMenu.parseInt(string, -1);
                        carrierConfig.getConfig().putInt(value, i);
                        CarrierConfigMenu.this.mTestConfig.putInt(value, i);
                        break;
                    case 2:
                    case 7:
                        carrierConfig.getConfig().putString(value, string);
                        CarrierConfigMenu.this.mTestConfig.putString(value, string);
                        break;
                    case 3:
                    case 8:
                        int[] intArray = CarrierConfigMenu.toIntArray(string);
                        carrierConfig.getConfig().putIntArray(value, intArray);
                        CarrierConfigMenu.this.mTestConfig.putIntArray(value, intArray);
                        string = Arrays.toString(intArray);
                        break;
                    case 4:
                    case 9:
                        String[] stringArray = CarrierConfigMenu.toStringArray(string);
                        carrierConfig.getConfig().putStringArray(value, stringArray);
                        CarrierConfigMenu.this.mTestConfig.putStringArray(value, stringArray);
                        string = Arrays.toString(stringArray);
                        break;
                    default:
                        ImsLog.e(CarrierConfigMenu.this.mSlotId, "Unknown configuration type.");
                        return false;
                }
                CarrierConfigMenu.this.setConfigChanged(true);
            }
            EditTextPreference editTextPreference = (EditTextPreference) CarrierConfigMenu.this.mConfigValues.valueAt(this.mConfigType);
            if (editTextPreference != null) {
                editTextPreference.setSummary(string);
            }
            return true;
        }
    }

    final class ConfigBundleKeyChangeListener extends ConfigListener implements Preference.OnPreferenceChangeListener {
        ConfigBundleKeyChangeListener(int i) {
            super(i);
        }

        @Override // android.preference.Preference.OnPreferenceChangeListener
        public boolean onPreferenceChange(Preference preference, Object obj) {
            String string = obj.toString();
            ImsLog.d(CarrierConfigMenu.this.mSlotId, "onConfigBundleKeyChanged: key=" + string);
            ListPreference listPreference = (ListPreference) CarrierConfigMenu.this.mConfigBundleKeys.valueAt(this.mConfigType);
            if (listPreference != null) {
                listPreference.setSummary(string);
            }
            ListPreference listPreference2 = (ListPreference) CarrierConfigMenu.this.mConfigBundleItems.valueAt(this.mConfigType);
            if (listPreference2 != null) {
                List list = (List) CarrierConfigMenu.BUNDLE_ITEMS_MAP.get(CarrierConfigMenu.getFirstToken(string, "/"));
                if (list != null) {
                    String[] strArr = (String[]) list.toArray(new String[0]);
                    listPreference2.setEntries(strArr);
                    listPreference2.setEntryValues(strArr);
                }
                listPreference2.setSummary("");
            }
            EditTextPreference editTextPreference = (EditTextPreference) CarrierConfigMenu.this.mConfigBundleValues.valueAt(this.mConfigType);
            if (editTextPreference == null) {
                return true;
            }
            editTextPreference.setDialogMessage("");
            editTextPreference.setSummary("");
            editTextPreference.setText("");
            return true;
        }
    }

    final class ConfigBundleItemChangeListener extends ConfigListener implements Preference.OnPreferenceChangeListener {
        ConfigBundleItemChangeListener(int i) {
            super(i);
        }

        /* JADX WARN: Code duplicated, block: B:45:0x00bc  */
        @Override // android.preference.Preference.OnPreferenceChangeListener
        public boolean onPreferenceChange(Preference preference, Object obj) {
            String strValueOf;
            String[] stringArray;
            String string = obj.toString();
            ImsLog.d(CarrierConfigMenu.this.mSlotId, "onConfigBundleItemChanged: key=" + string);
            ListPreference listPreference = (ListPreference) CarrierConfigMenu.this.mConfigBundleKeys.valueAt(this.mConfigType);
            String value = listPreference != null ? listPreference.getValue() : null;
            if (value == null) {
                ImsLog.w(CarrierConfigMenu.this.mSlotId, "Bundle key is not found.");
                return false;
            }
            String firstToken = CarrierConfigMenu.getFirstToken(value, "/");
            String lastToken = CarrierConfigMenu.getLastToken(value, "/");
            ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, CarrierConfigMenu.this.mSlotId);
            CarrierConfig carrierConfig = configInterface != null ? configInterface.getCarrierConfig() : null;
            PersistableBundle bundle = carrierConfig != null ? carrierConfig.getBundle(firstToken) : null;
            if (bundle != null && lastToken != null) {
                bundle = bundle.getPersistableBundle(lastToken);
            }
            if (bundle != null) {
                int configType = CarrierConfigMenu.getConfigType(string);
                if (configType == 0) {
                    strValueOf = String.valueOf(bundle.getBoolean(string, false));
                } else if (configType == 1) {
                    int i = bundle.getInt(string, -1);
                    if (i >= 0) {
                        strValueOf = String.valueOf(i);
                    } else {
                        strValueOf = "";
                    }
                } else if (configType == 2) {
                    strValueOf = bundle.getString(string, null);
                    if (strValueOf == null) {
                        strValueOf = "";
                    }
                } else if (configType == 3) {
                    int[] intArray = bundle.getIntArray(string);
                    if (intArray != null) {
                        strValueOf = Arrays.toString(intArray);
                    } else {
                        strValueOf = "";
                    }
                } else if (configType == 4 && (stringArray = bundle.getStringArray(string)) != null) {
                    strValueOf = Arrays.toString(stringArray);
                } else {
                    strValueOf = "";
                }
            } else {
                strValueOf = "";
            }
            ListPreference listPreference2 = (ListPreference) CarrierConfigMenu.this.mConfigBundleItems.valueAt(this.mConfigType);
            if (listPreference2 != null) {
                listPreference2.setSummary(string);
            }
            EditTextPreference editTextPreference = (EditTextPreference) CarrierConfigMenu.this.mConfigBundleValues.valueAt(this.mConfigType);
            if (editTextPreference != null) {
                editTextPreference.setDialogMessage(string);
                editTextPreference.setSummary(strValueOf);
                if (strValueOf.startsWith("[") && strValueOf.endsWith("]")) {
                    editTextPreference.setText(strValueOf.substring(1, strValueOf.length() - 1));
                } else {
                    editTextPreference.setText(strValueOf);
                }
            }
            return true;
        }
    }

    final class ConfigBundleValueChangeListener extends ConfigListener implements Preference.OnPreferenceChangeListener {
        ConfigBundleValueChangeListener(int i) {
            super(i);
        }

        @Override // android.preference.Preference.OnPreferenceChangeListener
        public boolean onPreferenceChange(Preference preference, Object obj) {
            boolean z;
            boolean z2;
            boolean z3;
            boolean z4;
            boolean z5;
            PersistableBundle persistableBundle;
            ListPreference listPreference = (ListPreference) CarrierConfigMenu.this.mConfigBundleKeys.valueAt(this.mConfigType);
            PersistableBundle persistableBundle2 = null;
            String value = listPreference != null ? listPreference.getValue() : null;
            ListPreference listPreference2 = (ListPreference) CarrierConfigMenu.this.mConfigBundleItems.valueAt(this.mConfigType);
            String value2 = listPreference2 != null ? listPreference2.getValue() : null;
            String string = obj.toString();
            ImsLog.d(CarrierConfigMenu.this.mSlotId, "onConfigBundleValueChanged: value=" + string + ", key=" + value2 + ", bundleKey=" + value);
            if (value2 == null) {
                ImsLog.w(CarrierConfigMenu.this.mSlotId, "CarrierConfig: key is invalid.");
                return false;
            }
            if (value == null) {
                ImsLog.w(CarrierConfigMenu.this.mSlotId, "Bundle key is not found.");
                return false;
            }
            String firstToken = CarrierConfigMenu.getFirstToken(value, "/");
            String lastToken = CarrierConfigMenu.getLastToken(value, "/");
            ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, CarrierConfigMenu.this.mSlotId);
            CarrierConfig carrierConfig = configInterface != null ? configInterface.getCarrierConfig() : null;
            PersistableBundle bundle = carrierConfig != null ? carrierConfig.getBundle(firstToken) : null;
            PersistableBundle persistableBundle3 = CarrierConfigMenu.this.mTestConfig.getPersistableBundle(firstToken);
            if (bundle == null) {
                ImsLog.i(CarrierConfigMenu.this.mSlotId, "New PersistableBundle is created: ".concat(value));
                bundle = new PersistableBundle();
                z = true;
            } else {
                z = false;
            }
            if (persistableBundle3 == null) {
                ImsLog.i(CarrierConfigMenu.this.mSlotId, "New PersistableBundle(test) is created: ".concat(value));
                persistableBundle3 = new PersistableBundle();
                z2 = true;
            } else {
                z2 = false;
            }
            if (lastToken != null) {
                persistableBundle2 = bundle.getPersistableBundle(lastToken);
                if (persistableBundle2 == null) {
                    ImsLog.i(CarrierConfigMenu.this.mSlotId, "New PersistableBundle(sub) is created: ".concat(value));
                    persistableBundle2 = new PersistableBundle();
                    z5 = true;
                } else {
                    z5 = false;
                }
                persistableBundle = persistableBundle3.getPersistableBundle(lastToken);
                if (persistableBundle == null) {
                    z3 = false;
                    ImsLog.i(CarrierConfigMenu.this.mSlotId, "New PersistableBundle(sub/test) is created: ".concat(value));
                    persistableBundle = new PersistableBundle();
                    z4 = true;
                } else {
                    z3 = false;
                    z4 = false;
                }
            } else {
                z3 = false;
                z4 = false;
                z5 = false;
                persistableBundle = null;
            }
            PersistableBundle persistableBundle4 = persistableBundle2 != null ? persistableBundle2 : bundle;
            PersistableBundle persistableBundle5 = persistableBundle != null ? persistableBundle : persistableBundle3;
            boolean z6 = z4;
            int configType = CarrierConfigMenu.getConfigType(value2);
            if (configType == 0) {
                boolean zBooleanValue = Boolean.valueOf(string).booleanValue();
                persistableBundle4.putBoolean(value2, zBooleanValue);
                persistableBundle5.putBoolean(value2, zBooleanValue);
            } else if (configType == 1) {
                int i = CarrierConfigMenu.parseInt(string, -1);
                persistableBundle4.putInt(value2, i);
                persistableBundle5.putInt(value2, i);
            } else if (configType == 2) {
                persistableBundle4.putString(value2, string);
                persistableBundle5.putString(value2, string);
            } else if (configType == 3) {
                int[] intArray = CarrierConfigMenu.toIntArray(string);
                persistableBundle4.putIntArray(value2, intArray);
                persistableBundle5.putIntArray(value2, intArray);
                string = Arrays.toString(intArray);
            } else if (configType == 4) {
                String[] stringArray = CarrierConfigMenu.toStringArray(string);
                persistableBundle4.putStringArray(value2, stringArray);
                persistableBundle5.putStringArray(value2, stringArray);
                string = Arrays.toString(stringArray);
            } else {
                ImsLog.e(CarrierConfigMenu.this.mSlotId, "Unknown configuration type.");
                return z3;
            }
            if (z5) {
                bundle.putPersistableBundle(lastToken, persistableBundle2);
            }
            if (z && carrierConfig != null) {
                carrierConfig.getConfig().putPersistableBundle(firstToken, bundle);
            }
            if (z6) {
                persistableBundle3.putPersistableBundle(lastToken, persistableBundle);
            }
            if (z2) {
                CarrierConfigMenu.this.mTestConfig.putPersistableBundle(firstToken, persistableBundle3);
            }
            CarrierConfigMenu.this.setConfigChanged(true);
            EditTextPreference editTextPreference = (EditTextPreference) CarrierConfigMenu.this.mConfigBundleValues.valueAt(this.mConfigType);
            if (editTextPreference != null) {
                editTextPreference.setSummary(string);
            }
            if (!CarrierConfigMenu.KEYS_OF_VALUE_USED_AS_BUNDLE_KEY.contains(value2)) {
                return true;
            }
            CarrierConfigMenu.this.createBundleKeys(true);
            CarrierConfigMenu.this.initBundleKeys();
            return true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void createBundleKeys(boolean z) {
        if (z) {
            this.mBundleKeys.clear();
        }
        if (this.mBundleKeys.isEmpty()) {
            this.mBundleKeys.add("imsvoice.audio_codec_capability_payload_types_bundle");
            this.mBundleKeys.add("imsvt.video_codec_capability_payload_types_bundle");
            this.mBundleKeys.add("imsrtt.text_codec_capability_payload_types_bundle");
            ConfigInterface configInterface = (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, this.mSlotId);
            CarrierConfig carrierConfig = configInterface != null ? configInterface.getCarrierConfig() : null;
            if (carrierConfig == null) {
                ImsLog.w(this.mSlotId, "CarrierConfig is not found.");
                return;
            }
            PersistableBundle bundle = carrierConfig.getBundle("imsvoice.audio_codec_capability_payload_types_bundle");
            if (bundle != null) {
                addPayloadDescriptionKeys(this.mBundleKeys, "imsvoice.amrwb_payload_description_bundle", bundle.getIntArray("imsvoice.amrwb_payload_type_int_array"));
                addPayloadDescriptionKeys(this.mBundleKeys, "imsvoice.amrnb_payload_description_bundle", bundle.getIntArray("imsvoice.amrnb_payload_type_int_array"));
                addPayloadDescriptionKeys(this.mBundleKeys, "imsvoice.evs_payload_description_bundle", bundle.getIntArray("imsvoice.evs_payload_type_int_array"));
            }
            PersistableBundle bundle2 = carrierConfig.getBundle("imsvt.video_codec_capability_payload_types_bundle");
            if (bundle2 != null) {
                addPayloadDescriptionKeys(this.mBundleKeys, "imsvt.hevc_payload_description_bundle", bundle2.getIntArray("imsvt.hevc_payload_type_int_array"));
                addPayloadDescriptionKeys(this.mBundleKeys, "imsvt.h264_payload_description_bundle", bundle2.getIntArray("imsvt.h264_payload_type_int_array"));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initBundleKeys() {
        SearchableListPreference searchableListPreference = (SearchableListPreference) this.mConfigBundleKeys.valueAt(0);
        if (searchableListPreference != null) {
            String[] strArr = (String[]) this.mBundleKeys.toArray(new String[0]);
            searchableListPreference.setEntries(strArr);
            searchableListPreference.setEntryValues(strArr);
        }
        SearchableListPreference searchableListPreference2 = (SearchableListPreference) this.mConfigBundleKeys.valueAt(1);
        if (searchableListPreference2 != null) {
            String[] strArr2 = (String[]) ASSETS_BUNDLE_KEYS.toArray(new String[0]);
            searchableListPreference2.setEntries(strArr2);
            searchableListPreference2.setEntryValues(strArr2);
        }
    }

    private static void addPayloadDescriptionKeys(List list, String str, int[] iArr) {
        if (iArr != null) {
            for (int i : iArr) {
                list.add(str + "/" + String.valueOf(i));
            }
        }
    }

    private void initConfigItems() {
        SparseArray configKeys = getConfigKeys();
        if (configKeys != null) {
            for (int i = 0; i < 10; i++) {
                String[] strArr = (String[]) ((Collection) configKeys.valueAt(i)).toArray(new String[0]);
                SearchableListPreference searchableListPreference = (SearchableListPreference) this.mConfigItems.valueAt(i);
                if (searchableListPreference != null) {
                    searchableListPreference.setEntries(strArr);
                    searchableListPreference.setEntryValues(strArr);
                }
            }
        }
    }

    private static SparseArray getConfigKeys() {
        if (sConfigKeys == null) {
            ArrayList arrayList = new ArrayList();
            ArrayList arrayList2 = new ArrayList();
            readConfigKeys("carrier_config/aosp_carrier_config.xml", arrayList);
            readConfigKeys("carrier_config/carrier_config.xml", arrayList2);
            ImsLog.i("ConfigKeys: public=" + arrayList.size() + ", assets=" + arrayList2.size());
            sConfigKeys = new SparseArray();
            for (int i = 0; i < 10; i++) {
                sConfigKeys.put(i, new ArrayList());
            }
            distributeConfigKeys(arrayList, (Collection) sConfigKeys.valueAt(0), (Collection) sConfigKeys.valueAt(1), (Collection) sConfigKeys.valueAt(2), (Collection) sConfigKeys.valueAt(3), (Collection) sConfigKeys.valueAt(4));
            distributeConfigKeys(arrayList2, (Collection) sConfigKeys.valueAt(5), (Collection) sConfigKeys.valueAt(6), (Collection) sConfigKeys.valueAt(7), (Collection) sConfigKeys.valueAt(8), (Collection) sConfigKeys.valueAt(9));
            for (int i2 = 0; i2 < 10; i2++) {
                ((List) sConfigKeys.valueAt(i2)).sort(null);
            }
        }
        return sConfigKeys;
    }

    private static void readConfigKeys(String str, Collection collection) {
        try {
            InputStream inputStreamOpen = AppContext.getInstance().getAssets().open(str);
            try {
                XmlPullParser xmlPullParserNewPullParser = XmlPullParserFactory.newInstance().newPullParser();
                xmlPullParserNewPullParser.setInput(inputStreamOpen, "utf-8");
                while (true) {
                    int next = xmlPullParserNewPullParser.next();
                    if (next == 1) {
                        break;
                    } else if (next == 2 && "carrier_config".equals(xmlPullParserNewPullParser.getName())) {
                        ConfigXmlUtils.readConfigKeys(xmlPullParserNewPullParser, collection);
                    }
                }
                if (inputStreamOpen != null) {
                    inputStreamOpen.close();
                }
            } catch (Throwable th) {
                if (inputStreamOpen != null) {
                    try {
                        inputStreamOpen.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (IOException | IllegalArgumentException | XmlPullParserException e) {
            ImsLog.e("readConfigKeys: " + e.toString());
        }
    }

    private static void distributeConfigKeys(Collection collection, Collection collection2, Collection collection3, Collection collection4, Collection collection5, Collection collection6) {
        Iterator it = collection.iterator();
        while (it.hasNext()) {
            String str = (String) it.next();
            if (str.endsWith("_string")) {
                collection4.add(str);
            } else if (str.endsWith("_string_array")) {
                collection6.add(str);
            } else if (str.endsWith("_int")) {
                collection3.add(str);
            } else if (str.endsWith("_bool") || str.endsWith("_boolean")) {
                collection2.add(str);
            } else if (str.endsWith("_int_array")) {
                collection5.add(str);
            } else if (str.equals("ignore_data_enabled_changed_for_video_calls")) {
                collection2.add(str);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getConfigType(String str) {
        if (str.endsWith("_string")) {
            return 2;
        }
        if (str.endsWith("_string_array")) {
            return 4;
        }
        if (str.endsWith("_int")) {
            return 1;
        }
        if (str.endsWith("_bool") || str.endsWith("_boolean")) {
            return 0;
        }
        return str.endsWith("_int_array") ? 3 : 10;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int[] toIntArray(String str) {
        String[] stringArray = toStringArray(str);
        int length = stringArray.length;
        int[] iArr = new int[length];
        for (int i = 0; i < length; i++) {
            iArr[i] = parseInt(stringArray[i], -1);
        }
        return iArr;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String[] toStringArray(String str) {
        String[] strArrSplit = str.split("\\s*,\\s*");
        return strArrSplit == null ? new String[0] : strArrSplit;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int parseInt(String str, int i) {
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            ImsLog.w("parseInt: value=" + str + ", " + e);
            return i;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String getFirstToken(String str, String str2) {
        int iIndexOf = str.indexOf(str2);
        return iIndexOf < 0 ? str : str.substring(0, iIndexOf);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String getLastToken(String str, String str2) {
        int iIndexOf = str.indexOf(str2);
        if (iIndexOf < 0) {
            return null;
        }
        return str.substring(iIndexOf + 1, str.length());
    }
}
