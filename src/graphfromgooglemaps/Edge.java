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

import java.io.Serializable;
import java.util.List;

/**
 *
 * @author martin
 */
public class Edge implements Serializable{
    Node node1;
    Node node2;
    double length;
    boolean bidirectional = true;
    List<RoadFlowIndicatorLayer.RoadPoint> points;

    String comment;
    
    Edge(Node start, Node end, double length, List<RoadFlowIndicatorLayer.RoadPoint> points, boolean bidirectional) {
        node1 = start;
        node2 = end;
        this.length = length;
        this.points = points;
        this.bidirectional = bidirectional; 
        comment = "";
    }
    public void setComment(String comment){
        this.comment = comment;
    }
    public String getComment(){
        return comment;
    }
}
