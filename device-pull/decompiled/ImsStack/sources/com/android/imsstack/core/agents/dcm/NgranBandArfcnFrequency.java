package com.android.imsstack.core.agents.dcm;

/* JADX INFO: loaded from: classes.dex */
public enum NgranBandArfcnFrequency {
    NR_BAND_1(1, 422000, 434000, 1),
    NR_BAND_2(2, 386000, 398000, 1),
    NR_BAND_3(3, 361000, 376000, 1),
    NR_BAND_5(5, 173800, 178800, 1),
    NR_BAND_7(7, 524000, 538000, 1),
    NR_BAND_8(8, 185000, 192000, 1),
    NR_BAND_12(12, 145800, 149200, 1),
    NR_BAND_14(14, 151600, 153600, 1),
    NR_BAND_18(18, 172000, 175000, 1),
    NR_BAND_20(20, 158200, 164200, 1),
    NR_BAND_25(25, 386000, 399000, 1),
    NR_BAND_26(26, 171800, 178800, 1),
    NR_BAND_28(28, 151600, 160600, 1),
    NR_BAND_29(29, 143400, 145600, 1),
    NR_BAND_30(30, 470000, 472000, 1),
    NR_BAND_34(34, 402000, 405000, 2),
    NR_BAND_38(38, 514000, 524000, 2),
    NR_BAND_39(39, 376000, 384000, 2),
    NR_BAND_40(40, 460000, 480000, 2),
    NR_BAND_41(41, 499200, 537999, 2),
    NR_BAND_46(46, 743334, 795000, 2),
    NR_BAND_47(47, 790334, 795000, 2),
    NR_BAND_48(48, 636667, 646666, 2),
    NR_BAND_50(50, 286400, 303400, 2),
    NR_BAND_51(51, 285400, 286400, 2),
    NR_BAND_53(53, 496700, 499000, 2),
    NR_BAND_65(65, 422000, 440000, 1),
    NR_BAND_66(66, 422000, 440000, 1),
    NR_BAND_70(70, 399000, 404000, 1),
    NR_BAND_71(71, 123400, 130400, 1),
    NR_BAND_74(74, 295000, 303600, 1),
    NR_BAND_75(75, 286400, 303400, 1),
    NR_BAND_76(76, 285400, 286400, 1),
    NR_BAND_77(77, 620000, 680000, 2),
    NR_BAND_78(78, 620000, 653333, 2),
    NR_BAND_79(79, 693334, 733333, 2),
    NR_BAND_90(90, 499200, 538000, 2),
    NR_BAND_91(91, 285400, 286400, 1),
    NR_BAND_92(92, 286400, 303400, 1),
    NR_BAND_93(93, 285400, 286400, 1),
    NR_BAND_94(94, 286400, 286400, 1),
    NR_BAND_96(96, 795000, 875000, 2),
    NR_BAND_257(257, 2054166, 2104165, 2),
    NR_BAND_258(258, 2016667, 2070832, 2),
    NR_BAND_259(259, 2270833, 2337499, 2),
    NR_BAND_260(260, 2229166, 2279165, 2),
    NR_BAND_261(261, 2070833, 2084999, 2);

    private final int mArfcnRangeFirst;
    private final int mArfcnRangeLast;
    private final int mBand;
    private final int mDuplexMode;

    NgranBandArfcnFrequency(int i, int i2, int i3, int i4) {
        this.mBand = i;
        this.mArfcnRangeFirst = i2;
        this.mArfcnRangeLast = i3;
        this.mDuplexMode = i4;
    }

    public int getBand() {
        return this.mBand;
    }

    public int getArfcnRangeFirst() {
        return this.mArfcnRangeFirst;
    }

    public int getArfcnRangeLast() {
        return this.mArfcnRangeLast;
    }

    public int getDuplexMode() {
        return this.mDuplexMode;
    }
}
