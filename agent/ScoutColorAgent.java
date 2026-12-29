import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.security.MessageDigest;
import java.security.ProtectionDomain;
import java.io.InputStream;
import java.util.Arrays;

public final class ScoutColorAgent {
    private static final String TARGET = "bbp/chambers/CoxScouterExternalOverlay";
    private static final String EXPECTED = "2a31284e32cc10e63d75063b61ee2acde369c7e6240f4c2c47215b6aa610d3d9";
    public static void premain(String arguments, Instrumentation instrumentation) throws Exception {
        byte[] replacement;
        try (InputStream in = ScoutColorAgent.class.getResourceAsStream("/ScoutOverlay.class")) {
            if (in == null) throw new IllegalStateException("Scout overlay patch missing");
            replacement = in.readAllBytes();
        }
        instrumentation.addTransformer(new ClassFileTransformer() {
            public byte[] transform(ClassLoader loader, String name, Class<?> type, ProtectionDomain domain, byte[] bytes) {
                if (!TARGET.equals(name)) return null;
                try {
                    byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
                    StringBuilder hash = new StringBuilder();
                    for (byte b : digest) hash.append(String.format("%02x", b & 255));
                    if (!EXPECTED.equals(hash.toString())) {
                        System.err.println("Scout color patch skipped: installed scout version changed");
                        return null;
                    }
                    System.err.println("Scout color patch applied");
                    return Arrays.copyOf(replacement, replacement.length);
                } catch (Exception e) {
                    System.err.println("Scout color patch skipped: " + e);
                    return null;
                }
            }
        });
    }
}
