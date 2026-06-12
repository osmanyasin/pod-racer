package game;

import bot.Bot;
import core.Action;
import core.State;
import display.Renderer;
import physics.Physics;

public class GameLoop {

    private static final int TARGET_MS = 16;

    private final State state;
    private final Bot[] bots;
    private final Physics physics;
    private final Renderer renderer;

    public GameLoop(State state, Bot[] bots, Renderer renderer) {
        this.state = state;
        this.bots = bots;
        this.physics = new Physics(state);
        this.renderer = renderer;
    }

    public void start() {
        Thread.ofPlatform()
                .name("game-loop")
                .start(this::loop);
    }

    private void loop() {
        for (Bot bot : bots) {
            bot.init(state.track());
        }

        while (true) {
            long start = System.currentTimeMillis();

            Action[] actions = new Action[4];
            State snapshot = state.snapshot();
            System.arraycopy(bots[0].getActions(snapshot, 0), 0, actions, 0, 2);
            System.arraycopy(bots[1].getActions(snapshot, 1), 0, actions, 2, 2);

            physics.tick(actions);
            renderer.repaint();

            long elapsed = System.currentTimeMillis() - start;
            if (elapsed < TARGET_MS) {
                try {
                    Thread.sleep(TARGET_MS - elapsed);
                } catch (InterruptedException _) {
                }
            }
        }
    }
}
