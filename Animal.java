
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.*;

public class Animal {
    NeuralNetBrain brain;
    double xPos;
    double yPos;
    int angle;
    double curSpeed = 0;
    double maxSpeed = 10;
    double maxTurnSpeed = 25;
    double energy = 100;
    double sight = 50;
    double fov = 30;
    // add eyes to see other animals later

    int numCyclesLived = 0;
    int maxCycles = 0;
    // ArrayList<Food> foodList = new ArrayList<Food>();

    int startX;
    int startY;
    int startA;

    public Animal(int x, int y) {
        this.brain = new NeuralNetBrain(6, 2, 0.9, 20);
        this.xPos = x;
        this.yPos = y;
        this.angle = (int) (Math.random() * 360);

        this.startA = angle;
        this.startX = x;
        this.startY = y;
    }

    public int seesFood() {
        int numSeen = 0;
        for (Food f : foodList) {
            if (Math.sqrt(Math.pow((f.xPos - xPos), 2) + Math.pow((f.yPos - yPos), 2)) <= sight && !f.eaten) {
                double ang = (Math.toDegrees(Math.atan2((yPos - f.yPos), (xPos - f.xPos))) + 180) % 360;
                ang = ((angle - ang) + 180 + 360) % 360 - 180;

                if (ang <= fov && ang >= -fov) {
                    numSeen++;
                }

            }
        }

        return numSeen;
    }

    public void move() {
        double[] outputs = brain.eval(new double[] { seesFood(), curSpeed, xPos, yPos, angle, energy });

        double newAngle = 50 * outputs[0];
        double rX = Math.cos(Math.toRadians(newAngle)) + Math.cos(Math.toRadians(angle));
        double rY = Math.sin(Math.toRadians(newAngle)) + Math.sin(Math.toRadians(angle));

        angle = (int) ((Math.toDegrees(Math.atan2(rY, rX)) + 360) % 360);
        curSpeed = maxSpeed * outputs[1];
        if (curSpeed > maxSpeed) {
            curSpeed = maxSpeed;
        }

        energy -= Math.abs(curSpeed + newAngle) / 10;
        energy -= 1;

        xPos += curSpeed * Math.cos(Math.toRadians(angle));
        yPos += curSpeed * Math.sin(Math.toRadians(angle));

        // Check for food collision
        for (int i = 0; i < foodList.size(); i++) {
            Food f = foodList.get(i);

            double xDif = (xPos - 2) - (f.xPos - f.size / 2);
            double yDif = (yPos - 2) - (f.yPos - f.size / 2);
            double distanceSquared = xDif * xDif + yDif * yDif;
            boolean collision = distanceSquared < (f.size + 4) * (f.size + 4);
            if (collision && !foodList.get(i).eaten) {
                foodList.get(i).eaten = true;
                energy += f.getEnergy();
            }
        }

        if (this.xPos > 390) {
            this.xPos = 390;
        }
        if (this.yPos > 390) {
            this.yPos = 390;
        }
        if (this.xPos < 10) {
            this.xPos = 10;
        }
        if (this.yPos < 10) {
            this.yPos = 10;
        }

        if (energy > 0) {
            numCyclesLived++;
        }
    }

    public void simulate() {

        while (this.energy > 0) {
            this.move();
        }

        // System.out.println("Max Cycle Lived: " + this.numCyclesLived);
        this.maxCycles = 0;
        this.resetAnimal();

    }

    public void resetAnimal() {
        for (Food f : foodList) {
            f.eaten = false;
        }

        this.maxCycles = this.numCyclesLived;
        this.energy = 100;
        this.xPos = startX;
        this.yPos = startY;
        this.angle = startA;
        this.curSpeed = 0;
        this.numCyclesLived = 0;
    }

    

    public static Animal startGen() {

        for (int i = 0; i < 100; i++) {
            animalList.add(new Animal(200, 200));
            animalList.get(i).simulate();
        }

        animalList.sort(new AnimalComparator());

        return nextGen(1);
    }

