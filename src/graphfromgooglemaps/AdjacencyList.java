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

import java.awt.geom.Point2D;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author martin
 */
public class AdjacencyList implements Serializable{
    List<Node> nodes;
    List<Edge> edges;

    transient List<AdjacencyListChangeListener> changeListeners;
    
    public AdjacencyList() {
        nodes = new ArrayList<>();
        edges = new ArrayList<>();
    }

    public void addChangeListener(AdjacencyListChangeListener listener){
        if(changeListeners == null){  // because trtansient
            changeListeners = new ArrayList<>();
        }
        changeListeners.add(listener);
    }
    
    public void removeChangeListener(AdjacencyListChangeListener listener){
        if(changeListeners == null){
            changeListeners = new ArrayList<>();
        }
        changeListeners.remove(listener);
    }
    
    void fireEdgeAtIndexChanged(int index){
        for(AdjacencyListChangeListener listener:changeListeners){
            listener.edgeAtIndexChanged(index);
        }
    }

    void fireEdgeRemoved(int index){
        if(changeListeners == null){
            return;
        }
        for(AdjacencyListChangeListener listener:changeListeners){
            listener.edgeRemoved(index);
        }
    }

    public void removeEdge(int index){
        edges.remove(index);
        fireEdgeRemoved(index);
    }
    
    public Node getNode(String name) {
        for (Node node : nodes) {
            if (node.name.equals(name)) {
                return node;
            }
        }
        return null;
    }

    /**
     * If a node exists this method returns that node. If not a newly created
     * node is returned.
     *
     * @param name
     * @return
     */
    public Node putNode(String name, Point2D point) {
        int maxId = -1;
        for (Node node : nodes) {
            if (node.id > maxId){
                maxId = node.id;
            }
            if (node.name.equals(name)) {
                return node;
            }
        }
        Node newNode = new Node(name, point);
        newNode.id = maxId + 1;
        newNode.name = name;
        newNode.point = point;
        nodes.add(newNode);
        return newNode;
    }
    
    /**
     * The list can contain several similar edges.
     * @param start
     * @param end
     * @param length
     * @param points
     * @param bidirectional
     * @return 
     */
    public Edge putEdge(Node start, Node end, double length, List<RoadFlowIndicatorLayer.RoadPoint> points, boolean bidirectional){
        Edge edge = new Edge(start, end, length, points, bidirectional);
        edges.add(edge);
        return edge;
    }

}
