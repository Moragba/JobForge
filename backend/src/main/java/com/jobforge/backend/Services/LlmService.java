package com.jobforge.backend.Services;

import java.util.Map;
import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Service;
import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import com.google.genai.types.ThinkingConfig;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.Schema;

@Service

public class LlmService {

    public final Schema responseSchema;

    public LlmService() {
        String schemaJson;
        try{
            schemaJson = new String(getClass().getResourceAsStream("/Schemas/response_schema.json").readAllBytes(), StandardCharsets.UTF_8);            
        }catch(Exception e){
            throw new RuntimeException("Fehler beim Laden des Schemas: " + e.getMessage(), e);
        }
        responseSchema = Schema.fromJson(schemaJson);
    }
    
    public final Client client = new Client();

    private final String instructionsPrompt = "Du bist ein professioneller Karriere-Coach und Experte für HR und Recruiting. Deine Aufgabe ist es, ein maßgeschneidertes, überzeugendes und authentisches Anschreiben für eine Bewerbung zu erstellen.\r\n" + //
                        "\r\n" + //
                        "Hier sind die Grundlagen, auf denen du aufbaust:\r\n" + //
                        "1. Mein bisheriges Standard-Anschreiben (siehe anhang\r\n" + //
                        "2. Die Stellenbeschreibung des Arbeitgebers (siehe unten\r\n" + //
                        "3. Meine Qualifikationen, die du VOLLSTÄNDIG aus den von mir hochgeladenen/mitgelieferten Dokumenten (Lebenslauf, Zertifikate, Hard-/Softskills, Projektliste) entnehmen musst.\r\n" + //
                        "\r\n" + //
                        "Richtlinien für das Anschreiben:\r\n" + //
                        "- Analysiere die Stellenbeschreibung nach den wichtigsten Hard- und Softskills sowie den Kernaufgaben.\r\n" + //
                        "- Gleiche diese Anforderungen mit meinen hochgeladenen Dokumenten ab. Nutze spezifische Erfolge, Projekte oder Zertifikate aus den Dokumenten, um meine Eignung zu belegen. Erfinde KEINE Fakten oder Qualifikationen hinzu.\r\n" + //
                        "- Übernimm den grundlegenden Aufbau und meinen persönlichen Stil aus meinem Standard-Anschreiben, aber passe den Inhalt so an, dass er perfekt auf die neue Stelle gematcht ist.";

    private String generatePrompt(Map<String, String> extractedUserData, Map<String, String> fileData) {
        StringBuilder promptBuilder = new StringBuilder();

        promptBuilder.append(instructionsPrompt).append("\n\n");

        promptBuilder.append("Hier sind die extrahierten Benutzerdaten:\n");
        for (Map.Entry<String, String> entry : extractedUserData.entrySet()) {
            promptBuilder.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }

        promptBuilder.append("\nHier sind die extrahierten Dateiinhalte:\n");
        for (Map.Entry<String, String> entry : fileData.entrySet()) {
            promptBuilder.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }

        return promptBuilder.toString();
    }

    

    public String generateResponse(Map<String, String> extractedUserData, Map<String, String> fileData) {
        GenerateContentConfig config = GenerateContentConfig.builder()
            .responseMimeType("application/json")
            .responseSchema(responseSchema)
            .systemInstruction(Content.fromParts(Part.fromText(instructionsPrompt)))
            .build();
        
        String prompt = generatePrompt(extractedUserData, fileData);

        GenerateContentResponse response = client.models.generateContent("gemini-3.5-flash-lite", prompt, config);

        return response.text();
    }
}
