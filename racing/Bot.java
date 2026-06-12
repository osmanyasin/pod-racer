package racing;

interface Bot {

    Action[] getActions(State state, int teamId);
}

