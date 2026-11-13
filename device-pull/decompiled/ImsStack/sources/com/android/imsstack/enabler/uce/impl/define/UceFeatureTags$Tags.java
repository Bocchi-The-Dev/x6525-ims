package com.android.imsstack.enabler.uce.impl.define;

/* JADX INFO: loaded from: classes.dex */
public enum UceFeatureTags$Tags {
    FEATURE_TAG_PRESENCE("urn%3Aurn-7%3A3gpp-application.ims.iari.rcse.dp", 1),
    FEATURE_TAG_IPCALL_VOICE("urn%3Aurn-7%3A3gpp-service.ims.icsi.mmtel", 2),
    FEATURE_TAG_IPCALL_VIDEO("urn%3Aurn-7%3A3gpp-service.ims.icsi.mmtel\";video", 4),
    FEATURE_TAG_PAGER_MESSAGING("urn%3Aurn-7%3A3gpp-service.ims.icsi.oma.cpm.msg", 8),
    FEATURE_TAG_LARGE_MESSAGING("urn%3Aurn-7%3A3gpp-service.ims.icsi.oma.cpm.largemsg", 16),
    FEATURE_TAG_CPM_CHAT("urn%3Aurn-7%3A3gpp-service.ims.icsi.oma.cpm.session", 32),
    FEATURE_TAG_SIMPLE_IM("urn%3Aurn-7%3A3gpp-application.ims.iari.rcse.im", 64),
    FEATURE_TAG_STORE_AND_FORWARD_GROUP_CHAT("urn%3Aurn-7%3A3gpp-application.ims.iari.rcs.fullsfgroupchat", 128),
    FEATURE_TAG_FILE_TRANSFER_THUMBNAIL("urn%3Aurn-7%3A3gpp-application.ims.iari.rcs.ftthumb", 256),
    FEATURE_TAG_FT_STORE_AND_FORWARD("urn%3Aurn-7%3A3gpp-application.ims.iari.rcs.ftstandfw", 512),
    FEATURE_TAG_FT_HTTP("urn%3Aurn-7%3A3gpp-application.ims.iari.rcs.fthttp", 1024),
    FEATURE_TAG_GEOLOCATION_PUSH("urn%3Aurn-7%3A3gpp-application.ims.iari.rcs.geopush", 2048),
    FEATURE_TAG_FILE_TRANSFER("urn%3Aurn-7%3A3gpp-application.ims.iari.rcse.ft", 4096),
    FEATURE_TAG_SHARED_MAP("urn%3Aurn-7%3A3gpp-service.ims.icsi.gsma.sharedmap", 8192),
    FEATURE_TAG_SHARED_SKETCH("urn%3Aurn-7%3A3gpp-service.ims.icsi.gsma.sharedsketch", 16384),
    FEATURE_TAG_CALL_COMPOSER("urn%3Aurn-7%3A3gpp-service.ims.icsi.gsma.callcomposer", 32768),
    FEATURE_TAG_CALL_COMPOSER_MMTEL("+g.gsma.callcomposer", 65536),
    FEATURE_TAG_CALL_POST_CALL("urn%3Aurn-7%3A3gpp-service.ims.icsi.gsma.callunanswered", 131072),
    FEATURE_TAG_FT_SMS("urn%3Aurn-7%3A3gpp-application.ims.iari.rcs.ftsms", 262144),
    FEATURE_TAG_GEOLOCATION_SMS("urn%3Aurn-7%3A3gpp-application.ims.iari.rcs.geosms", 524288),
    FEATURE_TAG_CHATBOT_SESSION("urn%3Aurn-7%3A3gpp-application.ims.iari.rcs.chatbot", 1048576),
    FEATURE_TAG_CHATBOT_SA("urn%3Aurn-7%3A3gpp-application.ims.iari.rcs.chatbot.sa", 2097152),
    FEATURE_TAG_IS_BOT("+g.gsma.rcs.isbot", 4194304),
    FEATURE_TAG_CHATBOT_VERSION_V1("+g.gsma.rcs.botversion=\"#=1\"", 8388608),
    FEATURE_TAG_CHATBOT_VERSION_V2("+g.gsma.rcs.botversion=\"#=1,#=2\"", 16777216);

    private final long mCapability;
    private final String mFeatureTag;

    UceFeatureTags$Tags(String str, long j) {
        this.mFeatureTag = str;
        this.mCapability = j;
    }

    public String getTag() {
        return this.mFeatureTag;
    }

    public long getCapa() {
        return this.mCapability;
    }
}
