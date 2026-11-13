package com.android.imsstack.enabler.ssc;

import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.core.agents.SimAgent;
import com.android.imsstack.core.config.CarrierConfig;
import com.android.imsstack.util.ImsLog;
import java.util.Arrays;
import java.util.HashMap;
import java.util.function.IntPredicate;

/* JADX INFO: loaded from: classes.dex */
public abstract class SscConfig {
    private static HashMap sConfigInterfaces = new HashMap();

    public static void init(int i) {
        ImsLog.d("init(" + i + ")");
        setConfigInterface(i, (ConfigInterface) AgentFactory.getInstance().getAgent(ConfigInterface.class, i));
    }

    static void setConfigInterface(int i, ConfigInterface configInterface) {
        if (configInterface == null) {
            return;
        }
        sConfigInterfaces.put(Integer.valueOf(i), configInterface);
    }

    public static void clear(int i) {
        ImsLog.d("clear (" + i + ")");
        sConfigInterfaces.remove(Integer.valueOf(i));
    }

    private static String getString(int i, String str) {
        CarrierConfig carrierConfig = getCarrierConfig(i);
        if (carrierConfig == null) {
            return null;
        }
        return carrierConfig.getString(str);
    }

    private static boolean getBoolean(int i, String str) {
        CarrierConfig carrierConfig = getCarrierConfig(i);
        if (carrierConfig == null) {
            return false;
        }
        return carrierConfig.getBoolean(str);
    }

    private static int getInt(int i, String str) {
        CarrierConfig carrierConfig = getCarrierConfig(i);
        if (carrierConfig == null) {
            return -1;
        }
        return carrierConfig.getInt(str);
    }

    private static int[] getIntArray(int i, String str) {
        CarrierConfig carrierConfig = getCarrierConfig(i);
        if (carrierConfig == null) {
            return null;
        }
        return carrierConfig.getIntArray(str);
    }

    private static CarrierConfig getCarrierConfig(int i) {
        ConfigInterface configInterface = (ConfigInterface) sConfigInterfaces.get(Integer.valueOf(i));
        if (configInterface == null) {
            return null;
        }
        return configInterface.getCarrierConfig();
    }

    static boolean isUtSupported(int i) {
        return getBoolean(i, "carrier_supports_ss_over_ut_bool");
    }

    static String getImsUserAgent(int i) {
        return getString(i, "ims.ims_user_agent_string");
    }

    static int getGbaMode(int i) {
        return getInt(i, "gba_mode_int");
    }

    static boolean isCrossSimFeatureEnabled(int i) {
        return getBoolean(i, "carrier_cross_sim_ims_available_bool");
    }

    static boolean isImsRegistrationRequired(int i) {
        return getBoolean(i, "imsss.ut_requires_ims_registration_bool");
    }

    static boolean isCsfbSupported(int i) {
        return getBoolean(i, "imsss.use_csfb_on_xcap_over_ut_failure_bool");
    }

    static boolean isUtSupportedWhenPsDataOff(int i) {
        return getBoolean(i, "imsss.ut_supported_when_ps_data_off_bool");
    }

    static boolean isUtSupportedWhenRoaming(int i) {
        return getBoolean(i, "imsss.ut_supported_when_roaming_bool");
    }

    static int getUtServerPort(int i) {
        return getInt(i, "imsss.ut_as_server_port_int");
    }

    static int getUtTransportType(int i) {
        return getInt(i, "imsss.ut_transport_type_int");
    }

    static int[] getServerBasedServices(int i) {
        return getIntArray(i, "imsss.ut_server_based_services_int_array");
    }

    static int[] getTerminalBasedServices(int i) {
        return getIntArray(i, "imsss.ut_terminal_based_services_int_array");
    }

    static int[] getSupportedRats(int i) {
        return getIntArray(i, "imsss.xcap_over_ut_supported_rats_int_array");
    }

    static String getUtServerFqdn(int i) {
        return getString(i, "imsss.ut_as_server_fqdn_string");
    }

    static String getAuidPrefix(int i) {
        return getString(i, "imsss.xcap_auid_prefix_string");
    }

    static int[] getSmCausePermBlock(int i) {
        return getIntArray(i, "imsss.ut_sm_cause_permanent_block_int_array");
    }

    static int[] getHttpPermBlockErrorCodes(int i) {
        return getIntArray(i, "imsss.ut_http_permanent_error_code_int_array");
    }

    static int[] getSmCauseTempBlock(int i) {
        return getIntArray(i, "imsss.ut_sm_cause_temporary_block_int_array");
    }

    static int[] getHttpTempBlockErrorCodes(int i) {
        return getIntArray(i, "imsss.ut_http_temporary_error_code_int_array");
    }

    static int getMaxRetryCount(int i) {
        return getInt(i, "imsss.ut_max_retry_count_int");
    }

    static int getTimerForTempBlock(int i) {
        return getInt(i, "imsss.ut_temporary_block_timer_min_int") * 60000;
    }

    static boolean isCfActionErasureSupported(int i) {
        return getBoolean(i, "imsss.ut_support_cf_action_erasure_bool");
    }

