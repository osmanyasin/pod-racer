package bot;

import core.Action;
import core.State;
import core.Track;

@FunctionalInterface
public interface Bot {

    Action[] getActions(State state, int teamId);

    default void init(Track track) {
    }
}
