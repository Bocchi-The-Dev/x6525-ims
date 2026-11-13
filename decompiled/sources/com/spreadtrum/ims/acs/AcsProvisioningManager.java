package com.spreadtrum.ims.acs;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.telephony.TelephonyManager;
import android.telephony.ims.ProvisioningManager;
import android.telephony.ims.RcsConfig;
import android.text.TextUtils;
import android.util.Log;
import com.android.ims.internal.ContactId;
import com.android.ims.internal.PhoneNumber;
import com.android.internal.telephony.uicc.IccUtils;
import com.android.unisoc.telephony.RadioInteractorListener;
import com.spreadtrum.ims.ImsServiceImpl;
import com.spreadtrum.ims.datachannel.ImsDataChannel;
import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.Locale;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class AcsProvisioningManager {
    public static final String ACTION_RETRY = "com.spreadtrum.ims.acs.AcsController.ACTION_RETRY";
    private static final int BUFFER_READER_SIZE = 1000;
    private static final int HTTP_STATUS_ERROR_NETWORK_AUTHENTICATION_REQUIRED = 511;
    private static final String LOG_TAG = "AcsProvisioningManager";
    private static final int OTP_TIME_OUT = 120000;
    private static final String PARAM_CLIENT_VENDOR = "client_vendor";
    private static final String PARAM_CLIENT_VERSION = "client_version";
    private static final String PARAM_IMEI = "IMEI";
    private static final String PARAM_IMSI = "IMSI";
    private static final String PARAM_MSISDN = "msisdn";
    private static final String PARAM_RCS_PROFILE = "rcs_profile";
    private static final String PARAM_RCS_VERSION = "rcs_version";
    private static final String PARAM_SMS_PORT = "SMS_port";
    private static final String PARAM_TERMINAL_MODEL = "terminal_model";
    private static final String PARAM_TERMINAL_SW_VERSION = "terminal_sw_version";
    private static final String PARAM_TERMINAL_VENDOR = "terminal_vendor";
    private static final String PARAM_TOKEN = "token";
    private static final String PARAM_VERS = "vers";
    public static final String PDUS = "pdus";
    private static final String PROVISIONING_OPERATIONS_THREAD_NAME = "ProvisioningOps";
    private static final String PROVISIONING_URI_FILENAME = "rcs_provisioning_uri.txt";
    private static final String RESULT_CONTENT = "Otp sent to terminal";
    private static final String RESULT_VALIDITY = "VALIDITY";
    private static final String RESULT_VERSION = "version";
    private static final int RETRY_MAX_COUNT_OTP = 10;
    private static final long SECONDS_TO_MILLISECONDS_CONVERSION_RATE = 1000;
    private static Uri.Builder mHttpsReqUriBuilder;
    private AcsController mAcsController;
    private AcsProvisioningConnection mAcsProvisioningConn;
    private AcsProvisioningSMS mAcsProvisioningSMS;
    private final Context mCtx;
    private boolean mFirstProvAfterBoot;
    private int mPhoneId;
    private Handler mProvisioningOperationHandler;
    private final PendingIntent mRetryIntent;
    private int mServiceId;
    private TelephonyManager mTelephonyManager;
    private boolean mWaitingForOTP;
    public static final String UTF8_STR = "utf-8";
    public static final Charset UTF8 = Charset.forName(UTF8_STR);
    public static int NETWORK_ACCESS_UNKNOWN = -1;
    public static int NETWORK_ACCESS_2G = 0;
    public static int NETWORK_ACCESS_3G = 1;
    public static int NETWORK_ACCESS_3GPLUS = 2;
    public static int NETWORK_ACCESS_WIFI = 3;
    public static int NETWORK_ACCESS_4G = 4;
    private int mRetryCount = 0;
    private int mRetryAfter511ErrorCount = 0;

    public AcsProvisioningManager(Context context, int phoneId, AcsController controller, boolean first) {
        this.mFirstProvAfterBoot = false;
        this.mCtx = context;
        this.mPhoneId = phoneId;
        this.mServiceId = phoneId + 1;
        this.mAcsController = controller;
        this.mFirstProvAfterBoot = first;
        this.mTelephonyManager = (TelephonyManager) context.getSystemService("phone");
        this.mRetryIntent = PendingIntent.getBroadcast(this.mCtx, 0, new Intent(ACTION_RETRY + this.mPhoneId), RadioInteractorListener.LISTEN_NR_CFG_INFO_EVENT);
    }

    private String readStream(InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        try {
            BufferedReader r = new BufferedReader(new InputStreamReader(in, UTF8), 1000);
            for (String line = r.readLine(); line != null; line = r.readLine()) {
                sb.append(line);
            }
            String line2 = sb.toString();
            return line2;
        } finally {
            tryToClose(in);
        }
    }

    public void initialize() {
        this.mProvisioningOperationHandler = allocateBgHandler(PROVISIONING_OPERATIONS_THREAD_NAME);
        this.mAcsProvisioningConn = new AcsProvisioningConnection(this, this.mCtx);
        this.mAcsProvisioningSMS = new AcsProvisioningSMS(this, this.mCtx);
    }

    private Handler allocateBgHandler(String threadName) {
        HandlerThread thread = new HandlerThread(threadName);
        thread.start();
        return new Handler(thread.getLooper());
    }

    boolean connectionEvent(String action) throws IOException {
        try {
            if (!"android.net.conn.CONNECTIVITY_CHANGE".equals(action)) {
                return false;
            }
            NetworkInfo networkInfo = this.mAcsProvisioningConn.getActiveNetworkInfo();
            if (networkInfo == null) {
                return false;
            }
            if (!networkInfo.isConnected()) {
                log("Disconnection from network");
                return false;
            }
            log("Connected to data network");
            updateConfig();
            return true;
        } finally {
            this.mAcsProvisioningConn.unregisterNetworkStateListener();
        }
    }

    public HttpURLConnection executeHttpRequest(boolean secured, String request) throws IOException {
        String protocol = secured ? "https" : "http";
        URL url = new URL(protocol + "://" + request);
        HttpURLConnection cnx = (HttpURLConnection) url.openConnection();
        cnx.setRequestProperty("Accept-Language", AcsProvisioningUtils.getUserLanguage());
        return cnx;
    }

    private String getHttpsRequestArguments(String smsPort, String token, ContactId msisdn) {
        if (mHttpsReqUriBuilder == null) {
            mHttpsReqUriBuilder = new Uri.Builder();
            mHttpsReqUriBuilder.appendQueryParameter(PARAM_TERMINAL_VENDOR, TerminalInfo.getTerminalVendor());
            mHttpsReqUriBuilder.appendQueryParameter(PARAM_TERMINAL_MODEL, TerminalInfo.getTerminalModel());
            mHttpsReqUriBuilder.appendQueryParameter(PARAM_TERMINAL_SW_VERSION, TerminalInfo.getTerminalSoftwareVersion());
            SharedPreferences preferences = this.mCtx.getSharedPreferences(AcsUtils.ACS_PREFS_NAME, 0);
            preferences.edit();
            mHttpsReqUriBuilder.appendQueryParameter("client_vendor", preferences.getString("client_vendor" + this.mPhoneId, ""));
            mHttpsReqUriBuilder.appendQueryParameter("client_version", preferences.getString("client_version" + this.mPhoneId, ""));
            mHttpsReqUriBuilder.appendQueryParameter("rcs_profile", preferences.getString("rcs_profile" + this.mPhoneId, ""));
            mHttpsReqUriBuilder.appendQueryParameter("rcs_version", preferences.getString("rcs_version" + this.mPhoneId, ""));
        }
        Uri.Builder uriBuilder = mHttpsReqUriBuilder.build().buildUpon();
        byte[] config = RcsConfig.loadRcsConfigForSub(this.mCtx, AcsUtils.getSubIdByPhoneId(this.mPhoneId), false);
        RcsConfig rcsConfig = new RcsConfig(config);
        uriBuilder.appendQueryParameter(PARAM_VERS, rcsConfig.getString(PARAM_VERS, ImsDataChannel.STREAM_ID_BOOTSTRAP_0));
        uriBuilder.appendQueryParameter(PARAM_IMEI, this.mTelephonyManager.getImei(this.mPhoneId));
        uriBuilder.appendQueryParameter(PARAM_IMSI, this.mTelephonyManager.getSubscriberId(AcsUtils.getSubIdByPhoneId(this.mPhoneId)));
        if (smsPort != null) {
            uriBuilder.appendQueryParameter(PARAM_SMS_PORT, smsPort);
        }
        if (msisdn != null) {
            uriBuilder.appendQueryParameter(PARAM_MSISDN, msisdn.toString());
        }
        if (getNetworkAccessType(this.mCtx) == NETWORK_ACCESS_WIFI) {
            uriBuilder.appendQueryParameter(PARAM_TOKEN, token != null ? token : "");
        }
        return uriBuilder.toString();
    }

    /* JADX WARN: Code duplicated, block: B:115:0x00d5 A[EXC_TOP_SPLITTER, PHI: r2
      0x00d5: PHI (r2v1 'msisdn' com.android.ims.internal.ContactId) = 
      (r2v0 'msisdn' com.android.ims.internal.ContactId)
      (r2v0 'msisdn' com.android.ims.internal.ContactId)
      (r2v0 'msisdn' com.android.ims.internal.ContactId)
      (r2v15 'msisdn' com.android.ims.internal.ContactId)
     binds: [B:3:0x004a, B:5:0x004e, B:7:0x0052, B:26:0x00c3] A[DONT_GENERATE, DONT_INLINE], SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:35:0x0128 A[Catch: all -> 0x00cf, TRY_ENTER, TryCatch #3 {all -> 0x00cf, blocks: (B:13:0x0085, B:15:0x008b, B:17:0x00a8, B:26:0x00c3, B:35:0x0128, B:37:0x012e, B:50:0x01bd, B:52:0x01c3, B:55:0x01ed, B:64:0x020a), top: B:117:0x0085 }] */
    /* JADX WARN: Code duplicated, block: B:40:0x0154  */
    /* JADX WARN: Code duplicated, block: B:41:0x015e  */
    /* JADX WARN: Code duplicated, block: B:42:0x0168 A[Catch: all -> 0x02cc, TryCatch #2 {all -> 0x02cc, blocks: (B:32:0x00d5, B:38:0x014f, B:39:0x0151, B:42:0x0168, B:44:0x0183), top: B:115:0x00d5 }] */
    /* JADX WARN: Code duplicated, block: B:44:0x0183 A[Catch: all -> 0x02cc, TRY_LEAVE, TryCatch #2 {all -> 0x02cc, blocks: (B:32:0x00d5, B:38:0x014f, B:39:0x0151, B:42:0x0168, B:44:0x0183), top: B:115:0x00d5 }] */
    /* JADX WARN: Code duplicated, block: B:46:0x01a1  */
    /* JADX WARN: Code duplicated, block: B:48:0x01af  */
    /* JADX WARN: Code duplicated, block: B:52:0x01c3 A[Catch: all -> 0x00cf, TryCatch #3 {all -> 0x00cf, blocks: (B:13:0x0085, B:15:0x008b, B:17:0x00a8, B:26:0x00c3, B:35:0x0128, B:37:0x012e, B:50:0x01bd, B:52:0x01c3, B:55:0x01ed, B:64:0x020a), top: B:117:0x0085 }] */
    /* JADX WARN: Code duplicated, block: B:53:0x01e5  */
    /* JADX WARN: Code duplicated, block: B:55:0x01ed A[Catch: all -> 0x00cf, TRY_LEAVE, TryCatch #3 {all -> 0x00cf, blocks: (B:13:0x0085, B:15:0x008b, B:17:0x00a8, B:26:0x00c3, B:35:0x0128, B:37:0x012e, B:50:0x01bd, B:52:0x01c3, B:55:0x01ed, B:64:0x020a), top: B:117:0x0085 }] */
    /* JADX WARN: Code duplicated, block: B:57:0x01f7  */
    /* JADX WARN: Code duplicated, block: B:60:0x01fe  */
    /* JADX WARN: Code duplicated, block: B:64:0x020a A[Catch: all -> 0x00cf, TRY_ENTER, TRY_LEAVE, TryCatch #3 {all -> 0x00cf, blocks: (B:13:0x0085, B:15:0x008b, B:17:0x00a8, B:26:0x00c3, B:35:0x0128, B:37:0x012e, B:50:0x01bd, B:52:0x01c3, B:55:0x01ed, B:64:0x020a), top: B:117:0x0085 }] */
    /* JADX WARN: Code duplicated, block: B:66:0x021b  */
    /* JADX WARN: Code duplicated, block: B:69:0x0222  */
    /* JADX WARN: Code duplicated, block: B:73:0x022e  */
    /* JADX WARN: Code duplicated, block: B:75:0x023d A[Catch: all -> 0x02c8, TryCatch #1 {all -> 0x02c8, blocks: (B:91:0x029a, B:74:0x0236, B:47:0x01a3, B:49:0x01b1, B:75:0x023d, B:77:0x025c, B:79:0x0266, B:81:0x026c), top: B:114:0x0151 }] */
    /* JADX WARN: Code duplicated, block: B:77:0x025c A[Catch: all -> 0x02c8, TryCatch #1 {all -> 0x02c8, blocks: (B:91:0x029a, B:74:0x0236, B:47:0x01a3, B:49:0x01b1, B:75:0x023d, B:77:0x025c, B:79:0x0266, B:81:0x026c), top: B:114:0x0151 }] */
    /* JADX WARN: Code duplicated, block: B:79:0x0266 A[Catch: all -> 0x02c8, TryCatch #1 {all -> 0x02c8, blocks: (B:91:0x029a, B:74:0x0236, B:47:0x01a3, B:49:0x01b1, B:75:0x023d, B:77:0x025c, B:79:0x0266, B:81:0x026c), top: B:114:0x0151 }] */
    /* JADX WARN: Code duplicated, block: B:84:0x0287  */
    /* JADX WARN: Code duplicated, block: B:87:0x028e  */
    /* JADX WARN: Code duplicated, block: B:93:0x02b5  */
    /* JADX WARN: Code duplicated, block: B:96:0x02bc  */
    public AcsProvisioningResult sendFirstRequestsToRequireOTP(ContactId msisdn, String primaryUri, String secondaryUri) throws Throwable {
        String smsPortForOTP;
        String args;
        ContactId contact;
        PhoneNumber phoneNumber;
        ContactId msisdn2;
        ContactId msisdn3 = msisdn;
        AcsProvisioningResult result = new AcsProvisioningResult();
        log("Send 1rst HTTPS request to get OTP (msisdn=" + msisdn3 + ")(retry_count=" + this.mRetryCount + ")(waitingOTP=" + this.mWaitingForOTP + ")");
        HttpURLConnection urlConnection = null;
        if (msisdn3 == null) {
            smsPortForOTP = AcsProvisioningSMS.generateSmsPortForProvisioning();
            SharedPreferences preferences = this.mCtx.getSharedPreferences(AcsUtils.ACS_PREFS_NAME, 0);
            String token = preferences.getString(PARAM_TOKEN + AcsUtils.getSubIdByPhoneId(this.mPhoneId), "");
            args = getHttpsRequestArguments(smsPortForOTP, token, msisdn3);
            String request = primaryUri + args;
            urlConnection = executeHttpRequest(true, request);
            result.mCode = urlConnection.getResponseCode();
            if (200 != result.mCode) {
                String request2 = secondaryUri + args;
                urlConnection.disconnect();
                urlConnection = executeHttpRequest(true, request2);
                result.mCode = urlConnection.getResponseCode();
            }
            switch (result.mCode) {
                case 200:
                    log("HTTPS request returns with 200 OK");
                    result.mContent = readStream(urlConnection.getInputStream());
                    if (TextUtils.isEmpty(result.mContent)) {
                        this.mRetryCount++;
                        this.mWaitingForOTP = true;
                        result.mWaitingForSMSOTP = true;
                        this.mAcsProvisioningSMS.registerSmsProvisioningReceiver(smsPortForOTP, primaryUri);
                        AcsController.startRetryAlarm(this.mCtx, this.mRetryIntent, 120000L);
                    } else {
                        this.mRetryCount++;
                        this.mWaitingForOTP = true;
                        result.mWaitingForSMSOTP = true;
                        this.mAcsProvisioningSMS.registerSmsProvisioningReceiver(smsPortForOTP, primaryUri);
                        AcsController.startRetryAlarm(this.mCtx, this.mRetryIntent, 120000L);
                    }
                    if (urlConnection != null) {
                        urlConnection.disconnect();
                    }
                    if (!result.mWaitingForSMSOTP) {
                        this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
                    }
                    return result;
                case ImsServiceImpl.IMS_ERROR_CAUSE_ERRCODE_REG_FORBIDDED /* 403 */:
                    log("Request to get OTP failed: Forbidden. MSISDN=" + msisdn3);
                    if (this.mRetryCount >= 5) {
                        result.mRetryAfter = getRetryAfter(urlConnection);
                        log("Request to get OTP failed: code=" + result.mCode);
                        if (urlConnection != null) {
                            urlConnection.disconnect();
                        }
                        if (!result.mWaitingForSMSOTP) {
                            this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
                        }
                        return result;
                    }
                    this.mRetryCount++;
                    String line1Number = this.mTelephonyManager.getLine1Number(AcsUtils.getSubIdByPhoneId(this.mPhoneId));
                    contact = null;
                    phoneNumber = ContactUtil.getInstance(this.mCtx).getValidPhoneNumberFromAndroid(line1Number);
                    if (phoneNumber != null) {
                        contact = ContactUtil.getInstance(this.mCtx).createContactIdFromValidatedData(phoneNumber);
                    }
                    msisdn2 = AcsProvisioningMsisdnInput.getInstance().displayPopupAndWaitResponse(this.mCtx, contact);
                    if (!contactIdEquals(contact, msisdn2)) {
                        String line1AlphaTag = this.mTelephonyManager.getLine1AlphaTag(AcsUtils.getSubIdByPhoneId(this.mPhoneId));
                        this.mTelephonyManager.setLine1NumberForDisplay(AcsUtils.getSubIdByPhoneId(this.mPhoneId), line1AlphaTag, msisdn2.toString());
                    }
                    if (msisdn2 == null) {
                        log("No MSISDN set by end user: cannot authenticate!");
                        result.mCode = result.UNKNOWN_MSISDN_CODE;
                        if (urlConnection != null) {
                            urlConnection.disconnect();
                        }
                        if (!result.mWaitingForSMSOTP) {
                            this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
                        }
                        return result;
                    }
                    log("MSISDN set by end user=".concat(msisdn2.toString()));
                    AcsProvisioningResult acsProvisioningResultSendFirstRequestsToRequireOTP = sendFirstRequestsToRequireOTP(msisdn2, primaryUri, secondaryUri);
                    if (urlConnection != null) {
                        urlConnection.disconnect();
                    }
                    if (!result.mWaitingForSMSOTP) {
                        this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
                    }
                    return acsProvisioningResultSendFirstRequestsToRequireOTP;
                case 503:
                    result.mRetryAfter = getRetryAfter(urlConnection);
                    log("Request to get OTP failed: code=" + result.mCode);
                    if (urlConnection != null) {
                        urlConnection.disconnect();
                    }
                    if (!result.mWaitingForSMSOTP) {
                        this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
                    }
                    return result;
                default:
                    log("Request to get OTP failed: code=" + result.mCode);
                    if (urlConnection != null) {
                        urlConnection.disconnect();
                    }
                    if (!result.mWaitingForSMSOTP) {
                        this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
                    }
                    return result;
            }
        }
        try {
            if (this.mRetryCount <= 0 || !this.mWaitingForOTP) {
                try {
                    smsPortForOTP = AcsProvisioningSMS.generateSmsPortForProvisioning();
                    SharedPreferences preferences2 = this.mCtx.getSharedPreferences(AcsUtils.ACS_PREFS_NAME, 0);
                    String token2 = preferences2.getString(PARAM_TOKEN + AcsUtils.getSubIdByPhoneId(this.mPhoneId), "");
                    args = getHttpsRequestArguments(smsPortForOTP, token2, msisdn3);
                    String request3 = primaryUri + args;
                    urlConnection = executeHttpRequest(true, request3);
                    result.mCode = urlConnection.getResponseCode();
                    if (200 != result.mCode && !isEmpty(secondaryUri)) {
                        String request4 = secondaryUri + args;
                        urlConnection.disconnect();
                        urlConnection = executeHttpRequest(true, request4);
                        result.mCode = urlConnection.getResponseCode();
                    }
                    try {
                        switch (result.mCode) {
                            case 200:
                                log("HTTPS request returns with 200 OK");
                                result.mContent = readStream(urlConnection.getInputStream());
                                if ((TextUtils.isEmpty(result.mContent) || result.mContent.contains(RESULT_CONTENT)) && this.mRetryCount < 10) {
                                    this.mRetryCount++;
                                    this.mWaitingForOTP = true;
                                    result.mWaitingForSMSOTP = true;
                                    this.mAcsProvisioningSMS.registerSmsProvisioningReceiver(smsPortForOTP, primaryUri);
                                    AcsController.startRetryAlarm(this.mCtx, this.mRetryIntent, 120000L);
                                }
                                if (urlConnection != null) {
                                    urlConnection.disconnect();
                                }
                                if (!result.mWaitingForSMSOTP && 403 != result.mCode) {
                                    this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
                                }
                                return result;
                            case ImsServiceImpl.IMS_ERROR_CAUSE_ERRCODE_REG_FORBIDDED /* 403 */:
                                log("Request to get OTP failed: Forbidden. MSISDN=" + msisdn3);
                                if (this.mRetryCount >= 5) {
                                    result.mRetryAfter = getRetryAfter(urlConnection);
                                    log("Request to get OTP failed: code=" + result.mCode);
                                    if (urlConnection != null) {
                                        urlConnection.disconnect();
                                    }
                                    if (!result.mWaitingForSMSOTP && 403 != result.mCode) {
                                        this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
                                    }
                                    return result;
                                }
                                this.mRetryCount++;
                                String line1Number2 = this.mTelephonyManager.getLine1Number(AcsUtils.getSubIdByPhoneId(this.mPhoneId));
                                contact = null;
                                phoneNumber = ContactUtil.getInstance(this.mCtx).getValidPhoneNumberFromAndroid(line1Number2);
                                if (phoneNumber != null) {
                                    contact = ContactUtil.getInstance(this.mCtx).createContactIdFromValidatedData(phoneNumber);
                                }
                                msisdn2 = AcsProvisioningMsisdnInput.getInstance().displayPopupAndWaitResponse(this.mCtx, contact);
                                if (!contactIdEquals(contact, msisdn2)) {
                                    String line1AlphaTag2 = this.mTelephonyManager.getLine1AlphaTag(AcsUtils.getSubIdByPhoneId(this.mPhoneId));
                                    this.mTelephonyManager.setLine1NumberForDisplay(AcsUtils.getSubIdByPhoneId(this.mPhoneId), line1AlphaTag2, msisdn2.toString());
                                }
                                if (msisdn2 == null) {
                                    log("No MSISDN set by end user: cannot authenticate!");
                                    result.mCode = result.UNKNOWN_MSISDN_CODE;
                                    if (urlConnection != null) {
                                        urlConnection.disconnect();
                                    }
                                    if (!result.mWaitingForSMSOTP && 403 != result.mCode) {
                                        this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
                                    }
                                    return result;
                                }
                                log("MSISDN set by end user=".concat(msisdn2.toString()));
                                AcsProvisioningResult acsProvisioningResultSendFirstRequestsToRequireOTP2 = sendFirstRequestsToRequireOTP(msisdn2, primaryUri, secondaryUri);
                                if (urlConnection != null) {
                                    urlConnection.disconnect();
                                }
                                if (!result.mWaitingForSMSOTP && 403 != result.mCode) {
                                    this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
                                }
                                return acsProvisioningResultSendFirstRequestsToRequireOTP2;
                            case 503:
                                result.mRetryAfter = getRetryAfter(urlConnection);
                                log("Request to get OTP failed: code=" + result.mCode);
                                if (urlConnection != null) {
                                    urlConnection.disconnect();
                                }
                                if (!result.mWaitingForSMSOTP) {
                                    this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
                                }
                                return result;
                            default:
                                log("Request to get OTP failed: code=" + result.mCode);
                                if (urlConnection != null) {
                                    urlConnection.disconnect();
                                }
                                if (!result.mWaitingForSMSOTP) {
                                    this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
                                }
                                return result;
                        }
                    } catch (Throwable th) {
                        th = th;
                    }
                } catch (Throwable th2) {
                    th = th2;
                }
            } else {
                this.mWaitingForOTP = false;
                String line1Number3 = this.mTelephonyManager.getLine1Number(AcsUtils.getSubIdByPhoneId(this.mPhoneId));
                PhoneNumber phoneNumber2 = ContactUtil.getInstance(this.mCtx).getValidPhoneNumberFromAndroid(line1Number3);
                ContactId contact2 = phoneNumber2 != null ? ContactUtil.getInstance(this.mCtx).createContactIdFromValidatedData(phoneNumber2) : null;
                msisdn3 = AcsProvisioningMsisdnInput.getInstance().displayPopupAndWaitResponse(this.mCtx, contact2);
                try {
                    if (!contactIdEquals(contact2, msisdn3)) {
                        String line1AlphaTag3 = this.mTelephonyManager.getLine1AlphaTag(AcsUtils.getSubIdByPhoneId(this.mPhoneId));
                        this.mTelephonyManager.setLine1NumberForDisplay(AcsUtils.getSubIdByPhoneId(this.mPhoneId), line1AlphaTag3, msisdn3.toString());
                    }
                    if (msisdn3 == null) {
                        log("No MSISDN set by end user: cannot authenticate!");
                        result.mCode = result.UNKNOWN_MSISDN_CODE;
                        if (0 != 0) {
                            urlConnection.disconnect();
                        }
                        if (!result.mWaitingForSMSOTP && 403 != result.mCode) {
                            this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
                        }
                        return result;
                    }
                    log("MSISDN set by end user=".concat(msisdn3.toString()));
                    smsPortForOTP = AcsProvisioningSMS.generateSmsPortForProvisioning();
                    SharedPreferences preferences3 = this.mCtx.getSharedPreferences(AcsUtils.ACS_PREFS_NAME, 0);
                    String token3 = preferences3.getString(PARAM_TOKEN + AcsUtils.getSubIdByPhoneId(this.mPhoneId), "");
                    args = getHttpsRequestArguments(smsPortForOTP, token3, msisdn3);
                    String request5 = primaryUri + args;
                    urlConnection = executeHttpRequest(true, request5);
                    result.mCode = urlConnection.getResponseCode();
                    if (200 != result.mCode) {
                        String request6 = secondaryUri + args;
                        urlConnection.disconnect();
                        urlConnection = executeHttpRequest(true, request6);
                        result.mCode = urlConnection.getResponseCode();
                    }
                    switch (result.mCode) {
                        case 200:
                            log("HTTPS request returns with 200 OK");
                            result.mContent = readStream(urlConnection.getInputStream());
                            if (TextUtils.isEmpty(result.mContent)) {
                                this.mRetryCount++;
                                this.mWaitingForOTP = true;
                                result.mWaitingForSMSOTP = true;
                                this.mAcsProvisioningSMS.registerSmsProvisioningReceiver(smsPortForOTP, primaryUri);
                                AcsController.startRetryAlarm(this.mCtx, this.mRetryIntent, 120000L);
                            } else {
                                this.mRetryCount++;
                                this.mWaitingForOTP = true;
                                result.mWaitingForSMSOTP = true;
                                this.mAcsProvisioningSMS.registerSmsProvisioningReceiver(smsPortForOTP, primaryUri);
                                AcsController.startRetryAlarm(this.mCtx, this.mRetryIntent, 120000L);
                            }
                            if (urlConnection != null) {
                                urlConnection.disconnect();
                            }
                            if (!result.mWaitingForSMSOTP) {
                                this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
                            }
                            return result;
                        case ImsServiceImpl.IMS_ERROR_CAUSE_ERRCODE_REG_FORBIDDED /* 403 */:
                            log("Request to get OTP failed: Forbidden. MSISDN=" + msisdn3);
                            if (this.mRetryCount >= 5) {
                                result.mRetryAfter = getRetryAfter(urlConnection);
                                log("Request to get OTP failed: code=" + result.mCode);
                                if (urlConnection != null) {
                                    urlConnection.disconnect();
                                }
                                if (!result.mWaitingForSMSOTP) {
                                    this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
                                }
                                return result;
                            }
                            this.mRetryCount++;
                            String line1Number4 = this.mTelephonyManager.getLine1Number(AcsUtils.getSubIdByPhoneId(this.mPhoneId));
                            contact = null;
                            phoneNumber = ContactUtil.getInstance(this.mCtx).getValidPhoneNumberFromAndroid(line1Number4);
                            if (phoneNumber != null) {
                                contact = ContactUtil.getInstance(this.mCtx).createContactIdFromValidatedData(phoneNumber);
                            }
                            msisdn2 = AcsProvisioningMsisdnInput.getInstance().displayPopupAndWaitResponse(this.mCtx, contact);
                            if (!contactIdEquals(contact, msisdn2)) {
                                String line1AlphaTag4 = this.mTelephonyManager.getLine1AlphaTag(AcsUtils.getSubIdByPhoneId(this.mPhoneId));
                                this.mTelephonyManager.setLine1NumberForDisplay(AcsUtils.getSubIdByPhoneId(this.mPhoneId), line1AlphaTag4, msisdn2.toString());
                            }
                            if (msisdn2 == null) {
                                log("No MSISDN set by end user: cannot authenticate!");
                                result.mCode = result.UNKNOWN_MSISDN_CODE;
                                if (urlConnection != null) {
                                    urlConnection.disconnect();
                                }
                                if (!result.mWaitingForSMSOTP) {
                                    this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
                                }
                                return result;
                            }
                            log("MSISDN set by end user=".concat(msisdn2.toString()));
                            AcsProvisioningResult acsProvisioningResultSendFirstRequestsToRequireOTP3 = sendFirstRequestsToRequireOTP(msisdn2, primaryUri, secondaryUri);
                            if (urlConnection != null) {
                                urlConnection.disconnect();
                            }
                            if (!result.mWaitingForSMSOTP) {
                                this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
                            }
                            return acsProvisioningResultSendFirstRequestsToRequireOTP3;
                        case 503:
                            result.mRetryAfter = getRetryAfter(urlConnection);
                            log("Request to get OTP failed: code=" + result.mCode);
                            if (urlConnection != null) {
                                urlConnection.disconnect();
                            }
                            if (!result.mWaitingForSMSOTP) {
                                this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
                            }
                            return result;
                        default:
                            log("Request to get OTP failed: code=" + result.mCode);
                            if (urlConnection != null) {
                                urlConnection.disconnect();
                            }
                            if (!result.mWaitingForSMSOTP) {
                                this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
                            }
                            return result;
                    }
                } catch (Throwable th3) {
                    th = th3;
                }
            }
        } catch (Throwable th4) {
            th = th4;
        }
        if (urlConnection != null) {
            urlConnection.disconnect();
        }
        if (!result.mWaitingForSMSOTP && 403 != result.mCode) {
            this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
        }
        throw th;
    }

    private boolean contactIdEquals(ContactId a, ContactId b) {
        return a == b || (a != null && a.equals(b));
    }

    void updateConfigWithOTP(String otp, String requestUri) throws IOException {
        this.mAcsController.cancelRetryAlarm(this.mCtx, this.mRetryIntent);
        AcsProvisioningResult result = sendSecondHttpsRequestWithOTP(otp, requestUri);
        processProvisioningResult(result);
    }

    private String buildProvisioningAddress() {
        String mccmnc = this.mTelephonyManager.getSimOperator(AcsUtils.getSubIdByPhoneId(this.mPhoneId));
        int tmpmcc = 0;
        int tmpmnc = 0;
        try {
            tmpmcc = Integer.parseInt(mccmnc.substring(0, 3));
            tmpmnc = Integer.parseInt(mccmnc.substring(3));
        } catch (Exception e) {
            log("getMccMnc: invalid string" + mccmnc);
        }
        String mnc = String.format(Locale.US, "%03d", Integer.valueOf(tmpmnc));
        String mcc = String.format(Locale.US, "%03d", Integer.valueOf(tmpmcc));
        String acsServer = "config.rcs.mnc" + mnc + ".mcc" + mcc + ".pub.3gppnetwork.org";
        return acsServer;
    }

    public AcsProvisioningResult getConfig() throws IOException {
        AcsProvisioningResult result = new AcsProvisioningResult();
        log("Request config via HTTPS");
        HttpURLConnection urlConnection = null;
        try {
            String primaryUri = buildProvisioningAddress();
            log("HCS/RCS Uri to connect: " + primaryUri + " or " + ((String) null));
            CookieManager cookieManager = new CookieManager();
            CookieHandler.setDefault(cookieManager);
            NetworkInfo networkInfo = this.mAcsProvisioningConn.getActiveNetworkInfo();
            if (networkInfo != null && networkInfo.getType() != 0) {
                String line1Number = this.mTelephonyManager.getLine1Number(AcsUtils.getSubIdByPhoneId(this.mPhoneId));
                ContactId contactId = null;
                if (line1Number != null) {
                    PhoneNumber phoneNumber = ContactUtil.getInstance(this.mCtx).getValidPhoneNumberFromAndroid(line1Number);
                    contactId = ContactUtil.getInstance(this.mCtx).createContactIdFromValidatedData(phoneNumber);
                }
                return sendFirstRequestsToRequireOTP(contactId, primaryUri, null);
            }
            log("HTTP provisioning on mobile network");
            String requestUri = primaryUri;
            HttpURLConnection urlConnection2 = executeHttpRequest(false, primaryUri);
            result.mCode = urlConnection2.getResponseCode();
            if (200 != result.mCode && !isEmpty(null)) {
                urlConnection2.disconnect();
                requestUri = null;
                urlConnection2 = executeHttpRequest(false, null);
                result.mCode = urlConnection2.getResponseCode();
            }
            switch (result.mCode) {
                case 200:
                    urlConnection.disconnect();
                    String request = requestUri + getHttpsRequestArguments(null, null, null);
                    log("Request provisioning: ".concat(request));
                    urlConnection = executeHttpRequest(true, request);
                    result.mCode = urlConnection.getResponseCode();
                    switch (result.mCode) {
                        case 200:
                            result.mContent = readStream(urlConnection.getInputStream());
                            return result;
                        case 503:
                            result.mRetryAfter = getRetryAfter(urlConnection);
                            break;
                    }
                    log("Second HTTPS request failed with code " + result.mCode);
                    return result;
                case 503:
                    result.mRetryAfter = getRetryAfter(urlConnection);
                    break;
                case 511:
                    return sendFirstRequestsToRequireOTP(null, primaryUri, null);
            }
            log("First HTTPS request failed with code " + result.mCode);
            return result;
        } finally {
            if (urlConnection != null) {
                urlConnection.disconnect();
            }
        }
    }

    public void updateConfig() throws IOException {
        this.mAcsController.cancelRetryAlarm(this.mCtx, this.mRetryIntent);
        AcsProvisioningResult result = getConfig();
        processProvisioningResult(result);
    }

    AcsProvisioningResult sendSecondHttpsRequestWithOTP(String otp, String requestUri) throws IOException {
        AcsProvisioningResult result = new AcsProvisioningResult();
        log("Send second HTTPS with OTP");
        HttpURLConnection urlConnection = null;
        try {
            String request = requestUri + "?OTP=" + otp;
            urlConnection = executeHttpRequest(true, request);
            result.mCode = urlConnection.getResponseCode();
            switch (result.mCode) {
                case 200:
                    result.mContent = readStream(urlConnection.getInputStream());
                    return result;
                case 503:
                    result.mRetryAfter = getRetryAfter(urlConnection);
                    break;
            }
            log("Request with OTP failed code=" + result.mCode);
            return result;
        } finally {
            if (urlConnection != null) {
                urlConnection.disconnect();
            }
        }
    }

    private long getRetryAfter(HttpURLConnection response) {
        String header = response.getHeaderField("Retry-After");
        if (header == null) {
            return 0L;
        }
        return ((long) Integer.valueOf(header).intValue()) * SECONDS_TO_MILLISECONDS_CONVERSION_RATE;
    }

    private void processProvisioningResult(AcsProvisioningResult result) {
        if (200 != result.mCode) {
            if (503 == result.mCode) {
                log("Server Unavailable. Retry after: " + result.mRetryAfter + "ms");
                if (this.mFirstProvAfterBoot) {
                    provisioningFails();
                    if (result.mRetryAfter > 0) {
                        AcsController.startRetryAlarm(this.mCtx, this.mRetryIntent, result.mRetryAfter);
                        return;
                    }
                    return;
                }
                return;
            }
            if (403 == result.mCode) {
                log("Provisioning forbidden: reset account");
                provisioningFails();
                return;
            }
            if (511 == result.mCode) {
                log("Provisioning authentication required");
                SharedPreferences preferences = this.mCtx.getSharedPreferences(AcsUtils.ACS_PREFS_NAME + AcsUtils.getSubIdByPhoneId(this.mPhoneId), 0);
                SharedPreferences.Editor editor = preferences.edit();
                editor.putString(PARAM_TOKEN + AcsUtils.getSubIdByPhoneId(this.mPhoneId), "");
                editor.commit();
                if (!retryAfter511Error()) {
                    provisioningFails();
                    return;
                }
                return;
            }
            log("Provisioning error " + result.mCode);
            if (this.mFirstProvAfterBoot) {
                provisioningFails();
                retry();
                return;
            }
            return;
        }
        this.mRetryAfter511ErrorCount = 0;
        if (result.mWaitingForSMSOTP) {
            log("Waiting for SMS with OTP.");
            return;
        }
        log("Provisioning request successful");
        ProvisioningManager provisioningManager = ProvisioningManager.createForSubscriptionId(AcsUtils.getSubIdByPhoneId(this.mPhoneId));
        byte[] resultContent = IccUtils.hexStringToBytes(result.mContent);
        provisioningManager.notifyRcsAutoConfigurationReceived(resultContent, false);
        try {
            this.mFirstProvAfterBoot = false;
            RcsConfig rcsConfig = new RcsConfig(resultContent);
            int version = rcsConfig.getInteger(RESULT_VERSION, 0);
            long validity = rcsConfig.getInteger(RESULT_VALIDITY, 0);
            log("Provisioning version=" + version + ", validity=" + validity);
            String token = rcsConfig.getString(PARAM_TOKEN, "");
            SharedPreferences preferences2 = this.mCtx.getSharedPreferences(AcsUtils.ACS_PREFS_NAME, 0);
            SharedPreferences.Editor editor2 = preferences2.edit();
            editor2.putString(PARAM_TOKEN + AcsUtils.getSubIdByPhoneId(this.mPhoneId), token);
            editor2.commit();
            this.mRetryCount = 0;
            if (ProvisioningInfo.Version.DISABLED_DORMANT.toInt() == version) {
                log("Provisioning: RCS client in dormant state");
                if (validity > 0) {
                    AcsController.startRetryAlarm(this.mCtx, this.mRetryIntent, validity);
                }
            } else if (ProvisioningInfo.Version.DISABLED_NOQUERY.toInt() == version) {
                log("Provisioning: disable RCS client");
            } else if (ProvisioningInfo.Version.RESETED_NOQUERY.toInt() == version) {
                log("Provisioning forbidden: reset account");
            } else if (ProvisioningInfo.Version.RESETED.toInt() == version) {
                log("Provisioning forbidden: no account");
            } else if (validity > 0) {
                AcsController.startRetryAlarm(this.mCtx, this.mRetryIntent, validity);
            }
        } catch (Exception e) {
            log("Can't parse provisioning document");
            if (this.mFirstProvAfterBoot) {
                log("As this is first launch and we do not have a valid configuration yet, retry later");
                provisioningFails();
                retry();
            }
        }
    }

    private boolean retryAfter511Error() {
        if (this.mRetryAfter511ErrorCount < 5) {
            this.mRetryAfter511ErrorCount++;
            AcsController.startRetryAlarm(this.mCtx, this.mRetryIntent, 5000L);
            log("Retry after 511 error (" + this.mRetryAfter511ErrorCount + "/5) provisioning after 5000ms");
            return true;
        }
        log("No more retry after 511 error for provisioning");
        this.mRetryAfter511ErrorCount = 0;
        return false;
    }

    public void provisioningFails() {
        if (getNetworkAccessType(this.mCtx) == NETWORK_ACCESS_WIFI) {
            this.mAcsProvisioningConn.registerWifiDisablingListener();
        }
    }

    void retry() {
        if (this.mRetryCount < 5) {
            this.mRetryCount++;
            int retryDelay = ((this.mRetryCount - 1) * 2 * 300000) + 300000;
            AcsController.startRetryAlarm(this.mCtx, this.mRetryIntent, retryDelay);
            log("Retry provisioning count: " + this.mRetryCount);
            return;
        }
        log("No more retry for provisioning");
    }

    public void unregisterSmsProvisioningReceiver() {
        this.mAcsProvisioningSMS.unregisterSmsProvisioningReceiver();
    }

    public void unregisterNetworkStateListener() {
        this.mAcsProvisioningConn.unregisterNetworkStateListener();
    }

    public void unregisterWifiDisablingListener() {
        this.mAcsProvisioningConn.unregisterWifiDisablingListener();
    }

    public void registerNetworkStateListener() {
        this.mAcsProvisioningConn.registerNetworkStateListener();
    }

    public void resetCounters() {
        this.mRetryCount = 0;
        this.mRetryAfter511ErrorCount = 0;
    }

    public void scheduleProvisioningOperation() {
        this.mProvisioningOperationHandler.post(new Runnable() { // from class: com.spreadtrum.ims.acs.AcsProvisioningManager.1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    AcsProvisioningManager.this.updateConfig();
                } catch (IOException e) {
                    AcsProvisioningManager.this.log("Unable to handle connection event, Message = " + e.getMessage());
                    if (AcsProvisioningManager.this.isFirstProvisioningAfterBoot()) {
                        AcsProvisioningManager.this.log("Initial provisioning failed!");
                        AcsProvisioningManager.this.provisioningFails();
                        AcsProvisioningManager.this.retry();
                    }
                } catch (RuntimeException e2) {
                    AcsProvisioningManager.this.log("Failed to update configuration!" + e2);
                }
            }
        });
    }

    void scheduleProvisioningOperation(Runnable task) {
        this.mProvisioningOperationHandler.post(task);
    }

    void quitProvisioningOperation() {
        this.mProvisioningOperationHandler.getLooper().quit();
    }

    public boolean isFirstProvisioningAfterBoot() {
        return this.mFirstProvAfterBoot;
    }

    public int getNetworkAccessType(Context context) {
        ConnectivityManager connectivityMgr = (ConnectivityManager) context.getSystemService("connectivity");
        NetworkInfo networkInfo = connectivityMgr.getActiveNetworkInfo();
        if (networkInfo == null) {
            return NETWORK_ACCESS_UNKNOWN;
        }
        int networkType = networkInfo.getType();
        switch (networkType) {
            case 0:
                return getNetworkSubType(networkInfo.getSubtype());
            case 1:
                return NETWORK_ACCESS_WIFI;
            default:
                return NETWORK_ACCESS_UNKNOWN;
        }
    }

    private int getNetworkSubType(int subType) {
        switch (subType) {
            case 1:
            case 2:
                return NETWORK_ACCESS_2G;
            case 3:
            case 10:
                return NETWORK_ACCESS_3G;
            case 4:
            case 5:
            case 6:
            case 7:
            case 11:
            case 12:
            case 14:
            default:
                return NETWORK_ACCESS_UNKNOWN;
            case 8:
            case 9:
            case 15:
                return NETWORK_ACCESS_3GPLUS;
            case 13:
                return NETWORK_ACCESS_4G;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void log(String info) {
        Log.i(LOG_TAG, "[" + this.mServiceId + "]:" + info);
    }

    private boolean isEmpty(String str) {
        return str == null || str.trim().length() == 0;
    }

    IOException tryToClose(Closeable c) {
        if (c != null) {
            try {
                c.close();
                return null;
            } catch (IOException e) {
                log("Failed to close the stream, Message=" + e.getMessage());
                return e;
            }
        }
        return null;
    }

    class AcsProvisioningResult {
        int UNKNOWN_REASON_CODE = -1;
        int UNKNOWN_MSISDN_CODE = -2;
        int mCode = this.UNKNOWN_REASON_CODE;
        long mRetryAfter = 0;
        String mContent = null;
        boolean mWaitingForSMSOTP = false;

        AcsProvisioningResult() {
        }
    }
}
