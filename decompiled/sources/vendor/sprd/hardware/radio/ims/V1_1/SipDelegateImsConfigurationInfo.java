package vendor.sprd.hardware.radio.ims.V1_1;

import android.os.HidlSupport;
import android.os.HwBlob;
import android.os.HwParcel;
import java.util.ArrayList;
import java.util.Objects;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public final class SipDelegateImsConfigurationInfo {
    public boolean is_compact_form_enabled_bool = false;
    public boolean is_keepalive_enabled_bool = false;
    public int udp_max_payload_size_int = 0;
    public String protocl_type = new String();
    public String ue_public_user_id = new String();
    public String ue_private_user_id = new String();
    public String home_domain = new String();
    public String imei = new String();
    public String iptype = new String();
    public String ue_default_ipaddress = new String();
    public int ue_default_port_int = 0;
    public String server_default_ipaddress = new String();
    public int server_default_port_int = 0;
    public boolean is_nat_enabled_bool = false;
    public String ue_public_ipaddress_with_nat = new String();
    public int ue_public_port_with_nat_int = 0;
    public boolean is_gruu_enabled_bool = false;
    public String ue_public_gruu = new String();
    public boolean is_ipsec_enabled_bool = false;
    public int ue_ipsec_client_port_int = 0;
    public int ue_ipsec_server_port_int = 0;
    public int ue_ipsec_old_client_port_int = 0;
    public int server_ipsec_client_port_int = 0;
    public int server_ipsec_server_port_int = 0;
    public int server_ipsec_old_client_port_int = 0;
    public String auhentication_header = new String();
    public String authentication_nonce = new String();
    public String service_route_header = new String();
    public String security_verify_header = new String();
    public String path_header = new String();
    public String sip_user_agent_header = new String();
    public String uri_user_part = new String();
    public String p_access_network_info_header = new String();
    public String p_last_access_network_info_header = new String();
    public String cellular_network_info_header = new String();
    public String p_associated_uri_header = new String();

    public final boolean equals(Object otherObject) {
        if (this == otherObject) {
            return true;
        }
        if (otherObject == null || otherObject.getClass() != SipDelegateImsConfigurationInfo.class) {
            return false;
        }
        SipDelegateImsConfigurationInfo other = (SipDelegateImsConfigurationInfo) otherObject;
        if (this.is_compact_form_enabled_bool == other.is_compact_form_enabled_bool && this.is_keepalive_enabled_bool == other.is_keepalive_enabled_bool && this.udp_max_payload_size_int == other.udp_max_payload_size_int && HidlSupport.deepEquals(this.protocl_type, other.protocl_type) && HidlSupport.deepEquals(this.ue_public_user_id, other.ue_public_user_id) && HidlSupport.deepEquals(this.ue_private_user_id, other.ue_private_user_id) && HidlSupport.deepEquals(this.home_domain, other.home_domain) && HidlSupport.deepEquals(this.imei, other.imei) && HidlSupport.deepEquals(this.iptype, other.iptype) && HidlSupport.deepEquals(this.ue_default_ipaddress, other.ue_default_ipaddress) && this.ue_default_port_int == other.ue_default_port_int && HidlSupport.deepEquals(this.server_default_ipaddress, other.server_default_ipaddress) && this.server_default_port_int == other.server_default_port_int && this.is_nat_enabled_bool == other.is_nat_enabled_bool && HidlSupport.deepEquals(this.ue_public_ipaddress_with_nat, other.ue_public_ipaddress_with_nat) && this.ue_public_port_with_nat_int == other.ue_public_port_with_nat_int && this.is_gruu_enabled_bool == other.is_gruu_enabled_bool && HidlSupport.deepEquals(this.ue_public_gruu, other.ue_public_gruu) && this.is_ipsec_enabled_bool == other.is_ipsec_enabled_bool && this.ue_ipsec_client_port_int == other.ue_ipsec_client_port_int && this.ue_ipsec_server_port_int == other.ue_ipsec_server_port_int && this.ue_ipsec_old_client_port_int == other.ue_ipsec_old_client_port_int && this.server_ipsec_client_port_int == other.server_ipsec_client_port_int && this.server_ipsec_server_port_int == other.server_ipsec_server_port_int && this.server_ipsec_old_client_port_int == other.server_ipsec_old_client_port_int && HidlSupport.deepEquals(this.auhentication_header, other.auhentication_header) && HidlSupport.deepEquals(this.authentication_nonce, other.authentication_nonce) && HidlSupport.deepEquals(this.service_route_header, other.service_route_header) && HidlSupport.deepEquals(this.security_verify_header, other.security_verify_header) && HidlSupport.deepEquals(this.path_header, other.path_header) && HidlSupport.deepEquals(this.sip_user_agent_header, other.sip_user_agent_header) && HidlSupport.deepEquals(this.uri_user_part, other.uri_user_part) && HidlSupport.deepEquals(this.p_access_network_info_header, other.p_access_network_info_header) && HidlSupport.deepEquals(this.p_last_access_network_info_header, other.p_last_access_network_info_header) && HidlSupport.deepEquals(this.cellular_network_info_header, other.cellular_network_info_header) && HidlSupport.deepEquals(this.p_associated_uri_header, other.p_associated_uri_header)) {
            return true;
        }
        return false;
    }

    public final int hashCode() {
        return Objects.hash(Integer.valueOf(HidlSupport.deepHashCode(Boolean.valueOf(this.is_compact_form_enabled_bool))), Integer.valueOf(HidlSupport.deepHashCode(Boolean.valueOf(this.is_keepalive_enabled_bool))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.udp_max_payload_size_int))), Integer.valueOf(HidlSupport.deepHashCode(this.protocl_type)), Integer.valueOf(HidlSupport.deepHashCode(this.ue_public_user_id)), Integer.valueOf(HidlSupport.deepHashCode(this.ue_private_user_id)), Integer.valueOf(HidlSupport.deepHashCode(this.home_domain)), Integer.valueOf(HidlSupport.deepHashCode(this.imei)), Integer.valueOf(HidlSupport.deepHashCode(this.iptype)), Integer.valueOf(HidlSupport.deepHashCode(this.ue_default_ipaddress)), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.ue_default_port_int))), Integer.valueOf(HidlSupport.deepHashCode(this.server_default_ipaddress)), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.server_default_port_int))), Integer.valueOf(HidlSupport.deepHashCode(Boolean.valueOf(this.is_nat_enabled_bool))), Integer.valueOf(HidlSupport.deepHashCode(this.ue_public_ipaddress_with_nat)), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.ue_public_port_with_nat_int))), Integer.valueOf(HidlSupport.deepHashCode(Boolean.valueOf(this.is_gruu_enabled_bool))), Integer.valueOf(HidlSupport.deepHashCode(this.ue_public_gruu)), Integer.valueOf(HidlSupport.deepHashCode(Boolean.valueOf(this.is_ipsec_enabled_bool))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.ue_ipsec_client_port_int))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.ue_ipsec_server_port_int))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.ue_ipsec_old_client_port_int))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.server_ipsec_client_port_int))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.server_ipsec_server_port_int))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.server_ipsec_old_client_port_int))), Integer.valueOf(HidlSupport.deepHashCode(this.auhentication_header)), Integer.valueOf(HidlSupport.deepHashCode(this.authentication_nonce)), Integer.valueOf(HidlSupport.deepHashCode(this.service_route_header)), Integer.valueOf(HidlSupport.deepHashCode(this.security_verify_header)), Integer.valueOf(HidlSupport.deepHashCode(this.path_header)), Integer.valueOf(HidlSupport.deepHashCode(this.sip_user_agent_header)), Integer.valueOf(HidlSupport.deepHashCode(this.uri_user_part)), Integer.valueOf(HidlSupport.deepHashCode(this.p_access_network_info_header)), Integer.valueOf(HidlSupport.deepHashCode(this.p_last_access_network_info_header)), Integer.valueOf(HidlSupport.deepHashCode(this.cellular_network_info_header)), Integer.valueOf(HidlSupport.deepHashCode(this.p_associated_uri_header)));
    }

    public final String toString() {
        return "{.is_compact_form_enabled_bool = " + this.is_compact_form_enabled_bool + ", .is_keepalive_enabled_bool = " + this.is_keepalive_enabled_bool + ", .udp_max_payload_size_int = " + this.udp_max_payload_size_int + ", .protocl_type = " + this.protocl_type + ", .ue_public_user_id = " + this.ue_public_user_id + ", .ue_private_user_id = " + this.ue_private_user_id + ", .home_domain = " + this.home_domain + ", .imei = " + this.imei + ", .iptype = " + this.iptype + ", .ue_default_ipaddress = " + this.ue_default_ipaddress + ", .ue_default_port_int = " + this.ue_default_port_int + ", .server_default_ipaddress = " + this.server_default_ipaddress + ", .server_default_port_int = " + this.server_default_port_int + ", .is_nat_enabled_bool = " + this.is_nat_enabled_bool + ", .ue_public_ipaddress_with_nat = " + this.ue_public_ipaddress_with_nat + ", .ue_public_port_with_nat_int = " + this.ue_public_port_with_nat_int + ", .is_gruu_enabled_bool = " + this.is_gruu_enabled_bool + ", .ue_public_gruu = " + this.ue_public_gruu + ", .is_ipsec_enabled_bool = " + this.is_ipsec_enabled_bool + ", .ue_ipsec_client_port_int = " + this.ue_ipsec_client_port_int + ", .ue_ipsec_server_port_int = " + this.ue_ipsec_server_port_int + ", .ue_ipsec_old_client_port_int = " + this.ue_ipsec_old_client_port_int + ", .server_ipsec_client_port_int = " + this.server_ipsec_client_port_int + ", .server_ipsec_server_port_int = " + this.server_ipsec_server_port_int + ", .server_ipsec_old_client_port_int = " + this.server_ipsec_old_client_port_int + ", .auhentication_header = " + this.auhentication_header + ", .authentication_nonce = " + this.authentication_nonce + ", .service_route_header = " + this.service_route_header + ", .security_verify_header = " + this.security_verify_header + ", .path_header = " + this.path_header + ", .sip_user_agent_header = " + this.sip_user_agent_header + ", .uri_user_part = " + this.uri_user_part + ", .p_access_network_info_header = " + this.p_access_network_info_header + ", .p_last_access_network_info_header = " + this.p_last_access_network_info_header + ", .cellular_network_info_header = " + this.cellular_network_info_header + ", .p_associated_uri_header = " + this.p_associated_uri_header + "}";
    }

    public final void readFromParcel(HwParcel parcel) {
        HwBlob blob = parcel.readBuffer(400L);
        readEmbeddedFromParcel(parcel, blob, 0L);
    }

    public static final ArrayList<SipDelegateImsConfigurationInfo> readVectorFromParcel(HwParcel parcel) {
        ArrayList<SipDelegateImsConfigurationInfo> _hidl_vec = new ArrayList<>();
        HwBlob _hidl_blob = parcel.readBuffer(16L);
        int _hidl_vec_size = _hidl_blob.getInt32(8L);
        HwBlob childBlob = parcel.readEmbeddedBuffer(_hidl_vec_size * 400, _hidl_blob.handle(), 0L, true);
        _hidl_vec.clear();
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            SipDelegateImsConfigurationInfo _hidl_vec_element = new SipDelegateImsConfigurationInfo();
            _hidl_vec_element.readEmbeddedFromParcel(parcel, childBlob, _hidl_index_0 * 400);
            _hidl_vec.add(_hidl_vec_element);
        }
        return _hidl_vec;
    }

    public final void readEmbeddedFromParcel(HwParcel parcel, HwBlob _hidl_blob, long _hidl_offset) {
        this.is_compact_form_enabled_bool = _hidl_blob.getBool(_hidl_offset + 0);
        this.is_keepalive_enabled_bool = _hidl_blob.getBool(_hidl_offset + 1);
        this.udp_max_payload_size_int = _hidl_blob.getInt32(_hidl_offset + 4);
        this.protocl_type = _hidl_blob.getString(_hidl_offset + 8);
        parcel.readEmbeddedBuffer(this.protocl_type.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 8 + 0, false);
        this.ue_public_user_id = _hidl_blob.getString(_hidl_offset + 24);
        parcel.readEmbeddedBuffer(this.ue_public_user_id.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 24 + 0, false);
        this.ue_private_user_id = _hidl_blob.getString(_hidl_offset + 40);
        parcel.readEmbeddedBuffer(this.ue_private_user_id.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 40 + 0, false);
        this.home_domain = _hidl_blob.getString(_hidl_offset + 56);
        parcel.readEmbeddedBuffer(this.home_domain.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 56 + 0, false);
        this.imei = _hidl_blob.getString(_hidl_offset + 72);
        parcel.readEmbeddedBuffer(this.imei.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 72 + 0, false);
        this.iptype = _hidl_blob.getString(_hidl_offset + 88);
        parcel.readEmbeddedBuffer(this.iptype.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 88 + 0, false);
        this.ue_default_ipaddress = _hidl_blob.getString(_hidl_offset + 104);
        parcel.readEmbeddedBuffer(this.ue_default_ipaddress.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 104 + 0, false);
        this.ue_default_port_int = _hidl_blob.getInt32(_hidl_offset + 120);
        this.server_default_ipaddress = _hidl_blob.getString(_hidl_offset + 128);
        parcel.readEmbeddedBuffer(this.server_default_ipaddress.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 128 + 0, false);
        this.server_default_port_int = _hidl_blob.getInt32(_hidl_offset + 144);
        this.is_nat_enabled_bool = _hidl_blob.getBool(_hidl_offset + 148);
        this.ue_public_ipaddress_with_nat = _hidl_blob.getString(_hidl_offset + 152);
        parcel.readEmbeddedBuffer(this.ue_public_ipaddress_with_nat.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 152 + 0, false);
        this.ue_public_port_with_nat_int = _hidl_blob.getInt32(_hidl_offset + 168);
        this.is_gruu_enabled_bool = _hidl_blob.getBool(_hidl_offset + 172);
        this.ue_public_gruu = _hidl_blob.getString(_hidl_offset + 176);
        parcel.readEmbeddedBuffer(this.ue_public_gruu.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 176 + 0, false);
        this.is_ipsec_enabled_bool = _hidl_blob.getBool(_hidl_offset + 192);
        this.ue_ipsec_client_port_int = _hidl_blob.getInt32(_hidl_offset + 196);
        this.ue_ipsec_server_port_int = _hidl_blob.getInt32(_hidl_offset + 200);
        this.ue_ipsec_old_client_port_int = _hidl_blob.getInt32(_hidl_offset + 204);
        this.server_ipsec_client_port_int = _hidl_blob.getInt32(_hidl_offset + 208);
        this.server_ipsec_server_port_int = _hidl_blob.getInt32(_hidl_offset + 212);
        this.server_ipsec_old_client_port_int = _hidl_blob.getInt32(_hidl_offset + 216);
        this.auhentication_header = _hidl_blob.getString(_hidl_offset + 224);
        parcel.readEmbeddedBuffer(this.auhentication_header.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 224 + 0, false);
        this.authentication_nonce = _hidl_blob.getString(_hidl_offset + 240);
        parcel.readEmbeddedBuffer(this.authentication_nonce.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 240 + 0, false);
        this.service_route_header = _hidl_blob.getString(_hidl_offset + 256);
        parcel.readEmbeddedBuffer(this.service_route_header.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 256 + 0, false);
        this.security_verify_header = _hidl_blob.getString(_hidl_offset + 272);
        parcel.readEmbeddedBuffer(this.security_verify_header.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 272 + 0, false);
        this.path_header = _hidl_blob.getString(_hidl_offset + 288);
        parcel.readEmbeddedBuffer(this.path_header.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 288 + 0, false);
        this.sip_user_agent_header = _hidl_blob.getString(_hidl_offset + 304);
        parcel.readEmbeddedBuffer(this.sip_user_agent_header.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 304 + 0, false);
        this.uri_user_part = _hidl_blob.getString(_hidl_offset + 320);
        parcel.readEmbeddedBuffer(this.uri_user_part.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 320 + 0, false);
        this.p_access_network_info_header = _hidl_blob.getString(_hidl_offset + 336);
        parcel.readEmbeddedBuffer(this.p_access_network_info_header.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 336 + 0, false);
        this.p_last_access_network_info_header = _hidl_blob.getString(_hidl_offset + 352);
        parcel.readEmbeddedBuffer(this.p_last_access_network_info_header.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 352 + 0, false);
        this.cellular_network_info_header = _hidl_blob.getString(_hidl_offset + 368);
        parcel.readEmbeddedBuffer(this.cellular_network_info_header.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 368 + 0, false);
        this.p_associated_uri_header = _hidl_blob.getString(_hidl_offset + 384);
        parcel.readEmbeddedBuffer(this.p_associated_uri_header.getBytes().length + 1, _hidl_blob.handle(), _hidl_offset + 384 + 0, false);
    }

    public final void writeToParcel(HwParcel parcel) {
        HwBlob _hidl_blob = new HwBlob(400);
        writeEmbeddedToBlob(_hidl_blob, 0L);
        parcel.writeBuffer(_hidl_blob);
    }

    public static final void writeVectorToParcel(HwParcel parcel, ArrayList<SipDelegateImsConfigurationInfo> _hidl_vec) {
        HwBlob _hidl_blob = new HwBlob(16);
        int _hidl_vec_size = _hidl_vec.size();
        _hidl_blob.putInt32(8L, _hidl_vec_size);
        _hidl_blob.putBool(12L, false);
        HwBlob childBlob = new HwBlob(_hidl_vec_size * 400);
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            _hidl_vec.get(_hidl_index_0).writeEmbeddedToBlob(childBlob, _hidl_index_0 * 400);
        }
        _hidl_blob.putBlob(0L, childBlob);
        parcel.writeBuffer(_hidl_blob);
    }

    public final void writeEmbeddedToBlob(HwBlob _hidl_blob, long _hidl_offset) {
        _hidl_blob.putBool(0 + _hidl_offset, this.is_compact_form_enabled_bool);
        _hidl_blob.putBool(1 + _hidl_offset, this.is_keepalive_enabled_bool);
        _hidl_blob.putInt32(4 + _hidl_offset, this.udp_max_payload_size_int);
        _hidl_blob.putString(8 + _hidl_offset, this.protocl_type);
        _hidl_blob.putString(24 + _hidl_offset, this.ue_public_user_id);
        _hidl_blob.putString(40 + _hidl_offset, this.ue_private_user_id);
        _hidl_blob.putString(56 + _hidl_offset, this.home_domain);
        _hidl_blob.putString(72 + _hidl_offset, this.imei);
        _hidl_blob.putString(88 + _hidl_offset, this.iptype);
        _hidl_blob.putString(104 + _hidl_offset, this.ue_default_ipaddress);
        _hidl_blob.putInt32(120 + _hidl_offset, this.ue_default_port_int);
        _hidl_blob.putString(128 + _hidl_offset, this.server_default_ipaddress);
        _hidl_blob.putInt32(144 + _hidl_offset, this.server_default_port_int);
        _hidl_blob.putBool(148 + _hidl_offset, this.is_nat_enabled_bool);
        _hidl_blob.putString(152 + _hidl_offset, this.ue_public_ipaddress_with_nat);
        _hidl_blob.putInt32(168 + _hidl_offset, this.ue_public_port_with_nat_int);
        _hidl_blob.putBool(172 + _hidl_offset, this.is_gruu_enabled_bool);
        _hidl_blob.putString(176 + _hidl_offset, this.ue_public_gruu);
        _hidl_blob.putBool(192 + _hidl_offset, this.is_ipsec_enabled_bool);
        _hidl_blob.putInt32(196 + _hidl_offset, this.ue_ipsec_client_port_int);
        _hidl_blob.putInt32(200 + _hidl_offset, this.ue_ipsec_server_port_int);
        _hidl_blob.putInt32(204 + _hidl_offset, this.ue_ipsec_old_client_port_int);
        _hidl_blob.putInt32(208 + _hidl_offset, this.server_ipsec_client_port_int);
        _hidl_blob.putInt32(212 + _hidl_offset, this.server_ipsec_server_port_int);
        _hidl_blob.putInt32(216 + _hidl_offset, this.server_ipsec_old_client_port_int);
        _hidl_blob.putString(224 + _hidl_offset, this.auhentication_header);
        _hidl_blob.putString(240 + _hidl_offset, this.authentication_nonce);
        _hidl_blob.putString(256 + _hidl_offset, this.service_route_header);
        _hidl_blob.putString(272 + _hidl_offset, this.security_verify_header);
        _hidl_blob.putString(288 + _hidl_offset, this.path_header);
        _hidl_blob.putString(304 + _hidl_offset, this.sip_user_agent_header);
        _hidl_blob.putString(320 + _hidl_offset, this.uri_user_part);
        _hidl_blob.putString(336 + _hidl_offset, this.p_access_network_info_header);
        _hidl_blob.putString(352 + _hidl_offset, this.p_last_access_network_info_header);
        _hidl_blob.putString(368 + _hidl_offset, this.cellular_network_info_header);
        _hidl_blob.putString(384 + _hidl_offset, this.p_associated_uri_header);
    }
}