    static int getCfnrTimerUpdateMethod(int i) {
        return getInt(i, "imsss.ut_cfnr_timer_update_method_int");
    }

    static boolean isCfQueryAllAndCfAllConditionalSupported(int i) {
        return getBoolean(i, "imsss.ut_query_cf_all_and_cf_all_conditional_support_bool");
    }

    static int getOirNetworkDefaultOperation(int i) {
        return getInt(i, "imsss.ut_oir_network_default_operation_int");
    }

    static boolean isOirTirAlwaysTemporaryMode(int i) {
        return getBoolean(i, "imsss.ut_oir_tir_always_temporary_mode_bool");
    }

    static int getTimerForTempBlockWithAnyReason(int i) {
        return getInt(i, "imsss.ut_temporary_block_timer_with_any_reason_sec_int") * SimAgent.IsimLoadedState.MAX_DELAY_MS;
    }

    static String getPhoneContextForTargetAddress(int i) {
        return getString(i, "imsss.ut_target_address_phone_context_string");
    }

    static String getCountryCodeToReplaceCountryCodeWithZero(int i) {
        return getString(i, "imsss.ut_target_address_country_code_replace_to_zero_string");
    }

    static String getCountryCodeToReplaceZeroWithCountryCode(int i) {
        return getString(i, "imsss.ut_target_address_zero_replace_to_country_code_string");
    }

    static boolean isOmitNamespaceOfDocumentElement(int i) {
        return getBoolean(i, "imsss.ut_omit_namespace_of_document_element_bool");
    }

    static boolean isOmitNamespaceSs(int i) {
        return getBoolean(i, "imsss.ut_omit_namespace_ss_bool");
    }

    static boolean isOmitNamespaceCp(int i) {
        return getBoolean(i, "imsss.ut_omit_namespace_cp_bool");
    }

    static int getXcapApnInactivityTimer(int i) {
        return getInt(i, "imsss.ut_xcap_apn_inactivity_timer_sec_int") * SimAgent.IsimLoadedState.MAX_DELAY_MS;
    }

    static boolean isErrorPhraseDisplayedWith409(int i) {
        return getBoolean(i, "imsss.ut_display_error_phrase_with_409_error_bool");
    }

    static boolean insertNewRule(int i) {
        return getBoolean(i, "imsss.ut_insert_new_rule_bool");
    }

    static int getUriTypeForCfTargetNumber(int i) {
        return getInt(i, "imsss.ut_uri_type_for_cf_target_number_int");
    }

    static int getUtTransactionTimer(int i) {
        return getInt(i, "imsss.ut_transaction_timer_sec_int");
    }

    static boolean isSyncWithCsForTbSs(int i) {
        return getBoolean(i, "imsss.ut_sync_with_cs_for_tb_ss_bool");
    }

    static boolean isNetworkQueryForTbOirNetworkDefault(int i) {
        return getBoolean(i, "imsss.ut_network_query_for_tb_oir_network_default_bool");
    }

    static boolean isUpdateCbWithoutPassword(int i) {
        return getBoolean(i, "imsss.ut_update_cb_without_password_bool");
    }

    static boolean isUpdateCbWithConditionsElement(int i) {
        return getBoolean(i, "imsss.ut_update_cb_with_conditions_element_bool");
    }

    static boolean useRootElementWhenDocQuery(int i) {
        return getBoolean(i, "imsss.ut_use_root_element_when_doc_query_bool");
    }

    static boolean isGbaSupported(int i) {
        int gbaMode = getGbaMode(i);
        return gbaMode == 1 || gbaMode == 2;
    }

    static boolean isTls(int i) {
        return getUtTransportType(i) == 3;
    }

    static boolean isServerBasedService(int i, final int i2) {
        int[] serverBasedServices = getServerBasedServices(i);
        if (serverBasedServices == null) {
            return false;
        }
        return Arrays.stream(serverBasedServices).anyMatch(new IntPredicate() { // from class: com.android.imsstack.enabler.ssc.SscConfig$$ExternalSyntheticLambda0
            @Override // java.util.function.IntPredicate
            public final boolean test(int i3) {
                return SscConfig.$r8$lambda$wY8MTmo7eehK5CZ2BW94Br27D3Q(i2, i3);
            }
        });
    }

    public static /* synthetic */ boolean $r8$lambda$wY8MTmo7eehK5CZ2BW94Br27D3Q(int i, int i2) {
        return i2 == i;
    }

    static boolean isTerminalBasedService(int i, final int i2) {
        int[] terminalBasedServices = getTerminalBasedServices(i);
        if (terminalBasedServices == null) {
            return false;
        }
        return Arrays.stream(terminalBasedServices).anyMatch(new IntPredicate() { // from class: com.android.imsstack.enabler.ssc.SscConfig$$ExternalSyntheticLambda1
            @Override // java.util.function.IntPredicate
            public final boolean test(int i3) {
                return SscConfig.m506$r8$lambda$v3lYfxjymdpSYVJnhtTxBwdDrM(i2, i3);
            }
        });
    }

