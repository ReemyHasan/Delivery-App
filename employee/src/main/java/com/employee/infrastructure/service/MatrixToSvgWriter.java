package com.employee.infrastructure.service;

import com.google.zxing.common.BitMatrix;

public class MatrixToSvgWriter {

    public static String toSvg(BitMatrix matrix, int scale) {
        int width = matrix.getWidth();
        int height = matrix.getHeight();

        int svgWidth = width * scale;
        int svgHeight = height * scale;

        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<svg xmlns=\"http://www.w3.org/2000/svg\" ")
                .append("width=\"").append(width).append("\" ")
                .append("height=\"").append(height).append("\" ")
                .append("shape-rendering=\"crispEdges\">\n");
        sb.append("<rect width=\"100%\" height=\"100%\" fill=\"white\"/>\n");

        sb.append("<g fill=\"black\">\n");
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (matrix.get(x, y)) {
                    sb.append("<rect x=\"").append(x * scale)
                            .append("\" y=\"").append(y * scale)
                            .append("\" width=\"").append(scale)
                            .append("\" height=\"").append(scale)
                            .append("\"/>\n");

                }
            }
        }
        sb.append("</g>\n");
        sb.append("</svg>\n");

        return sb.toString();
    }
}