package com.jobtrack.service;

import com.jobtrack.model.cv.CVData;
import com.jobtrack.model.cv.CVSection;
import com.jobtrack.model.cv.CVSectionCatalog;
import com.jobtrack.model.cv.CVTemplate;
import com.jobtrack.model.cv.EducationEntry;
import com.jobtrack.model.cv.ExperienceEntry;
import com.jobtrack.model.cv.PersonalDetails;
import com.jobtrack.model.cv.SkillEntry;

import org.apache.poi.xwpf.usermodel.IBodyElement;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CVDocumentServiceTest {

    @TempDir
    Path temporaryDirectory;

    private final CVDocumentService documentService =
            new CVDocumentService();

    @Test
    void createsReadableDocumentsForEveryTemplate() throws Exception {

        for (CVTemplate template : CVTemplate.values()) {
            Path output = temporaryDirectory.resolve(
                    template.name() + ".docx"
            );
            documentService.export(sampleData(template), output);

            assertTrue(Files.size(output) > 0);
            try (InputStream input = Files.newInputStream(output);
                 XWPFDocument document = new XWPFDocument(input)) {
                String text = documentText(document);
                assertTrue(text.contains("Avery Morgan"));
                assertTrue(text.contains("Business Analyst"));
                assertTrue(text.toLowerCase(Locale.ROOT)
                        .contains("publications"));
                assertTrue(text.contains("Community Data Project"));
                assertFalse(text.contains("Hidden certification"));
                assertFalse(text.contains("AWARDS & ACHIEVEMENTS"));
                assertTrue(document.getStyles().styleExist("CVHeading"));

                if (template == CVTemplate.ATS_FRIENDLY) {
                    assertTrue(document.getTables().isEmpty());
                    assertTrue(document.getParagraphs().stream()
                            .anyMatch(paragraph ->
                                    paragraph.getText().contains(
                                            "Designed data workflows"
                                    )
                                            && paragraph.getNumID() != null));
                }
                if (template == CVTemplate.MODERN) {
                    assertFalse(document.getTables().isEmpty());
                }
                if (template == CVTemplate.PROFESSIONAL) {
                    assertEquals(2, document.getTables().get(0)
                            .getRow(0).getTableCells().size());
                }
            }
        }
    }

    @Test
    void preservesSectionAndEntryOrderAndOmitsEmptySections()
            throws Exception {

        Path output = temporaryDirectory.resolve("ordered.docx");
        CVData data = sampleData(CVTemplate.ATS_FRIENDLY);
        documentService.export(data, output);

        try (InputStream input = Files.newInputStream(output);
             XWPFDocument document = new XWPFDocument(input)) {
            String text = documentText(document);
            assertTrue(text.indexOf("EDUCATION")
                    < text.indexOf("WORK EXPERIENCE"));
            assertTrue(text.indexOf("WORK EXPERIENCE")
                    < text.indexOf("PROFESSIONAL SUMMARY"));
            assertTrue(text.indexOf("Business Analyst | Northwind Services")
                    < text.indexOf("Operations Manager"));
            assertFalse(text.contains("CERTIFICATIONS & LICENSES"));
            assertTrue(text.contains("Community Data Project"));
        }
    }

    @Test
    void supportsResearchAndTeachingSectionsInAcademicCvs()
            throws Exception {

        CVData base = sampleData(CVTemplate.ACADEMIC);
        List<CVSection> optionalSections =
                new ArrayList<>(base.optionalSections());
        optionalSections.add(new CVSection(
                CVSectionCatalog.RESEARCH_EXPERIENCE,
                "Research Experience",
                "Research Assistant | Western University | 2021-2023\n"
                        + "Analyzed survey data for a community health study.",
                true,
                false
        ));
        optionalSections.add(new CVSection(
                CVSectionCatalog.TEACHING_EXPERIENCE,
                "Teaching Experience",
                "Teaching Assistant | Western University | 2020-2021\n"
                        + "Led weekly tutorials in business statistics.",
                true,
                false
        ));
        List<String> included = new ArrayList<>(
                base.includedSectionIds()
        );
        included.add(CVSectionCatalog.RESEARCH_EXPERIENCE);
        included.add(CVSectionCatalog.TEACHING_EXPERIENCE);

        CVData academicData = new CVData(
                base.personalDetails(),
                base.summary(),
                base.experience(),
                base.education(),
                base.skills(),
                optionalSections,
                included,
                CVSectionCatalog.defaultOrder(CVTemplate.ACADEMIC),
                CVTemplate.ACADEMIC
        );
        Path output = temporaryDirectory.resolve("academic.docx");
        documentService.export(academicData, output);

        try (InputStream input = Files.newInputStream(output);
             XWPFDocument document = new XWPFDocument(input)) {
            String text = documentText(document);
            assertTrue(text.contains("Research Experience"));
            assertTrue(text.contains("Research Assistant"));
            assertTrue(text.contains("Teaching Experience"));
            assertTrue(text.contains("Teaching Assistant"));
            assertTrue(text.indexOf("Research Experience")
                    < text.indexOf("Teaching Experience"));
        }
    }

    @Test
    void rejectsMissingNameAndDoesNotCreateAnOutputFile() {

        Path output = temporaryDirectory.resolve("missing-name.docx");
        CVData data = sampleData(CVTemplate.ATS_FRIENDLY);
        CVData invalidData = new CVData(
                new PersonalDetails("", "", "", "", "", "", "", ""),
                data.summary(),
                data.experience(),
                data.education(),
                data.skills(),
                data.optionalSections(),
                data.includedSectionIds(),
                data.sectionOrder(),
                data.template()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> documentService.export(invalidData, output)
        );
        assertFalse(Files.exists(output));
    }

    @Test
    void surfacesDestinationWriteErrors() {

        CVData data = sampleData(CVTemplate.ATS_FRIENDLY);
        assertThrows(
                IOException.class,
                () -> documentService.export(data, temporaryDirectory)
        );
    }

    private CVData sampleData(CVTemplate template) {

        return new CVData(
                new PersonalDetails(
                        "Avery Morgan",
                        "Business Analyst",
                        "avery@example.com",
                        "+1 555 0100",
                        "Toronto, Canada",
                        "https://linkedin.com/in/avery",
                        "https://avery.example.com",
                        "https://portfolio.example.com"
                ),
                "Analyst with experience improving service operations.",
                List.of(
                        new ExperienceEntry(
                                "Business Analyst",
                                "Northwind Services",
                                "Full-time",
                                "Toronto",
                                LocalDate.of(2022, 1, 1),
                                LocalDate.of(2024, 2, 1),
                                false,
                                "Responsibilities:\n"
                                        + "- Designed data workflows\n"
                                        + "- Coordinated delivery",
                                "Reduced manual reporting time"
                        ),
                        new ExperienceEntry(
                                "Operations Manager",
                                "Harbor Group",
                                "Part-time",
                                "Toronto",
                                LocalDate.of(2020, 1, 1),
                                null,
                                true,
                                "Managed a cross-functional team",
                                ""
                        )
                ),
                List.of(new EducationEntry(
                        "Bachelor of Commerce",
                        "Western University",
                        "Business Administration",
                        "London, Canada",
                        LocalDate.of(2016, 9, 1),
                        LocalDate.of(2020, 5, 1),
                        false,
                        "Dean's List",
                        "Focused on operations and analytics.",
                        "Operations Research, Business Statistics"
                )),
                List.of(
                        new SkillEntry("Process Mapping", "Professional", ""),
                        new SkillEntry(
                                "Stakeholder Communication",
                                "Communication",
                                "Advanced"
                        )
                ),
                List.of(
                        new CVSection(
                                "certifications",
                                "Certifications & Licenses",
                                "Hidden certification",
                                false,
                                false
                        ),
                        new CVSection(
                                "publications",
                                "Publications",
                                "Service Design Review | 2024",
                                true,
                                false
                        ),
                        new CVSection(
                                "awards",
                                "Awards & Achievements",
                                "",
                                true,
                                false
                        ),
                        new CVSection(
                                "custom-test",
                                "Community Projects",
                                "Community Data Project",
                                true,
                                true
                        )
                ),
                List.of(
                        CVSectionCatalog.EDUCATION,
                        CVSectionCatalog.EXPERIENCE,
                        CVSectionCatalog.SUMMARY,
                        CVSectionCatalog.SKILLS,
                        "certifications",
                        "publications",
                        "awards",
                        "custom-test"
                ),
                List.of(
                        CVSectionCatalog.EDUCATION,
                        CVSectionCatalog.EXPERIENCE,
                        CVSectionCatalog.SUMMARY,
                        CVSectionCatalog.SKILLS,
                        "publications",
                        "awards",
                        "custom-test"
                ),
                template
        );
    }

    private String documentText(XWPFDocument document) {

        StringBuilder text = new StringBuilder();
        for (IBodyElement element : document.getBodyElements()) {
            if (element instanceof XWPFParagraph paragraph) {
                text.append(paragraph.getText()).append('\n');
            } else if (element instanceof XWPFTable table) {
                text.append(table.getText()).append('\n');
            }
        }
        return text.toString();
    }
}
