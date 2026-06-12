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

    Track[] tracks = {
            Track.oval(),
            Track.hairpin(),
            Track.random(5, 42L),
            Track.fromText("MyTrack\n3\n2000 4500\n8000 1500\n14000 4500")
    };

    Track track = tracks[new Random().nextInt(tracks.length)];

    Bot[] bots = {new HeuristicBot(), new NaiveBot()};
    String[] botNames = {"HeuristicBot", "NaiveBot"};

    State state = getState(track);
    Renderer renderer = new Renderer(state, botNames);
    GameLoop gameLoop = new GameLoop(state, bots, renderer);

    JFrame frame = new JFrame("Mad Pod Racing - %s vs %s on %s".formatted(botNames[0], botNames[1], track.name()));
    frame.add(renderer);
    frame.pack();
    frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);

    gameLoop.start();
}

private static State getState(Track track) {
    Vec2 cp0 = track.get(0);
    Vec2 cp1 = track.get(1);
    double dx = cp1.x() - cp0.x();
    double dy = cp1.y() - cp0.y();
    double len = Math.hypot(dx, dy);
    double ux = dx / len;
    double uy = dy / len;
    double px = -uy;
    double py = ux;
    double startAngle = Math.atan2(uy, ux);
    double spread = 600;

    Vec2 base = new Vec2(cp0.x() - ux * 1200, cp0.y() - uy * 1200);
    Vec2 base2 = new Vec2(base.x() - ux * 800, base.y() - uy * 800);

    Pod[] pods = {
            new Pod(0, 0, base.x() + px * spread * 0.5, base.y() + py * spread * 0.5, startAngle),
            new Pod(0, 1, base.x() - px * spread * 0.5, base.y() - py * spread * 0.5, startAngle),
            new Pod(1, 0, base2.x() + px * spread * 0.5, base2.y() + py * spread * 0.5, startAngle),
            new Pod(1, 1, base2.x() - px * spread * 0.5, base2.y() - py * spread * 0.5, startAngle),
    };

    return new State(pods, track);
}
