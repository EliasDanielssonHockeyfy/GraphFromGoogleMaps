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
import java.text.DecimalFormat;

/**
 *
 * @author martin
 */
public class Node implements Serializable{
    String name;
    int id;
    Point2D point;
    
    public Node(String name, Point2D location){
        this.name = name;
        point = location;
    }
    @Override
    public String toString(){
        DecimalFormat df = new DecimalFormat("#.00"); 
        return name + " @[" + df.format(point.getX()) + ", " +
                df.format(point.getY()) + "]. id = " + id;
    }
}
