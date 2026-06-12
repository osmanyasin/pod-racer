package racing;

class HeuristicBot implements Bot {

    @Override
    public Action[] getActions(State state, int teamId) {
        var actions = new Action[2];
        int offset = teamId * 2;

        for (int i = 0; i < 2; i++) {
            Pod pod = state.pods()[offset + i];
            Vec2 cp = state.checkpoints().get(pod.nextCheck);
            actions[i] = new Action(cp.x, cp.y, 100, false, false);
        }
        return actions;
    }
}
