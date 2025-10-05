package com.employee.infrastructure.service;

import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.employee.infrastructure.service.MediaService;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.EnumMap;
import java.util.UUID;

import static com.employee.general.utils.PublicFunctions.getMessage;

@Service
public class BarcodeGenerator {



    private static final String DEFAULT_IMAGE_FORMAT = ".png";
    private final MediaService mediaService;

    public BarcodeGenerator(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    public static byte[] generateBarcode(String text) throws IOException, WriterException {
        var height = 145;
        var width = 330;
        EnumMap<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        MultiFormatWriter writer = new MultiFormatWriter();

        BitMatrix bitMatrix = writer.encode(text, BarcodeFormat.CODE_128, width, height, hints); // TO DO use CODE 128 in future if needed


        if (".svg".equalsIgnoreCase(DEFAULT_IMAGE_FORMAT)) {
            // ✅ Generate SVG string and return bytes
            String svg = MatrixToSvgWriter.toSvg(bitMatrix, 1);
            return svg.getBytes(StandardCharsets.UTF_8);
        } else {
            // ✅ Default: generate PNG (bitmap)

            Color barcodeColor = new Color(42, 92, 170);
            Color backgroundColor = Color.WHITE;

            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    image.setRGB(x, y, bitMatrix.get(x, y) ? barcodeColor.getRGB() : backgroundColor.getRGB());
                }
            }
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(image, "png", outputStream);
            return outputStream.toByteArray();
        }
    }


     static String decodeBarcode(MultipartFile file) throws IOException, NotFoundException {
        BufferedImage bufferedImage = ImageIO.read(file.getInputStream());

        LuminanceSource source = new BufferedImageLuminanceSource(bufferedImage);
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));

        Result result = new MultiFormatReader().decode(bitmap);
        return result.getText();
    }

    public String calculateCheckDigit(String code12) {
        int sum = 0;
        for (int i = 0; i < 12; i++) {
            int digit = code12.charAt(i) - '0';
            sum += (i % 2 == 0) ? digit : digit * 3;
        }
        int mod = sum % 10;
        return mod == 0 ? "0" : String.valueOf(10 - mod);
    }


//    public String generateTrackingNumber() {
//        return UUID.randomUUID().toString().replace("-", "").substring(0, 24).toUpperCase();
////        String base = String.format("%012d", new Random().nextInt(1_000_000_000));
////        String checkDigit = calculateCheckDigit(base);
////        return base + checkDigit;
//    }

    public String generateTrackingNumber(String prefix) {
        // Generate random part
        String randomPart = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();

        // Concatenate warehouse code + random part
        return prefix + randomPart;
    }

    public String generateBarcodeImage(String trackingNumber) throws BadRequestException {
        try {
            byte[] barcodeBytes = generateBarcode(trackingNumber);
            return mediaService.writeImageFromBytes("barcodes", trackingNumber, barcodeBytes, DEFAULT_IMAGE_FORMAT);
        } catch (Exception e) {
            throw new BadRequestException(getMessage("failed_generate_barcode_image"));
        }
    }

    public String generateBarcodeBase64(String text) throws BadRequestException {
        try {
            byte[] barcodeBytes = generateBarcode(text);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(barcodeBytes);
        } catch (Exception e) {
            throw new BadRequestException(getMessage("failed_generate_barcode_image"));
        }
    }
}
