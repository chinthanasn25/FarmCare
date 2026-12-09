package com.farming.service;

import com.farming.entity.PlantScanRecord;
import com.farming.entity.UserAccount;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

/**
 * Generates downloadable PDF analysis reports for AI Plant Doctor scan results.
 */
@Service
public class ScanReportPdfService {

    private static final Color FOREST_GREEN = new Color(27, 94, 54);
    private static final Color DARK_TEXT = new Color(38, 51, 42);
    private static final Color MUTED_TEXT = new Color(92, 107, 97);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    public byte[] generatePdf(PlantScanRecord scan, UserAccount farmer) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 42, 42, 42, 42);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, FOREST_GREEN);
            Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 10, MUTED_TEXT);
            Font headingFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, FOREST_GREEN);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10.5f, DARK_TEXT);

            Paragraph title = new Paragraph("FarmCare AI Plant Doctor — Analysis Report", titleFont);
            title.setSpacingAfter(4);
            doc.add(title);

            String farmerLine = farmer != null
                    ? "Farmer: " + farmer.getFullName() + " (" + farmer.getEmail() + ")"
                    : "Guest Session";
            Paragraph meta = new Paragraph(
                    farmerLine + "   |   Generated: " + DATE_FMT.format(scan.getCreatedAt()), subFont);
            meta.setSpacingAfter(14);
            doc.add(meta);

            if (scan.getImageBytes() != null && scan.getImageBytes().length > 0) {
                try {
                    Image img = Image.getInstance(scan.getImageBytes());
                    img.scaleToFit(260, 180);
                    img.setAlignment(Element.ALIGN_LEFT);
                    img.setSpacingAfter(12);
                    doc.add(img);
                } catch (Exception ignored) {
                    // Skip image embedding if format cannot be decoded by OpenPDF
                }
            }

            addSection(doc, "1. Detected / Suspected Crop", scan.getDetectedCrop(), headingFont, bodyFont);
            addSection(doc, "2. Health Status", scan.getHealthStatus(), headingFont, bodyFont);
            addSection(doc, "3. Possible Disease / Pest / Deficiency", scan.getSuspectedCondition(), headingFont, bodyFont);
            if (scan.getConfidencePercent() != null) {
                addSection(doc, "Model Confidence", scan.getConfidencePercent() + "% (preliminary visual estimate only)", headingFont, bodyFont);
            }
            addSection(doc, "4. Symptoms Detected", scan.getSymptomsDetected(), headingFont, bodyFont);
            addSection(doc, "5. Possible Causes", scan.getPossibleCauses(), headingFont, bodyFont);
            addSection(doc, "6. Severity Assessment", scan.getSeverityAssessment(), headingFont, bodyFont);
            addSection(doc, "7. Preventive Measures", scan.getPreventiveMeasures(), headingFont, bodyFont);
            addSection(doc, "8. Organic & Natural Management Options", scan.getOrganicTreatmentOptions(), headingFont, bodyFont);
            addSection(doc, "9. Soil Health & Crop Management", scan.getSoilAndCropSuggestions(), headingFont, bodyFont);
            addSection(doc, "10. Chemical Pesticide Safety Information", scan.getChemicalSafetyNote(), headingFont, bodyFont);
            addSection(doc, "11. Trusted Agricultural References", scan.getTrustedReferenceLinks(), headingFont, bodyFont);

            Paragraph disclaimer = new Paragraph(
                    "DISCLAIMER: Visual AI plant screening is preliminary and not a confirmed laboratory diagnosis. " +
                    "Always verify with an agricultural extension officer and follow registered product labels before treatment.",
                    subFont
            );
            disclaimer.setSpacingBefore(14);
            doc.add(disclaimer);

            doc.close();
            return out.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to generate PDF report: " + ex.getMessage(), ex);
        }
    }

    private void addSection(Document doc, String heading, String content, Font headingFont, Font bodyFont)
            throws DocumentException {
        Paragraph h = new Paragraph(heading, headingFont);
        h.setSpacingBefore(6);
        h.setSpacingAfter(2);
        doc.add(h);

        Paragraph b = new Paragraph(content != null && !content.isBlank() ? content : "-", bodyFont);
        b.setSpacingAfter(6);
        doc.add(b);
    }
}
