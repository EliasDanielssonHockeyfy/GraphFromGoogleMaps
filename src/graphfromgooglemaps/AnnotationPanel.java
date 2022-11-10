/*
 * Copyright 2019 martin.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package graphfromgooglemaps;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 *
 * @author martin
 */
public class AnnotationPanel extends JPanel {

    private List<Edge> edges;

    MouseListener nodeMouseListener;
    
    AnnotationPanel(Dimension size) {
        setLayout(null);
        setOpaque(false);
        edges = new ArrayList<>();
        this.setSize(size);
        JLabel jLabel = new JLabel("Top shelf");
        add(jLabel);
        jLabel.setSize(jLabel.getPreferredSize());
        jLabel.setLocation(30, 30);
    }

    Annotation getAnnotation(Point point) {
        return null;
    }

    void setPointList(List<Edge> edges) {
        this.edges = edges;
        invalidate();
    }
    
    void removeAllNodeLabels(){
        Component[] components = getComponents();
        for(Component c: components){
            if(c instanceof NodeLabel){
                remove(c);
            }
        }        
    }
    
    public void setNodeMouseListener(MouseListener ml){
        nodeMouseListener = ml;
    }
    
    void setNodeList(List<Node> nodes){
        removeAllNodeLabels();

        MouseListener ml = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // edit on doubleclick
                if(e.getClickCount() == 1){
                    nodeMouseListener.mouseClicked(e);
                }
            }
        };
        
        for(Node node: nodes){
            NodeLabel nodeLabel = new NodeLabel(node);
            add(nodeLabel);
            nodeLabel.addMouseListener(ml);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(Color.yellow);
        
        for (Edge edge : edges) {
            for (RoadFlowIndicatorLayer.RoadPoint p : edge.points) {
                Line2D result = RoadFlowIndicatorLayer.getLineWithFluff(p);
                g.drawLine((int) result.getX1(), (int) result.getY1(),
                        (int) result.getX2(), (int) result.getY2());
            }
        }
        super.paintComponent(g);
    }
}
