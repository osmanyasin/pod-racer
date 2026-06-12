package core;

public record Vec2(double x, double y) {

    public static final Vec2 ZERO = new Vec2(0, 0);

    public Vec2 add(Vec2 o) {
        return new Vec2(x + o.x, y + o.y);
    }

    public Vec2 sub(Vec2 o) {
        return new Vec2(x - o.x, y - o.y);
    }

    public Vec2 scale(double s) {
        return new Vec2(x * s, y * s);
    }

    public double dot(Vec2 o) {
        return x * o.x + y * o.y;
    }

    public double lengthSq() {
        return x * x + y * y;
    }

    public double length() {
        return Math.sqrt(lengthSq());
    }

    public double distTo(Vec2 o) {
        return sub(o).length();
    }

    public double distSqTo(Vec2 o) {
        return sub(o).lengthSq();
    }

    public Vec2 normalize() {
        double l = length();
        return l < 1e-9 ? ZERO : scale(1.0 / l);
    }

    public Vec2 truncate() {
        return new Vec2((double) (int) x, (double) (int) y);
    }

    public Vec2 rounded() {
        return new Vec2(Math.round(x), Math.round(y));
    }

    public double angle() {
        return Math.atan2(y, x);
    }

    @Override
    public String toString() {
        return "(%.0f, %.0f)".formatted(x, y);
    }
}
