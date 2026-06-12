package bot;

import core.Action;
import core.State;

public class NaiveBot implements Bot {

    @Override
    public Action[] getActions(State state, int teamId) {
        var actions = new Action[2];
        int offset  = teamId * 2;
        for (int i = 0; i < 2; i++) {
            var pod = state.pods()[offset + i];
            var cp  = state.track().get(pod.nextCheck);
            actions[i] = Action.thrust(cp.x(), cp.y(), 100);
        }
        return actions;
    }
}
