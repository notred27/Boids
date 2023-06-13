

import javax.swing.*;

public class NeuralNetBrain {
    public double[] inputs;
    // public double[] outputs;
    public int numInputs;
    public int numOutputs;
    public double[][] connections;
    public double mutationRate = 0.3;


    public NeuralNetBrain(int numInputs, int numOutputs, double mutationRate, int numStartingMutations) {
        this.numInputs = numInputs;
        this.numOutputs = numOutputs;
        this.mutationRate = mutationRate;
        this.connect(numInputs, numOutputs);

        for (int i = 0; i < numStartingMutations; i++) {
            this.formRandomConnection();
        }
    }



    public void connect(int numInputs, int numOutputs) {
        this.numInputs = numInputs;
        this.numOutputs = numOutputs;
        connections = new double[numInputs][numOutputs];

    }

    public void formRandomConnection() {
        if (Math.random() <= mutationRate) {
            connections[(int) (Math.random() * numInputs)][(int) (Math.random() * numOutputs)] = 1
                    - (Math.random() * 2);
        }
    }

    

    public double[] eval(double[] inputs) {
        this.inputs = inputs;
        double[] outputs = new double[numOutputs];

        for (int i = 0; i < numInputs; i++) {
            for (int j = 0; j < numOutputs; j++) {
                outputs[j] += inputs[i] * connections[i][j];
            }
        }

        for (int i = 0; i < numOutputs; i++) {
            outputs[i] = 1 / (1 + Math.pow(Math.E, -outputs[i])) - 0.5;
            outputs[i] = Math.floor(outputs[i] / 0.5);
        }
        return outputs;
    }

    public void printNet() {
        for (int i = 0; i < this.connections.length; i++) {
            for (int j = 0; j < this.connections[i].length; j++) {
                System.out.print(this.connections[i][j] + " ");
            }
            System.out.print("\n");
        }
    }


    public NeuralNetBrain reproduce(NeuralNetBrain other) {
        NeuralNetBrain child = new NeuralNetBrain(numInputs, numOutputs, mutationRate, 0);

        for(int i = 0; i < connections.length; i++){
            for(int j = 0; j < connections[0].length; j++) {
                if (Math.random() > 0.5) {
                    child.connections[i][j] = this.connections[i][j];

                } else {
                    child.connections[i][j] = other.connections[i][j];
                }
            }
        }


        for (int i = 0; i < 5; i++) {
            this.formRandomConnection();
        }

        return child;
    }

    public static void main(String[] args) {
        NeuralNetBrain brain = new NeuralNetBrain(7,2, 0.3,10);
        JFrame f = new JFrame();
        JPanel p = new NetPane(brain);

        f.add(p);
        f.pack();
        f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        f.setVisible(true);
    }

    
}
