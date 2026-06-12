package racing;

import javax.swing.*;
import java.awt.*;

import static racing.Constants.CHECKPOINT_RADIUS;
import static racing.Constants.FRICTION;
import static racing.Constants.MAP_HEIGHT;
import static racing.Constants.MAP_WIDTH;
import static racing.Constants.MAX_TURN_ANGLE;
import static racing.Constants.POD_RADIUS;
import static racing.Constants.SCALE;

class Engine extends JPanel {

    private final State state;
    private final Bot[] bots;

    Engine(State state, Bot[] bots) {
        this.state = state;
        this.bots = bots;
        setPreferredSize(new Dimension(MAP_WIDTH, MAP_HEIGHT));
        setBackground(new Color(20, 20, 20));
    }

    void gameLoop() {
        while (true) {
            long startTime = System.currentTimeMillis();

            var actions = new Action[4];
            System.arraycopy(bots[0].getActions(state, 0), 0, actions, 0, 2);
            System.arraycopy(bots[1].getActions(state, 1), 0, actions, 2, 2);

            tick(actions);
            repaint();

            long elapsed = System.currentTimeMillis() - startTime;
            if (elapsed < 16) {
                try {
                    Thread.sleep(16 - elapsed);
                } catch (InterruptedException _) {
                }
            }
        }
    }

    private void tick(Action[] actions) {
        for (int i = 0; i < state.pods().length; i++) {
            Pod p = state.pods()[i];

            if (actions[i] instanceof Action(double tx, double ty, int thrustInput, boolean boost, boolean shield)) {
                double angleToTarget = Math.atan2(ty - p.pos.y, tx - p.pos.x);
                double diff = angleToTarget - p.angle;

                while (diff <= -Math.PI) diff += 2 * Math.PI;
                while (diff > Math.PI) diff -= 2 * Math.PI;

                p.angle += Math.clamp(diff, -MAX_TURN_ANGLE, MAX_TURN_ANGLE);

                if (shield && p.shieldCooldown == 0) {
                    p.shieldActive = true;
                    p.shieldCooldown = 4;
                } else {
                    p.shieldActive = false;
                    if (p.shieldCooldown > 0) p.shieldCooldown--;
                }

                double thrust = (boost && p.boostAvailable) ? 650.0 : Math.clamp(thrustInput, 0, 100);
                if (boost && p.boostAvailable) {
                    p.boostAvailable = false;
                }

                if (!p.shieldActive) {
                    p.vel.x += Math.cos(p.angle) * thrust;
                    p.vel.y += Math.sin(p.angle) * thrust;
                }
            }
        }

        for (Pod p : state.pods()) {
            p.pos.x += p.vel.x;
            p.pos.y += p.vel.y;
        }

        for (int i = 0; i < state.pods().length; i++) {
            for (int j = i + 1; j < state.pods().length; j++) {
                Pod p1 = state.pods()[i];
                Pod p2 = state.pods()[j];
                double dist = Math.hypot(p1.pos.x - p2.pos.x, p1.pos.y - p2.pos.y);

                if (dist < POD_RADIUS * 2) {
                    double nx = (p1.pos.x - p2.pos.x) / dist;
                    double ny = (p1.pos.y - p2.pos.y) / dist;

                    double overlap = (POD_RADIUS * 2) - dist;
                    p1.pos.x += nx * overlap / 2.0;
                    p1.pos.y += ny * overlap / 2.0;
                    p2.pos.x -= nx * overlap / 2.0;
                    p2.pos.y -= ny * overlap / 2.0;

                    double dvx = p1.vel.x - p2.vel.x;
                    double dvy = p1.vel.y - p2.vel.y;
                    double impact = dvx * nx + dvy * ny;

                    if (impact >= 0) continue;

                    double m1 = p1.shieldActive ? 10.0 : 1.0;
                    double m2 = p2.shieldActive ? 10.0 : 1.0;

                    double impulse = Math.max(-impact * 2.0 * (m1 * m2) / (m1 + m2), 120.0);

                    p1.vel.x += (impulse / m1) * nx;
                    p1.vel.y += (impulse / m1) * ny;
                    p2.vel.x -= (impulse / m2) * nx;
                    p2.vel.y -= (impulse / m2) * ny;
                }
            }
        }

        for (Pod p : state.pods()) {
            Vec2 cp = state.checkpoints().get(p.nextCheck);
            if (Math.hypot(p.pos.x - cp.x, p.pos.y - cp.y) <= CHECKPOINT_RADIUS) {
                p.nextCheck = (p.nextCheck + 1) % state.checkpoints().size();
            }
            p.vel.x = Math.clamp(Math.rint(p.vel.x * FRICTION), -2000, 2000);
            p.vel.y = Math.clamp(Math.rint(p.vel.y * FRICTION), -2000, 2000);
            p.pos.x = Math.round(p.pos.x);
            p.pos.y = Math.round(p.pos.y);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (g instanceof Graphics2D g2) {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(50, 150, 50, 200));
            for (Vec2 cp : state.checkpoints()) {
                int r = (int) (CHECKPOINT_RADIUS * SCALE);
                g2.fillOval((int) (cp.x * SCALE) - r, (int) (cp.y * SCALE) - r, r * 2, r * 2);
            }

            for (int i = 0; i < state.pods().length; i++) {
                Pod p = state.pods()[i];
                g2.setColor(i < 2 ? new Color(255, 50, 50) : new Color(50, 150, 255));
                if (p.shieldActive) g2.setColor(Color.LIGHT_GRAY);

                int r = (int) (POD_RADIUS * SCALE);
                int cx = (int) (p.pos.x * SCALE);
                int cy = (int) (p.pos.y * SCALE);
                g2.fillOval(cx - r, cy - r, r * 2, r * 2);

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2));
                int ex = cx + (int) (Math.cos(p.angle) * r);
                int ey = cy + (int) (Math.sin(p.angle) * r);
                g2.drawLine(cx, cy, ex, ey);
            }
        }
    }
}
