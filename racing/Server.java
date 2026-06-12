package racing;

import javax.swing.*;
import java.util.List;

class Server {

    void main() {
        var track = List.of(
                new Vec2(3000, 3000), new Vec2(13000, 3000),
                new Vec2(13000, 7000), new Vec2(3000, 7000)
        );

        Pod[] pods = {
                new Pod(3000, 3100), new Pod(2900, 2900),
                new Pod(3100, 3100), new Pod(3100, 2900)
        };

        Vec2 target = track.getFirst();
        for (Pod p : pods) {
            p.angle = Math.atan2(target.y - p.pos.y, target.x - p.pos.x);
        }

        var state = new State(pods, track);
        var bots = new Bot[]{new HeuristicBot(), new HeuristicBot()};

        var frame = new JFrame("Mad Pod Racing - Java Arena");
        var engine = new Engine(state, bots);

        frame.add(engine);
        frame.pack();
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        Thread.ofPlatform()
                .name("game-loop-thread")
                .start(engine::gameLoop);
    }
}
