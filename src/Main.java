import bot.Bot;
import bot.HeuristicBot;
import bot.NaiveBot;
import core.Pod;
import core.State;
import core.Track;
import core.Vec2;
import display.Renderer;
import game.GameLoop;

import javax.swing.*;

void main() {

    var track = Track.oval();
    // var track = Track.hairpin();
    // var track = Track.random(5, 42L);
    // var track = Track.fromText("MyTrack\n3\n2000 4500\n8000 1500\n14000 4500");

    Bot[] bots = {new HeuristicBot(), new NaiveBot()};
    String[] botNames = {"HeuristicBot", "NaiveBot"};

    var cp0 = track.get(0);
    var cp1 = track.get(1);
    double dx = cp1.x() - cp0.x(), dy = cp1.y() - cp0.y();
    double len = Math.hypot(dx, dy);
    double ux = dx / len, uy = dy / len;
    double px = -uy, py = ux;
    double startAngle = Math.atan2(uy, ux);
    double spread = 600;

    var base = new Vec2(cp0.x() - ux * 1200, cp0.y() - uy * 1200);
    var base2 = new Vec2(base.x() - ux * 800, base.y() - uy * 800);

    Pod[] pods = {
            new Pod(0, 0, base.x() + px * spread * 0.5, base.y() + py * spread * 0.5, startAngle),
            new Pod(0, 1, base.x() - px * spread * 0.5, base.y() - py * spread * 0.5, startAngle),
            new Pod(1, 0, base2.x() + px * spread * 0.5, base2.y() + py * spread * 0.5, startAngle),
            new Pod(1, 1, base2.x() - px * spread * 0.5, base2.y() - py * spread * 0.5, startAngle),
    };

    var state = new State(pods, track);
    var renderer = new Renderer(state, botNames);
    var gameLoop = new GameLoop(state, bots, renderer);

    var frame = new JFrame("Mad Pod Racing — %s vs %s on %s"
            .formatted(botNames[0], botNames[1], track.name()));
    frame.add(renderer);
    frame.pack();
    frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);

    gameLoop.start();
}
