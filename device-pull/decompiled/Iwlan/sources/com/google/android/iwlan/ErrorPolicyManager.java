package com.google.android.iwlan;

import android.content.Context;
import android.net.ipsec.ike.exceptions.IkeProtocolException;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.telephony.data.DataService;
import android.text.TextUtils;
import android.util.Log;
import java.io.PrintWriter;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class ErrorPolicyManager {
    private final String LOG_TAG;
    private int carrierId;
    private String mCarrierConfigErrorPolicyString;
    private final Map mCarrierConfigPolicies;
    private final Context mContext;
    private final Map mDefaultPolicies;
    private final ErrorStats mErrorStats;
    Handler mHandler;
    private HandlerThread mHandlerThread;
    private ApnWithIwlanError mMostRecentError;
    private final Map mRetryActionStoreByApn;
    private final int mSlotId;
    private Set mUnthrottlingEvents;
    private static final String[] GENERIC_ERROR_DETAIL_STRINGS = {"*", "IO_EXCEPTION", "TIMEOUT_EXCEPTION", "SERVER_SELECTION_FAILED", "TUNNEL_TRANSFORM_FAILED"};
    public static final Duration UNSPECIFIED_RETRY_DURATION = Duration.ofMillis(-1);
    private static final ErrorPolicy FALLBACK_ERROR_POLICY = builder().setErrorType(1).setRetryArray(List.of(5, -1)).setErrorDetails(List.of("*")).setUnthrottlingEvents(Collections.EMPTY_LIST).build();
    private static final Map mInstances = new ConcurrentHashMap();

    interface RetryAction {
        IwlanError error();

        int errorCountOfSameCause();

        ErrorPolicy errorPolicy();

        int getCurrentFqdnIndex(int i);

        long lastErrorTime();

        boolean shouldRetryWithInitialAttach();

        Duration totalBackoffDuration();
    }

    static ErrorPolicy.Builder builder() {
        return new AutoValue_ErrorPolicyManager_ErrorPolicy.Builder().setInfiniteRetriesWithLastRetryTime(false);
    }

    public static /* synthetic */ ErrorPolicyManager $r8$lambda$XFM0sxHIrVldScD9kWqce_pJ5mg(Context context, int i, Integer num) {
        return new ErrorPolicyManager(context, i);
    }

    public static ErrorPolicyManager getInstance(final Context context, final int i) {
        return (ErrorPolicyManager) mInstances.computeIfAbsent(Integer.valueOf(i), new Function() { // from class: com.google.android.iwlan.ErrorPolicyManager$$ExternalSyntheticLambda0
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ErrorPolicyManager.$r8$lambda$XFM0sxHIrVldScD9kWqce_pJ5mg(context, i, (Integer) obj);
            }
        });
    }

    public static void resetAllInstances() {
        mInstances.clear();
    }

    public synchronized long reportIwlanError(String str, IwlanError iwlanError) {
        this.mMostRecentError = new ApnWithIwlanError(str, iwlanError);
        if (iwlanError.getErrorType() == 0) {
            Log.d(this.LOG_TAG, "reportIwlanError: NO_ERROR");
            this.mRetryActionStoreByApn.remove(str);
            return -1L;
        }
        this.mErrorStats.update(str, iwlanError);
        PolicyDerivedRetryAction policyDerivedRetryActionGenerateRetryAction = ((ApnRetryActionStore) this.mRetryActionStoreByApn.computeIfAbsent(str, new Function() { // from class: com.google.android.iwlan.ErrorPolicyManager$$ExternalSyntheticLambda1
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return this.f$0.lambda$reportIwlanError$1((String) obj);
            }
        })).generateRetryAction(iwlanError);
        Log.d(this.LOG_TAG, "Current RetryAction index: " + policyDerivedRetryActionGenerateRetryAction.currentRetryIndex() + " and time: " + policyDerivedRetryActionGenerateRetryAction.totalBackoffDuration());
        return policyDerivedRetryActionGenerateRetryAction.totalBackoffDuration().toSeconds();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ ApnRetryActionStore lambda$reportIwlanError$1(String str) {
        return new ApnRetryActionStore(str);
    }

    public synchronized long reportIwlanError(String str, IwlanError iwlanError, long j) {
        if (iwlanError.getErrorType() == 0) {
            Log.d(this.LOG_TAG, "reportIwlanError: NO_ERROR");
            this.mRetryActionStoreByApn.remove(str);
            return -1L;
        }
        this.mErrorStats.update(str, iwlanError);
        IkeBackoffNotifyRetryAction ikeBackoffNotifyRetryActionGenerateRetryAction = ((ApnRetryActionStore) this.mRetryActionStoreByApn.computeIfAbsent(str, new Function() { // from class: com.google.android.iwlan.ErrorPolicyManager$$ExternalSyntheticLambda2
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return this.f$0.lambda$reportIwlanError$2((String) obj);
            }
        })).generateRetryAction(iwlanError, Duration.ofSeconds(j));
        Log.d(this.LOG_TAG, "Current configured backoff time: " + ikeBackoffNotifyRetryActionGenerateRetryAction.totalBackoffDuration);
        return ikeBackoffNotifyRetryActionGenerateRetryAction.totalBackoffDuration.toSeconds();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ ApnRetryActionStore lambda$reportIwlanError$2(String str) {
        return new ApnRetryActionStore(str);
    }

    public synchronized boolean canBringUpTunnel(String str) {
        boolean z;
        try {
            RetryAction lastRetryAction = getLastRetryAction(str);
            z = lastRetryAction == null || getRemainingBackoffDuration(lastRetryAction).isNegative() || getRemainingBackoffDuration(lastRetryAction).isZero();
            Log.d(this.LOG_TAG, "canBringUpTunnel: " + z);
        } catch (Throwable th) {
            throw th;
        }
        return z;
    }

    public synchronized int getDataFailCause(String str) {
        RetryAction lastRetryAction;
        lastRetryAction = getLastRetryAction(str);
        return lastRetryAction == null ? 0 : getDataFailCause(lastRetryAction.error());
    }

    private int getDataFailCause(IwlanError iwlanError) {
        switch (iwlanError.getErrorType()) {
            case 0:
                return 0;
            case 1:
                return getDataFailCauseForIkeProtocolException(iwlanError.getException());
            case 2:
                return 16386;
            case 3:
                return 65535;
            case 4:
                return 16388;
            case 5:
                return 16391;
            case 6:
                return 2043;
            case 7:
                return 16394;
            case 8:
                return 16392;
            case 9:
                return 16390;
            case 10:
                return 50;
            case 11:
                return 51;
            case 12:
                return 16395;
            case 13:
                return 16397;
            case 14:
                return 16396;
            default:
                return 65535;
        }
    }

    private int getDataFailCauseForIkeProtocolException(Exception exc) {
        if (!(exc instanceof IkeProtocolException)) {
            return 16393;
        }
        int errorType = ((IkeProtocolException) exc).getErrorType();
        if (errorType == 24) {
            return 16385;
        }
        if (errorType == 36) {
            return 16398;
        }
        int i = 9006;
        if (errorType != 9006) {
            i = 10500;
            if (errorType != 10500) {
                i = 11001;
                if (errorType != 11001) {
                    i = 11005;
                    if (errorType != 11005) {
                        i = 11011;
                        if (errorType != 11011) {
                            i = 11055;
                            if (errorType != 11055) {
                                i = 15500;
                                if (errorType != 15500) {
                                    i = 8192;
                                    if (errorType != 8192) {
                                        i = 8193;
                                        if (errorType != 8193) {
                                            i = 8241;
                                            if (errorType != 8241) {
                                                i = 8242;
                                                if (errorType != 8242) {
                                                    i = 8244;
                                                    if (errorType != 8244) {
                                                        i = 8245;
                                                        if (errorType != 8245) {
                                                            switch (errorType) {
                                                                case 9000:
                                                                    return 9000;
                                                                case 9001:
                                                                    return 9001;
                                                                case 9002:
                                                                    return 9002;
                                                                case 9003:
                                                                    return 9003;
                                                                default:
                                                                    return 16393;
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return i;
    }

    public synchronized int getMostRecentDataFailCause() {
        ApnWithIwlanError apnWithIwlanError = this.mMostRecentError;
        if (apnWithIwlanError == null) {
            return 0;
        }
        return getDataFailCause(apnWithIwlanError.mIwlanError);
    }

    public synchronized Duration getRemainingBackoffDuration(String str) {
        Duration remainingBackoffDuration;
        try {
            RetryAction lastRetryAction = getLastRetryAction(str);
            if (lastRetryAction == null) {
                remainingBackoffDuration = UNSPECIFIED_RETRY_DURATION;
            } else {
                remainingBackoffDuration = getRemainingBackoffDuration(lastRetryAction);
            }
        } catch (Throwable th) {
            throw th;
        }
        return remainingBackoffDuration;
    }

    private static Duration getRemainingBackoffDuration(RetryAction retryAction) {
        Duration durationMinus = retryAction.totalBackoffDuration().minus(Duration.ofMillis(IwlanHelper.elapsedRealtime() - retryAction.lastErrorTime()));
        return durationMinus.isNegative() ? Duration.ZERO : durationMinus;
    }

    public synchronized int getLastErrorCountOfSameCause(String str) {
        RetryAction lastRetryAction;
        lastRetryAction = getLastRetryAction(str);
        return lastRetryAction != null ? lastRetryAction.errorCountOfSameCause() : 0;
    }

    public synchronized int getCurrentFqdnIndex(int i) {
        RetryAction lastRetryAction;
        lastRetryAction = getLastRetryAction(this.mMostRecentError.mApn);
        return lastRetryAction == null ? -1 : lastRetryAction.getCurrentFqdnIndex(i);
    }

    private synchronized RetryAction getLastRetryAction(String str) {
        ApnRetryActionStore apnRetryActionStore;
        apnRetryActionStore = (ApnRetryActionStore) this.mRetryActionStoreByApn.get(str);
        return apnRetryActionStore == null ? null : apnRetryActionStore.getLastRetryAction();
    }

    public synchronized IwlanError getLastError(String str) {
        IwlanError iwlanErrorError;
        try {
            RetryAction lastRetryAction = getLastRetryAction(str);
            if (lastRetryAction == null) {
                iwlanErrorError = new IwlanError(0);
            } else {
                iwlanErrorError = lastRetryAction.error();
            }
        } catch (Throwable th) {
            throw th;
        }
        return iwlanErrorError;
    }

    public synchronized boolean shouldRetryWithInitialAttach(String str) {
        RetryAction lastRetryAction;
        lastRetryAction = getLastRetryAction(str);
        return lastRetryAction != null && lastRetryAction.shouldRetryWithInitialAttach();
    }

    public void logErrorPolicies() {
        Log.d(this.LOG_TAG, "mCarrierConfigPolicies:");
        for (Map.Entry entry : this.mCarrierConfigPolicies.entrySet()) {
            Log.d(this.LOG_TAG, "Apn: " + ((String) entry.getKey()));
            Iterator it = ((List) entry.getValue()).iterator();
            while (it.hasNext()) {
                ((ErrorPolicy) it.next()).log();
            }
        }
        Log.d(this.LOG_TAG, "mDefaultPolicies:");
        for (Map.Entry entry2 : this.mDefaultPolicies.entrySet()) {
            Log.d(this.LOG_TAG, "Apn: " + ((String) entry2.getKey()));
            Iterator it2 = ((List) entry2.getValue()).iterator();
            while (it2.hasNext()) {
                ((ErrorPolicy) it2.next()).log();
            }
        }
    }

    public synchronized void dump(final PrintWriter printWriter) {
        printWriter.println("---- ErrorPolicyManager ----");
        this.mRetryActionStoreByApn.forEach(new BiConsumer() { // from class: com.google.android.iwlan.ErrorPolicyManager$$ExternalSyntheticLambda3
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) {
                ErrorPolicyManager.m1$r8$lambda$GUrH5PYXv_aWCLFuTSMx7vHBGQ(printWriter, (String) obj, (ErrorPolicyManager.ApnRetryActionStore) obj2);
            }
        });
        printWriter.println(this.mErrorStats);
        printWriter.println("----------------------------");
    }

    /* JADX INFO: renamed from: $r8$lambda$GUrH5PY-Xv_aWCLFuTSMx7vHBGQ, reason: not valid java name */
    public static /* synthetic */ void m1$r8$lambda$GUrH5PYXv_aWCLFuTSMx7vHBGQ(final PrintWriter printWriter, String str, ApnRetryActionStore apnRetryActionStore) {
        printWriter.println("APN: " + str);
        printWriter.println("Last RetryAction: " + apnRetryActionStore.getLastRetryAction());
        apnRetryActionStore.mLastRetryActionByCause.forEach(new BiConsumer() { // from class: com.google.android.iwlan.ErrorPolicyManager$$ExternalSyntheticLambda4
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) {
                ErrorPolicyManager.m2$r8$lambda$zUwTS_1ELGhKzuX39xf_rVZm3k(printWriter, (ErrorPolicyManager.ErrorCause) obj, (ErrorPolicyManager.RetryAction) obj2);
            }
        });
    }

    /* JADX INFO: renamed from: $r8$lambda$zUwTS_1ELGhKzuX39xf_-rVZm3k, reason: not valid java name */
    public static /* synthetic */ void m2$r8$lambda$zUwTS_1ELGhKzuX39xf_rVZm3k(PrintWriter printWriter, ErrorCause errorCause, RetryAction retryAction) {
        printWriter.println(errorCause);
        printWriter.println(retryAction);
    }

    private ErrorPolicyManager(Context context, int i) {
        HashMap map = new HashMap();
        this.mDefaultPolicies = map;
        this.mCarrierConfigPolicies = new HashMap();
        this.mRetryActionStoreByApn = new ConcurrentHashMap();
        this.mErrorStats = new ErrorStats();
        this.carrierId = -1;
        this.mContext = context;
        this.mSlotId = i;
        this.LOG_TAG = ErrorPolicyManager.class.getSimpleName() + "[" + i + "]";
        initHandler();
        try {
            map.putAll(readErrorPolicies(new JSONArray(IwlanCarrierConfig.getDefaultConfigString("iwlan.key_error_policy_config_string"))));
            this.mCarrierConfigErrorPolicyString = null;
            readFromCarrierConfig(IwlanHelper.getCarrierId(context, i));
            updateUnthrottlingEvents();
        } catch (IllegalArgumentException | JSONException e) {
            throw new AssertionError(e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public ErrorPolicy findErrorPolicy(String str, IwlanError iwlanError) {
        ErrorPolicy preferredErrorPolicy = this.mCarrierConfigPolicies.containsKey(str) ? getPreferredErrorPolicy((List) this.mCarrierConfigPolicies.get(str), iwlanError) : null;
        if (preferredErrorPolicy == null && this.mCarrierConfigPolicies.containsKey("*")) {
            preferredErrorPolicy = getPreferredErrorPolicy((List) this.mCarrierConfigPolicies.get("*"), iwlanError);
        }
        if (preferredErrorPolicy == null && this.mDefaultPolicies.containsKey(str)) {
            preferredErrorPolicy = getPreferredErrorPolicy((List) this.mDefaultPolicies.get(str), iwlanError);
        }
        if (preferredErrorPolicy == null && this.mDefaultPolicies.containsKey("*")) {
            preferredErrorPolicy = getPreferredErrorPolicy((List) this.mDefaultPolicies.get("*"), iwlanError);
        }
        if (preferredErrorPolicy != null) {
            return preferredErrorPolicy;
        }
        logErrorPolicies();
        Log.e(this.LOG_TAG, "No matched error policy");
        return FALLBACK_ERROR_POLICY;
    }

    private ErrorPolicy getPreferredErrorPolicy(List list, IwlanError iwlanError) {
        Iterator it = list.iterator();
        ErrorPolicy errorPolicy = null;
        while (it.hasNext()) {
            ErrorPolicy errorPolicy2 = (ErrorPolicy) it.next();
            if (errorPolicy2.match(iwlanError)) {
                if (!errorPolicy2.isFallback()) {
                    return errorPolicy2;
                }
                if (errorPolicy == null || errorPolicy2.getErrorType() != 2) {
                    errorPolicy = errorPolicy2;
                }
            }
        }
        return errorPolicy;
    }

    void initHandler() {
        this.mHandler = new EpmHandler(getLooper());
    }

    Looper getLooper() {
        HandlerThread handlerThread = new HandlerThread("ErrorPolicyManagerThread");
        this.mHandlerThread = handlerThread;
        handlerThread.start();
        return this.mHandlerThread.getLooper();
    }

    Map readErrorPolicies(JSONArray jSONArray) throws JSONException, IllegalArgumentException {
        HashMap map = new HashMap();
        for (int i = 0; i < jSONArray.length(); i++) {
            JSONObject jSONObject = jSONArray.getJSONObject(i);
            String strTrim = ((String) jSONObject.get("ApnName")).trim();
            JSONArray jSONArray2 = (JSONArray) jSONObject.get("ErrorTypes");
            for (int i2 = 0; i2 < jSONArray2.length(); i2++) {
                JSONObject jSONObject2 = jSONArray2.getJSONObject(i2);
                String strTrim2 = ((String) jSONObject2.get("ErrorType")).trim();
                JSONArray jSONArray3 = (JSONArray) jSONObject2.get("ErrorDetails");
                int errorPolicyErrorType = getErrorPolicyErrorType(strTrim2);
                if (errorPolicyErrorType == -1) {
                    throw new IllegalArgumentException("Unknown error type in the parsing");
                }
                List retryArray = parseRetryArray((JSONArray) jSONObject2.get("RetryArray"));
                ErrorPolicy.Builder unthrottlingEvents = builder().setErrorType(errorPolicyErrorType).setErrorDetails(parseErrorDetails(errorPolicyErrorType, jSONArray3)).setRetryArray(retryArray).setUnthrottlingEvents(parseUnthrottlingEvents((JSONArray) jSONObject2.get("UnthrottlingEvents")));
                if (!retryArray.isEmpty() && ((Integer) retryArray.get(retryArray.size() - 1)).intValue() == -1) {
                    unthrottlingEvents.setInfiniteRetriesWithLastRetryTime(true);
                }
                if (jSONObject2.has("NumAttemptsPerFqdn")) {
                    unthrottlingEvents.setNumAttemptsPerFqdn(Integer.valueOf(jSONObject2.getInt("NumAttemptsPerFqdn")));
                }
                if (jSONObject2.has("HandoverAttemptCount")) {
                    if (errorPolicyErrorType != 3) {
                        throw new IllegalArgumentException("Handover attempt count should not be applied when errorType is not explicitly defined as IKE_PROTOCOL_ERROR_TYPE");
                    }
                    unthrottlingEvents.setHandoverAttemptCount(Integer.valueOf(jSONObject2.getInt("HandoverAttemptCount")));
                }
                ErrorPolicy errorPolicyBuild = unthrottlingEvents.build();
                map.putIfAbsent(strTrim, new ArrayList());
                ((List) map.get(strTrim)).add(errorPolicyBuild);
            }
        }
        return map;
    }

    private List parseRetryArray(JSONArray jSONArray) {
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < jSONArray.length(); i++) {
            String strTrim = jSONArray.getString(i).trim();
            if (strTrim.equals("-1") && (i != jSONArray.length() - 1 || i == 0)) {
                throw new IllegalArgumentException("Misplaced -1 in retry array");
            }
            if (TextUtils.isDigitsOnly(strTrim) || strTrim.equals("-1")) {
                arrayList.add(Integer.valueOf(Integer.parseInt(strTrim)));
            } else if (strTrim.contains("+r")) {
                String[] strArrSplit = strTrim.split("\\+r");
                if (strArrSplit.length == 2 && TextUtils.isDigitsOnly(strArrSplit[0]) && TextUtils.isDigitsOnly(strArrSplit[1])) {
                    arrayList.add(Integer.valueOf(Integer.parseInt(strArrSplit[0]) + ((int) (Math.random() * Long.parseLong(strArrSplit[1])))));
                } else {
                    throw new IllegalArgumentException("Randomized Retry time is not in acceptable format");
                }
            } else {
                throw new IllegalArgumentException("Retry time is not in acceptable format");
            }
        }
        return arrayList;
    }

    private List parseUnthrottlingEvents(JSONArray jSONArray) throws JSONException {
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < jSONArray.length(); i++) {
            int unthrottlingEvent = IwlanEventListener.getUnthrottlingEvent(jSONArray.getString(i).trim());
            if (unthrottlingEvent == -1) {
                throw new IllegalArgumentException("Unexpected unthrottlingEvent " + jSONArray.getString(i));
            }
            arrayList.add(Integer.valueOf(unthrottlingEvent));
        }
        return arrayList;
    }

    private List parseErrorDetails(int i, JSONArray jSONArray) {
        boolean zVerifyGenericErrorDetail;
        ArrayList arrayList = new ArrayList();
        for (int i2 = 0; i2 < jSONArray.length(); i2++) {
            String strTrim = jSONArray.getString(i2).trim();
            if (i != 2) {
                zVerifyGenericErrorDetail = i != 3 ? true : verifyIkeProtocolErrorDetail(strTrim);
            } else {
                zVerifyGenericErrorDetail = verifyGenericErrorDetail(strTrim);
            }
            if (!zVerifyGenericErrorDetail) {
                throw new IllegalArgumentException("Invalid ErrorDetail: " + strTrim + " for ErrorType: " + i);
            }
            arrayList.add(strTrim);
        }
        return arrayList;
    }

    private boolean verifyIkeProtocolErrorDetail(String str) {
        boolean z = true;
        if (!str.contains("-")) {
            return str.equals("*") || TextUtils.isDigitsOnly(str);
        }
        String[] strArrSplit = str.split("-");
        if (strArrSplit.length != 2) {
            return false;
        }
        for (String str2 : strArrSplit) {
            if (!TextUtils.isDigitsOnly(str2)) {
                z = false;
            }
        }
        return z;
    }

    private boolean verifyGenericErrorDetail(String str) {
        for (String str2 : GENERIC_ERROR_DETAIL_STRINGS) {
            if (str.equals(str2)) {
                return true;
            }
        }
        return false;
    }

    private int getErrorPolicyErrorType(String str) {
        str.hashCode();
        switch (str) {
            case "IKE_PROTOCOL_ERROR_TYPE":
                return 3;
            case "*":
                return 1;
            case "GENERIC_ERROR_TYPE":
                return 2;
            default:
                return -1;
        }
    }

    private synchronized Set getAllUnthrottlingEvents() {
        HashSet hashSet;
        try {
            hashSet = new HashSet();
            Iterator it = this.mCarrierConfigPolicies.entrySet().iterator();
            while (it.hasNext()) {
                Iterator it2 = ((List) ((Map.Entry) it.next()).getValue()).iterator();
                while (it2.hasNext()) {
                    hashSet.addAll(((ErrorPolicy) it2.next()).unthrottlingEvents());
                }
            }
            Iterator it3 = this.mDefaultPolicies.entrySet().iterator();
            while (it3.hasNext()) {
                Iterator it4 = ((List) ((Map.Entry) it3.next()).getValue()).iterator();
                while (it4.hasNext()) {
                    hashSet.addAll(((ErrorPolicy) it4.next()).unthrottlingEvents());
                }
            }
            hashSet.add(1);
        } catch (Throwable th) {
            throw th;
        }
        return hashSet;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void readFromCarrierConfig(int i) {
        try {
            String configString = IwlanCarrierConfig.getConfigString(this.mContext, this.mSlotId, "iwlan.key_error_policy_config_string");
            if (configString == null) {
                Log.e(this.LOG_TAG, "ErrorPolicy from Carrier Config is NULL");
                this.mCarrierConfigPolicies.clear();
                this.mCarrierConfigErrorPolicyString = null;
                return;
            }
            try {
                Map errorPolicies = readErrorPolicies(new JSONArray(configString));
                if (!errorPolicies.isEmpty()) {
                    this.mCarrierConfigErrorPolicyString = configString;
                    this.carrierId = i;
                    this.mCarrierConfigPolicies.clear();
                    this.mCarrierConfigPolicies.putAll(errorPolicies);
                }
            } catch (IllegalArgumentException | JSONException e) {
                Log.e(this.LOG_TAG, "Unable to parse the ErrorPolicy from CarrierConfig\n".concat(configString));
                this.mCarrierConfigPolicies.clear();
                this.mCarrierConfigErrorPolicyString = null;
                e.printStackTrace();
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateUnthrottlingEvents() {
        String string;
        Set set = this.mUnthrottlingEvents;
        Set allUnthrottlingEvents = getAllUnthrottlingEvents();
        this.mUnthrottlingEvents = getAllUnthrottlingEvents();
        if (set != null) {
            allUnthrottlingEvents.removeAll(set);
            set.removeAll(this.mUnthrottlingEvents);
        }
        IwlanEventListener.getInstance(this.mContext, this.mSlotId).addEventListener(new ArrayList(allUnthrottlingEvents), this.mHandler);
        if (set != null) {
            IwlanEventListener.getInstance(this.mContext, this.mSlotId).removeEventListener(new ArrayList(set), this.mHandler);
        }
        String str = this.LOG_TAG;
        StringBuilder sb = new StringBuilder("UnthrottlingEvents: ");
        Set set2 = this.mUnthrottlingEvents;
        if (set2 != null) {
            string = Arrays.toString(set2.toArray());
        } else {
            string = "null";
        }
        sb.append(string);
        Log.d(str, sb.toString());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void unthrottleLastErrorOnEvent(final int i) {
        Log.d(this.LOG_TAG, "unthrottleLastErrorOnEvent: " + i);
        this.mRetryActionStoreByApn.forEach(new BiConsumer() { // from class: com.google.android.iwlan.ErrorPolicyManager$$ExternalSyntheticLambda5
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) {
                ((ErrorPolicyManager.ApnRetryActionStore) obj2).handleUnthrottlingEvent(i);
            }
        });
        if (i == 1) {
            this.mRetryActionStoreByApn.clear();
        }
    }

    ErrorStats getErrorStats() {
        return this.mErrorStats;
    }

    abstract class ErrorPolicy {
        private static final String LOG_TAG = ErrorPolicyManager.class.getSimpleName();

        abstract List errorDetails();

        abstract int errorType();

        abstract Optional handoverAttemptCount();

        abstract boolean infiniteRetriesWithLastRetryTime();

        abstract Optional numAttemptsPerFqdn();

        abstract List retryArray();

        abstract List unthrottlingEvents();

        ErrorPolicy() {
        }

        abstract class Builder {
            abstract ErrorPolicy build();

            abstract Builder setErrorDetails(List list);

            abstract Builder setErrorType(int i);

            abstract Builder setHandoverAttemptCount(Integer num);

            abstract Builder setInfiniteRetriesWithLastRetryTime(boolean z);

            abstract Builder setNumAttemptsPerFqdn(Integer num);

            abstract Builder setRetryArray(List list);

            abstract Builder setUnthrottlingEvents(List list);

            Builder() {
            }
        }

        /* JADX WARN: Code duplicated, block: B:11:0x003c  */
        long getRetryTime(int i) {
            long jIntValue;
            if (retryArray().size() <= 0) {
                jIntValue = -1;
            } else {
                if (infiniteRetriesWithLastRetryTime()) {
                    i = Math.min(i, retryArray().size() - 2);
                }
                if (i < 0 || i >= retryArray().size()) {
                    jIntValue = -1;
                } else {
                    jIntValue = ((Integer) retryArray().get(i)).intValue();
                }
            }
            if (jIntValue == -1) {
                return 86400L;
            }
            return jIntValue;
        }

        int getCurrentFqdnIndex(int i, int i2) {
            if (numAttemptsPerFqdn().isEmpty() || retryArray().size() <= 0) {
                return -1;
            }
            return ((i + 1) / ((Integer) numAttemptsPerFqdn().get()).intValue()) % i2;
        }

        int getErrorType() {
            return errorType();
        }

        int getHandoverAttemptCount() {
            return ((Integer) handoverAttemptCount().orElse(Integer.MAX_VALUE)).intValue();
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public synchronized boolean canUnthrottle(int i) {
            return unthrottlingEvents().contains(Integer.valueOf(i));
        }

        boolean match(IwlanError iwlanError) {
            String genericErrorDetailString;
            if (errorType() == 1) {
                return true;
            }
            if (errorType() == 3 && iwlanError.getErrorType() == 1) {
                genericErrorDetailString = String.valueOf(((IkeProtocolException) iwlanError.getException()).getErrorType());
            } else {
                if (errorType() == 2) {
                    genericErrorDetailString = getGenericErrorDetailString(iwlanError);
                    if (genericErrorDetailString.equals("UNKNOWN")) {
                        return false;
                    }
                }
                return false;
            }
            for (String str : errorDetails()) {
                if (errorType() == 3 && iwlanError.getErrorType() == 1 && str.contains("-")) {
                    String[] strArrSplit = str.split("-");
                    int i = Integer.parseInt(strArrSplit[0]);
                    int i2 = Integer.parseInt(strArrSplit[1]);
                    int i3 = Integer.parseInt(genericErrorDetailString);
                    if (i3 >= i && i3 <= i2) {
                        return true;
                    }
                } else if (str.equals(genericErrorDetailString) || str.equals("*")) {
                    return true;
                }
            }
            return false;
        }

        void log() {
            String str = LOG_TAG;
            Log.d(str, "ErrorType: " + errorType());
            Log.d(str, "ErrorDetail: " + Arrays.toString(errorDetails().toArray()));
            Log.d(str, "RetryArray: " + Arrays.toString(retryArray().toArray()));
            Log.d(str, "InfiniteRetriesWithLastRetryTime: " + infiniteRetriesWithLastRetryTime());
            Log.d(str, "UnthrottlingEvents: " + Arrays.toString(unthrottlingEvents().toArray()));
            Log.d(str, "NumAttemptsPerFqdn: " + numAttemptsPerFqdn());
            Log.d(str, "handoverAttemptCount: " + handoverAttemptCount());
        }

        boolean isFallback() {
            return errorType() == 1 || (errorDetails().size() == 1 && ((String) errorDetails().get(0)).equals("*"));
        }

        String getGenericErrorDetailString(IwlanError iwlanError) {
            int errorType = iwlanError.getErrorType();
            if (errorType == 2) {
                return "IO_EXCEPTION";
            }
            if (errorType == 8) {
                return "IKE_NETWORK_LOST_EXCEPTION";
            }
            if (errorType == 4) {
                return "SERVER_SELECTION_FAILED";
            }
            if (errorType == 5) {
                return "TUNNEL_TRANSFORM_FAILED";
            }
            switch (errorType) {
                case 10:
                    return "EPDG_ADDRESS_ONLY_IPV4_ALLOWED";
                case 11:
                    return "EPDG_ADDRESS_ONLY_IPV6_ALLOWED";
                case 12:
                    return "IKE_INIT_TIMEOUT";
                case 13:
                    return "IKE_MOBILITY_TIMEOUT";
                case 14:
                    return "IKE_DPD_TIMEOUT";
                default:
                    return "UNKNOWN";
            }
        }
    }

    final class PolicyDerivedRetryAction extends Record implements RetryAction {
        private final int currentRetryIndex;
        private final IwlanError error;
        private final int errorCountOfSameCause;
        private final ErrorPolicy errorPolicy;
        private final long lastErrorTime;

        private /* synthetic */ boolean $record$equals(Object obj) {
            if (!(obj instanceof PolicyDerivedRetryAction)) {
                return false;
            }
            PolicyDerivedRetryAction policyDerivedRetryAction = (PolicyDerivedRetryAction) obj;
            return this.errorCountOfSameCause == policyDerivedRetryAction.errorCountOfSameCause && this.currentRetryIndex == policyDerivedRetryAction.currentRetryIndex && this.lastErrorTime == policyDerivedRetryAction.lastErrorTime && Objects.equals(this.error, policyDerivedRetryAction.error) && Objects.equals(this.errorPolicy, policyDerivedRetryAction.errorPolicy);
        }

        private /* synthetic */ Object[] $record$getFieldsAsObjects() {
            return new Object[]{this.error, this.errorPolicy, Long.valueOf(this.lastErrorTime), Integer.valueOf(this.errorCountOfSameCause), Integer.valueOf(this.currentRetryIndex)};
        }

        PolicyDerivedRetryAction(IwlanError iwlanError, ErrorPolicy errorPolicy, long j, int i, int i2) {
            this.error = iwlanError;
            this.errorPolicy = errorPolicy;
            this.lastErrorTime = j;
            this.errorCountOfSameCause = i;
            this.currentRetryIndex = i2;
        }

        public int currentRetryIndex() {
            return this.currentRetryIndex;
        }

        @Override // java.lang.Record
        public final boolean equals(Object obj) {
            return $record$equals(obj);
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.RetryAction
        public IwlanError error() {
            return this.error;
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.RetryAction
        public int errorCountOfSameCause() {
            return this.errorCountOfSameCause;
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.RetryAction
        public ErrorPolicy errorPolicy() {
            return this.errorPolicy;
        }

        @Override // java.lang.Record
        public final int hashCode() {
            return ErrorPolicyManager$PolicyDerivedRetryAction$$ExternalSyntheticRecord0.m(this.errorCountOfSameCause, this.currentRetryIndex, this.lastErrorTime, this.error, this.errorPolicy);
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.RetryAction
        public long lastErrorTime() {
            return this.lastErrorTime;
        }

        @Override // java.lang.Record
        public final String toString() {
            return ErrorPolicyManager$IkeBackoffNotifyRetryAction$$ExternalSyntheticRecord0.m($record$getFieldsAsObjects(), PolicyDerivedRetryAction.class, "error;errorPolicy;lastErrorTime;errorCountOfSameCause;currentRetryIndex");
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.RetryAction
        public Duration totalBackoffDuration() {
            return Duration.ofSeconds(errorPolicy().getRetryTime(currentRetryIndex()));
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.RetryAction
        public int getCurrentFqdnIndex(int i) {
            return errorPolicy().getCurrentFqdnIndex(currentRetryIndex(), i);
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.RetryAction
        public boolean shouldRetryWithInitialAttach() {
            ErrorPolicy errorPolicy = errorPolicy();
            return errorPolicy.getErrorType() == 3 && currentRetryIndex() + 1 >= errorPolicy.getHandoverAttemptCount();
        }
    }

    final class IkeBackoffNotifyRetryAction extends Record implements RetryAction {
        private final IwlanError error;
        private final int errorCountOfSameCause;
        private final ErrorPolicy errorPolicy;
        private final long lastErrorTime;
        private final Duration totalBackoffDuration;

        private /* synthetic */ boolean $record$equals(Object obj) {
            if (!(obj instanceof IkeBackoffNotifyRetryAction)) {
                return false;
            }
            IkeBackoffNotifyRetryAction ikeBackoffNotifyRetryAction = (IkeBackoffNotifyRetryAction) obj;
            return this.errorCountOfSameCause == ikeBackoffNotifyRetryAction.errorCountOfSameCause && this.lastErrorTime == ikeBackoffNotifyRetryAction.lastErrorTime && Objects.equals(this.error, ikeBackoffNotifyRetryAction.error) && Objects.equals(this.errorPolicy, ikeBackoffNotifyRetryAction.errorPolicy) && Objects.equals(this.totalBackoffDuration, ikeBackoffNotifyRetryAction.totalBackoffDuration);
        }

        private /* synthetic */ Object[] $record$getFieldsAsObjects() {
            return new Object[]{this.error, this.errorPolicy, Long.valueOf(this.lastErrorTime), Integer.valueOf(this.errorCountOfSameCause), this.totalBackoffDuration};
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.RetryAction
        public int getCurrentFqdnIndex(int i) {
            return 0;
        }

        IkeBackoffNotifyRetryAction(IwlanError iwlanError, ErrorPolicy errorPolicy, long j, int i, Duration duration) {
            this.error = iwlanError;
            this.errorPolicy = errorPolicy;
            this.lastErrorTime = j;
            this.errorCountOfSameCause = i;
            this.totalBackoffDuration = duration;
        }

        @Override // java.lang.Record
        public final boolean equals(Object obj) {
            return $record$equals(obj);
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.RetryAction
        public IwlanError error() {
            return this.error;
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.RetryAction
        public int errorCountOfSameCause() {
            return this.errorCountOfSameCause;
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.RetryAction
        public ErrorPolicy errorPolicy() {
            return this.errorPolicy;
        }

        @Override // java.lang.Record
        public final int hashCode() {
            return ErrorPolicyManager$IkeBackoffNotifyRetryAction$$ExternalSyntheticRecord1.m(this.errorCountOfSameCause, this.lastErrorTime, this.error, this.errorPolicy, this.totalBackoffDuration);
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.RetryAction
        public long lastErrorTime() {
            return this.lastErrorTime;
        }

        @Override // java.lang.Record
        public final String toString() {
            return ErrorPolicyManager$IkeBackoffNotifyRetryAction$$ExternalSyntheticRecord0.m($record$getFieldsAsObjects(), IkeBackoffNotifyRetryAction.class, "error;errorPolicy;lastErrorTime;errorCountOfSameCause;totalBackoffDuration");
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.RetryAction
        public Duration totalBackoffDuration() {
            return this.totalBackoffDuration;
        }

        @Override // com.google.android.iwlan.ErrorPolicyManager.RetryAction
        public boolean shouldRetryWithInitialAttach() {
            ErrorPolicy errorPolicy = errorPolicy();
            return errorPolicy.getErrorType() == 3 && errorPolicy.getHandoverAttemptCount() == 0;
        }
    }

    interface ErrorCause {
        int iwlanErrorType();

        static ErrorCause fromIwlanError(IwlanError iwlanError) {
            if (iwlanError.getErrorType() == 1) {
                return new AutoValue_ErrorPolicyManager_IkeProtocolErrorCause(((IkeProtocolException) iwlanError.getException()).getErrorType());
            }
            return new AutoValue_ErrorPolicyManager_NonIkeProtocolErrorCause(iwlanError.getErrorType());
        }
    }

    abstract class NonIkeProtocolErrorCause implements ErrorCause {
        NonIkeProtocolErrorCause() {
        }
    }

    abstract class IkeProtocolErrorCause implements ErrorCause {
        abstract int ikeProtocolErrorType();

        IkeProtocolErrorCause() {
        }
    }

    class ApnRetryActionStore {
        final String mApn;
        RetryAction mLastRetryAction;
        final ConcurrentHashMap mLastRetryActionByCause = new ConcurrentHashMap();

        ApnRetryActionStore(String str) {
            this.mApn = str;
        }

        private boolean shouldAccumulateRetryIndex(RetryAction retryAction, IwlanError iwlanError) {
            if (!(retryAction instanceof PolicyDerivedRetryAction)) {
                return false;
            }
            boolean z = retryAction.error().equals(iwlanError) || (iwlanError.getErrorType() == 1 && retryAction.error().getErrorType() == 1);
            if (!z) {
                Log.d(ErrorPolicyManager.this.LOG_TAG, "Doesn't match to the previous error" + iwlanError);
            }
            return z;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public PolicyDerivedRetryAction generateRetryAction(IwlanError iwlanError) {
            ErrorCause errorCauseFromIwlanError = ErrorCause.fromIwlanError(iwlanError);
            RetryAction retryAction = (RetryAction) this.mLastRetryActionByCause.get(errorCauseFromIwlanError);
            PolicyDerivedRetryAction policyDerivedRetryAction = new PolicyDerivedRetryAction(iwlanError, ErrorPolicyManager.this.findErrorPolicy(this.mApn, iwlanError), IwlanHelper.elapsedRealtime(), retryAction != null ? retryAction.errorCountOfSameCause() + 1 : 1, shouldAccumulateRetryIndex(retryAction, iwlanError) ? ((PolicyDerivedRetryAction) retryAction).currentRetryIndex() + 1 : 0);
            this.mLastRetryActionByCause.put(errorCauseFromIwlanError, policyDerivedRetryAction);
            this.mLastRetryAction = policyDerivedRetryAction;
            return policyDerivedRetryAction;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public IkeBackoffNotifyRetryAction generateRetryAction(IwlanError iwlanError, Duration duration) {
            ErrorCause errorCauseFromIwlanError = ErrorCause.fromIwlanError(iwlanError);
            RetryAction retryAction = (RetryAction) this.mLastRetryActionByCause.get(errorCauseFromIwlanError);
            IkeBackoffNotifyRetryAction ikeBackoffNotifyRetryAction = new IkeBackoffNotifyRetryAction(iwlanError, ErrorPolicyManager.this.findErrorPolicy(this.mApn, iwlanError), IwlanHelper.elapsedRealtime(), retryAction != null ? 1 + retryAction.errorCountOfSameCause() : 1, duration);
            this.mLastRetryActionByCause.put(errorCauseFromIwlanError, ikeBackoffNotifyRetryAction);
            this.mLastRetryAction = ikeBackoffNotifyRetryAction;
            return ikeBackoffNotifyRetryAction;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void handleUnthrottlingEvent(final int i) {
            ConcurrentHashMap concurrentHashMap = this.mLastRetryActionByCause;
            if (i == 1) {
                concurrentHashMap.clear();
            } else {
                concurrentHashMap.entrySet().removeIf(new Predicate() { // from class: com.google.android.iwlan.ErrorPolicyManager$ApnRetryActionStore$$ExternalSyntheticLambda0
                    @Override // java.util.function.Predicate
                    public final boolean test(Object obj) {
                        return ((ErrorPolicyManager.RetryAction) ((Map.Entry) obj).getValue()).errorPolicy().canUnthrottle(i);
                    }
                });
            }
            DataService.DataServiceProvider dataServiceProvider = IwlanDataService.getDataServiceProvider(ErrorPolicyManager.this.mSlotId);
            boolean z = i == 1;
            RetryAction retryAction = this.mLastRetryAction;
            boolean z2 = retryAction != null && retryAction.errorPolicy().canUnthrottle(i);
            if (z || z2) {
                this.mLastRetryAction = null;
                if (dataServiceProvider == null) {
                    Log.w(ErrorPolicyManager.this.LOG_TAG, "DataServiceProvider not found for slot: " + ErrorPolicyManager.this.mSlotId);
                    return;
                }
                dataServiceProvider.notifyApnUnthrottled(this.mApn);
                Log.d(ErrorPolicyManager.this.LOG_TAG, "unthrottled error for: " + this.mApn);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public RetryAction getLastRetryAction() {
            return this.mLastRetryAction;
        }
    }

    class ApnWithIwlanError {
        final String mApn;
        final IwlanError mIwlanError;

        ApnWithIwlanError(String str, IwlanError iwlanError) {
            this.mApn = str;
            this.mIwlanError = iwlanError;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isValidCarrierConfigChangedEvent(int i) {
        String str;
        String configString = IwlanCarrierConfig.getConfigString(this.mContext, this.mSlotId, "iwlan.key_error_policy_config_string");
        if (i != this.carrierId || (str = this.mCarrierConfigErrorPolicyString) == null) {
            return true;
        }
        return (configString == null || Objects.equals(str, configString)) ? false : true;
    }

    final class EpmHandler extends Handler {
        private final String TAG;

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            Log.d(this.TAG, "msg.what = " + message.what);
            int i = message.what;
            if (i != 1) {
                if (i == 2 || i == 3 || i == 4 || i == 5 || i == 7) {
                    ErrorPolicyManager.this.unthrottleLastErrorOnEvent(i);
                    return;
                } else {
                    Log.d(this.TAG, "Unknown message received!");
                    return;
                }
            }
            Log.d(this.TAG, "On CARRIER_CONFIG_CHANGED_EVENT");
            int carrierId = IwlanHelper.getCarrierId(ErrorPolicyManager.this.mContext, ErrorPolicyManager.this.mSlotId);
            if (ErrorPolicyManager.this.isValidCarrierConfigChangedEvent(carrierId)) {
                Log.d(this.TAG, "Unthrottle last error and read from carrier config");
                ErrorPolicyManager.this.unthrottleLastErrorOnEvent(1);
                ErrorPolicyManager.this.readFromCarrierConfig(carrierId);
                ErrorPolicyManager.this.updateUnthrottlingEvents();
            }
        }

        EpmHandler(Looper looper) {
            super(looper);
            this.TAG = EpmHandler.class.getSimpleName();
        }
    }

    class ErrorStats {
        Map mStats = new HashMap();
        private Date mStartTime = Calendar.getInstance().getTime();
        private int mStatCount = 0;

        ErrorStats() {
        }

        void update(String str, IwlanError iwlanError) {
            if (this.mStats.size() >= 10 || this.mStatCount >= 1000) {
                reset();
            }
            if (!this.mStats.containsKey(str)) {
                this.mStats.put(str, new HashMap());
            }
            Map map = (Map) this.mStats.get(str);
            String string = iwlanError.toString();
            if (!map.containsKey(string)) {
                map.put(string, 0L);
            }
            map.put(string, Long.valueOf(((Long) map.get(string)).longValue() + 1));
            this.mStats.put(str, map);
            this.mStatCount++;
        }

        void reset() {
            this.mStartTime = Calendar.getInstance().getTime();
            this.mStats = new HashMap();
            this.mStatCount = 0;
        }

        public String toString() {
            StringBuilder sb = new StringBuilder("mStartTime: ");
            sb.append(this.mStartTime);
            sb.append("\nErrorStats");
            for (Map.Entry entry : this.mStats.entrySet()) {
                sb.append("\n\tApn: ");
                sb.append((String) entry.getKey());
                for (Map.Entry entry2 : ((Map) entry.getValue()).entrySet()) {
                    sb.append("\n\t  ");
                    sb.append((String) entry2.getKey());
                    sb.append(" : ");
                    sb.append(entry2.getValue());
                }
            }
            return sb.toString();
        }
    }
}
