package com.jobpilot.parser;

import com.jobpilot.exception.ApiException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;

/** Extracts plain text from PDF (Apache PDFBox) and DOCX (Apache POI) files. */
@Component
public class ResumeFileReader {
    private static final int MAX_PAGES = 20;
    private static final int MAX_CHARS = 200_000;

    public String readPdf(byte[] data) {
        try (PDDocument doc = Loader.loadPDF(data)) {
            if (doc.isEncrypted()) throw ApiException.badRequest("Password-protected PDFs are not supported");
            if (doc.getNumberOfPages() > MAX_PAGES) throw ApiException.badRequest("PDF has too many pages for a resume");
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            return cap(stripper.getText(doc));
        } catch (IOException e) {
            throw ApiException.badRequest("This PDF could not be read. Is the file damaged?");
        }
    }

    public String readDocx(byte[] data) {
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(data));
             XWPFWordExtractor extractor = new XWPFWordExtractor(doc)) {
            return cap(extractor.getText());
        } catch (IOException | RuntimeException e) {
            if (e instanceof ApiException) throw (ApiException) e;
            throw ApiException.badRequest("This DOCX could not be read. Is the file damaged?");
        }
    }

    private static String cap(String text) {
        if (text == null) return "";
        return text.length() > MAX_CHARS ? text.substring(0, MAX_CHARS) : text;
    }
}
