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
import java.util.Map;

import static com.qlc.general.utils.PublicFunctions.*;

@Service
@RequiredArgsConstructor
public class PdfService {


    @Value("${pdf.fonts.arabic}")
    private String arabicFont;

    private final BarcodeGenerator barcodeGenerator;

    private boolean containsArabic(String text) {
        return text != null && text.matches(".*[\\u0600-\\u06FF]+.*");
    }

    private String fixMixedLanguageText(String text) {
        if (text == null || text.isEmpty()) return "";

        StringBuilder result = new StringBuilder();
        String[] words = text.split(" ");

        for (String word : words) {
            String cleanWord = word.replaceAll("[^\\p{L}\\p{N}]", "");
            if (cleanWord.matches(".*[\\u0600-\\u06FF]+.*")) {
                result.append(reshapeArabic(word)).append(" ");
            } else {
                result.append(word).append(" ");
            }
        }
        return result.toString().trim();
    }

    private String localizeText(String text, Locale locale) {
        String safe = safeString(text);
        if (locale.getLanguage().equals("ar")) {
            return reshapeArabic(safe);
        }
        return fixMixedLanguageText(safe);
    }


    public byte[] generatePdf(String templateFileName, Map<String, String> data, Locale locale) {
        try {
            InputStream templateStream = getClass().getResourceAsStream("/templates/"+templateFileName);

            String template = StreamUtils.copyToString(templateStream, StandardCharsets.UTF_8);

            for (Map.Entry<String, String> entry : data.entrySet()) {
                String value = localizeText(entry.getValue(), locale);
                template = template.replace("${" + entry.getKey() + "}", value);
            }

            String direction = locale.getLanguage().equals("ar") ? "rtl" : "ltr";
            String align = locale.getLanguage().equals("ar") ? "right" : "left";

            template = template.replace("${direction}", direction)
                    .replace("${align}", align)
                    .replace("${lang}", locale.getLanguage());

            template = template.replace("${fontFamily}", "Noto Arabic");


            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.toStream(out);

            builder.useFont(new File(arabicFont), "Noto Arabic");


            builder.withHtmlContent(template, null);
            builder.run();

            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF", e);
        }
    }
}
