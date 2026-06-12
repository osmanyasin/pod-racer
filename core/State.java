package core;

import java.util.Arrays;

public record State(Pod[] pods, Track track) {

    public State snapshot() {
        var copy = new Pod[pods.length];
        for (int i = 0; i < pods.length; i++) copy[i] = pods[i].copy();
        return new State(copy, track);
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

    public Pod leader(int teamId) { return teamPods(teamId)[0]; }

    public Pod leadingOpponent(int myTeamId) {
        return Arrays.stream(pods)
                .filter(p -> p.teamId != myTeamId && !p.eliminated)
                .max((a, b) -> Double.compare(progressScore(a), progressScore(b)))
                .orElse(null);
    }

    @Override
    public String toString() {
        return "State[track=%s, pods=%s]".formatted(track.name(), Arrays.toString(pods));
    }
}
