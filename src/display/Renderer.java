package display;

import core.Pod;
import core.State;
import core.Vec2;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Line2D;
import java.util.List;

import static core.Constants.CHECKPOINT_RADIUS;
import static core.Constants.MAP_HEIGHT;
import static core.Constants.MAP_WIDTH;
import static core.Constants.POD_RADIUS;
import static core.Constants.SCALE;

public class Renderer extends JPanel {

    private static final Color[] TEAM_COLORS = {new Color(255, 80, 80), new Color(80, 150, 255)};
    private static final Color CP_FILL = new Color(50, 200, 80, 60);
    private static final Color CP_BORDER = new Color(50, 200, 80, 200);
    private static final Color VEL_COLOR = new Color(180, 255, 180, 160);
    private static final Color GRID_COLOR = new Color(40, 40, 60);
    private static final String MONOSPACED = "Monospaced";

    private final transient State state;
    private final transient String[] botNames;

    public Renderer(State state, String[] botNames) {
        this.state = state;
        this.botNames = botNames;
        setPreferredSize(new Dimension((int) (MAP_WIDTH * SCALE), (int) (MAP_HEIGHT * SCALE) + 30));
        setBackground(new Color(15, 15, 25));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (!(g instanceof Graphics2D g2)) return;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawGrid(g2);
        drawTrack(g2);
        drawPods(g2);
        drawHUD(g2);
    }

    private void drawGrid(Graphics2D g2) {
        g2.setColor(GRID_COLOR);
        g2.setStroke(new BasicStroke(0.5f));
        for (int x = 0; x <= MAP_WIDTH; x += 2000)
            g2.drawLine(sx(x), 0, sx(x), sy(MAP_HEIGHT));
        for (int y = 0; y <= MAP_HEIGHT; y += 2000)
            g2.drawLine(0, sy(y), sx(MAP_WIDTH), sy(y));
    }

    private void drawTrack(Graphics2D g2) {
        List<Vec2> cps = state.track().checkpoints();
        int n = cps.size();

        g2.setColor(new Color(80, 80, 120));
        g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                0, new float[]{6, 5}, 0));
        for (int i = 0; i < n; i++) {
            Vec2 a = cps.get(i);
            Vec2 b = cps.get((i + 1) % n);
            g2.draw(new Line2D.Double(sx(a.x()), sy(a.y()), sx(b.x()), sy(b.y())));
        }

        for (int i = 0; i < n; i++) {
            Vec2 cp = cps.get(i);
            int cx = sx(cp.x());
            int cy = sy(cp.y());
            int r = (int) (CHECKPOINT_RADIUS * SCALE);

            g2.setColor(CP_FILL);
            g2.fillOval(cx - r, cy - r, r * 2, r * 2);
            g2.setColor(CP_BORDER);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawOval(cx - r, cy - r, r * 2, r * 2);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font(MONOSPACED, Font.BOLD, 11));
            g2.drawString(String.valueOf(i), cx - 4, cy + 4);
        }
    }

    private void drawPods(Graphics2D g2) {
        for (Pod p : state.pods()) {
            if (p.eliminated) continue;

            Color color = TEAM_COLORS[p.teamId];
            int cx = sx(p.pos.x());
            int cy = sy(p.pos.y());
            int r = (int) (POD_RADIUS * SCALE);

            double angle = p.angle;
            double halfBase = r * 0.75;

            int[][] pts = localToScreen(cx, cy, angle, new double[][]{
                    {r * 1.6,  0},
                    {-r,  halfBase},
                    {-r, -halfBase}
            });
            Polygon tri = new Polygon(pts[0], pts[1], 3);

            if (p.shieldActive) {
                g2.setColor(new Color(255, 255, 100, 140));
                g2.setStroke(new BasicStroke(3f));
                g2.drawOval(cx - r - 4, cy - r - 4, (r + 4) * 2, (r + 4) * 2);
            }

            int alpha = p.podId == 0 ? 220 : 140;
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
            g2.fill(tri);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(tri);

            g2.setColor(VEL_COLOR);
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(cx, cy,
                    cx + (int) (p.vel.x() * SCALE * 4),
                    cy + (int) (p.vel.y() * SCALE * 4));

            g2.setColor(Color.WHITE);
            g2.setFont(new Font(MONOSPACED, Font.BOLD, 9));
            g2.drawString("T%dP%d L%d".formatted(p.teamId, p.podId, p.lap), cx - 12, cy - r - 4);
        }
    }

    private int[][] localToScreen(int cx, int cy, double angle, double[][] points) {
        int[] xs = new int[points.length];
        int[] ys = new int[points.length];
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        for (int i = 0; i < points.length; i++) {
            xs[i] = cx + (int) (points[i][0] * cos - points[i][1] * sin);
            ys[i] = cy + (int) (points[i][0] * sin + points[i][1] * cos);
        }
        return new int[][]{xs, ys};
    }

    private void drawHUD(Graphics2D g2) {
        int panelH = (int) (MAP_HEIGHT * SCALE);
        g2.setColor(new Color(10, 10, 20));
        g2.fillRect(0, panelH, getWidth(), 30);
        g2.setFont(new Font(MONOSPACED, Font.BOLD, 12));

        g2.setColor(Color.LIGHT_GRAY);
        g2.drawString("Turn: %d".formatted(getTurnFromPhysics()), 8, panelH + 20);

        for (int t = 0; t < 2; t++) {
            g2.setColor(TEAM_COLORS[t]);
            Pod leader = state.leader(t);
            g2.drawString("%s - cp:%d lap:%d".formatted(botNames[t], leader.nextCheck, leader.lap),
                    180 + t * 380, panelH + 20);
        }
    }

    protected int getTurnFromPhysics() {
        return state.pods()[0].totalChecksPassed;
    }

    private int sx(double worldX) {
        return (int) (worldX * SCALE);
    }

    private int sy(double worldY) {
        return (int) (worldY * SCALE);
    }
}
