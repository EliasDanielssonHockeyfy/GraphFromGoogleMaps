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

import javax.swing.JLabel;
import jdk.net.Sockets;

/**
 *
 * @author martin
 */
public class NodeLabel extends JLabel{
    private Node node;
    public NodeLabel(Node node){
        this.node = node;
        setOpaque(false);
        setIcon(Main.NODE_ICON);
        int iconWidth = Main.NODE_ICON.getIconWidth();
        int iconHeight = Main.NODE_ICON.getIconHeight();
        setToolTipText(node.toString());
        int x = Math.max((int)node.point.getX() - iconWidth / 2, 0);
        int y = Math.max((int)node.point.getY() - iconHeight / 2, 0);
        
        setLocation(x, y);
        setSize(iconWidth, iconHeight);
    }

    void setNode(Node newNode){
        node = newNode;
    }
    
    Node getNode() {
        return node;
    }
}
