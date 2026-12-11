package androidx.test.platform.app;
/** Minimal stand-in for androidx.test (not reachable from this build environment). */
public final class InstrumentationRegistry {
    private static android.app.Instrumentation inst;
    public static void registerInstance(android.app.Instrumentation i, android.os.Bundle args) { inst = i; }
    public static android.app.Instrumentation getInstrumentation() { return inst; }
}
