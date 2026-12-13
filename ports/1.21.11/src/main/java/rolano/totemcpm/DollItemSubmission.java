package rolano.totemcpm;

import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import rolano.totemcpm.mixin.CpmCollectorAccess;

public final class DollItemSubmission {
    private static final ThreadLocal<SubmitNodeCollector> CURRENT = new ThreadLocal<>();

    private DollItemSubmission() {}

    public static SubmitNodeCollector get() {
        return CURRENT.get();
    }

    public static void set(SubmitNodeCollector collector) {
        if (collector == null) CURRENT.remove();
        else CURRENT.set(collector);
    }

    public static SubmitNodeCollector base(SubmitNodeCollector original) {
        OrderedSubmitNodeCollector collector = original;
        for (int i = 0; i < 8 && collector instanceof CpmCollectorAccess access; i++) {
            collector = access.totemcpm$getDelegate();
        }
        return collector instanceof SubmitNodeCollector result ? result : original;
    }
}
