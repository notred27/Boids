public class Pred {
    double xPos = 200;
    double yPos = 200;

     double visionRadius = 100;
    static double separateRadius = 50;
    double[] direction =new double[]{10, Math.random() * 360};
    static double maxVel = 10;

    static double[]  angle_add(double[] a, double[] b){
        double rX = Math.cos(Math.toRadians(a[1])) * a[0] + Math.cos(Math.toRadians(b[1])) * b[0];
        double rY = Math.sin(Math.toRadians(a[1])) * a[0] + Math.sin(Math.toRadians(b[1])) * b[0];
        return new double[]{a[0], (Math.toDegrees(Math.atan2(rY,rX))+ 360) % 360};
    }


    public void move() {
        if (this.xPos > 390){
            this.direction = angle_add(this.direction, new double[] {20, 180});
            
        } else if (this.xPos < 10){
            this.direction = angle_add(this.direction, new double[] {20, 0});
            
        } else if (this.yPos > 390){
            this.direction = angle_add(this.direction, new double[] {20, 270});
            
        } else if (this.yPos < 10){
            this.direction = angle_add(this.direction, new double[] {20, 90});
            
        }

        this.xPos += (  this.direction[0] * Math.cos(Math.toRadians(this.direction[1]))) / 10;
        this.yPos += (  this.direction[0] * Math.sin(Math.toRadians(this.direction[1]))) / 10;
            
    }

}
