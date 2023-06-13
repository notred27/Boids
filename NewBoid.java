import java.awt.Dimension;
import java.util.ArrayList;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class NewBoid {

    double xPos = 200;
    double yPos = 200;
    boolean dead = false;
    static double mouseX = 200;
    static double mouseY = 200;
    static double visionRadius = 100;
    static double separateRadius = 50;
    double[] direction =new double[]{10, Math.random() * 360};
    static double maxVel = 10;


    public NewBoid(double x, double y){
        this.xPos = x;
        this.yPos = y;
    }

    static double[] points_2_vec(double x1, double y1,double x2, double y2){
        double X = x2-x1;
        double Y = y2-y1;
    
        
        return new double[]{Math.sqrt(X* X + Y * Y), (Math.toDegrees(Math.atan2(Y,X))+ 360) % 360};
        

    }

    static double[]  vec_add(double[] a, double[] b){
        double rX = Math.cos(Math.toRadians(a[1])) * a[0] + Math.cos(Math.toRadians(b[1])) * b[0];
        double rY = Math.sin(Math.toRadians(a[1])) * a[0] + Math.sin(Math.toRadians(b[1])) * b[0];
        return new double[]{Math.sqrt(rX* rX + rY * rY), (Math.toDegrees(Math.atan2(rY,rX))+ 360) % 360};
    }


    static double[]  vec_sub(double[] a, double[] b){
        double rX = Math.cos(Math.toRadians(a[1])) * a[0] - Math.cos(Math.toRadians(b[1])) * b[0];
        double rY = Math.sin(Math.toRadians(a[1])) * a[0] - Math.sin(Math.toRadians(b[1])) * b[0];
        return new double[]{Math.sqrt(rX* rX + rY * rY), (Math.toDegrees(Math.atan2(rY,rX))+ 360) % 360};
    }


    double[] getCM() {
        double sX = -1;
        double sY = -1;
        int numClose = 0;
        for (NewBoid boid : boidList ){

            if(points_2_vec(this.xPos, this.yPos, boid.xPos, boid.yPos)[0] <= visionRadius && !boid.equals(this)) {
                sX += boid.xPos;
                sY += boid.yPos;
                numClose += 1;
            }
        }

        return new double[]{sX / numClose, sY / numClose};
    }

    double[] separate() {
    
        
        // double [] target = new double[]{0,0};


        // int total = 0;
        // for (NewBoid boid : boidList ){
            
        //     double dist = Math.sqrt((boid.xPos - this.xPos) * (boid.xPos - this.xPos)  + (boid.yPos - this.yPos)* (boid.yPos - this.yPos));
                
        //     if (!boid.equals(this) && dist <= separateRadius ) {
        //         double[] vec_diff = vec_sub(this.direction, boid.direction);
        //         vec_diff[0] /= dist * dist;
        //         vec_add(target, vec_diff);
        //         total++;
        //     }
            
        // }
        // System.out.println(total);
        // if (total == 0) {
        //     return null;
        // }

        // target[0] /= total;
        // if(target[0] > maxVel) {
        //     target[0] = maxVel;
        // }
        // System.out.println(target[0] + " " + target[1]);
        // return target;


        NewBoid closest = null;
        
        for (NewBoid boid : boidList ){
            
            if (closest == null) {

                closest = boid;
            
            } else if (Math.sqrt((boid.xPos - this.xPos) * (boid.xPos - this.xPos)  + (boid.yPos - this.yPos)* (boid.yPos - this.yPos)) < Math.sqrt((closest.xPos - this.xPos) * (closest.xPos - this.xPos)  + (closest.yPos - this.yPos)* (closest.yPos - this.yPos)) && !boid.equals(this)) {
                
                closest = boid;
          
            }
            
        }

        if(closest != null) {
            if(Math.sqrt((closest.xPos - this.xPos) * (closest.xPos - this.xPos)  + (closest.yPos - this.yPos)* (closest.yPos - this.yPos)) <= separateRadius ) {
                
                double[] cl =  points_2_vec(this.xPos, this.yPos, closest.xPos, closest.yPos);
                cl[1] += 180;
                cl[1] %= 360;

                 //cl[0] *=  1/ (1 + Math.log(cl[0])); //mag adjust
               // System.out.println(cl[0]);
                return angle_add(this.direction,cl);

                
            }
        }
        return null;
    }


    static double[] findPrey() {

        NewBoid closest = null;
        double dist = Integer.MAX_VALUE;
        for (NewBoid boid : boidList ){
            
            if (closest == null) {
                closest = boid;
            
            } else if (Math.sqrt((boid.xPos - predator.xPos) * (boid.xPos - predator.xPos)  + (boid.yPos - predator.yPos)* (boid.yPos - predator.yPos)) < dist) {
                closest = boid;
                dist = Math.sqrt((boid.xPos - predator.xPos) * (boid.xPos - predator.xPos)  + (boid.yPos - predator.yPos)* (boid.yPos - predator.yPos)) ;
            }
        }

        if(closest != null) {
            if(dist <= predator.visionRadius ) {
                double[] cl =  points_2_vec(predator.xPos, predator.yPos, closest.xPos, closest.yPos);
                return angle_add(predator.direction,cl); 
            }
        }
        return null;
    }

    static double[]  vec_avg(NewBoid a, NewBoid b){
        
        return new double[]{vec_add(a.direction, b.direction)[0] / 2, ((a.direction[1] + b.direction[1]) / 2) % 360};
    }

    static double[]  angle_add(double[] a, double[] b){
        double rX = Math.cos(Math.toRadians(a[1])) * a[0] + Math.cos(Math.toRadians(b[1])) * b[0];
        double rY = Math.sin(Math.toRadians(a[1])) * a[0] + Math.sin(Math.toRadians(b[1])) * b[0];
        return new double[]{a[0], (Math.toDegrees(Math.atan2(rY,rX))+ 360) % 360};
    }
    
    static ArrayList<NewBoid> boidList = new ArrayList<NewBoid>();
    static Pred predator = new Pred();
    public static void main(String[] args){
        
        JFrame f = new JFrame();
        JPanel p = new Pane();

        
        for(int i = 0; i < 10; i++) {

            boidList.add(new NewBoid(150 + Math.random() * 100,150 + Math.random() * 100));
        }
       
        


        f.add(p);
        f.pack();
        f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        f.setVisible(true);

    }


    static class Pane extends JPanel implements MouseMotionListener {
        public Pane() {
            this.setPreferredSize(new Dimension(400, 400));
            this.addMouseMotionListener(this);
           int delay = 10; //milliseconds
            ActionListener taskPerformer = new ActionListener() {
                public void actionPerformed(ActionEvent evt) {

                    
                    double[] tmp = vec_avg(boidList.get(0), boidList.get(1));
                    tmp[0] *= 0.5;
                    for (NewBoid boid : boidList ){

                    double[] cm = boid.getCM();

                    if (cm[0] > 0 && cm[1] >0) {
                        double[] vec = points_2_vec(boid.xPos , boid.yPos , cm[0], cm[1]);
                        vec[0] *= 0.5;
                        boid.direction = angle_add(boid.direction, vec);
                    }


                    
                    boid.direction = angle_add(boid.direction,tmp);   //flocking, but fix
                    
                    double[] sep = boid.separate();
                    if (sep != null) {
                        boid.direction = angle_add(boid.direction, sep);
                    }
                    
                    }

                    for (NewBoid boid : boidList ){
                        if (boid.xPos > 390){
                            boid.direction = angle_add(boid.direction, new double[] {20, 180});
                            
                        } else if (boid.xPos < 10){
                            boid.direction = angle_add(boid.direction, new double[] {20, 0});
                            
                        } else if (boid.yPos > 390){
                            boid.direction = angle_add(boid.direction, new double[] {20, 270});
                            
                        } else if (boid.yPos < 10){
                            boid.direction = angle_add(boid.direction, new double[] {20, 90});
                            
                        }
                
                        boid.xPos += (  boid.direction[0] * Math.cos(Math.toRadians(boid.direction[1]))) / 10;
                        boid.yPos += (  boid.direction[0] * Math.sin(Math.toRadians(boid.direction[1]))) / 10;
                        repaint();

                        
                    }
                    predator.direction = findPrey();
                    predator.move();

                    for (int i = 0; i < boidList.size(); i++){
                        NewBoid boid = boidList.get(i);
                        if (predator.xPos >= boid.xPos - 2 && predator.xPos <= boid.xPos + 2  && predator.yPos >= boid.yPos - 2 && predator.yPos <= boid.yPos + 2 ) {
                            boidList.remove(boid);
                        }
                    }

                   
                    
                }
            };
            new Timer(delay, taskPerformer).start();
          

        }


        @Override
        public void paint(Graphics g) {
            Graphics2D m = (Graphics2D)g;
            m.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            m.setColor(Color.black);
            m.clearRect(0, 0, 400, 400);
            m.drawRect(10,10, 380, 380);

            for (NewBoid boid : boidList ){

                m.setColor(Color.black);

                m.drawOval((int)boid.xPos - 2, (int)boid.yPos- 2, 4, 4);

                m.setColor(Color.green);
                m.drawOval((int)(boid.xPos - visionRadius / 2), (int)(boid.yPos- visionRadius / 2), (int) visionRadius, (int) visionRadius);
                m.setColor(Color.red);

           

                m.setColor(Color.blue);
                m.drawLine((int)boid.xPos, (int)boid.yPos, (int)( boid.xPos + boid.direction[0] * Math.cos(Math.toRadians(boid.direction[1]))), (int)( boid.yPos + boid.direction[0] * Math.sin(Math.toRadians( boid.direction[1]))));
                
            }


            m.setColor(Color.red);
            m.drawOval((int)predator.xPos - 2, (int)predator.yPos- 2, 4, 4);
            m.drawOval((int)(predator.xPos - visionRadius / 2), (int)(predator.yPos- visionRadius / 2), (int) visionRadius, (int) visionRadius);
            m.drawLine((int)predator.xPos, (int)predator.yPos, (int)( predator.xPos + predator.direction[0] * Math.cos(Math.toRadians(predator.direction[1]))), (int)( predator.yPos + predator.direction[0] * Math.sin(Math.toRadians( predator.direction[1]))));
        }   


      

        @Override
        public void mouseDragged(MouseEvent e) {
            // TODO Auto-generated method stub
                    }


        @Override
        public void mouseMoved(MouseEvent e) {
            // TODO Auto-generated method stub
            //System.out.println(Math.log(points_2_vec(boid.xPos, yPos, e.getX(), e.getY())[0]));

            mouseX = e.getX();
            mouseY = e.getY();
            //xPos = xPos + Math.log(points_2_vec(xPos, yPos, e.getX(), e.getY())[0]);
        }
    }
}