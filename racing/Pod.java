package racing;

class Pod {

    final Vec2 pos;
    final Vec2 vel;
    double angle;
    int nextCheck;
    boolean boostAvailable = true;
    boolean shieldActive = false;
    int shieldCooldown = 0;

    Pod(double x, double y) {
        this.pos = new Vec2(x, y);
        this.vel = new Vec2(0, 0);
    }
}
