package com.synapx.claims.util;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

public class FnolGenerator {

    @Test
    public void generateFnolDocuments() throws IOException {
        Path outputDir = Paths.get("sample-fnol");
        if (!Files.exists(outputDir)) {
            Files.createDirectories(outputDir);
        }

        List<FnolScenario> scenarios = Arrays.asList(
                new FnolScenario(
                        "fnol-rearend-collision",
                        """
                                FIRST NOTICE OF LOSS - AUTOMOBILE CLAIM

                                Date of Incident: 2026-02-01
                                Time of Incident: 08:30 AM
                                Location: I-95 Southbound, near Exit 42, Miami, FL

                                Policyholder: John Doe
                                Policy Number: AUTO-987654321

                                Vehicle: 2023 Toyota Camry (Silver)
                                VIN: 4T1B11HK8JU987654

                                Description of Incident:
                                I was driving southbound on I-95 in stop-and-go traffic. I came to a complete stop due to traffic ahead. The vehicle behind me, a black Ford F-150, failed to stop and rear-ended my vehicle. The impact pushed me slightly into the car ahead, but there was no damage to that car.

                                Damage:
                                Rear bumper is completely crushed. Trunk lid is bent and won't open. Tail lights are broken. Estimated damage looks significant, probably around $4,500.

                                Injuries:
                                I have a sore neck and some back pain. I will be visiting urgent care later today.

                                Police Report: Still waiting for the officer to file it. Case #26-00123.

                                Contact Info:
                                Phone: 555-0199
                                Email: john.doe@email.com
                                """),
                new FnolScenario(
                        "fnol-home-water-damage",
                        """
                                Homeowners Insurance Claim - First Notice of Loss

                                Policyholder: Sarah Jenkins
                                Policy Number: HOME-456789012
                                Property Address: 123 Maple Avenue, Springfield, IL 62704

                                Incident Date: 2026-02-07
                                Incident Time: Approximately 6:00 PM

                                Description:
                                I returned home from work to find water covering a large portion of the hardwood floor in the kitchen and dining area. The source appears to be a burst supply line under the kitchen sink. The water was running for an unknown amount of time, likely several hours.

                                Damage:
                                - Hardwood flooring in kitchen and dining room is cupped and warped.
                                - Kitchen cabinets (base units) are waterlogged.
                                - Drywall behind the sink is wet and soft.
                                - Some area rugs are soaked.

                                Estimated Repair Cost:
                                Initial contractor estimate is around $12,000 for drying, mitigation, and repairs.

                                Mitigation:
                                I have shut off the main water supply and called a plumber to fix the leak. a restoration company is on their way to start water extraction.

                                Contact:
                                Mobile: 555-0288
                                """),
                new FnolScenario(
                        "fnol-theft-personal-property",
                        """
                                THEFT CLAIM REPORT

                                Policy Information:
                                Name: Michael Chen
                                Policy: RENT-123456789

                                Date of Loss: 2026-02-05
                                Time: Between 7:00 PM and 9:00 PM
                                Location: Gym Parking Lot, 45 Fitness Blvd, Austin, TX

                                Incident Details:
                                I went to the gym for a workout. When I returned to my car, I noticed the passenger side window was smashed. My gym bag, which I had left on the floorboard under a jacket, was missing.

                                Items Stolen:
                                1. MacBook Pro 14-inch (2025 model) - Serial #C02XYZ123 - Value: $2,000
                                2. iPad Air (5th Gen) - Value: $600
                                3. Sony Noise Cancelling Headphones - Value: $350
                                4. Leather Messenger Bag - Value: $200

                                Total Estimated Loss: $3,150

                                Police Report:
                                Filed with Austin PD. Report number 2026-556677.

                                Contact:
                                Email: m.chen88@example.com
                                Phone: 555-0377
                                """));

        for (FnolScenario scenario : scenarios) {
            // Write Text File
            Path txtPath = outputDir.resolve(scenario.filename + ".txt");
            Files.writeString(txtPath, scenario.content);
            System.out.println("Generated: " + txtPath);

            // Write PDF File
            createPdf(outputDir.resolve(scenario.filename + ".pdf").toFile(), scenario.content);
        }
    }

    private void createPdf(File dest, String content) throws IOException {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage();
            doc.addPage(page);

            try (PDPageContentStream contents = new PDPageContentStream(doc, page)) {
                contents.beginText();
                contents.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                contents.newLineAtOffset(50, 700);
                contents.setLeading(14.5f);

                String[] lines = content.split("\n");
                for (String line : lines) {
                    // Basic handling for long lines might be needed, but for sample data we keep it
                    // simple
                    // Assume lines fit or let them clip for this quick generation
                    contents.showText(sanitize(line));
                    contents.newLine();
                }

                contents.endText();
            }
            doc.save(dest);
            System.out.println("Generated: " + dest.toPath());
        }
    }

    // PDFBox requires standard fonts to only have WinAnsi characters.
    private String sanitize(String s) {
        return s.replaceAll("[^\\x00-\\x7F]", "");
    }

    private static class FnolScenario {
        String filename;
        String content;

        FnolScenario(String filename, String content) {
            this.filename = filename;
            this.content = content;
        }
    }
}
