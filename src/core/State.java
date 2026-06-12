package core;

import java.util.Arrays;
import java.util.Objects;

public record State(Pod[] pods, Track track) {

    public State snapshot() {
        Pod[] copies = new Pod[pods.length];
        for (int i = 0; i < pods.length; i++) {
            copies[i] = pods[i].copy();
        }
        return new State(copies, track);
    }

    public double progressScore(Pod p) {
        if (p.eliminated) return Double.NEGATIVE_INFINITY;
        return p.totalChecksPassed * Constants.PROGRESS_CONSTANT
                - p.pos.distTo(track.get(p.nextCheck));
    }

    public Pod[] teamPods(int teamId) {
        return Arrays.stream(pods)
                .filter(p -> p.teamId == teamId)
                .sorted((a, b) -> Double.compare(progressScore(b), progressScore(a)))
                .toArray(Pod[]::new);
    }

    public Pod leader(int teamId) {
        return teamPods(teamId)[0];
    }

    public Pod leadingOpponent(int myTeamId) {
        return Arrays.stream(pods)
                .filter(p -> p.teamId != myTeamId && !p.eliminated)
                .max((a, b) -> Double.compare(progressScore(a), progressScore(b)))
                .orElse(null);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        State other = (State) obj;
        return Arrays.equals(this.pods, other.pods) && Objects.equals(this.track, other.track);
    }

    @Override
    public int hashCode() {
        int result = Arrays.hashCode(pods);
        result = 31 * result + Objects.hashCode(track);
        return result;
    }

    @Override
    public String toString() {
        return "State[track=%s, pods=%s]".formatted(track.name(), Arrays.toString(pods));
    }
}
