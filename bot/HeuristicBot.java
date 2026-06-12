package bot;

import core.Action;
import core.Pod;
import core.State;
import core.Track;
import core.Vec2;
import physics.Physics;

import static core.Constants.*;

public class HeuristicBot implements Bot {

    private static final double DRIFT_FACTOR = 3.0;
    private static final double EARLY_SWITCH_K = 3.5;
    private static final double BRAKE_K = 2.0;
    private static final double BOOST_ANGLE_MAX = Math.toRadians(10.0);

    private int boostTargetCheckpoint = -1;

    @Override
    public void init(Track track) {
        double maxDist = -1;
        for (int i = 0; i < track.checkpointCount(); i++) {
            double d = track.get(i).distTo(track.get(i + 1));
            if (d > maxDist) {
                maxDist = d;
                boostTargetCheckpoint = (i + 1) % track.checkpointCount();
            }
        }
    }

    @Override
    public Action[] getActions(State state, int teamId) {
        var pods = state.teamPods(teamId);
        var racer = pods[0];
        var blocker = pods[1];

        var actions = new Action[2];
        actions[racer.podId] = raceAction(racer, state);
        actions[blocker.podId] = blockAction(blocker, state);
        return actions;
    }

    // ── Racer ────────────────────────────────────────────────────────────────

    private Action raceAction(Pod pod, State state) {
        var track = state.track();
        var currentCp = track.get(pod.nextCheck);
        var nextCp = track.get(pod.nextCheck + 1);

        double speed = pod.vel.length();
        double distToCp = pod.pos.distTo(currentCp);

        Vec2 aimPoint = (distToCp < speed * EARLY_SWITCH_K) ? nextCp : currentCp;

        aimPoint = new Vec2(
                aimPoint.x() - pod.vel.x() * DRIFT_FACTOR,
                aimPoint.y() - pod.vel.y() * DRIFT_FACTOR
        );

        double angleToAim = Math.atan2(aimPoint.y() - pod.pos.y(), aimPoint.x() - pod.pos.x());
        double relAngle = Math.abs(Physics.normalizeAngle(angleToAim - pod.angle));

        double angleFactor = Math.max(0, 1.0 - relAngle / (Math.PI / 2));
        double distFactor = Math.min(1.0, distToCp / (BRAKE_K * CHECKPOINT_RADIUS));
        int thrust = (int) (MAX_THRUST * angleFactor * distFactor);

        if (pod.boostAvailable
                && pod.nextCheck == boostTargetCheckpoint
                && relAngle < BOOST_ANGLE_MAX) {
            return Action.boost(aimPoint.x(), aimPoint.y());
        }

        return Action.thrust(aimPoint.x(), aimPoint.y(), thrust);
    }

    // ── Interceptor ──────────────────────────────────────────────────────────

    private Action blockAction(Pod pod, State state) {
        var target = state.leadingOpponent(pod.teamId);
        if (target == null) return raceAction(pod, state);

        Vec2 oppNextCp = state.track().get(target.nextCheck);
        double distToOpp = pod.pos.distTo(target.pos);
        double distToOppCp = pod.pos.distTo(oppNextCp);

        Vec2 aimPoint = (distToOpp < distToOppCp * 1.2) ? target.pos : oppNextCp;

        aimPoint = new Vec2(
                aimPoint.x() - pod.vel.x() * DRIFT_FACTOR,
                aimPoint.y() - pod.vel.y() * DRIFT_FACTOR
        );

        return Action.thrust(aimPoint.x(), aimPoint.y(), 100);
    }
}
