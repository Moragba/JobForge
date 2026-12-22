package com.jobforge.backend;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.jobforge.backend.Services.DokumentService;
import com.jobforge.backend.Services.LlmService;
import com.jobforge.backend.Services.PdfBuilderService;



@RestController
//Frontend den Zugriff erlauben, da es auf einem anderen Port läuft
@CrossOrigin(origins = "http://localhost:8091")
public class ResultController {
    private final SessionData sessionData;
    private final DokumentService dokumentService; 
    private final LlmService llmService;    
    private final PdfBuilderService pdfBuilderService;


    public ResultController(SessionData sessionData, DokumentService dokumentService, LlmService llmService, PdfBuilderService pdfBuilderService) {
        this.sessionData = sessionData;
        this.dokumentService = dokumentService;
        this.llmService = llmService;
        this.pdfBuilderService = pdfBuilderService;
    }

    @PostMapping("/api/result")
    public ResponseEntity<byte[]> postMethodName() {
        Map<String, String> userData = sessionData.getUserData();
        List<StoredFile> fileData = sessionData.getFileData();

        Map<String, String> extractedTextMap = new HashMap<>();

        for (StoredFile file : fileData) {
            String extractedText = dokumentService.extractTextFromDocument(file);
            extractedTextMap.put(file.fileName(), extractedText);
        }
        String llmResponse = llmService.generateResponse(userData, extractedTextMap);

        ObjectMapper objectMapper = new ObjectMapper();
        
        try{
            ResponseData responseData = objectMapper.readValue(llmResponse, ResponseData.class);
            byte[] pdfBytes = pdfBuilderService.generatePdf(responseData);

            return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"generated_document.pdf\"")
            .body(pdfBytes);
            
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);}
    }
    
    
}
