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

import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 *
 * @author martin
 */
public class ProjectFileSelector {

    private final JFrame parent;

    public ProjectFileSelector(JFrame parent) {
        this.parent = parent;
    }

    public File getOpenFilename() {
        return getFile(true);
    }

    public File getSaveFilename() {
        return getFile(false);
    }
    
    private File getFile(boolean open){
        JFileChooser chooser = new JFileChooser();
        FileNameExtensionFilter filter = new FileNameExtensionFilter(
                "Graph projects", "grp");
        chooser.setFileFilter(filter);
        chooser.setCurrentDirectory(new File("./"));
        int returnVal = open ? chooser.showOpenDialog(parent) : chooser.showSaveDialog(parent);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            return chooser.getSelectedFile();
        }
        return null;        
    }
}
