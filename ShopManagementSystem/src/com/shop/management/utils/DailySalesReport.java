package com.shop.management.utils;

import java.util.List;
import java.util.Map;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

public class DailySalesReport {

    private static String safe(Object o) {
        return (o == null) ? "" : o.toString();
    }

    public static String generateDailyReport(String date, List<Map<String, Object>> data) {

        try (PDDocument doc = new PDDocument()) {

            PDPage page = new PDPage();
            doc.addPage(page);

            PDPageContentStream cs = new PDPageContentStream(doc, page);

            PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDType1Font regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

            int y = 750;

            // -----------------------------
            // REPORT TITLE
            // -----------------------------
            cs.beginText();
            cs.setFont(bold, 24);
            cs.newLineAtOffset(180, y);
            cs.showText("Daily Sales Report");
            cs.endText();

            y -= 40;

            // -----------------------------
            // DATE
            // -----------------------------
            cs.beginText();
            cs.setFont(regular, 14);
            cs.newLineAtOffset(50, y);
            cs.showText("Date: " + date);
            cs.endText();

            y -= 30;

            int lastSaleId = -1;

            // -----------------------------
            // LOOP THROUGH SALES DATA
            // -----------------------------
            for (Map<String, Object> row : data) {

                int saleId = Integer.parseInt(safe(row.get("sale_id")));

                // IF NEW SALE → PRINT HEADER
                if (saleId != lastSaleId) {

                    y -= 20;

                    cs.beginText();
                    cs.setFont(bold, 16);
                    cs.newLineAtOffset(50, y);
                    cs.showText("Sale ID: " + saleId);
                    cs.endText();

                    y -= 18;

                    cs.beginText();
                    cs.setFont(regular, 12);
                    cs.newLineAtOffset(50, y);
                    cs.showText("Customer: " + safe(row.get("customer")));
                    cs.endText();

                    y -= 18;

                    cs.beginText();
                    cs.setFont(regular, 12);
                    cs.newLineAtOffset(50, y);
                    cs.showText("Time: " + safe(row.get("date")));
                    cs.endText();

                    y -= 20;

                    // Table Header
                    cs.beginText();
                    cs.setFont(bold, 12);
                    cs.newLineAtOffset(50, y);
                    cs.showText("Product               Qty       Price       Total");
                    cs.endText();

                    y -= 15;

                    lastSaleId = saleId;
                }

                // -----------------------------
                // PRODUCT LINE
                // -----------------------------
                String product = safe(row.get("product_name"));
                int qty = Integer.parseInt(safe(row.get("quantity")));
                double price = Double.parseDouble(safe(row.get("price")));
                double lineTotal = qty * price;

                cs.beginText();
                cs.setFont(regular, 12);
                cs.newLineAtOffset(50, y);
                cs.showText(product + "    " + qty + "       " + price + "        " + lineTotal);
                cs.endText();

                y -= 15;
            }

            cs.close();

           String timestamp = new java.text.SimpleDateFormat("HH-mm-ss").format(new java.util.Date());
String path = "bills/DailyReport_" + date + "_" + timestamp + ".pdf";

            doc.save(path);

            return path;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}