    public static Animal nextGen(int generation) {
        if (generation <= stopGen) {
            // Reproduction
            ArrayList<Animal> tmp = new ArrayList<Animal>();
            for (int i = 0; i < 100; i++) {
                Animal child = new Animal(200, 200);
                child.brain = animalList.get((int) (Math.random() * 10)).brain
                        .reproduce(animalList.get((int) (Math.random() * 10)).brain);
                tmp.add(child);
            }

            for (int i = 0; i < 10; i++) {
                tmp.add(animalList.get(i));
            }

            animalList.clear();
            animalList.addAll(tmp);
            tmp.clear();

            // Simulation
            for (int i = 0; i < animalList.size(); i++) {

                animalList.get(i).simulate();
            }

            animalList.sort(new AnimalComparator());

            return nextGen(generation + 1);
        } else {
            Animal best = animalList.get(0);
            System.out.println("Best " + best.maxCycles + " in " + generation + " generations.");

            return animalList.get(0);
        }
    }

    static int stopGen = 30;
    static ArrayList<Food> foodList = new ArrayList<Food>();
    static ArrayList<Animal> animalList = new ArrayList<Animal>();
    static JPanel net;

    public static void main(String[] args) {

        for (int i = 0; i < 20; i++) {
            foodList.add(new Food(380, 380));
        }

        Animal bestAnimal = startGen();

        JFrame f = new JFrame();
        JPanel p = new Pane(bestAnimal);

        net = new NetPane(bestAnimal.brain);
        JPanel combo = new JPanel();
        combo.add(p);
        combo.add(net);
        f.add(combo);
        f.pack();
        f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        f.setVisible(true);

    }

    static Timer sim;

    static class Pane extends JPanel {
        private Animal bestAnimal;

        public Pane(Animal bestAnimal) {
            this.setPreferredSize(new Dimension(400, 400));
            this.bestAnimal = bestAnimal;

            int delay = 50; // milliseconds
            ActionListener taskPerformer = new ActionListener() {
                public void actionPerformed(ActionEvent evt) {

                    if (bestAnimal.energy > 0) {
                        bestAnimal.move();
                    } else {
                        sim.stop();
                        System.out.println("Max Cycle Lived: " + bestAnimal.numCyclesLived);
                    }
                    repaint();
                    net.repaint();

                }
            };

            sim = new Timer(delay, taskPerformer);
            sim.start();

        }

        @Override
        public void paint(Graphics g) {
            Graphics2D m = (Graphics2D) g;
            m.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            m.setColor(Color.black);
            m.clearRect(0, 0, 400, 400);
            m.drawRect(10, 10, 380, 380);

            m.setColor(Color.black);
            m.drawOval((int) bestAnimal.xPos - 2, (int) bestAnimal.yPos - 2, 4, 4);

            m.setColor(Color.blue);
            m.drawLine((int) bestAnimal.xPos, (int) bestAnimal.yPos,
                    (int) (bestAnimal.xPos + bestAnimal.curSpeed * Math.cos(Math.toRadians(bestAnimal.angle))),
                    (int) (bestAnimal.yPos + bestAnimal.curSpeed * Math.sin(Math.toRadians(bestAnimal.angle))));

            // FOV lines
            m.drawLine((int) bestAnimal.xPos, (int) bestAnimal.yPos,
                    (int) (bestAnimal.xPos
                            + bestAnimal.sight * Math.cos(Math.toRadians(bestAnimal.angle + bestAnimal.fov))),
                    (int) (bestAnimal.yPos
                            + bestAnimal.sight * Math.sin(Math.toRadians(bestAnimal.angle + bestAnimal.fov))));

            m.drawLine((int) bestAnimal.xPos, (int) bestAnimal.yPos,
                    (int) (bestAnimal.xPos
                            + bestAnimal.sight * Math.cos(Math.toRadians(bestAnimal.angle - bestAnimal.fov))),
                    (int) (bestAnimal.yPos
                            + bestAnimal.sight * Math.sin(Math.toRadians(bestAnimal.angle - bestAnimal.fov))));

            //FOV arc
            int startAngle = (360 - (int) (bestAnimal.angle - bestAnimal.fov)) % 360;
            m.drawArc((int) (bestAnimal.xPos - bestAnimal.sight), (int) (bestAnimal.yPos - bestAnimal.sight),
                    (int) bestAnimal.sight * 2, (int) bestAnimal.sight * 2, startAngle, (int) (-2 * bestAnimal.fov));

            for (Food food : foodList) {
                if (!food.eaten) {
                    m.setColor(Color.green);
                    m.fillOval(food.xPos - (int) (food.size / 2), food.yPos - (int) (food.size / 2), food.size,
                            food.size);
                } else {
                    m.setColor(Color.red);
                    m.fillOval(food.xPos - (int) (food.size / 2), food.yPos - (int) (food.size / 2), food.size,
                            food.size);
                }
            }
        }

    }

}
