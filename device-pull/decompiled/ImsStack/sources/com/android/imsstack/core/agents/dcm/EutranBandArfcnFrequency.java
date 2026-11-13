package com.android.imsstack.core.agents.dcm;

/* JADX INFO: loaded from: classes.dex */
public enum EutranBandArfcnFrequency {
    EUTRAN_BAND_1(1, 0, 599, 1),
    EUTRAN_BAND_2(2, 600, 1199, 1),
    EUTRAN_BAND_3(3, 1200, 1949, 1),
    EUTRAN_BAND_4(4, 1950, 2399, 1),
    EUTRAN_BAND_5(5, 2400, 2649, 1),
    EUTRAN_BAND_6(6, 2650, 2749, 1),
    EUTRAN_BAND_7(7, 2750, 3449, 1),
    EUTRAN_BAND_8(8, 3450, 3799, 1),
    EUTRAN_BAND_9(9, 3800, 4149, 1),
    EUTRAN_BAND_10(10, 4150, 4749, 1),
    EUTRAN_BAND_11(11, 4750, 4949, 1),
    EUTRAN_BAND_12(12, 5010, 5179, 1),
    EUTRAN_BAND_13(13, 5180, 5279, 1),
    EUTRAN_BAND_14(14, 5280, 5379, 1),
    EUTRAN_BAND_17(17, 5730, 5849, 1),
    EUTRAN_BAND_18(18, 5850, 5999, 1),
    EUTRAN_BAND_19(19, 6000, 6149, 1),
    EUTRAN_BAND_20(20, 6150, 6449, 1),
    EUTRAN_BAND_21(21, 6450, 6599, 1),
    EUTRAN_BAND_22(22, 6600, 7399, 1),
    EUTRAN_BAND_23(23, 7500, 7699, 1),
    EUTRAN_BAND_24(24, 7700, 8039, 1),
    EUTRAN_BAND_25(25, 8040, 8689, 1),
    EUTRAN_BAND_26(26, 8690, 9039, 1),
    EUTRAN_BAND_27(27, 9040, 9209, 1),
    EUTRAN_BAND_28(28, 9210, 9659, 1),
    EUTRAN_BAND_30(30, 9770, 9869, 1),
    EUTRAN_BAND_31(31, 9870, 9919, 1),
    EUTRAN_BAND_33(33, 36000, 36199, 2),
    EUTRAN_BAND_34(34, 36200, 36349, 2),
    EUTRAN_BAND_35(35, 36350, 36949, 2),
    EUTRAN_BAND_36(36, 36950, 37549, 2),
    EUTRAN_BAND_37(37, 37550, 37749, 2),
    EUTRAN_BAND_38(38, 37750, 38249, 2),
    EUTRAN_BAND_39(39, 38250, 38649, 2),
    EUTRAN_BAND_40(40, 38650, 39649, 2),
    EUTRAN_BAND_41(41, 39650, 41589, 2),
    EUTRAN_BAND_42(42, 41590, 43589, 2),
    EUTRAN_BAND_43(43, 43590, 45589, 2),
    EUTRAN_BAND_44(44, 45590, 46589, 2),
    EUTRAN_BAND_45(45, 46590, 46789, 2),
    EUTRAN_BAND_46(46, 46790, 54539, 2),
    EUTRAN_BAND_47(47, 54540, 55239, 2),
    EUTRAN_BAND_48(48, 55240, 56739, 2),
    EUTRAN_BAND_49(49, 56740, 58239, 2),
    EUTRAN_BAND_50(50, 58240, 59089, 2),
    EUTRAN_BAND_51(51, 59090, 59139, 2),
    EUTRAN_BAND_52(52, 59140, 60139, 2),
    EUTRAN_BAND_53(53, 60140, 60254, 2),
    EUTRAN_BAND_65(65, 65536, 66435, 1),
    EUTRAN_BAND_66(66, 66436, 67335, 1),
    EUTRAN_BAND_68(68, 67536, 67835, 1),
    EUTRAN_BAND_70(70, 68336, 68585, 1),
    EUTRAN_BAND_71(71, 68586, 68935, 1),
    EUTRAN_BAND_72(72, 68936, 68985, 1),
    EUTRAN_BAND_73(73, 68986, 69035, 1),
    EUTRAN_BAND_74(74, 69036, 69465, 1),
    EUTRAN_BAND_85(85, 70366, 70545, 1),
    EUTRAN_BAND_87(87, 70546, 70595, 1),
    EUTRAN_BAND_88(88, 70596, 70645, 1);

    private final int mBand;
    private final int mDownlinkOffset;
    private final int mDownlinkRange;
    private final int mDuplexMode;

    EutranBandArfcnFrequency(int i, int i2, int i3, int i4) {
        this.mBand = i;
        this.mDownlinkOffset = i2;
        this.mDownlinkRange = i3;
        this.mDuplexMode = i4;
    }

    public int getBand() {
        return this.mBand;
    }

    public int getDownlinkOffset() {
        return this.mDownlinkOffset;
    }

    public int getDownlinkRange() {
        return this.mDownlinkRange;
    }

    public int getDuplexMode() {
        return this.mDuplexMode;
    }

    public boolean isEarfcnInRange(int i) {
        return i >= getDownlinkOffset() && i <= getDownlinkRange();
    }
}
