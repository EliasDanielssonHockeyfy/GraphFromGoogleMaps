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

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import javax.imageio.ImageIO;

/**
 *
 * @author martin
 */
public class ProjectData implements Serializable{
    public String name;
    public transient BufferedImage imageData;
    public AdjacencyList adjacencyList;
    public MapScale mapScale;
    public File lastSavedAs;

    /**
     * Create a new project with a title
     * @param name Title of the project
     */
    public ProjectData(String name){
        mapScale = new MapScale(-5, -5, 5, 5);
        adjacencyList = new AdjacencyList();
        this.name = name;
        lastSavedAs = null;
    }
    
    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        ImageIO.write(imageData, "png", out); // png is lossless
    }
    
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        imageData = ImageIO.read(in); // png is lossless
    }
    
}
