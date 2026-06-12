package physics;

import core.Action;
import core.Pod;
import core.State;
import core.Vec2;

import static core.Constants.BOOST_THRUST;
import static core.Constants.FRICTION;
import static core.Constants.MAX_THRUST;
import static core.Constants.MAX_TURN_ANGLE;
import static core.Constants.MIN_IMPULSE;
import static core.Constants.POD_RADIUS;
import static core.Constants.SHIELD_COOLDOWN;
import static core.Constants.TIMEOUT_TURNS;

public class Physics {

    private final State state;
    private int turn = 0;

    public Physics(State state) {
        this.state = state;
    }

    public void tick(Action[] actions) {
        Pod[] pods = state.pods();

        for (int i = 0; i < pods.length; i++) {
            applyAction(pods[i], actions[i], turn == 0);
        }

        resolveMovement(pods);

        for (Pod p : pods) {
            if (p.eliminated || p.finished) continue;
            p.vel = p.vel.scale(FRICTION).truncate();
            p.pos = p.pos.rounded();
        }

        for (Pod p : pods) {
            if (p.eliminated || p.finished) continue;
            updateProgress(p);
            p.shieldActive = false;
            if (p.shieldCooldown > 0) p.shieldCooldown--;
        }

        turn++;
    }

    private void applyAction(Pod p, Action a, boolean firstTurn) {
        if (p.eliminated || p.finished) return;

        double angleToTarget = Math.atan2(a.targetY() - p.pos.y(), a.targetX() - p.pos.x());
        double diff = normalizeAngle(angleToTarget - p.angle);
        p.angle += firstTurn ? diff : Math.clamp(diff, -MAX_TURN_ANGLE, MAX_TURN_ANGLE);

        if (a.shield() && p.shieldCooldown == 0) {
            p.shieldActive = true;
            p.shieldCooldown = SHIELD_COOLDOWN;
            return;
        }
        if (p.shieldCooldown > 0) return;

        double thrust;
        if (a.boost() && p.boostAvailable) {
            thrust = BOOST_THRUST;
            p.boostAvailable = false;
        } else {
            thrust = Math.clamp(a.thrust(), 0, (int) MAX_THRUST);
        }

        p.vel = new Vec2(
                p.vel.x() + Math.cos(p.angle) * thrust,
                p.vel.y() + Math.sin(p.angle) * thrust
        );
    }

    private void resolveMovement(Pod[] pods) {
        double timeLeft = 1.0;
        int safety = 20;

        while (timeLeft > 1e-9 && safety-- > 0) {
            double earliest = timeLeft;
            int colA = -1;
            int colB = -1;

            for (int i = 0; i < pods.length; i++) {
                for (int j = i + 1; j < pods.length; j++) {
                    if (pods[i].eliminated || pods[j].eliminated) continue;
                    double t = collisionTime(pods[i], pods[j], timeLeft);
                    if (t >= 0 && t < earliest) {
                        earliest = t;
                        colA = i;
                        colB = j;
                    }
                }
            }

            for (Pod p : pods) {
                if (!p.eliminated && !p.finished)
                    p.pos = new Vec2(p.pos.x() + p.vel.x() * earliest,
                            p.pos.y() + p.vel.y() * earliest);
            }

            if (colA >= 0) resolveCollision(pods[colA], pods[colB]);
            timeLeft -= earliest;
        }
    }

    private double collisionTime(Pod a, Pod b, double maxT) {
        double dx = b.pos.x() - a.pos.x();
        double dy = b.pos.y() - a.pos.y();
        double dvx = b.vel.x() - a.vel.x();
        double dvy = b.vel.y() - a.vel.y();

        double qa = dvx * dvx + dvy * dvy;
        if (qa < 1e-9) return -1;

        double qb = 2.0 * (dx * dvx + dy * dvy);
        double qc = dx * dx + dy * dy - (2 * POD_RADIUS) * (2 * POD_RADIUS);
        double disc = qb * qb - 4.0 * qa * qc;
        if (disc < 0) return -1;

        double t = (-qb - Math.sqrt(disc)) / (2.0 * qa);
        return (t >= 0 && t <= maxT) ? t : -1;
    }

    private void resolveCollision(Pod a, Pod b) {
        double mA = a.mass();
        double mB = b.mass();
        double m = (mA * mB) / (mA + mB);

        Vec2 n = b.pos.sub(a.pos).normalize();
        double dvDotN = (b.vel.x() - a.vel.x()) * n.x() + (b.vel.y() - a.vel.y()) * n.y();
        double impulse = Math.max(MIN_IMPULSE, -2.0 * m * dvDotN);

        a.vel = new Vec2(a.vel.x() - (impulse / mA) * n.x(), a.vel.y() - (impulse / mA) * n.y());
        b.vel = new Vec2(b.vel.x() + (impulse / mB) * n.x(), b.vel.y() + (impulse / mB) * n.y());
    }

    private void updateProgress(Pod p) {
        Vec2 cp = state.track().get(p.nextCheck);
        Vec2 from = new Vec2(p.pos.x() - p.vel.x() / FRICTION,
                p.pos.y() - p.vel.y() / FRICTION);

        if (segmentIntersectsCircle(from, p.pos, cp)) {
            p.nextCheck = (p.nextCheck + 1) % state.track().checkpointCount();
            p.totalChecksPassed++;
            p.turnsWithoutCheck = 0;

            if (p.nextCheck == 0) {
                p.lap++;
                if (p.lap >= state.track().laps()) p.finished = true;
            }
        } else {
            if (++p.turnsWithoutCheck >= TIMEOUT_TURNS) p.eliminated = true;
        }
    }

    private boolean segmentIntersectsCircle(Vec2 from, Vec2 to, Vec2 center) {
        Vec2 d = to.sub(from);
        Vec2 fc = from.sub(center);
        double a = d.lengthSq();
        if (a < 1e-9) {
            return fc.lengthSq() <= core.Constants.CHECKPOINT_RADIUS * core.Constants.CHECKPOINT_RADIUS;
        }
        double t = Math.clamp(-fc.dot(d) / a, 0.0, 1.0);
        Vec2 closest = new Vec2(from.x() + t * d.x(), from.y() + t * d.y());
        return closest.distSqTo(center) <= core.Constants.CHECKPOINT_RADIUS * core.Constants.CHECKPOINT_RADIUS;
    }

    public static double normalizeAngle(double angle) {
        while (angle > Math.PI) {
            angle -= 2 * Math.PI;
        }
        while (angle <= -Math.PI) {
            angle += 2 * Math.PI;
        }
        return angle;
    }
}
