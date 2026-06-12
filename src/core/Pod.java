package core;

public class Pod {

    public final int teamId;
    public final int podId;

    public Vec2 pos;
    public Vec2 vel = Vec2.ZERO;
    public double angle;
    public int nextCheck = 0;
    public int lap = 0;
    public int totalChecksPassed = 0;
    public int turnsWithoutCheck = 0;

    public boolean boostAvailable = true;
    public boolean shieldActive = false;
    public int shieldCooldown = 0;

    public boolean eliminated = false;
    public boolean finished = false;

    public Pod(int teamId, int podId, double x, double y, double angle) {
        this.teamId = teamId;
        this.podId = podId;
        this.pos = new Vec2(x, y);
        this.angle = angle;
    }

    public double mass() {
        return shieldActive ? 10.0 : 1.0;
    }

    public Pod copy() {
        var c = new Pod(teamId, podId, pos.x(), pos.y(), angle);
        c.vel = vel;
        c.nextCheck = nextCheck;
        c.lap = lap;
        c.totalChecksPassed = totalChecksPassed;
        c.turnsWithoutCheck = turnsWithoutCheck;
        c.boostAvailable = boostAvailable;
        c.shieldActive = shieldActive;
        c.shieldCooldown = shieldCooldown;
        c.eliminated = eliminated;
        c.finished = finished;
        return c;
    }

    @Override
    public String toString() {
        return "Pod[T%dP%d pos=%s vel=%s cp=%d lap=%d]"
                .formatted(teamId, podId, pos, vel, nextCheck, lap);
    }
}
