package com.android.imsstack.core.carrier;

/* JADX INFO: loaded from: classes.dex */
public abstract class ImsCarrierResolver {

    public class Carrier {
        private final int mCarrierId;
        private final int mSpecificCarrierId;
        private String mOperator = "";
        private String mCountry = "";
        private String mOperatorSub = "";
        private boolean mTestSim = false;

        Carrier(int i, int i2) {
            this.mCarrierId = i;
            this.mSpecificCarrierId = i2;
        }

        public String getOperator() {
            return this.mOperator;
        }

        public String getOperatorSub() {
            return this.mOperatorSub;
        }

        public String getCountry() {
            return this.mCountry;
        }

        public String toString() {
            return "[ Carrier :: cid=(" + this.mCarrierId + "/" + this.mSpecificCarrierId + "), opco=(" + this.mOperator + "-" + this.mCountry + "/" + this.mOperatorSub + "), test=" + this.mTestSim + " ]";
        }

        void setOperator(String str) {
            this.mOperator = str;
        }

        void setOperatorSub(String str) {
            this.mOperatorSub = str;
        }

        void setCountry(String str) {
            this.mCountry = str;
        }

        void setTestSim(boolean z) {
            this.mTestSim = z;
        }
    }

    public static Carrier getCarrierFromCarrierId(SimCarrierId simCarrierId) {
        Carrier carrier = new Carrier(simCarrierId.getCarrierId(), simCarrierId.getSpecificCarrierId());
        if (setTestSim(carrier, simCarrierId.getCarrierId())) {
            carrier.setCountry("COM");
            return carrier;
        }
        if (setOperatorForKR(carrier, simCarrierId.getCarrierId())) {
            carrier.setCountry("KR");
            return carrier;
        }
        if (setOperatorForJP(carrier, simCarrierId.getCarrierId())) {
            carrier.setCountry("JP");
            return carrier;
        }
        if (setOperatorForCA(carrier, simCarrierId.getCarrierId())) {
            carrier.setCountry("CA");
            return carrier;
        }
        if (setOperatorForUS(carrier, simCarrierId.getCarrierId(), simCarrierId.getSpecificCarrierId())) {
            carrier.setCountry("US");
            return carrier;
        }
        setOperator(carrier, simCarrierId.getCarrierId(), simCarrierId.getSpecificCarrierId());
        return carrier;
    }

    private static boolean setOperatorForKR(Carrier carrier, int i) {
        switch (i) {
            case 1890:
                carrier.setOperator("KT");
                return true;
            case 1891:
                carrier.setOperator("SKT");
                return true;
            case 1892:
                carrier.setOperator("LGU");
                return true;
            default:
                return false;
        }
    }

    private static boolean setOperatorForJP(Carrier carrier, int i) {
        if (i == 850) {
            carrier.setOperator("DCM");
            return true;
        }
        if (i == 1581) {
            carrier.setOperator("KDDI");
            return true;
        }
        if (i != 1894) {
            return false;
        }
        carrier.setOperator("SBM");
        return true;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:31:0x0051  */
    private static boolean setOperatorForUS(Carrier carrier, int i, int i2) {
        if (i == 1) {
            carrier.setOperator("TMO");
        } else if (i == 1187) {
            carrier.setOperator("ATT");
        } else if (i == 1246) {
            carrier.setOperator("VZW");
        } else if (i == 1779) {
            carrier.setOperator("CRK");
        } else if (i == 1839) {
            carrier.setOperator("VZW");
        } else if (i == 1952) {
            carrier.setOperator("USC");
        } else if (i == 1989) {
            switch (i2) {
                case 10014:
                    carrier.setOperator("TMO");
                    break;
                case 10015:
                    carrier.setOperator("SPR");
                    break;
                case 10016:
                    carrier.setOperator("USC");
                    break;
            }
        } else if (i == 2119) {
            carrier.setOperator("ATT");
        } else {
            if (i != 2256) {
                return false;
            }
            carrier.setOperator("CCA");
        }
        return true;
    }

    private static boolean setOperatorForCA(Carrier carrier, int i) {
        if (i == 576) {
            carrier.setOperator("BELL");
            return true;
        }
        if (i == 578) {
            carrier.setOperator("BELL");
            carrier.setOperatorSub("MTS");
            return true;
        }
        if (i == 580) {
            carrier.setOperator("BELL");
            carrier.setOperatorSub("SKC");
            return true;
        }
        if (i == 1895) {
            carrier.setOperator("VTR");
            carrier.setOperatorSub("FRD");
            return true;
        }
        if (i == 2008) {
            carrier.setOperator("VTR");
            return true;
        }
        if (i == 1403) {
            carrier.setOperator("RGS");
            return true;
        }
        if (i != 1404) {
            return false;
        }
        carrier.setOperator("TLS");
        return true;
    }

    private static void setOperator(Carrier carrier, int i, int i2) {
        if (i == -1) {
            carrier.setOperator("OPEN");
            carrier.setCountry("COM");
        } else {
            carrier.setOperator(String.valueOf(i));
            carrier.setCountry(String.valueOf(i2));
        }
    }

    private static boolean setTestSim(Carrier carrier, int i) {
        if (i != 1911) {
            return false;
        }
        carrier.setTestSim(true);
        carrier.setOperator("TEST");
        return true;
    }
}
