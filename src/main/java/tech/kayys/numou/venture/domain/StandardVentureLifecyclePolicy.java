package tech.kayys.numou.venture.domain;

/** Initial neutral transition policy, intentionally independent of industry and jurisdiction. */
public final class StandardVentureLifecyclePolicy implements VentureLifecyclePolicy {
    public static final String VERSION = "venture-lifecycle/1";
    public static final StandardVentureLifecyclePolicy INSTANCE = new StandardVentureLifecyclePolicy();

    private StandardVentureLifecyclePolicy() {}

    @Override
    public String version() {
        return VERSION;
    }

    @Override
    public boolean allows(VentureStatus from, VentureStatus to) {
        return switch (from) {
            case PROPOSED -> to == VentureStatus.FORMING || to == VentureStatus.CANCELLED;
            case FORMING -> to == VentureStatus.READY || to == VentureStatus.ACTIVE || to == VentureStatus.CANCELLED;
            case READY -> to == VentureStatus.ACTIVE || to == VentureStatus.FORMING || to == VentureStatus.CANCELLED;
            case ACTIVE -> to == VentureStatus.SUSPENDED || to == VentureStatus.COMPLETING;
            case SUSPENDED -> to == VentureStatus.ACTIVE || to == VentureStatus.COMPLETING;
            case COMPLETING -> to == VentureStatus.COMPLETED || to == VentureStatus.DISSOLVED;
            case COMPLETED -> to == VentureStatus.DISSOLVED;
            case DISSOLVED, CANCELLED -> false;
        };
    }
}
