package core;

public record Action(double targetX, double targetY, int thrust, boolean boost, boolean shield) {

    public static Action thrust(double tx, double ty, int thrust) {
        return new Action(tx, ty, Math.clamp(thrust, 0, 100), false, false);
    }

    public static Action boost(double tx, double ty) {
        return new Action(tx, ty, 0, true, false);
    }

    public static Action shield(double tx, double ty) {
        return new Action(tx, ty, 0, false, true);
    }

    public Vec2 target() {
        return new Vec2(targetX, targetY);
    }
}
