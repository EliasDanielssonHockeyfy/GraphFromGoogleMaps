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

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author martin
 */
class ProjectList {
    private List<ProjectData> projects;
    
    public ProjectList(){
        projects = new ArrayList<>();
    }
    
    public ProjectData newProject(String id) {
        ProjectData project = new ProjectData(id);
        projects.add(project);
        return project;
    }
    public void addProject(ProjectData project){
        projects.add(project);
    }
    public int size(){
        return projects.size();
    }
    public ProjectData getProject(int index){
        return projects.get(index);        
    }
}
