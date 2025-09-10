package com.qlc.infrastructure.service;



import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.qlc.general.exception.CustomException;
import com.qlc.modules.packet.dto.response.PackageDTO;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.helper.W3CDom;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import static com.qlc.general.utils.PublicFunctions.*;

@Service
@RequiredArgsConstructor
public class PdfService {


    @Value("${pdf.fonts.arabic}")
    private String arabicFont;

    private final BarcodeGenerator barcodeGenerator;

    private String localizeText(String text, Locale locale) {
        String safe = safeString(text);
        boolean reshapeToArabic = locale.getLanguage().equals("ar");
        return reshapeToArabic ? reshapeArabic(safe) : safe;
    }

    private byte[] generatePdfFromTemplate(String templatePath, Map<String, Object> dataModel, Locale locale) {
        try {
            // Load template
            InputStream templateStream = getClass().getResourceAsStream(templatePath);
            String template = StreamUtils.copyToString(templateStream, StandardCharsets.UTF_8);

            // Process template with data
            template = processTemplate(template, dataModel, locale);

//            Files.writeString(Paths.get("debug.html"), template, StandardCharsets.UTF_8);


            // Generate PDF
            return renderPdf(template, locale);
        } catch (Exception e) {
            throw new CustomException(getMessage("error.generating_pdf"));
        }
    }

    private String processTemplate(String template, Map<String, Object> dataModel, Locale locale) {
        // Localization & direction
        String direction = locale.getLanguage().equals("ar") ? "rtl" : "ltr";
        String align = locale.getLanguage().equals("ar") ? "right" : "left";

        dataModel.put("lang", locale.getLanguage());
        dataModel.put("direction", direction);
        dataModel.put("align", align);

        if (locale.getLanguage().equals("ar")) {
            dataModel.put("fontFamily", "Noto Arabic");
        } else {
            dataModel.put("fontFamily", "DejaVu Sans");
        }

        // Replace placeholders
        for (Map.Entry<String, Object> entry : dataModel.entrySet()) {
            template = template.replace("${" + entry.getKey() + "}", safeString(entry.getValue()));
        }

        return template;
    }


    private byte[] renderPdf(String htmlContent, Locale locale) throws Exception {

        Document jsoupDoc = Jsoup.parse(htmlContent, "UTF-8");
        jsoupDoc.outputSettings().syntax(Document.OutputSettings.Syntax.xml);
        org.w3c.dom.Document w3cDoc = new W3CDom().fromJsoup(jsoupDoc);

//        System.out.println("Jsoup HTML:\n" + jsoupDoc.outerHtml());

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();

            // Attach W3C Document
            builder.withW3cDocument(w3cDoc, null);

            // Add Arabic font
            builder.useFont(new File(arabicFont), "Noto Arabic");

            // Output to byte array
            builder.toStream(out);

            // Run the PDF generation
            builder.run();

            return out.toByteArray();
        }
    }

    public byte[] createPackageBillPdf(PackageDTO data, Locale locale, boolean isApproved) {
        try {
            Map<String, Object> dataModel = new HashMap<>();

            // Add all the data needed for package bill
            dataModel.put("title", localizeText(getMessage("details_receipt"), locale));
            dataModel.put("senderLabel", localizeText(getMessage("sender_name"), locale));
            dataModel.put("senderName", localizeText(data.getSenderFullName(), locale));
            dataModel.put("senderPhoneLabel", localizeText(getMessage("phone"), locale));
            dataModel.put("senderPhone", localizeText(data.getSenderMobile(), locale));
            dataModel.put("senderAddressLabel", localizeText(getMessage("address"), locale));
            dataModel.put("senderAddress", localizeText(data.getSenderAddress(), locale));
            dataModel.put("receiverLabel", localizeText(getMessage("receiver_name"), locale));
            dataModel.put("receiverName", localizeText(data.getReceiverFullName(), locale));
            dataModel.put("receiverPhoneLabel", localizeText(getMessage("phone"), locale));
            dataModel.put("receiverPhone", localizeText(data.getReceiverMobile(), locale));
            dataModel.put("receiverAddressLabel", localizeText(getMessage("address"), locale));
            dataModel.put("receiverAddress", localizeText(data.getReceiverAddress(), locale));
            dataModel.put("priceLabel", localizeText(getMessage("price"), locale));
            dataModel.put("price", isApproved ? safeString(data.getActualFee()) : safeString(data.getEstimatedFee()));
            dataModel.put("trackingLabel", localizeText(getMessage("track_id"), locale));
            dataModel.put("tracking", localizeText(data.getTrackingNumber(), locale));
            dataModel.put("statusLabel", localizeText(getMessage("status"), locale));
            dataModel.put("status", localizeText(data.getDeliveryStatus(), locale));
            dataModel.put("barcodeImage", barcodeGenerator.generateBarcodeBase64(data.getTrackingNumber()));

            return generatePdfFromTemplate("/templates/package-bill.html", dataModel, locale);
        }
        catch (Exception e) {
            throw new CustomException(getMessage("error.generating_pdf"));
        }
    }


}
