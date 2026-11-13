package com.google.android.iwlan.epdg;

/* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
/* JADX WARN: Unknown enum class pattern. Please report as an issue! */
/* JADX INFO: loaded from: classes.dex */
abstract class IkeSessionState {
    private static final /* synthetic */ IkeSessionState[] $VALUES = $values();
    public static final IkeSessionState CHILD_SESSION_OPENED;
    public static final IkeSessionState IKE_MOBILITY_IN_PROGRESS;
    public static final IkeSessionState IKE_SESSION_INIT_IN_PROGRESS;
    public static final IkeSessionState NO_IKE_SESSION;

    public abstract int getErrorType();

    /* JADX INFO: renamed from: com.google.android.iwlan.epdg.IkeSessionState$1, reason: invalid class name */
    final enum AnonymousClass1 extends IkeSessionState {
        @Override // com.google.android.iwlan.epdg.IkeSessionState
        public int getErrorType() {
            return 0;
        }

        private AnonymousClass1(String str, int i) {
            super(str, i);
        }
    }

    private static /* synthetic */ IkeSessionState[] $values() {
        return new IkeSessionState[]{NO_IKE_SESSION, IKE_SESSION_INIT_IN_PROGRESS, IKE_MOBILITY_IN_PROGRESS, CHILD_SESSION_OPENED};
    }

    private IkeSessionState(String str, int i) {
        super(str, i);
    }

    public static IkeSessionState valueOf(String str) {
        return (IkeSessionState) Enum.valueOf(IkeSessionState.class, str);
    }

    public static IkeSessionState[] values() {
        return (IkeSessionState[]) $VALUES.clone();
    }

    static {
        NO_IKE_SESSION = new AnonymousClass1("NO_IKE_SESSION", 0);
        IKE_SESSION_INIT_IN_PROGRESS = new AnonymousClass2("IKE_SESSION_INIT_IN_PROGRESS", 1);
        IKE_MOBILITY_IN_PROGRESS = new AnonymousClass3("IKE_MOBILITY_IN_PROGRESS", 2);
        CHILD_SESSION_OPENED = new AnonymousClass4("CHILD_SESSION_OPENED", 3);
    }

    /* JADX INFO: renamed from: com.google.android.iwlan.epdg.IkeSessionState$2, reason: invalid class name */
    final enum AnonymousClass2 extends IkeSessionState {
        @Override // com.google.android.iwlan.epdg.IkeSessionState
        public int getErrorType() {
            return 12;
        }

        private AnonymousClass2(String str, int i) {
            super(str, i);
        }
    }

    /* JADX INFO: renamed from: com.google.android.iwlan.epdg.IkeSessionState$3, reason: invalid class name */
    final enum AnonymousClass3 extends IkeSessionState {
        @Override // com.google.android.iwlan.epdg.IkeSessionState
        public int getErrorType() {
            return 13;
        }

        private AnonymousClass3(String str, int i) {
            super(str, i);
        }
    }

    /* JADX INFO: renamed from: com.google.android.iwlan.epdg.IkeSessionState$4, reason: invalid class name */
    final enum AnonymousClass4 extends IkeSessionState {
        @Override // com.google.android.iwlan.epdg.IkeSessionState
        public int getErrorType() {
            return 14;
        }

        private AnonymousClass4(String str, int i) {
            super(str, i);
        }
    }
}
