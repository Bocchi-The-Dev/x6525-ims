package com.spreadtrum.ims.acs;

import android.content.Context;
import android.content.res.Configuration;
import android.text.TextUtils;
import android.util.Log;
import android.util.SparseArray;
import com.android.ims.internal.ContactId;
import com.android.ims.internal.ImsManagerEx;
import com.android.ims.internal.PhoneNumber;
import com.spreadtrum.ims.datachannel.ImsDataChannel;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class ContactUtil {
    private static final int COUNTRY_AREA_CODE_IDX = 1;
    private static final int COUNTRY_CODE_IDX = 0;
    private static final String COUNTRY_CODE_PREFIX = "+";
    private static final String LOG_TAG = "ContactUtil";
    private static final int MCC_UNDEFINED = 0;
    private static final String MSISDN_PREFIX_INTERNATIONAL = "00";
    private static volatile ContactUtil sInstance;
    private String mCountryAreaCode;
    private String mCountryCode;
    private final Context mCtx;
    private static final String REGEXP_CONTACT = "^00\\d{1,15}$|^[+]?\\d{1,15}$|^\\d{1,15}$";
    private static final Pattern PATTERN_CONTACT = Pattern.compile(REGEXP_CONTACT);
    private static final SparseArray<String[]> sCountryCodes = new SparseArray<String[]>() { // from class: com.spreadtrum.ims.acs.ContactUtil.1
        {
            put(202, new String[]{"30"});
            put(204, new String[]{"31", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(ImsManagerEx.IMS_CALL_EVENT_SHOW_LOW_BATTERY_DIALOG, new String[]{"32", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(ImsManagerEx.IMS_CALL_EVENT_CONF_DISCONNECT, new String[]{"33", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(ImsManagerEx.IMS_CALL_EVENT_CONF_PARTICIPANT_REMOVE_FAILED, new String[]{"377"});
            put(ImsManagerEx.IMS_CALL_EVENT_CONF_NONE_PARTICIPANT, new String[]{"376"});
            put(ImsManagerEx.IMS_CALL_EVENT_CONF_NOT_SUPPORT, new String[]{"34"});
            put(ImsManagerEx.IMS_CALL_EVENT_CONF_VOWIFI_CALL_RETRY, new String[]{"36", "06"});
            put(ImsManagerEx.IMS_CALL_EVENT_RTT_CALL_DOWNGRADE, new String[]{"387", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(ImsManagerEx.IMS_CALL_EVENT_CONF_CANT_MERGE_MORE, new String[]{"385", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(220, new String[]{"381", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(222, new String[]{"39"});
            put(225, new String[]{"379"});
            put(226, new String[]{"40", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(228, new String[]{"41", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(230, new String[]{"420", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(231, new String[]{"421", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(232, new String[]{"43", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(234, new String[]{"44", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(235, new String[]{"44", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(238, new String[]{"45"});
            put(240, new String[]{"46", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(242, new String[]{"47"});
            put(244, new String[]{"358", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(246, new String[]{"370", "8"});
            put(247, new String[]{"371"});
            put(248, new String[]{"372"});
            put(250, new String[]{"7", "8"});
            put(255, new String[]{"380", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(257, new String[]{"375", "8"});
            put(259, new String[]{"373", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(260, new String[]{"48"});
            put(262, new String[]{"49", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(266, new String[]{"350"});
            put(268, new String[]{"351"});
            put(270, new String[]{"352"});
            put(272, new String[]{"353", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(274, new String[]{"354"});
            put(276, new String[]{"355", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(278, new String[]{"356"});
            put(280, new String[]{"357"});
            put(282, new String[]{"955", "8"});
            put(283, new String[]{"374", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(284, new String[]{"359", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(286, new String[]{"90", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(288, new String[]{"298"});
            put(289, new String[]{"955", "8"});
            put(290, new String[]{"299"});
            put(292, new String[]{"378"});
            put(293, new String[]{"386"});
            put(294, new String[]{"389", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(295, new String[]{"423"});
            put(297, new String[]{"382", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(302, new String[]{"1", "1"});
            put(308, new String[]{"508"});
            put(310, new String[]{"1", "1"});
            put(311, new String[]{"1", "1"});
            put(312, new String[]{"1", "1"});
            put(313, new String[]{"1", "1"});
            put(314, new String[]{"1", "1"});
            put(315, new String[]{"1", "1"});
            put(316, new String[]{"1", "1"});
            put(330, new String[]{"1-787", "1"});
            put(332, new String[]{"1-340", "1"});
            put(334, new String[]{"52", "01"});
            put(338, new String[]{"1-876", "1"});
            put(340, new String[]{"590", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(342, new String[]{"1-246", "1"});
            put(344, new String[]{"1-268", "1"});
            put(346, new String[]{"1-345", "1"});
            put(348, new String[]{"1-284", "1"});
            put(350, new String[]{"1-441", "1"});
            put(352, new String[]{"1-473", "1"});
            put(354, new String[]{"1-664", "1"});
            put(356, new String[]{"1-869", "1"});
            put(358, new String[]{"1-758", "1"});
            put(360, new String[]{"1-784", "1"});
            put(362, new String[]{"1-264", "1"});
            put(363, new String[]{"297"});
            put(364, new String[]{"1-242", "1"});
            put(365, new String[]{"1-264", "1"});
            put(366, new String[]{"1-767", "1"});
            put(368, new String[]{"53", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(370, new String[]{"1-809", "1"});
            put(372, new String[]{"509"});
            put(374, new String[]{"1-868", "1"});
            put(376, new String[]{"1-649", "1"});
            put(400, new String[]{"994", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(401, new String[]{"7-7", "8"});
            put(402, new String[]{"975"});
            put(404, new String[]{"91", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(405, new String[]{"91", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(410, new String[]{"92", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(412, new String[]{"93", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(413, new String[]{"94", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(414, new String[]{"95"});
            put(415, new String[]{"961", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(416, new String[]{"962", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(417, new String[]{"963", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(418, new String[]{"964"});
            put(419, new String[]{"965"});
            put(420, new String[]{"966", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(421, new String[]{"967", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(422, new String[]{"968"});
            put(424, new String[]{"971", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(425, new String[]{"972", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(426, new String[]{"973"});
            put(427, new String[]{"974"});
            put(428, new String[]{"976", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(429, new String[]{"977", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(430, new String[]{"971", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(431, new String[]{"971", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(432, new String[]{"98", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(434, new String[]{"998", "8"});
            put(436, new String[]{"992", "8"});
            put(437, new String[]{"996", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(438, new String[]{"993", "8"});
            put(440, new String[]{"81", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(441, new String[]{"81", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(450, new String[]{"82", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(452, new String[]{"84", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(454, new String[]{"852"});
            put(455, new String[]{"853"});
            put(456, new String[]{"855", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(457, new String[]{"856"});
            put(460, new String[]{"86", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(461, new String[]{"86", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(466, new String[]{"886", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(467, new String[]{"850"});
            put(470, new String[]{"880", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(472, new String[]{"960"});
            put(502, new String[]{"60", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(505, new String[]{"61", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(510, new String[]{"62", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(514, new String[]{"670"});
            put(515, new String[]{"63", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(520, new String[]{"66", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(525, new String[]{"65"});
            put(528, new String[]{"673"});
            put(530, new String[]{"64", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(534, new String[]{"1-670", "1"});
            put(535, new String[]{"1-671", "1"});
            put(536, new String[]{"674"});
            put(537, new String[]{"675"});
            put(539, new String[]{"676"});
            put(540, new String[]{"677"});
            put(541, new String[]{"678"});
            put(542, new String[]{"679"});
            put(543, new String[]{"681"});
            put(544, new String[]{"1-684", "1"});
            put(545, new String[]{"686"});
            put(546, new String[]{"687"});
            put(547, new String[]{"689"});
            put(548, new String[]{"682"});
            put(549, new String[]{"685"});
            put(550, new String[]{"691", "1"});
            put(551, new String[]{"692", "1"});
            put(552, new String[]{"680"});
            put(602, new String[]{"20", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(603, new String[]{"213", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(604, new String[]{"212", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(605, new String[]{"216"});
            put(606, new String[]{"281", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(607, new String[]{"220"});
            put(608, new String[]{"221"});
            put(609, new String[]{"222"});
            put(610, new String[]{"223"});
            put(611, new String[]{"224"});
            put(612, new String[]{"225"});
            put(613, new String[]{"226"});
            put(614, new String[]{"227"});
            put(615, new String[]{"228"});
            put(616, new String[]{"229"});
            put(617, new String[]{"230"});
            put(618, new String[]{"231"});
            put(619, new String[]{"232", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(620, new String[]{"233", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(621, new String[]{"234", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(622, new String[]{"235"});
            put(623, new String[]{"236"});
            put(624, new String[]{"237"});
            put(625, new String[]{"238"});
            put(626, new String[]{"239"});
            put(627, new String[]{"240"});
            put(628, new String[]{"241"});
            put(629, new String[]{"242"});
            put(630, new String[]{"242"});
            put(631, new String[]{"244", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(632, new String[]{"245"});
            put(633, new String[]{"248"});
            put(634, new String[]{"249", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(635, new String[]{"250"});
            put(636, new String[]{"251", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(637, new String[]{"252"});
            put(638, new String[]{"253"});
            put(639, new String[]{"254", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(640, new String[]{"255", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(641, new String[]{"256", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(642, new String[]{"257"});
            put(643, new String[]{"258"});
            put(645, new String[]{"260", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(646, new String[]{"261"});
            put(647, new String[]{"262", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(648, new String[]{"263", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(649, new String[]{"264", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(650, new String[]{"265"});
            put(651, new String[]{"266"});
            put(652, new String[]{"267"});
            put(653, new String[]{"268"});
            put(654, new String[]{"269"});
            put(655, new String[]{"27", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(657, new String[]{"291", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(702, new String[]{"501"});
            put(704, new String[]{"502"});
            put(706, new String[]{"503"});
            put(708, new String[]{"504"});
            put(710, new String[]{"505"});
            put(712, new String[]{"506"});
            put(714, new String[]{"507"});
            put(716, new String[]{"51", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(722, new String[]{"54", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(724, new String[]{"55", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(730, new String[]{"56", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(732, new String[]{"57", "09"});
            put(734, new String[]{"58", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(736, new String[]{"591", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(738, new String[]{"592"});
            put(742, new String[]{"594", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(744, new String[]{"595", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(746, new String[]{"597", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(748, new String[]{"598", ImsDataChannel.STREAM_ID_BOOTSTRAP_0});
            put(750, new String[]{"500"});
        }
    };

    private ContactUtil(Context ctx) {
        this.mCtx = ctx;
    }

    public static ContactUtil getInstance(Context context) {
        if (sInstance != null) {
            return sInstance;
        }
        synchronized (ContactUtil.class) {
            if (sInstance == null) {
                if (context == null) {
                    throw new IllegalArgumentException("Context is null");
                }
                sInstance = new ContactUtil(context);
            }
        }
        return sInstance;
    }

    public PhoneNumber getValidPhoneNumberFromAndroid(String contact) {
        try {
            if (isValidContact(contact)) {
                return new PhoneNumber(contact);
            }
            return null;
        } catch (RcsPermissionDeniedException e) {
            Log.i(LOG_TAG, "Failed to validate phone number from Android !" + e);
            return null;
        }
    }

    private String stripSeparators(String contact) {
        Matcher matcher = PATTERN_CONTACT.matcher(contact.replaceAll("[ -]", ""));
        if (matcher.find()) {
            return matcher.group();
        }
        return null;
    }

    public boolean isValidContact(String contact) throws RcsPermissionDeniedException {
        if (TextUtils.isEmpty(contact)) {
            return false;
        }
        String strippedContact = stripSeparators(contact);
        if (TextUtils.isEmpty(strippedContact)) {
            return false;
        }
        if (strippedContact.startsWith(COUNTRY_CODE_PREFIX) || strippedContact.startsWith(MSISDN_PREFIX_INTERNATIONAL)) {
            return true;
        }
        if (this.mCountryCode == null) {
            tryToDetermineAndCacheCountryAndAreaCodes();
        }
        return TextUtils.isEmpty(this.mCountryAreaCode) || strippedContact.startsWith(this.mCountryAreaCode);
    }

    public ContactId formatContact(String contact) throws RcsPermissionDeniedException {
        if (TextUtils.isEmpty(contact)) {
            throw new IllegalArgumentException("Input parameter is null or empty!");
        }
        String strippedContact = stripSeparators(contact);
        if (TextUtils.isEmpty(strippedContact)) {
            throw new IllegalArgumentException("Contact '" + contact + "' has invalid characters or is too long!");
        }
        if (strippedContact.startsWith(COUNTRY_CODE_PREFIX)) {
            return new ContactId(strippedContact);
        }
        if (strippedContact.startsWith(MSISDN_PREFIX_INTERNATIONAL)) {
            return new ContactId(new StringBuilder(COUNTRY_CODE_PREFIX).append((CharSequence) strippedContact, MSISDN_PREFIX_INTERNATIONAL.length(), strippedContact.length()).toString());
        }
        if (this.mCountryCode == null) {
            tryToDetermineAndCacheCountryAndAreaCodes();
        }
        if (TextUtils.isEmpty(this.mCountryAreaCode)) {
            return new ContactId(this.mCountryCode.concat(strippedContact));
        }
        if (strippedContact.startsWith(this.mCountryAreaCode)) {
            return new ContactId(new StringBuilder(this.mCountryCode).append((CharSequence) strippedContact, this.mCountryAreaCode.length(), strippedContact.length()).toString());
        }
        throw new IllegalArgumentException("Local phone number '" + strippedContact + "' should be prefixed with Country Area Code (" + this.mCountryAreaCode + ")");
    }

    private void tryToDetermineAndCacheCountryAndAreaCodes() throws RcsPermissionDeniedException {
        synchronized (ContactUtil.class) {
            if (this.mCountryCode != null) {
                return;
            }
            Configuration config = this.mCtx.getResources().getConfiguration();
            String[] countryCodeInfo = sCountryCodes.get(config.mcc);
            if (countryCodeInfo == null) {
                throw new RcsPermissionDeniedException("Failed to get mobile country code (" + config.mcc + ")!");
            }
            String ccWithoutHeader = countryCodeInfo[0];
            this.mCountryCode = COUNTRY_CODE_PREFIX.concat(ccWithoutHeader);
            this.mCountryAreaCode = null;
            if (countryCodeInfo.length == 2) {
                this.mCountryAreaCode = countryCodeInfo[1];
            }
        }
    }

    public ContactId createContactIdFromValidatedData(PhoneNumber phoneNumber) {
        try {
            return formatContact(phoneNumber.getNumber());
        } catch (RcsPermissionDeniedException e) {
            String errorMessage = "Phone number '" + phoneNumber + "' cannot be converted into contactId!";
            throw new IllegalStateException(errorMessage, e);
        }
    }
}
