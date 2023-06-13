import java.awt.*;
import javax.swing.*;

public class NetPane extends JPanel {

        NeuralNetBrain brain;
        int width = 200;
        int height = 200;


        int inputOffset = 10;
        int outputOffset = width - 50;
        
        public NetPane(NeuralNetBrain brain) {
            this.setPreferredSize(new Dimension(width, height));
            this.brain = brain;
        }

        @Override
        public void paint(Graphics g) {
            Graphics2D m = (Graphics2D) g;
            m.clearRect(0, 0, width, height);
            m.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int sizeInputs = (height - 10) / brain.numInputs;
            int sizeOutputs = (height - 10) / brain.numOutputs;

            int sizeNodes = Math.min(sizeInputs, sizeOutputs);

            int quarterAdj = sizeNodes / 2;
            for (int i = 0; i < brain.connections.length; i++) {
                for (int j = 0; j < brain.connections[i].length; j++) {
                    if (brain.connections[i][j] != 0.0) {
                        if (brain.connections[i][j] < 0) {
                            m.setColor(new Color(255, 255 - (int) (255 * Math.abs(brain.connections[i][j])), 255 - (int) (255 * Math.abs(brain.connections[i][j]))));
                        } else {
                            m.setColor(new Color(255 - (int) (255 * Math.abs(brain.connections[i][j])), 255, 255 - (int) (255 * Math.abs(brain.connections[i][j]))));
                        }
                        m.drawLine(inputOffset + quarterAdj, 5 + i * (sizeNodes) + quarterAdj, outputOffset + quarterAdj,
                                5 + j * (sizeNodes) + quarterAdj);
                    }
                }
            }

            m.setColor(Color.black);

            for (int i = 0; i < brain.numInputs; i++) {
                m.drawOval(inputOffset, 5 + i * (sizeNodes), sizeNodes - 2, sizeNodes - 2);
            }

            for (int i = 0; i < brain.numOutputs; i++) {
                m.drawOval(outputOffset, 5 + i * (sizeNodes), sizeNodes - 2, sizeNodes - 2);
            }

            


            
            for (int i = 0; i < brain.numInputs; i++) {
                m.setColor(Color.white);
                m.fillOval(inputOffset, 5 + i * (sizeNodes), sizeNodes - 2, sizeNodes - 2);
                m.setColor(Color.black);
                m.drawString(Double.toString(brain.inputs[i]), inputOffset + 5, 25 + i * (sizeNodes));
            }

            double[] res = (brain.eval(brain.inputs));

            for (int i = 0; i < brain.numOutputs; i++) {
                if (res[i] != 0) {
                    if (res[i] < 0) {
                        m.setColor(new Color(255, 255 - (int) (255 * Math.abs(res[i]) ), 255 - (int) (255 * Math.abs(res[i]) )));
                    } else {
                        m.setColor(new Color(255 - (int) (255 * Math.abs(res[i]) ), 255, 255 - (int) (255 * Math.abs(res[i]) )));
                    }
                } else {
                    m.setColor(Color.white);
                }

                m.fillOval(outputOffset, 5 + i * (sizeNodes), sizeNodes - 2, sizeNodes - 2);
                m.setColor(Color.black);
                m.drawString(Double.toString(Math.floor(res[i] * 10000) / 100) + "%", outputOffset + 5, 25 + i * (sizeNodes));
            }

        }

    }
