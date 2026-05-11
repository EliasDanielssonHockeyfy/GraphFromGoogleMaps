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

import java.awt.Dimension;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.MouseMotionListener;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Behaviour: Contains the translation of map coordinates. The calibration
 * procedure. Edge creation for the adjacency list.
 *
 * Composition: The map, imageLabel Map scaler Project data.
 *
 * @author martin
 */
public class MapPanel extends javax.swing.JPanel implements AdjacencyListChangeListener{

    MapScale mapScale;
    /**
     * If nonzero we are in the process of setting the real scale on this map.
     */
    int scalingClicksLeft = 0;
    Point scaleClickPoint;

    int pathClicksMade = 0;

    Node pathStartNode;
    Node pathEndNode;

    /**
     * No error handling is in this method.
     *
     * Doesn't check if imageLabel is sufficiently set up.
     *
     * @param me
     */
    private void labelMouseClicked(MouseEvent me) {
        if (scalingClicksLeft > 0) {
            scaleClick(me);
            return;
        }
        if (pathClicksMade == 0) {
            // First click in path
            pathClicksMade = 1;
            imageLabel.roadFlowIndicatorLayer.setStartingPoint(me.getPoint());
            if (me.getComponent() instanceof NodeLabel) {
                NodeLabel nl = (NodeLabel) me.getComponent();
                pathStartNode = nl.getNode();
                Point start = new Point((int)pathStartNode.point.getX(), 
                        (int)pathStartNode.point.getY());
                imageLabel.roadFlowIndicatorLayer.setStartingPoint(start);
            } else {
                pathStartNode = null;
            }
            return;
        }
        // this should trigger the edge entry dialog.
        pathClicksMade = 0;

        // check if node or open point is clicked.
        if (me.getComponent() instanceof NodeLabel) {
            NodeLabel nl = (NodeLabel) me.getComponent();
            pathEndNode = nl.getNode();
        } else {
            pathEndNode = null;
        }

        // gather suggestions for autocomplete
        
        String[] edgeComments = new String[project.adjacencyList.edges.size()];
        int index = 0;
        for(Edge edge: project.adjacencyList.edges){
            edgeComments[index++] = edge.comment;
        }
        
        String[] nodeNames = new String[project.adjacencyList.nodes.size()];
        index = 0;
        for(Node node: project.adjacencyList.nodes){
            nodeNames[index++] = node.name;
        }
        
        JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        
        EdgeInput edgeInput = new EdgeInput(topFrame, true, nodeNames, edgeComments);
        if (pathStartNode != null) {
            edgeInput.setStartNodeName(pathStartNode.name);
        }
        if (pathEndNode != null) {
            edgeInput.setEndNodeName(pathEndNode.name);
        }
        edgeInput.setNodeNameHints(project.adjacencyList.nodes);

        edgeInput.setLength(imageLabel.roadFlowIndicatorLayer.getPathLength());

        edgeInput.setWorldScaling(project.mapScale.getWorldLength(1.0));
        
        double birdLength = imageLabel.roadFlowIndicatorLayer.getStartPoint().distance(
                imageLabel.roadFlowIndicatorLayer.getEndPoint());
        edgeInput.setStraightLineLenghtHint(birdLength);
        
        edgeInput.setVisible(true);
        if (edgeInput.isCancelled()) {
            return;
        }
        Node node1 = project.adjacencyList.putNode(edgeInput.getStartNodeName(), imageLabel.roadFlowIndicatorLayer.getStartPoint());
        Node node2 = project.adjacencyList.putNode(edgeInput.getEndNodeName(), imageLabel.roadFlowIndicatorLayer.getEndPoint());
                
        Edge e = project.adjacencyList.putEdge(node1, node2, imageLabel.roadFlowIndicatorLayer.getPathLength(),
                imageLabel.roadFlowIndicatorLayer.getPath(), edgeInput.isBidirectional());
        e.comment = edgeInput.getComment();
        imageLabel.annotationPanel.setPointList(project.adjacencyList.edges);
        imageLabel.annotationPanel.setNodeList(project.adjacencyList.nodes);
        imageLabel.roadFlowIndicatorLayer.clear();
    }

