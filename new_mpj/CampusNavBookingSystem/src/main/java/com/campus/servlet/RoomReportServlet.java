package com.campus.servlet;

import com.campus.dao.BookingDAO;
import com.campus.dao.FacilityDAO;
import com.campus.dao.TimeSlotDAO;
import com.campus.model.Facility;
import com.campus.model.Role;
import com.campus.model.TimeSlot;
import com.campus.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RoomReportServlet extends HttpServlet {
    private final FacilityDAO facilityDAO = new FacilityDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final TimeSlotDAO timeSlotDAO = new TimeSlotDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user.getRole() != Role.ADMIN) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Only admin can download room reports.");
            return;
        }

        try {
            String type = "unavailable".equalsIgnoreCase(request.getParameter("type")) ? "unavailable" : "available";
            LocalDate date = parseDate(request.getParameter("date"));
            int slotId = parseSlot(request.getParameter("slotId"));
            List<Facility> rooms = roomsForReport(type, date, slotId);
            String slotName = slotId <= 0 ? "All slots" : timeSlotDAO.findLabelById(slotId);
            byte[] pdf = buildPdf(type, date, slotName, rooms);

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + type + "-rooms-report.pdf\"");
            response.setContentLength(pdf.length);
            response.getOutputStream().write(pdf);
        } catch (Exception e) {
            throw new ServletException("Unable to generate room report", e);
        }
    }

    private List<Facility> roomsForReport(String type, LocalDate date, int slotId) throws Exception {
        List<Facility> allRooms = facilityDAO.findBookableFacilities();
        Map<Integer, Integer> usedCapacity = bookingDAO.findUsedCapacityByFacility(date, slotId);
        List<Facility> result = new ArrayList<>();
        for (Facility room : allRooms) {
            int used = usedCapacity.getOrDefault(room.getFacilityId(), 0);
            boolean unavailable = used >= room.getCapacity();
            room.setAvailableCapacity(Math.max(0, room.getCapacity() - used));
            if (("available".equals(type) && !unavailable) || ("unavailable".equals(type) && unavailable)) {
                result.add(room);
            }
        }
        return result;
    }

    private byte[] buildPdf(String type, LocalDate date, String slotName, List<Facility> rooms) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(capitalize(type) + " Rooms Report");
        lines.add("Date: " + date + " | Slot: " + slotName);
        lines.add("Total rooms: " + rooms.size());
        lines.add("");
        for (Facility room : rooms) {
            lines.add(room.getName() + " | " + room.getType() + " | " + room.getBuilding()
                    + " | Capacity: " + room.getCapacity() + " | Available: " + room.getAvailableCapacity());
        }
        if (rooms.isEmpty()) {
            lines.add("No rooms found for this report.");
        }
        return minimalPdf(lines);
    }

    private byte[] minimalPdf(List<String> lines) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        write(output, "%PDF-1.4\n");
        offsets.add(output.size());
        write(output, "1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n");
        offsets.add(output.size());
        write(output, "2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n");
        offsets.add(output.size());
        write(output, "3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >> endobj\n");
        offsets.add(output.size());
        write(output, "4 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n");

        StringBuilder content = new StringBuilder();
        content.append("BT /F1 12 Tf 50 750 Td 14 TL ");
        int written = 0;
        for (String line : lines) {
            if (written >= 45) {
                break;
            }
            content.append("(").append(escapePdf(line)).append(") Tj T* ");
            written++;
        }
        content.append("ET");

        byte[] contentBytes = content.toString().getBytes(StandardCharsets.US_ASCII);
        offsets.add(output.size());
        write(output, "5 0 obj << /Length " + contentBytes.length + " >> stream\n");
        output.write(contentBytes);
        write(output, "\nendstream endobj\n");

        int xrefOffset = output.size();
        write(output, "xref\n0 6\n0000000000 65535 f \n");
        for (Integer offset : offsets) {
            write(output, String.format("%010d 00000 n \n", offset));
        }
        write(output, "trailer << /Size 6 /Root 1 0 R >>\nstartxref\n" + xrefOffset + "\n%%EOF");
        return output.toByteArray();
    }

    private void write(ByteArrayOutputStream output, String value) throws IOException {
        output.write(value.getBytes(StandardCharsets.US_ASCII));
    }

    private String escapePdf(String value) {
        return value.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    private LocalDate parseDate(String value) {
        return value == null || value.isBlank() ? LocalDate.now() : LocalDate.parse(value);
    }

    private int parseSlot(String value) {
        try {
            return value == null || value.isBlank() ? 0 : Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String capitalize(String value) {
        return value.substring(0, 1).toUpperCase() + value.substring(1);
    }
}
