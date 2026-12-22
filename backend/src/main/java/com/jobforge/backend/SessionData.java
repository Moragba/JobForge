package com.jobforge.backend;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

@SessionScope 
@Component 
public class SessionData {
    private final Map<String, String> userData = new HashMap<>();
    private final List<StoredFile> fileData = new ArrayList<>();

    public void addUserData(String fieldName, String fieldValue) {
        userData.put(fieldName, fieldValue);        
    }

    public void addFileData(StoredFile fileContent) {
        fileData.add(fileContent);        
    }

    public Map<String, String> getUserData() {
        return userData;
    }

    public List<StoredFile> getFileData() {
        return fileData;
    }
    
}
