package core;

public final class Constants {

    private Constants() {
    }

    public static final int MAP_WIDTH = 16000;
    public static final int MAP_HEIGHT = 9000;
    public static final double SCALE = 0.08;
    public static final double POD_RADIUS = 400.0;
    public static final double CHECKPOINT_RADIUS = 600.0;
    public static final double MAX_TURN_ANGLE = Math.toRadians(18.0);
    public static final double FRICTION = 0.85;
    public static final double BOOST_THRUST = 650.0;
    public static final double MAX_THRUST = 100.0;
    public static final double MIN_IMPULSE = 120.0;
    public static final int SHIELD_COOLDOWN = 3;
    public static final int TIMEOUT_TURNS = 100;
    public static final int MAX_TURNS = 600;
    public static final double PROGRESS_CONSTANT = 20_000.0;
}
