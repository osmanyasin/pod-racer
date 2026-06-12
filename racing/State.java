package racing;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

record State(Pod[] pods, List<Vec2> checkpoints) {

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        State other = (State) obj;
        return Arrays.equals(this.pods, other.pods) && Objects.equals(this.checkpoints, other.checkpoints);
    }

    @Override
    public int hashCode() {
        return 31 * Arrays.hashCode(pods) + Objects.hashCode(checkpoints);
    }

    @Override
    public String toString() {
        return "State[pods=" + Arrays.toString(pods) + ", checkpoints=" + checkpoints + "]";
    }
}
