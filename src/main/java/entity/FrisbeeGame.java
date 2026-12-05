package entity;

public class FrisbeeGame {

    public static final double PET_RADIUS = 100;
    public static final double FRISBEE_RADIUS = 20;

    private static final double INITIAL_SPEED = 450;

    private double petX;
    private double petY;
    private double frisbeeX;
    private double frisbeeY;

    private boolean paused = true;
    private boolean gameOver;

    private double survivalSeconds;

    public FrisbeeGame(double petX, double petY,
                       double frisbeeX, double frisbeeY) {
        this.petX = petX;
        this.petY = petY;
        this.frisbeeX = frisbeeX;
        this.frisbeeY = frisbeeY;
    }

    public int getHappinessReward() {
        if (!gameOver) {
            return 0;
        }

        return (int) Math.min(10, Math.floor(survivalSeconds / 30.0));
    }

    public void moveFrisbee(double x, double y) {
        if (paused || gameOver) {
            return;
        }

        frisbeeX = x;
        frisbeeY = y;

        checkCollision();
    }

    public void update(double elapsedSeconds) {
        if (!Double.isFinite(elapsedSeconds) || elapsedSeconds < 0) {
            throw new IllegalArgumentException(
                    "Elapsed time must be finite and non-negative.");
        }

        if (paused || gameOver) {
            return;
        }

        checkCollision();

        double remaining = elapsedSeconds;

        while (remaining > 0 && !gameOver) {
            double dx = frisbeeX - petX;
            double dy = frisbeeY - petY;
            double distance = Math.hypot(dx, dy);

            double distanceToContact =
                    distance - PET_RADIUS - FRISBEE_RADIUS;

            if (distanceToContact <= 0) {
                gameOver = true;
                break;
            }

            double speed = getSpeed();

            // Split updates at each 15-second speed change.
            double nextSpeedChange =
                    (Math.floor(survivalSeconds / 15) + 1) * 15;

            double secondsToSpeedChange =
                    nextSpeedChange - survivalSeconds;

            double stepSeconds =
                    Math.min(remaining, secondsToSpeedChange);

            double secondsToCollision = distanceToContact / speed;
            boolean caught = secondsToCollision <= stepSeconds;

            double actualSeconds = caught
                    ? secondsToCollision : stepSeconds;

            double movement = speed * actualSeconds;

            petX += dx / distance * movement;
            petY += dy / distance * movement;

            if (!caught && stepSeconds == secondsToSpeedChange) {
                survivalSeconds = nextSpeedChange;
            } else {
                survivalSeconds += actualSeconds;
            }

            remaining = Math.max(0, remaining - actualSeconds);

            if (caught) {
                gameOver = true;
            }
        }
    }

    private void checkCollision() {
        double distance = Math.hypot(
                frisbeeX - petX,
                frisbeeY - petY
        );

        if (distance <= PET_RADIUS + FRISBEE_RADIUS) {
            gameOver = true;
        }
    }

    public void pause() {
        paused = true;
    }

    public void resume() {
        if (!gameOver) {
            paused = false;
        }
    }

    public double getPetX() {
        return petX;
    }

    public double getPetY() {
        return petY;
    }

    public double getFrisbeeX() {
        return frisbeeX;
    }

    public double getFrisbeeY() {
        return frisbeeY;
    }

    public double getSurvivalSeconds() {
        return survivalSeconds;
    }

    public double getSpeed() {
        return INITIAL_SPEED + 30 * Math.floor(survivalSeconds / 15);
    }

    public boolean isPaused() {
        return paused;
    }

    public boolean isGameOver() {
        return gameOver;
    }
}
