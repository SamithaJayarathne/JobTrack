
package com.jobtrack.service;

import com.jobtrack.view.CVBuilderView;

import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CVDocumentService {

    private static final String ATS = "ATS-Friendly";
    private static final String PROFESSIONAL = "Professional";
    private static final String MODERN = "Modern";
    private static final String ACADEMIC = "Academic";

    public void export(CVBuilderView view, File outputFile)
            throws IOException {

        if (view == null || outputFile == null) {
            throw new IllegalArgumentException(
                    "CV data and output file are required."
            );
        }

        if (view.getFullName().isBlank()) {
            throw new IllegalArgumentException(
                    "Please enter your full name before exporting."
            );
        }

        String template = view.getSelectedTemplate();

        if (template == null || template.isBlank()) {
            template = ATS;
        }

        try (XWPFDocument document = new XWPFDocument()) {

            configureDocument(document);

            String primaryColor = getPrimaryColor(template);

            addHeader(document, view, template, primaryColor);

            if (ACADEMIC.equals(template)) {
                addSection(document, "EDUCATION",
                        view.getEducation(), primaryColor);

                addSection(document, "PROFESSIONAL EXPERIENCE",
                        view.getExperience(), primaryColor);
            } else {
                addSection(document, "PROFESSIONAL SUMMARY",
                        view.getSummary(), primaryColor);

                addSection(document, "WORK EXPERIENCE",
                        view.getExperience(), primaryColor);

                addSection(document, "EDUCATION",
                        view.getEducation(), primaryColor);
            }

            addSection(document, "SKILLS",
                    view.getSkills(), primaryColor);

            addSection(document, "CERTIFICATIONS & LICENSES",
                    view.getCertifications(), primaryColor);

            addSection(document, "PROJECTS & PORTFOLIO",
                    view.getProjects(), primaryColor);

            addSection(document, "LANGUAGES",
                    view.getLanguages(), primaryColor);

            addSection(document, "AWARDS & ACHIEVEMENTS",
                    view.getAchievements(), primaryColor);

            addSection(document, "VOLUNTEER EXPERIENCE",
                    view.getVolunteerExperience(), primaryColor);

            addSection(document, "REFERENCES",
                    view.getReferences(), primaryColor);

            addSection(document, "ADDITIONAL INFORMATION",
                    view.getAdditionalInformation(), primaryColor);

            File parent = outputFile.getAbsoluteFile().getParentFile();

            if (parent != null && !parent.exists()
                    && !parent.mkdirs()) {
                throw new IOException(
                        "Unable to create the selected directory."
                );
            }

            try (FileOutputStream output =
                         new FileOutputStream(outputFile)) {

                document.write(output);
            }
        }
    }

    private void configureDocument(XWPFDocument document) {

        document.getDocument().getBody()
                .addNewSectPr()
                .addNewPgMar()
                .setLeft(850);

        // Word document default font.
        // Individual paragraphs can override this.
    }

    private String getPrimaryColor(String template) {

        switch (template) {

            case PROFESSIONAL:
                return "243B53";

            case MODERN:
                return "2478FF";

            case ACADEMIC:
                return "34495E";

            case ATS:
            default:
                return "000000";
        }
    }

    private void addHeader(
            XWPFDocument document,
            CVBuilderView view,
            String template,
            String primaryColor) {

        XWPFParagraph nameParagraph =
                document.createParagraph();

        if (MODERN.equals(template)) {
            nameParagraph.setAlignment(
                    ParagraphAlignment.LEFT
            );
        } else {
            nameParagraph.setAlignment(
                    ParagraphAlignment.CENTER
            );
        }

        nameParagraph.setSpacingAfter(4);

        XWPFRun nameRun = nameParagraph.createRun();

        nameRun.setText(view.getFullName());
        nameRun.setBold(true);
        nameRun.setFontFamily("Arial");
        nameRun.setFontSize(
                MODERN.equals(template) ? 26 : 22
        );
        nameRun.setColor(primaryColor);

        if (!view.getProfessionalTitle().isBlank()) {

            XWPFParagraph titleParagraph =
                    document.createParagraph();

            titleParagraph.setAlignment(
                    nameParagraph.getAlignment()
            );

            titleParagraph.setSpacingAfter(8);

            XWPFRun titleRun =
                    titleParagraph.createRun();

            titleRun.setText(view.getProfessionalTitle());
            titleRun.setFontFamily("Arial");
            titleRun.setFontSize(12);
            titleRun.setColor(
                    ACADEMIC.equals(template)
                            ? "444444" : primaryColor
            );
        }

        List<String> contactDetails = new ArrayList<>();

        addIfPresent(contactDetails, view.getEmail());
        addIfPresent(contactDetails, view.getPhone());
        addIfPresent(contactDetails, view.getLocation());
        addIfPresent(contactDetails, view.getLinkedin());
        addIfPresent(contactDetails, view.getWebsite());

        if (!contactDetails.isEmpty()) {

            XWPFParagraph contactParagraph =
                    document.createParagraph();

            contactParagraph.setAlignment(
                    nameParagraph.getAlignment()
            );

            contactParagraph.setSpacingAfter(16);

            XWPFRun contactRun =
                    contactParagraph.createRun();

            contactRun.setText(
                    String.join(" | ", contactDetails)
            );

            contactRun.setFontFamily("Arial");
            contactRun.setFontSize(9);
            contactRun.setColor("555555");
        }
    }

    private void addSection(
            XWPFDocument document,
            String heading,
            String content,
            String primaryColor) {

        if (content == null || content.isBlank()) {
            return;
        }

        XWPFParagraph headingParagraph =
                document.createParagraph();

        headingParagraph.setSpacingBefore(12);
        headingParagraph.setSpacingAfter(5);

        XWPFRun headingRun =
                headingParagraph.createRun();

        headingRun.setText(heading);
        headingRun.setBold(true);
        headingRun.setFontFamily("Arial");
        headingRun.setFontSize(12);
        headingRun.setColor(primaryColor);

        String[] lines = content.split("\\R");

        for (String line : lines) {

            if (line.isBlank()) {
                continue;
            }

            XWPFParagraph paragraph =
                    document.createParagraph();

            paragraph.setSpacingAfter(3);

            XWPFRun run = paragraph.createRun();

            String trimmedLine = line.trim();

            run.setText(trimmedLine);
            run.setFontFamily("Arial");
            run.setFontSize(10);
            run.setColor("222222");

            if (trimmedLine.startsWith("- ")
                    || trimmedLine.startsWith("• ")) {

                run.setText("• " + trimmedLine.substring(2));
            }
        }
    }

    private void addIfPresent(
            List<String> details,
            String value) {

        if (value != null && !value.isBlank()) {
            details.add(value.trim());
        }
    }
}
