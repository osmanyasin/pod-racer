package core;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public record Track(String name, int laps, List<Vec2> checkpoints) {

    public Track {
        if (checkpoints.size() < 2)
            throw new IllegalArgumentException("Track needs at least 2 checkpoints");
        checkpoints = List.copyOf(checkpoints);
    }

    public int checkpointCount() { return checkpoints.size(); }

    public Vec2 get(int id) { return checkpoints.get(id % checkpoints.size()); }

    public static Track oval() {
        return new Track("Oval", 3, List.of(
                new Vec2(2000, 4500), new Vec2(8000, 1500),
                new Vec2(14000, 4500), new Vec2(8000, 7500)
        ));
    }

    public static Track hairpin() {
        return new Track("Hairpin", 3, List.of(
                new Vec2(2000, 2000), new Vec2(14000, 2000),
                new Vec2(14000, 7000), new Vec2(8000, 4500),
                new Vec2(2000, 7000)
        ));
    }

    public static Track random(int n, long seed) {
        var rng = new Random(seed);
        var cps = new ArrayList<Vec2>(n);
        int margin = 2000;
        for (int i = 0; i < n; i++) {
            cps.add(new Vec2(
                    margin + rng.nextInt(Constants.MAP_WIDTH  - 2 * margin),
                    margin + rng.nextInt(Constants.MAP_HEIGHT - 2 * margin)
            ));
        }
        return new Track("Random-%d".formatted(seed), 3, cps);
    }

    public static Track fromText(String text) {
        var lines = text.strip().split("\n");
        var name  = lines[0].strip();
        int laps  = Integer.parseInt(lines[1].strip());
        var cps   = new ArrayList<Vec2>();
        for (int i = 2; i < lines.length; i++) {
            var parts = lines[i].strip().split("\\s+");
            cps.add(new Vec2(Double.parseDouble(parts[0]), Double.parseDouble(parts[1])));
        }
        return new Track(name, laps, cps);
    }
}
