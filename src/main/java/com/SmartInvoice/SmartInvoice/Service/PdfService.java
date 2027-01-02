package com.SmartInvoice.SmartInvoice.Service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class PdfService {
    public String BytePdfToDocument(MultipartFile file) throws IOException {
         byte[] pdfInBytes = file.getBytes();

         try(PDDocument document = Loader.loadPDF(pdfInBytes)){
             PDFTextStripper pdfTextStripper = new PDFTextStripper();
             return pdfTextStripper.getText(document);
         }

    }

}