    private void labelMouseMoved(MouseEvent me) {
        if (scalingClicksLeft == 1) {
            imageLabel.transparentRectangle.mouseEvent(me);
            imageLabel.transparentRectangle.invalidate();
            imageLabel.repaint();
            return;
        }
        if (pathClicksMade == 1) {
            imageLabel.roadFlowIndicatorLayer.setEndPoint(me.getPoint());
            if (imageLabel.roadFlowIndicatorLayer.isPathComplete()) {
                imageLabel.roadFlowIndicatorLayer.invalidate();
                imageLabel.repaint();
            }
        }
    }

    private final MapAnnotatedImageLabel imageLabel;
    private final ProjectData project;

    /**
     * Creates new form ProjectPanel
     */
    MapPanel(ProjectData project) {
        this.project = project;
        initComponents();
        imageLabel = new MapAnnotatedImageLabel();
        imageLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent me) {
                MapPanel.this.labelMouseClicked(me);
            }
        });
        MouseMotionListener mml = new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent me) {
                MapPanel.this.labelMouseMoved(me);
            }
        };
        imageLabel.addMouseMotionListener(mml);
        scrollPane.getViewport().setView(imageLabel);
        MouseListener ml = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent me) {
                labelMouseClicked(me);
            }
        };
        imageLabel.annotationPanel.setNodeMouseListener(ml);
        
        if(project.imageData != null){
            setImage(project.imageData);
        }
        
        if(project.mapScale != null){
            this.mapScale = project.mapScale;
        }

        if(project.adjacencyList.edges.isEmpty() == false){
            imageLabel.annotationPanel.setPointList(project.adjacencyList.edges);
        }

        if(project.adjacencyList.nodes.isEmpty() == false){
            imageLabel.annotationPanel.setNodeList(project.adjacencyList.nodes);
        }
        project.adjacencyList.addChangeListener(this);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        scrollPane = new javax.swing.JScrollPane();

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(scrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(scrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane scrollPane;
    // End of variables declaration//GEN-END:variables

    /**
     * @return the project
     */
    public ProjectData getProject() {
        return project;
    }

    public void setImage(BufferedImage image) {
        project.imageData = image;

        imageLabel.setImage(image);
        Dimension imageDimension = new Dimension(image.getWidth(), image.getHeight());
        project.mapScale.setSourceDimension(imageDimension);
    }

    void startScalingClicks() {
        scalingClicksLeft = 2;
    }

    /**
     * Produces the scaling interface.
     *
     * @param me
     */
    private void scaleClick(MouseEvent me) {
        if (scalingClicksLeft == 0) {
            return;
        }
        if (scalingClicksLeft == 2) {
            scaleClickPoint = me.getPoint();
            scalingClicksLeft--;
            imageLabel.setPointHint(scaleClickPoint);
            imageLabel.transparentRectangle.showRectangle(scaleClickPoint);
            return;
        }
        scalingClicksLeft = 0; // Was 1
        JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        ScaleDialog scaleDialog = new ScaleDialog(topFrame, scaleClickPoint, me.getPoint());
        scaleDialog.setVisible(true);
        imageLabel.transparentRectangle.hideRectangle();

        Point point = me.getPoint();
        double mapX = scaleClickPoint.x;
        double mapY = scaleClickPoint.y;
        double mapWidth = me.getPoint().x - mapX;
        double mapHeight = me.getPoint().y - mapY;
        
        Rectangle2D rectMap = new Rectangle2D.Double(mapX, mapY, mapWidth, mapHeight);
        
        Rectangle2D rectWorld = new Rectangle2D.Double(
                scaleDialog.getLeft(), scaleDialog.getTop(),
                scaleDialog.getRight() - scaleDialog.getLeft(), 
                scaleDialog.getBottom() - scaleDialog.getTop());
        
        project.mapScale.setScaling(rectMap, rectWorld);
    }

    @Override
    public void edgeAtIndexChanged(int index) {
        imageLabel.annotationPanel.setNodeList(project.adjacencyList.nodes);
    }

    @Override
    public void edgeRemoved(int index) {
        imageLabel.annotationPanel.setPointList(project.adjacencyList.edges);
        imageLabel.annotationPanel.setNodeList(project.adjacencyList.nodes);
    }

    
}
