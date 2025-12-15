package Hms.utility;

import java.io.IOException;
import java.time.format.DateTimeFormatter;

import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.PDPageContentStream;

public class BillPdfGenerator {

    private static final DateTimeFormatter F = DateTimeFormatter.ISO_LOCAL_DATE;

    public static void generateBill(
            Patient p,
            long stayDays,
            double totalAmount
    ) throws IOException {

        PDDocument document = new PDDocument();
        PDPage page = new PDPage();
        document.addPage(page);

        PDPageContentStream content = new PDPageContentStream(document, page);

        content.beginText();
        content.setFont(PDType1Font.COURIER, 12); // ✅ fixed-width font
        content.setLeading(16f);
        content.newLineAtOffset(50, 750);

        content.showText("----------------------------------------");
        content.newLine();
        content.showText("             HOSPITAL BILL");
        content.newLine();
        content.showText("----------------------------------------");
        content.newLine();

        content.showText(String.format("Patient ID       : %s", p.getPatientId()));
        content.newLine();
        content.showText(String.format("Name             : %s", p.getName()));
        content.newLine();
        content.showText(String.format("Age              : %d", p.getAge()));
        content.newLine();
        content.showText(String.format("Gender           : %s", p.getGender()));
        content.newLine();
        content.showText(String.format("Ward             : %s", p.getWardName()));
        content.newLine();
        content.showText(String.format("Disease          : %s", p.getDisease()));
        content.newLine();
        content.showText(String.format("Doctor Assigned  : %s", p.getDoctorAssigned()));
        content.newLine();

        content.showText("----------------------------------------");
        content.newLine();
        content.showText(String.format("Admission Date   : %s", p.getAdmissionDate().format(F)));
        content.newLine();
        content.showText(String.format("Discharge Date   : %s",
                p.getDischargeDate() == null ? "N/A" : p.getDischargeDate().format(F)));
        content.newLine();
        content.showText(String.format("Total Stay Days  : %d", stayDays));
        content.newLine();

        content.showText("----------------------------------------");
        content.newLine();
        content.showText(String.format("TOTAL BILL AMOUNT: Rs. %.2f", totalAmount));

        content.newLine();
        content.showText("----------------------------------------");
        content.newLine();
        content.showText("      Thank you. Get well soon!");
        content.newLine();
        content.showText("----------------------------------------");

        content.endText();
        content.close();

        document.save("Bill_" + p.getPatientId() + ".pdf");
        document.close();
    }
}
