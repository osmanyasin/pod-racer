package bot;

import core.Action;
import core.Pod;
import core.State;
import core.Vec2;

public class NaiveBot implements Bot {

    @Override
    public Action[] getActions(State state, int teamId) {
        Action[] actions = new Action[2];
        int offset  = teamId * 2;
        for (int i = 0; i < 2; i++) {
            Pod pod = state.pods()[offset + i];
            Vec2 cp  = state.track().get(pod.nextCheck);
            actions[i] = Action.thrust(cp.x(), cp.y(), 100);
        }
        return actions;
    }
}
