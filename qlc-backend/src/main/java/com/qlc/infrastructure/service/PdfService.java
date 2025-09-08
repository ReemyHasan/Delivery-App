package com.qlc.infrastructure.service;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.qlc.modules.packet.dto.response.PackageDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import static com.qlc.general.utils.PublicFunctions.*;

@Service
@RequiredArgsConstructor
public class PdfService {


    @Value("${pdf.fonts.arabic}")
    private String arabicFont;

    private final BarcodeGenerator barcodeGenerator;

    private String localizeText(String text, Locale locale) {
        return locale.getLanguage().equals("ar") ? reshapeArabic(safeString(text)) : safeString(text);
    }
    public byte[] createPackageBillPdf(PackageDTO data, Locale locale, boolean isApproved) {
        try {
            // Load template
            InputStream templateStream = getClass().getResourceAsStream("/templates/package-bill.html");
            String template = StreamUtils.copyToString(templateStream, StandardCharsets.UTF_8);

            // Localization & direction
            String direction = locale.getLanguage().equals("ar") ? "rtl" : "ltr";
            String align = locale.getLanguage().equals("ar") ? "right" : "left";

            // Actual or estimated price
            String price = isApproved
                    ? safeString(data.getActualFee())
                    : safeString(data.getEstimatedFee());

            String barcodeBase64 = barcodeGenerator.generateBarcodeBase64(data.getTrackingNumber());


            // Fill placeholders
            template = template
                    .replace("${lang}", locale.getLanguage())
                    .replace("${direction}", direction)
                    .replace("${align}", align)
                    .replace("${title}", localizeText(getMessage("details_receipt"), locale))
                    .replace("${senderLabel}", localizeText(getMessage("sender_name"), locale))
                    .replace("${senderName}", localizeText(data.getSenderFullName(), locale))
                    .replace("${senderPhoneLabel}", localizeText(getMessage("phone"), locale))
                    .replace("${senderPhone}", localizeText(data.getSenderMobile(), locale))
                    .replace("${senderAddressLabel}", localizeText(getMessage("address"), locale))
                    .replace("${senderAddress}", localizeText(data.getSenderAddress(), locale))
                    .replace("${receiverLabel}", localizeText(getMessage("receiver_name"), locale))
                    .replace("${receiverName}", localizeText(data.getReceiverFullName(), locale))
                    .replace("${receiverPhoneLabel}", localizeText(getMessage("phone"), locale))
                    .replace("${receiverPhone}", localizeText(data.getReceiverMobile(), locale))
                    .replace("${receiverAddressLabel}", localizeText(getMessage("address"), locale))
                    .replace("${receiverAddress}", localizeText(data.getReceiverAddress(), locale))
                    .replace("${priceLabel}", localizeText(getMessage("price"), locale))
                    .replace("${price}", price)
                    .replace("${trackingLabel}", localizeText(getMessage("track_id"), locale))
                    .replace("${tracking}", localizeText(data.getTrackingNumber(), locale))
                    .replace("${statusLabel}", localizeText(getMessage("status"), locale))
                    .replace("${status}", localizeText(data.getDeliveryStatus(), locale))
                    .replace("${barcodeImage}", barcodeBase64);


            // Generate PDF
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(template, null);
            builder.toStream(out);


            if(locale.getLanguage().equals("ar")) {
                builder.useFont(new File(arabicFont), "Noto Arabic");

                template = template.replace("${fontFamily}", "Noto Arabic");
            } else {

                template = template.replace("${fontFamily}", "DejaVu Sans");
            }
            builder.withHtmlContent(template, null);


            builder.run();

            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF", e);
        }
    }


}
