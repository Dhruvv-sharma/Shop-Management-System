package com.shop.management.utils;

import com.shop.management.database.DBHelper;
import com.shop.management.models.Product;
import com.shop.management.models.ShopInfo;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

public class BillGenerator {

    private static String safe(String s) {
        return (s == null) ? "" : s;
    }

    // ⭐ NOW ACCEPTS CUSTOMER NAME
    public static String generateInvoicePDF(
        int billNo,
        Map<Product, Integer> cart,
        double totalAmount,
        String customerName
)
 {

        try (PDDocument document = new PDDocument()) {

            PDPage page = new PDPage();
            document.addPage(page);

            PDPageContentStream cs = new PDPageContentStream(document, page);

            PDType1Font FONT_BOLD = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDType1Font FONT_REGULAR = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDType1Font FONT_ITALIC = new PDType1Font(Standard14Fonts.FontName.HELVETICA_OBLIQUE);

            ShopInfo info = DBHelper.getShopInfo();

            int y = 750;

            /* ============================
                MAIN HEADER
               ============================ */
            String shopName = safe(info.getShopName());
            if (shopName.isBlank()) shopName = "SHOP INVOICE";

            cs.setFont(FONT_BOLD, 24);
            cs.beginText();
            cs.newLineAtOffset(180, y);
            cs.showText(shopName);
            cs.endText();

            y -= 20;
            cs.moveTo(50, y);
            cs.lineTo(550, y);
            cs.stroke();
            y -= 30;

            /* ============================
                INVOICE DETAILS
               ============================ */
            cs.setFont(FONT_REGULAR, 12);

            cs.beginText();
            cs.newLineAtOffset(50, y);
            cs.showText("Invoice No : INV-" + billNo);
            cs.endText();

            cs.beginText();
            cs.newLineAtOffset(350, y);
            cs.showText("Date : " + new SimpleDateFormat("dd-MM-yyyy  HH:mm").format(new Date()));
            cs.endText();

            y -= 20;

            // ⭐ Customer Name
            cs.beginText();
            cs.newLineAtOffset(50, y);
            cs.showText("Customer : " + safe(customerName));
            cs.endText();

            y -= 30;

            /* ============================
                TABLE HEADER
               ============================ */
            cs.setFont(FONT_BOLD, 12);

            cs.beginText(); cs.newLineAtOffset(50, y); cs.showText("Item"); cs.endText();
            cs.beginText(); cs.newLineAtOffset(250, y); cs.showText("Qty"); cs.endText();
            cs.beginText(); cs.newLineAtOffset(330, y); cs.showText("Price"); cs.endText();
            cs.beginText(); cs.newLineAtOffset(430, y); cs.showText("Total"); cs.endText();

            y -= 15;
            cs.moveTo(50, y);
            cs.lineTo(550, y);
            cs.stroke();
            y -= 20;

            cs.setFont(FONT_REGULAR, 12);

            /* ============================
                TABLE ROWS
               ============================ */
            for (Map.Entry<Product, Integer> entry : cart.entrySet()) {

                Product p = entry.getKey();
                int qty = entry.getValue();
                double price = p.getPrice();
                double lineTotal = qty * price;

                cs.beginText(); cs.newLineAtOffset(50, y); cs.showText(safe(p.getName())); cs.endText();
                cs.beginText(); cs.newLineAtOffset(250, y); cs.showText(String.valueOf(qty)); cs.endText();
                cs.beginText(); cs.newLineAtOffset(330, y); cs.showText(String.format("%.2f", price)); cs.endText();
                cs.beginText(); cs.newLineAtOffset(430, y); cs.showText(String.format("%.2f", lineTotal)); cs.endText();

                y -= 20;
            }

            y -= 20;

            /* ============================
                GRAND TOTAL
               ============================ */
            cs.moveTo(300, y);
            cs.lineTo(550, y);
            cs.stroke();

            y -= 25;

            cs.setFont(FONT_BOLD, 16);
            cs.beginText();
            cs.newLineAtOffset(350, y);
            cs.showText("Grand Total: Rs " + String.format("%.2f", totalAmount));
            cs.endText();

            y -= 40;

            /* ============================
                FOOTER
               ============================ */
            cs.setFont(FONT_ITALIC, 11);
            cs.beginText();
            cs.newLineAtOffset(50, y);
            cs.showText("Thank you, " + safe(customerName) + "! Visit again.");
            cs.endText();

            cs.close();

            /* ============================
                SAVE FILE
               ============================ */
            File dir = new File("bills");
            if (!dir.exists()) dir.mkdirs();

            String path = "bills/Invoice_" + billNo + ".pdf";
            document.save(path);

            return path;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
