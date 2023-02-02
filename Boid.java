import java.util.ArrayList;

public class Boid {
    static ArrayList<Boid> all = new ArrayList<Boid>();

    public double[] vector = new double[4]; // x, y, direction facing, speed?
    public double[] tmp = new double[4];
    public ArrayList<Boid> near = new ArrayList<Boid>();
    final static double proximity = 50;

    public Boid(double x, double y) {
        vector[0] = x;
        vector[1] = y;
        vector[2] = 0;
        vector[3] = 1;
        all.add(this);
    }

    public Boid(double x, double y, double dir) {
        vector[0] = x;
        vector[1] = y;
        vector[2] = dir % 360;
        vector[3] = 0.5 + (Math.random() );
        all.add(this);

    }

    static double turningFactor = 1; 
    public void move() {


        // if (vector[0] < 50) {
        //     vector[2] = (vector[2] + 1 * turningFactor)/ (1 + turningFactor);
        // }

        // if (vector[0] > 350) {
        //     vector[2] = (vector[2] + 180 * turningFactor) / (1 + turningFactor);
        // }

        // if (vector[1] < 50) {
        //     vector[2] = (vector[2] + 90 * turningFactor) / (1 + turningFactor);
        // }
        // if (vector[1] > 350) {
        //     vector[2] = (vector[2] + 270 * turningFactor) / (1 + turningFactor);
        // }


        //  if(vector[0] < 50 && vector[1] > 350) {
        //     vector[2] =  315 ;
        //  }

        
        if(vector[0] < 100 || vector[1] < 100 || vector[0] > 300 || vector[1] > 300) {
            double tmp  = 0;
            if(vector[0] >= 200) {
                tmp = 360 + Math.atan((vector[1] - 200) / (vector[0] - 200)) * 180 / Math.PI;
            } else {
                tmp = 180 + Math.atan((vector[1] - 200) / (vector[0] - 200)) * 180 / Math.PI;
            }
            tmp = (180 + tmp) % 360;

            vector[2] = (vector[2] + tmp * turningFactor) / (1 + turningFactor);
            vector[2] = vector[2] % 360;

                
        }
        

        vector[0] += Math.cos(vector[2] * Math.PI / 180.0) * vector[3];
        vector[1] += Math.sin(vector[2] * Math.PI / 180.0) * vector[3];
    }

    static void moveAll() {
        updateDirections();
        for (Boid b : all) {
            b.move();
        }

    }

    public void getNear() {
        near.clear();
        for (Boid b : all) {
            double dist = (b.vector[0] - vector[0]) * (b.vector[0] - vector[0])
                    + (b.vector[1] - vector[1]) * (b.vector[1] - vector[1]);
            dist = Math.sqrt(dist);

            if (dist <= proximity / 2 && !b.equals(this)) {
                near.add(b);
            }
        }
    }

    static double range = 20;

    static public void updateDirections() {
        for (Boid b : all) {

            b.getNear();

            int num_near = b.near.size();
            if (num_near != 0) {

                double x_cm = 0;
                double y_cm = 0;

                double avgAngle = 0;

                double x_avoid = 0;
                double y_avoid = 0;

                for (Boid n : b.near) {
                    x_cm += n.vector[0];
                    y_cm += n.vector[1];

                    avgAngle += n.vector[2];

                    double dist = (b.vector[0] - n.vector[0]) * (b.vector[0] - n.vector[0])
                            + (b.vector[1] - n.vector[1]) * (b.vector[1] - n.vector[1]);
                    dist = Math.sqrt(dist);

                    if (dist <= range) {
                        x_avoid += b.vector[0] - n.vector[0];
                        y_avoid += b.vector[1] - n.vector[1];
                    }
                }

                x_cm /= num_near;
                y_cm /= num_near;
                avgAngle /= num_near;
                double angleToCM = Math.atan((y_cm - b.vector[1]) / (x_cm - b.vector[0])) * 180 / Math.PI;
                double angleToAvoid = Math.atan((y_avoid - b.vector[1]) / (x_avoid - b.vector[0])) * 180 / Math.PI;

                double lengthCM = (y_cm - b.vector[1]) / (x_cm - b.vector[0]);
                double lengthAvoid = (y_avoid - b.vector[1]) / (x_avoid - b.vector[0]);

                double avoid = 0.001;

                // b.vector[2] = ((angleToCM * lengthCM+ b.vector[2] * b.vector[3] +
                // angleToAvoid * lengthAvoid) / (lengthCM + b.vector[3] + lengthAvoid)) % 360;

                b.vector[2] = ((int) ((angleToCM * 5+ b.vector[2] * 10+ angleToAvoid * avoid) / (10 + avoid + 5))) % 360;

                
                

                // if (b.vector[0] < 50) {
                // double strength = (20 / (b.vector[0] > 0? b.vector[0] : 1));
                // b.vector[2] = b.vector[2] / (1 + strength * turnfactor);
                // }
                // if (b.vector[0] > 350) {
                // double strength = (20 / (b.vector[0] > 0? b.vector[0] : 1));
                // b.vector[2] = (b.vector[2] + 180) / (1 + strength * turnfactor);
                // }

                // if (b.vector[0] < 50) {
                // double strength = (20 / (b.vector[0] > 0? b.vector[0] : 1));
                // b.vector[2] = (b.vector[2] + 270) / (1 + strength * turnfactor);
                // }
                // if (b.vector[0] > 350) {
                // double strength = (20 / (b.vector[0] > 0? b.vector[0] : 1));
                // b.vector[2] = (b.vector[2] + 90) / (1 + strength * turnfactor);
                // }

            }

        }

    
    }

}
