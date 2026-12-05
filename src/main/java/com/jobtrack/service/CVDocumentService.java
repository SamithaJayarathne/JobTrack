package com.jobtrack.service;

import com.jobtrack.model.cv.CVData;
import com.jobtrack.model.cv.CVDataValidator;
import com.jobtrack.model.cv.CVSection;
import com.jobtrack.model.cv.CVSectionCatalog;
import com.jobtrack.model.cv.CVTemplate;
import com.jobtrack.model.cv.EducationEntry;
import com.jobtrack.model.cv.ExperienceEntry;
import com.jobtrack.model.cv.PersonalDetails;
import com.jobtrack.model.cv.SkillEntry;

import org.apache.poi.xwpf.usermodel.Borders;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFAbstractNum;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFNumbering;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFStyle;
import org.apache.poi.xwpf.usermodel.XWPFStyles;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;

import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTAbstractNum;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTStyle;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STNumberFormat;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STStyleType;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTLvl;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CVDocumentService {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM yyyy");

    public void export(CVData data, Path outputPath) throws IOException {

        List<String> errors = CVDataValidator.validate(data);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join("\n", errors));
        }
        if (outputPath == null) {
            throw new IllegalArgumentException("Choose a destination for the CV.");
        }

        Path target = outputPath.toAbsolutePath().normalize();
        Path parent = target.getParent();
        if (parent == null) {
            throw new IOException("The selected destination is not valid.");
        }
        Files.createDirectories(parent);

        Path temporaryFile = Files.createTempFile(
                parent,
                ".jobtrack-cv-",
                ".tmp"
        );
        try {
            writeDocument(data, temporaryFile);
            try {
                Files.move(
                        temporaryFile,
                        target,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING
                );
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(
                        temporaryFile,
                        target,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    private void writeDocument(CVData data, Path destination)
            throws IOException {

        try (XWPFDocument document = new XWPFDocument()) {
            configureDocument(document);
            configureStyles(document);
            BigInteger bulletNumbering = createBulletNumbering(document);

            addHeader(document, data);
            addOrderedSections(document, data, bulletNumbering);

            try (var output = Files.newOutputStream(destination)) {
                document.write(output);
            }
        }
    }

    private void configureDocument(XWPFDocument document) {

        var body = document.getDocument().getBody();
        var section = body.isSetSectPr()
                ? body.getSectPr()
                : body.addNewSectPr();
        var pageSize = section.isSetPgSz()
                ? section.getPgSz()
                : section.addNewPgSz();
        pageSize.setW(BigInteger.valueOf(11906));
        pageSize.setH(BigInteger.valueOf(16838));

        var margins = section.isSetPgMar()
                ? section.getPgMar()
                : section.addNewPgMar();
        margins.setTop(BigInteger.valueOf(900));
        margins.setBottom(BigInteger.valueOf(900));
        margins.setLeft(BigInteger.valueOf(950));
        margins.setRight(BigInteger.valueOf(950));
        margins.setHeader(BigInteger.valueOf(450));
        margins.setFooter(BigInteger.valueOf(450));
    }

    private void configureStyles(XWPFDocument document) {

        XWPFStyles styles = document.createStyles();
        addParagraphStyle(styles, "CVTitle", "CV Title");
        addParagraphStyle(styles, "CVHeading", "CV Section Heading");
        addParagraphStyle(styles, "CVEntry", "CV Entry Heading");
        addParagraphStyle(styles, "CVBody", "CV Body");
    }

    private void addParagraphStyle(
            XWPFStyles styles,
            String id,
            String name
    ) {
        CTStyle style = CTStyle.Factory.newInstance();
        style.setStyleId(id);
        style.setType(STStyleType.PARAGRAPH);
        style.addNewName().setVal(name);
        style.addNewBasedOn().setVal("Normal");
        styles.addStyle(new XWPFStyle(style));
    }

    private BigInteger createBulletNumbering(XWPFDocument document) {

        XWPFNumbering numbering = document.createNumbering();
        CTAbstractNum abstractNum = CTAbstractNum.Factory.newInstance();
        abstractNum.setAbstractNumId(BigInteger.ZERO);

        CTLvl level = abstractNum.addNewLvl();
        level.setIlvl(BigInteger.ZERO);
        level.addNewStart().setVal(BigInteger.ONE);
        level.addNewNumFmt().setVal(STNumberFormat.BULLET);
        level.addNewLvlText().setVal("\u2022");
        level.addNewPPr().addNewInd()
                .setLeft(BigInteger.valueOf(720));
        level.getPPr().getInd().setHanging(BigInteger.valueOf(360));

        BigInteger abstractId = numbering.addAbstractNum(
                new XWPFAbstractNum(abstractNum)
        );
        return numbering.addNum(abstractId);
    }

    private void addHeader(XWPFDocument document, CVData data) {

        switch (data.template()) {
            case MODERN -> addModernHeader(document, data.personalDetails());
            case ACADEMIC -> addAcademicHeader(
                    document,
                    data.personalDetails()
            );
            case PROFESSIONAL -> addProfessionalHeader(
                    document,
                    data.personalDetails()
            );
            case ATS_FRIENDLY -> addAtsHeader(
                    document,
                    data.personalDetails()
            );
        }
    }

    private void addAtsHeader(
            XWPFDocument document,
            PersonalDetails details
    ) {
        addTitle(
                document,
                details.fullName(),
                ParagraphAlignment.LEFT,
                "Calibri",
                24,
                "000000"
        );
        addProfessionalTitle(
                document,
                details,
                ParagraphAlignment.LEFT,
                "Calibri",
                "000000"
        );
        addContactLine(
                document,
                details,
                ParagraphAlignment.LEFT,
                "Calibri",
                "333333"
        );
    }

    private void addProfessionalHeader(
            XWPFDocument document,
            PersonalDetails details
    ) {
        XWPFTable profile = document.createTable(1, 2);
        profile.setWidth("100%");
        profile.setCellMargins(180, 200, 180, 200);
        profile.removeBorders();

        XWPFTableCell identityCell = profile.getRow(0).getCell(0);
        identityCell.setWidth("62%");
        identityCell.setColor("F1F4F7");

        XWPFParagraph nameParagraph = identityCell.getParagraphs().get(0);
        nameParagraph.setStyle("CVTitle");
        nameParagraph.setSpacingAfter(50);
        nameParagraph.setKeepNext(true);
        XWPFRun nameRun = nameParagraph.createRun();
        styleRun(nameRun, "Arial", 23, true, "243B53");
        nameRun.setText(details.fullName());

        if (!blank(details.professionalTitle())) {
            XWPFParagraph titleParagraph = identityCell.addParagraph();
            XWPFRun titleRun = titleParagraph.createRun();
            styleRun(titleRun, "Arial", 12, false, "486581");
            titleRun.setText(details.professionalTitle());
        }

        XWPFTableCell contactCell = profile.getRow(0).getCell(1);
        contactCell.setWidth("38%");
        contactCell.setColor("F1F4F7");
        boolean firstContact = true;
        for (String value : contactDetails(details)) {
            XWPFParagraph paragraph = firstContact
                    ? contactCell.getParagraphs().get(0)
                    : contactCell.addParagraph();
            firstContact = false;
            paragraph.setAlignment(ParagraphAlignment.RIGHT);
            paragraph.setSpacingAfter(30);
            XWPFRun run = paragraph.createRun();
            styleRun(run, "Arial", 9, false, "52606D");
            run.setText(value);
        }

        XWPFParagraph spacer = document.createParagraph();
        spacer.setSpacingAfter(100);
    }

    private void addModernHeader(
            XWPFDocument document,
            PersonalDetails details
    ) {
        XWPFTable banner = document.createTable(1, 1);
        banner.setWidth("100%");
        banner.setCellMargins(220, 280, 220, 280);
        banner.removeBorders();

        XWPFTableCell cell = banner.getRow(0).getCell(0);
        cell.setColor("176B78");

        XWPFParagraph nameParagraph = cell.getParagraphs().get(0);
        nameParagraph.setStyle("CVTitle");
        nameParagraph.setAlignment(ParagraphAlignment.LEFT);
        nameParagraph.setSpacingAfter(60);
        XWPFRun nameRun = nameParagraph.createRun();
        styleRun(nameRun, "Aptos", 26, true, "FFFFFF");
        nameRun.setText(details.fullName());

        if (!blank(details.professionalTitle())) {
            XWPFParagraph titleParagraph = cell.addParagraph();
            titleParagraph.setSpacingAfter(70);
            XWPFRun titleRun = titleParagraph.createRun();
            styleRun(titleRun, "Aptos", 13, false, "E4F3F4");
            titleRun.setText(details.professionalTitle());
        }

        String contact = contactText(details);
        if (!contact.isBlank()) {
            XWPFParagraph contactParagraph = cell.addParagraph();
            XWPFRun contactRun = contactParagraph.createRun();
            styleRun(contactRun, "Aptos", 9, false, "E4F3F4");
            contactRun.setText(contact);
        }

        XWPFParagraph spacer = document.createParagraph();
        spacer.setSpacingAfter(80);
    }

    private void addAcademicHeader(
            XWPFDocument document,
            PersonalDetails details
    ) {
        addTitle(
                document,
                details.fullName(),
                ParagraphAlignment.CENTER,
                "Georgia",
                23,
                "34495E"
        );
        addProfessionalTitle(
                document,
                details,
                ParagraphAlignment.CENTER,
                "Georgia",
                "52606D"
        );
        addContactLine(
                document,
                details,
                ParagraphAlignment.CENTER,
                "Georgia",
                "52606D"
        );

        XWPFParagraph divider = document.createParagraph();
        divider.setSpacingAfter(100);
        divider.setBorderBottom(Borders.SINGLE);
    }

    private void addTitle(
            XWPFDocument document,
            String text,
            ParagraphAlignment alignment,
            String font,
            int size,
            String color
    ) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setStyle("CVTitle");
        paragraph.setAlignment(alignment);
        paragraph.setSpacingAfter(40);
        paragraph.setKeepNext(true);

        XWPFRun run = paragraph.createRun();
        styleRun(run, font, size, true, color);
        run.setText(text);
    }

    private void addProfessionalTitle(
            XWPFDocument document,
            PersonalDetails details,
            ParagraphAlignment alignment,
            String font,
            String color
    ) {
        if (blank(details.professionalTitle())) {
            return;
        }

        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(alignment);
        paragraph.setSpacingAfter(50);
        paragraph.setKeepNext(true);

        XWPFRun run = paragraph.createRun();
        styleRun(run, font, 12, false, color);
        run.setText(details.professionalTitle());
    }

    private void addContactLine(
            XWPFDocument document,
            PersonalDetails details,
            ParagraphAlignment alignment,
            String font,
            String color
    ) {
        String contact = contactText(details);
        if (contact.isBlank()) {
            return;
        }

        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(alignment);
        paragraph.setSpacingAfter(130);
        paragraph.setKeepNext(true);

        XWPFRun run = paragraph.createRun();
        styleRun(run, font, 9, false, color);
        run.setText(contact);
    }

    private String contactText(PersonalDetails details) {
        return String.join("  |  ", contactDetails(details));
    }

    private List<String> contactDetails(PersonalDetails details) {
        List<String> contacts = new ArrayList<>();
        addIfPresent(contacts, details.email());
        addIfPresent(contacts, details.phone());
        addIfPresent(contacts, details.location());
        addIfPresent(contacts, details.linkedinUrl());
        addIfPresent(contacts, details.websiteUrl());
        addIfPresent(contacts, details.portfolioUrl());
        return contacts;
    }

    private void addOrderedSections(
            XWPFDocument document,
            CVData data,
            BigInteger bulletNumbering
    ) {

        Map<String, CVSection> optional = new LinkedHashMap<>();
        for (CVSection section : data.optionalSections()) {
            optional.put(section.id(), section);
        }

        Set<String> included = Set.copyOf(data.includedSectionIds());
        List<String> order = data.sectionOrder().isEmpty()
                ? CVSectionCatalog.defaultOrder(data.template())
                : data.sectionOrder();

        for (String id : order) {
            if (!included.contains(id)) {
                continue;
            }

            switch (id) {
                case CVSectionCatalog.SUMMARY ->
                        addTextSection(
                                document,
                                "Professional Summary",
                                data.summary(),
                                data.template(),
                                bulletNumbering
                        );
                case CVSectionCatalog.EXPERIENCE ->
                        addExperienceSection(
                                document,
                                data.experience(),
                                data.template(),
                                bulletNumbering
                        );
                case CVSectionCatalog.EDUCATION ->
                        addEducationSection(
                                document,
                                data.education(),
                                data.template(),
                                bulletNumbering
                        );
                case CVSectionCatalog.SKILLS ->
                        addSkillsSection(
                                document,
                                data.skills(),
                                data.template(),
                                bulletNumbering
                        );
                default -> {
                    CVSection section = optional.get(id);
                    if (section != null
                            && section.included()
                            && !blank(section.content())) {
                        addTextSection(
                                document,
                                section.title(),
                                section.content(),
                                data.template(),
                                bulletNumbering
                        );
                    }
                }
            }
        }
    }

    private void addTextSection(
            XWPFDocument document,
            String title,
            String content,
            CVTemplate template,
            BigInteger bulletNumbering
    ) {
        if (blank(content)) {
            return;
        }

        addSectionHeading(document, title, template);
        addMultiline(document, content, template, bulletNumbering);
    }

    private void addExperienceSection(
            XWPFDocument document,
            List<ExperienceEntry> entries,
            CVTemplate template,
            BigInteger bulletNumbering
    ) {
        List<ExperienceEntry> visible = entries.stream()
                .filter(this::hasContent)
                .toList();
        if (visible.isEmpty()) {
            return;
        }

        addSectionHeading(document, "Work Experience", template);
        for (ExperienceEntry entry : visible) {
            String heading = joinNonBlank(
                    entry.jobTitle(),
                    entry.organization()
            );
            addEntryHeading(document, heading, template);

            String dates = dateRange(
                    entry.startDate(),
                    entry.endDate(),
                    entry.current()
            );
            String metadata = joinNonBlank(
                    entry.employmentType(),
                    entry.location(),
                    dates
            );
            addMetadata(document, metadata, template);

            addMultiline(
                    document,
                    entry.responsibilities(),
                    template,
                    bulletNumbering
            );
            if (!blank(entry.achievements())) {
                addEntryHeading(document, "Achievements", template);
                addMultiline(
                        document,
                        entry.achievements(),
                        template,
                        bulletNumbering
                );
            }
        }
    }

    private void addEducationSection(
            XWPFDocument document,
            List<EducationEntry> entries,
            CVTemplate template,
            BigInteger bulletNumbering
    ) {
        List<EducationEntry> visible = entries.stream()
                .filter(this::hasContent)
                .toList();
        if (visible.isEmpty()) {
            return;
        }

        addSectionHeading(document, "Education", template);
        for (EducationEntry entry : visible) {
            addEntryHeading(
                    document,
                    joinNonBlank(entry.qualification(), entry.institution()),
                    template
            );

            String metadata = joinNonBlank(
                    entry.fieldOfStudy(),
                    entry.location(),
                    dateRange(
                            entry.startDate(),
                            entry.endDate(),
                            entry.currentlyStudying()
                    ),
                    entry.results()
            );
            addMetadata(document, metadata, template);
            addMultiline(
                    document,
                    entry.description(),
                    template,
                    bulletNumbering
            );
            if (!blank(entry.coursework())) {
                addEntryHeading(document, "Relevant Coursework", template);
                addMultiline(
                        document,
                        entry.coursework(),
                        template,
                        bulletNumbering
                );
            }
        }
    }

    private void addSkillsSection(
            XWPFDocument document,
            List<SkillEntry> skills,
            CVTemplate template,
            BigInteger bulletNumbering
    ) {
        Map<String, List<String>> byCategory = new LinkedHashMap<>();
        for (SkillEntry skill : skills) {
            if (blank(skill.name())) {
                continue;
            }
            String category = blank(skill.category())
                    ? "Skills" : skill.category();
            String value = blank(skill.proficiency())
                    ? skill.name()
                    : skill.name() + " - " + skill.proficiency();
            byCategory.computeIfAbsent(category, key -> new ArrayList<>())
                    .add(value);
        }
        if (byCategory.isEmpty()) {
            return;
        }

        addSectionHeading(document, "Skills", template);
        for (Map.Entry<String, List<String>> group : byCategory.entrySet()) {
            if (!"Skills".equals(group.getKey())) {
                addEntryHeading(document, group.getKey(), template);
            }
            for (String skill : group.getValue()) {
                addBullet(document, skill, template, bulletNumbering);
            }
        }
    }

    private void addSectionHeading(
            XWPFDocument document,
            String title,
            CVTemplate template
    ) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setStyle("CVHeading");
        paragraph.setSpacingBefore(template == CVTemplate.ATS_FRIENDLY
                ? 160 : 220);
        paragraph.setSpacingAfter(90);
        paragraph.setKeepNext(true);

        XWPFRun run = paragraph.createRun();
        String heading = template == CVTemplate.ATS_FRIENDLY
                || template == CVTemplate.PROFESSIONAL
                ? title.toUpperCase()
                : title;

        switch (template) {
            case PROFESSIONAL -> {
                styleRun(run, "Arial", 12, true, "243B53");
                paragraph.setBorderBottom(Borders.SINGLE);
            }
            case MODERN -> {
                styleRun(run, "Aptos", 13, true, "176B78");
                paragraph.setBorderBottom(Borders.SINGLE);
            }
            case ACADEMIC -> {
                styleRun(run, "Georgia", 13, true, "34495E");
                paragraph.setBorderBottom(Borders.SINGLE);
            }
            case ATS_FRIENDLY ->
                    styleRun(run, "Calibri", 11, true, "000000");
        }
        run.setText(heading);
    }

    private void addEntryHeading(
            XWPFDocument document,
            String text,
            CVTemplate template
    ) {
        if (blank(text)) {
            return;
        }
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setStyle("CVEntry");
        paragraph.setSpacingBefore(90);
        paragraph.setSpacingAfter(30);
        paragraph.setKeepNext(true);

        XWPFRun run = paragraph.createRun();
        String font = template == CVTemplate.ACADEMIC
                ? "Georgia" : template == CVTemplate.MODERN
                ? "Aptos" : template == CVTemplate.ATS_FRIENDLY
                ? "Calibri" : "Arial";
        String color = template == CVTemplate.ATS_FRIENDLY
                ? "000000" : template == CVTemplate.ACADEMIC
                ? "34495E" : "243B53";
        styleRun(run, font, 10, true, color);
        run.setText(text);
    }

    private void addMetadata(
            XWPFDocument document,
            String text,
            CVTemplate template
    ) {
        if (blank(text)) {
            return;
        }
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setSpacingAfter(50);
        paragraph.setKeepNext(true);

        XWPFRun run = paragraph.createRun();
        String font = template == CVTemplate.ACADEMIC
                ? "Georgia" : template == CVTemplate.MODERN
                ? "Aptos" : template == CVTemplate.ATS_FRIENDLY
                ? "Calibri" : "Arial";
        styleRun(run, font, 9, false, "52606D");
        if (template == CVTemplate.ACADEMIC) {
            run.setItalic(true);
        }
        run.setText(text);
    }

    private void addMultiline(
            XWPFDocument document,
            String text,
            CVTemplate template,
            BigInteger bulletNumbering
    ) {
        if (blank(text)) {
            return;
        }

        for (String originalLine : text.split("\\R")) {
            String line = originalLine.trim();
            if (line.isEmpty()) {
                continue;
            }

            if (isBullet(line)) {
                addBullet(
                        document,
                        line.substring(1).trim(),
                        template,
                        bulletNumbering
                );
            } else {
                XWPFParagraph paragraph = document.createParagraph();
                paragraph.setStyle("CVBody");
                paragraph.setSpacingAfter(50);
                paragraph.setSpacingBetween(1.05);
                XWPFRun run = paragraph.createRun();
                styleRun(run, fontFor(template), 10, false, "222222");
                run.setText(line);
            }
        }
    }

    private void addBullet(
            XWPFDocument document,
            String text,
            CVTemplate template,
            BigInteger bulletNumbering
    ) {
        if (blank(text)) {
            return;
        }

        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setStyle("CVBody");
        paragraph.setNumID(bulletNumbering);
        paragraph.setSpacingAfter(35);
        paragraph.setSpacingBetween(1.05);

        XWPFRun run = paragraph.createRun();
        styleRun(run, fontFor(template), 10, false, "222222");
        run.setText(text);
    }

    private String fontFor(CVTemplate template) {
        return switch (template) {
            case PROFESSIONAL -> "Arial";
            case MODERN -> "Aptos";
            case ATS_FRIENDLY -> "Calibri";
            case ACADEMIC -> "Georgia";
        };
    }

    private void styleRun(
            XWPFRun run,
            String font,
            int size,
            boolean bold,
            String color
    ) {
        run.setFontFamily(font);
        run.setFontSize(size);
        run.setBold(bold);
        run.setColor(color);
    }

    private boolean isBullet(String line) {
        return line.startsWith("- ")
                || line.startsWith("* ")
                || line.startsWith("\u2022 ");
    }

    private boolean hasContent(ExperienceEntry entry) {
        return !blank(entry.jobTitle())
                || !blank(entry.organization())
                || !blank(entry.responsibilities())
                || !blank(entry.achievements());
    }

    private boolean hasContent(EducationEntry entry) {
        return !blank(entry.qualification())
                || !blank(entry.institution())
                || !blank(entry.description())
                || !blank(entry.coursework());
    }

    private String dateRange(
            LocalDate start,
            LocalDate end,
            boolean ongoing
    ) {
        String from = start == null ? "" : DATE_FORMAT.format(start);
        String to = ongoing
                ? "Present"
                : end == null ? "" : DATE_FORMAT.format(end);
        return joinNonBlank(from, to);
    }

    private String joinNonBlank(String... parts) {
        List<String> values = new ArrayList<>();
        for (String part : parts) {
            if (!blank(part)) {
                values.add(part.trim());
            }
        }
        return String.join(" | ", values);
    }

    private void addIfPresent(List<String> values, String value) {
        if (!blank(value)) {
            values.add(value.trim());
        }
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