    /* JADX INFO: renamed from: $r8$lambda$v3lYfx-jymdpSYVJnhtTxBwdDrM, reason: not valid java name */
    public static /* synthetic */ boolean m506$r8$lambda$v3lYfxjymdpSYVJnhtTxBwdDrM(int i, int i2) {
        return i2 == i;
    }

    static boolean isLocalUpdateRequiredForOir(int i) {
        return getOirNetworkDefaultOperation(i) == 4;
    }

    static boolean isSupportedNetwork(int i, final int i2) {
        int[] supportedRats = getSupportedRats(i);
        if (supportedRats == null) {
            return false;
        }
        return Arrays.stream(supportedRats).anyMatch(new IntPredicate() { // from class: com.android.imsstack.enabler.ssc.SscConfig$$ExternalSyntheticLambda2
            @Override // java.util.function.IntPredicate
            public final boolean test(int i3) {
                return SscConfig.m503$r8$lambda$GMdbgdfenkYyK_C2vA1FNunG8g(i2, i3);
            }
        });
    }

    /* JADX INFO: renamed from: $r8$lambda$GMdb-gdfenkYyK_C2vA1FNunG8g, reason: not valid java name */
    public static /* synthetic */ boolean m503$r8$lambda$GMdbgdfenkYyK_C2vA1FNunG8g(int i, int i2) {
        return i2 == i;
    }

    static boolean isPermanentBlockSmCause(int i, final int i2) {
        int[] smCausePermBlock = getSmCausePermBlock(i);
        if (smCausePermBlock == null) {
            return false;
        }
        return Arrays.stream(smCausePermBlock).anyMatch(new IntPredicate() { // from class: com.android.imsstack.enabler.ssc.SscConfig$$ExternalSyntheticLambda4
            @Override // java.util.function.IntPredicate
            public final boolean test(int i3) {
                return SscConfig.$r8$lambda$srqraQ8inYfcC8f9LIHoe5D0ZFA(i2, i3);
            }
        });
    }

    public static /* synthetic */ boolean $r8$lambda$srqraQ8inYfcC8f9LIHoe5D0ZFA(int i, int i2) {
        return i2 == i;
    }

    static boolean isTemporaryBlockSmCause(int i, final int i2) {
        int[] smCauseTempBlock = getSmCauseTempBlock(i);
        if (smCauseTempBlock == null) {
            return false;
        }
        return Arrays.stream(smCauseTempBlock).anyMatch(new IntPredicate() { // from class: com.android.imsstack.enabler.ssc.SscConfig$$ExternalSyntheticLambda3
            @Override // java.util.function.IntPredicate
            public final boolean test(int i3) {
                return SscConfig.$r8$lambda$iODA94g8nHyKSO6tBzrWrQ23pt8(i2, i3);
            }
        });
    }

    public static /* synthetic */ boolean $r8$lambda$iODA94g8nHyKSO6tBzrWrQ23pt8(int i, int i2) {
        return i2 == 0 || i2 == i;
    }

    static boolean isPermanentErrorCode(int i, final int i2) {
        int[] httpPermBlockErrorCodes = getHttpPermBlockErrorCodes(i);
        if (httpPermBlockErrorCodes == null) {
            return false;
        }
        return Arrays.stream(httpPermBlockErrorCodes).anyMatch(new IntPredicate() { // from class: com.android.imsstack.enabler.ssc.SscConfig$$ExternalSyntheticLambda5
            @Override // java.util.function.IntPredicate
            public final boolean test(int i3) {
                return SscConfig.m504$r8$lambda$bjzpbdbkmVx1lwlBJFlICT82H8(i2, i3);
            }
        });
    }

    /* JADX INFO: renamed from: $r8$lambda$bjzpbdbk-mVx1lwlBJFlICT82H8, reason: not valid java name */
    public static /* synthetic */ boolean m504$r8$lambda$bjzpbdbkmVx1lwlBJFlICT82H8(int i, int i2) {
        return (i2 % 100 == 99 && i2 / 100 == i / 100) || i2 == i;
    }

    static boolean isTemporaryErrorCode(int i, final int i2) {
        int[] httpTempBlockErrorCodes = getHttpTempBlockErrorCodes(i);
        if (httpTempBlockErrorCodes == null) {
            return false;
        }
        return Arrays.stream(httpTempBlockErrorCodes).anyMatch(new IntPredicate() { // from class: com.android.imsstack.enabler.ssc.SscConfig$$ExternalSyntheticLambda6
            @Override // java.util.function.IntPredicate
            public final boolean test(int i3) {
                return SscConfig.m505$r8$lambda$r12Hl1niUcaWunUDYjagaT4Fs(i2, i3);
            }
        });
    }

    /* JADX INFO: renamed from: $r8$lambda$r1--2Hl1niUcaWunUDYjagaT4Fs, reason: not valid java name */
    public static /* synthetic */ boolean m505$r8$lambda$r12Hl1niUcaWunUDYjagaT4Fs(int i, int i2) {
        return (i2 % 100 == 99 && i2 / 100 == i / 100) || i2 == i;
    }
}
