package com.jobforge.backend.Services;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import org.apache.tika.Tika;

import org.springframework.stereotype.Service;

import com.jobforge.backend.StoredFile;

@Service
public class DokumentService {
    private final Tika tika = new Tika();
    
    public String extractTextFromDocument(StoredFile fileData) {
        try{
            InputStream inputStream = new ByteArrayInputStream(fileData.fileContent());
            String fileValue = tika.parseToString(inputStream);

            return fileValue;
        } catch (Exception e) {
            e.printStackTrace();
            return "Fehler beim Extrahieren des Textes aus dem Dokument";
        }        
    }
}
