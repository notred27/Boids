import java.util.ArrayList;

public class BoidEnvironment {
    public double OUTER_RANGE = 20;
    private final double INNER_RANGE = 8;

    public double MIN_SPEED = 2;
    public double MAX_SPEED = 3;

    private double ALIGNING = 0.05;
    private double AVOIDING = 0.05;
    private double CENTERING = 0.0005;
    private final double TURN = 0.9;

    public double MOUSE_ATTENTION = 0.005;
    public double MOUSE_RANGE = 100;

// TODO:  Add a method for setting what happens at screen border? i.e. wrap vs turn away


    private static ArrayList<Boid> boidList = new ArrayList<Boid>();
    public int[] screenBounds = new int[4]; //Top, right, bottom, left


    public BoidEnvironment(int width, int height, int bound){
        this.screenBounds[0] = bound;
        this.screenBounds[1] = width - bound;
        this.screenBounds[2] = height - bound;
        this.screenBounds[3] = bound;
    }

    public int getNumBoids(){
        return boidList.size();
    }

    public void addBoid(double x, double y){
        // Start each boid moving in a random direction so they don't all sit still on one spot
        Boid boid = new Boid(x, y);
        double angle = Math.random() * 2 * Math.PI;
        double speed = MIN_SPEED + Math.random() * (MAX_SPEED - MIN_SPEED);
        boid.vx = Math.cos(angle) * speed;
        boid.vy = Math.sin(angle) * speed;
        boidList.add(boid);
    }

    public void removeBoid() {
        if(boidList.size() >= 1) {
            boidList.remove(0);
        }
    }

    public ArrayList<Boid> getBoids() {
        return boidList;
    }

    public void setAvoid(double val) {
        this.AVOIDING = val;
    }

    public void setAlign(double val) {
        this.ALIGNING = val;
    }

    public void setCenter(double val) {
        this.CENTERING = val;
    }

    public void setOuter(double val) {
        this.OUTER_RANGE = val;
    }

    public void updatePosition(){
        step(false, 0, 0);
    }

    public void updatePosition(int mx, int my) {
        step(true, mx, my);
    }

    private void step(boolean useMouse, int mx, int my) {
        int n = boidList.size();
        // Two values (x, y) per boid: boid i uses slots 2*i and 2*i + 1
        double[] avoid = new double[n * 2];
        double[] align = new double[n * 2];
        double[] center = new double[n * 2];
        int[] numVisible = new int[n];

        // Work out every boid's steering before moving any of them
        for (int i = 0; i < n; i++) {
            Boid boid = boidList.get(i);

            for (Boid other : boidList) {
                if (boid == other) {
                    continue;
                }
                double dist = boid.distanceTo(other);

                // Separation: move away from boids that are too close
                if (dist <= INNER_RANGE) {
                    avoid[2 * i] += boid.x - other.x;
                    avoid[2 * i + 1] += boid.y - other.y;
                }

                // Alignment and cohesion: look at every boid in view
                if (dist <= OUTER_RANGE) {
                    numVisible[i] += 1;
                    align[2 * i] += other.vx;
                    align[2 * i + 1] += other.vy;
                    center[2 * i] += other.x;
                    center[2 * i + 1] += other.y;
                }
            }

            if (numVisible[i] > 0) {
                align[2 * i] /= numVisible[i];
                align[2 * i + 1] /= numVisible[i];
                center[2 * i] /= numVisible[i];
                center[2 * i + 1] /= numVisible[i];
            }
        }

        for (int i = 0; i < n; i++) {
            Boid boid = boidList.get(i);

            if (useMouse) {
                double mouseDist = boid.distanceTo(mx, my);

                // Steer towards the mouse when it's in range
                if (mouseDist <= MOUSE_RANGE && mouseDist > 0) {
                    boid.vx += (mx - boid.x) * MOUSE_ATTENTION * (MOUSE_RANGE / mouseDist);
                    boid.vy += (my - boid.y) * MOUSE_ATTENTION * (MOUSE_RANGE / mouseDist);
                }

                // ...but back off when right next to it
                if (mouseDist <= 80) {
                    boid.vx += (boid.x - mx) * MOUSE_ATTENTION;
                    boid.vy += (boid.y - my) * MOUSE_ATTENTION;
                }
            }

            boid.vx += avoid[2 * i] * AVOIDING;
            boid.vy += avoid[2 * i + 1] * AVOIDING;

            // A boid with no neighbours in view has nothing to align with or move towards
            if (numVisible[i] > 0) {
                boid.vx += (align[2 * i] - boid.vx) * ALIGNING;
                boid.vy += (align[2 * i + 1] - boid.vy) * ALIGNING;

                boid.vx += (center[2 * i] - boid.x) * CENTERING;
                boid.vy += (center[2 * i + 1] - boid.y) * CENTERING;
            }

            // Keep boids on the screen (checked separately so corners push both ways)
            if (boid.y < screenBounds[0]) {
                boid.vy += TURN;
            }
            if (boid.x > screenBounds[1]) {
                boid.vx -= TURN;
            }
            if (boid.y > screenBounds[2]) {
                boid.vy -= TURN;
            }
            if (boid.x < screenBounds[3]) {
                boid.vx += TURN;
            }

            double speed = Math.sqrt(boid.vx * boid.vx + boid.vy * boid.vy);

            if (speed == 0) {
                // No direction to scale, so pick one at random
                double angle = Math.random() * 2 * Math.PI;
                boid.vx = Math.cos(angle) * MIN_SPEED;
                boid.vy = Math.sin(angle) * MIN_SPEED;
            } else if (speed > MAX_SPEED) {
                boid.vx = (boid.vx / speed) * MAX_SPEED;
                boid.vy = (boid.vy / speed) * MAX_SPEED;
            } else if (speed < MIN_SPEED) {
                boid.vx = (boid.vx / speed) * MIN_SPEED;
                boid.vy = (boid.vy / speed) * MIN_SPEED;
            }

            boid.x += boid.vx;
            boid.y += boid.vy;
        }
    }
}
