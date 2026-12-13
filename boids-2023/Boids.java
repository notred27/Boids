import java.awt.Dimension;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
public class Boids {

    

    public static void main(String[] args) {

        for(int i = 0; i < 20; i++) {
            double x = 50 + (Math.random() * 300);
            double y = 50 + (Math.random() * 300);
            double angle = (int) (Math.random() * 360);
            
            System.out.println(angle);
            Boid b = new Boid(x, y, angle);
        }



        JFrame f = new JFrame();
        JPanel p = new Pane();
        
        f.add(p);
        f.pack();
        f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        f.setVisible(true);


        // for(int i = 0; i < 20; i++) {
        //     Boid.moveAll();
        //     System.out.println(x.vector[2]  + "  " + x.vector[0] + "  " + x.vector[1]);
        //     System.out.println(y.vector[2]  + "  " + y.vector[0] + "  " + y.vector[1] + "\n");

        // }
    }


    static class Pane extends JPanel {
        public Pane() {
            this.setPreferredSize(new Dimension(400, 400));

            int delay = 10; //milliseconds
            ActionListener taskPerformer = new ActionListener() {
                public void actionPerformed(ActionEvent evt) {
                    Boid.moveAll();
                    repaint();
                }
            };
            new Timer(delay, taskPerformer).start();
          

        }


        @Override
        public void paint(Graphics g) {
            Graphics2D m = (Graphics2D)g;
            m.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            m.setColor(Color.white);
            m.clearRect(0, 0, 400, 400);

            for(Boid b:Boid.all) {
               // System.out.println(b.vector[0] + " " + b.vector[1]);
                m.setColor(Color.black);

                m.drawOval((int)b.vector[0] - 2, (int)b.vector[1] - 2, 4, 4);

                m.setColor(Color.red);

                m.drawOval((int)b.vector[0] - (int)Boid.proximity / 2, (int)b.vector[1] - (int)Boid.proximity / 2, (int)Boid.proximity, (int)Boid.proximity);


                m.setColor(Color.blue);
                m.drawLine((int)b.vector[0], (int)b.vector[1], (int)b.vector[0] + (int)(Math.cos(b.vector[2] * Math.PI / 180.0) * 10), (int)b.vector[1] + (int)(Math.sin(b.vector[2] * Math.PI / 180.0) * 10));

            }
        }
    }

}
