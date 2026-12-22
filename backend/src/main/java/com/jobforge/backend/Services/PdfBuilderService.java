package com.jobforge.backend.Services;

import org.springframework.stereotype.Service;

import com.jobforge.backend.ResponseData;

import com.lowagie.text.DocumentException;
import com.lowagie.text.FontFactory;
import com.lowagie.text.ListItem;
import com.lowagie.text.PageSize;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Font;
import com.lowagie.text.Element;
import com.lowagie.text.List;
import com.lowagie.text.Chunk;

import java.io.ByteArrayOutputStream;


@Service
public class PdfBuilderService {
    
    public byte[] generatePdf(ResponseData data) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            // DIN A4 Seite mit sauberen Rändern (Links, Rechts, Oben, Unten in pt)
            Document document = new Document(PageSize.A4, 65, 65, 55, 50);
            PdfWriter.getInstance(document, out);
            document.open();

            // Schriftarten (Helvetica entspricht optisch Arial/Calibri in PDF)
            Font subjectFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11.5f);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10.5f);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10.5f);

            // 1. Betreffzeile (fett)
            if (data.subject() != null && !data.subject().isBlank()) {
                Paragraph subject = new Paragraph(data.subject(), subjectFont);
                subject.setSpacingAfter(14f);
                document.add(subject);
            }

            // 2. Anrede
            if (data.salutation() != null && !data.salutation().isBlank()) {
                Paragraph salutation = new Paragraph(data.salutation(), normalFont);
                salutation.setSpacingAfter(10f);
                document.add(salutation);
            }

            // 3. Abschnitte (Fließtext-Absätze & Bulletpoint-Listen)
            if (data.sections() != null) {
                for (ResponseData.Section section : data.sections()) {
                    // Normaler Absatz
                    if (section.paragraph() != null && !section.paragraph().isBlank()) {
                        Paragraph p = new Paragraph(section.paragraph(), normalFont);
                        p.setLeading(14.5f); // Angenehmer Zeilenabstand
                        p.setAlignment(Element.ALIGN_LEFT);
                        p.setSpacingAfter(9f);
                        document.add(p);
                    }

                    // Bulletpoint-Liste
                    if (section.bullets() != null && !section.bullets().isEmpty()) {
                        List bulletList = new List(List.UNORDERED);
                        bulletList.setListSymbol("\u2022  "); // Klassischer runder Punkt
                        bulletList.setIndentationLeft(20f);

                        for (ResponseData.Bullet bullet : section.bullets()) {
                            ListItem item = new ListItem();
                            item.setLeading(14f);
                            item.setSpacingAfter(5f);

                            if (bullet.title() != null && !bullet.title().isBlank()) {
                                item.add(new Chunk(bullet.title() + ": ", boldFont));
                            }
                            if (bullet.text() != null && !bullet.text().isBlank()) {
                                item.add(new Chunk(bullet.text(), normalFont));
                            }
                            bulletList.add(item);
                        }
                        document.add(bulletList);

                        // Kleiner Abstand nach der Liste zum nächsten Absatz
                        Paragraph spacer = new Paragraph(" ");
                        spacer.setLeading(6f);
                        document.add(spacer);
                    }
                }
            }

            // 4. Grußformel & Unterschrift
            if (data.closing() != null && !data.closing().isBlank()) {
                Paragraph closing = new Paragraph(data.closing(), normalFont);
                closing.setSpacingBefore(6f);
                closing.setSpacingAfter(14f);
                document.add(closing);
            }

            if (data.signatureName() != null && !data.signatureName().isBlank()) {
                Paragraph signature = new Paragraph(data.signatureName(), normalFont);
                document.add(signature);
            }

            document.close();
            return out.toByteArray();

        } catch (DocumentException | java.io.IOException e) {
            throw new RuntimeException("Fehler beim Erstellen des PDFs", e);
        }
    }
}
