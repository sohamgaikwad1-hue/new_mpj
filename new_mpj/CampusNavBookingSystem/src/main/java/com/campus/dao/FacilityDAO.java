package com.campus.dao;

import com.campus.model.Facility;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FacilityDAO {
    public List<Facility> search(String keyword, String type, String building, String floor) throws SQLException {
        String sql = "SELECT r.room_id AS facility_id, r.room_name AS name, r.room_type AS type, " +
                "f.floor_name AS building, f.floor_id AS floor_no, r.room_name AS room_no, " +
                "CASE WHEN LOWER(r.room_type) = 'lab' THEN 35 ELSE 80 END AS capacity, " +
                "CONCAT(r.room_type, ' in ', f.floor_name) AS amenities " +
                "FROM rooms r JOIN floors f ON r.floor_id = f.floor_id WHERE " +
                "(? = '' OR LOWER(r.room_name) LIKE LOWER(?) OR LOWER(r.room_type) LIKE LOWER(?) OR LOWER(f.floor_name) LIKE LOWER(?)) AND " +
                "(? = '' OR LOWER(r.room_type) LIKE LOWER(?)) AND " +
                "(? = '' OR LOWER(f.floor_name) LIKE LOWER(?)) AND " +
                "(? = '' OR f.floor_id = ?) ORDER BY f.floor_id, r.room_name";

        List<Facility> facilities = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String keywordSafe = safe(keyword);
            String typeSafe = safe(type);
            String buildingSafe = safe(building);
            String floorSafe = safe(floor);
            Integer floorNumber = parseFloor(floorSafe);

            statement.setString(1, keywordSafe);
            statement.setString(2, "%" + keywordSafe + "%");
            statement.setString(3, "%" + keywordSafe + "%");
            statement.setString(4, "%" + keywordSafe + "%");
            statement.setString(5, typeSafe);
            statement.setString(6, "%" + normalizeType(typeSafe) + "%");
            statement.setString(7, buildingSafe);
            statement.setString(8, "%" + buildingSafe + "%");
            statement.setString(9, floorNumber == null ? "" : floorSafe);
            statement.setInt(10, floorNumber == null ? -1 : floorNumber);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    facilities.add(mapFacility(rs));
                }
            }
        }
        return facilities;
    }

    public List<Facility> findBookableFacilities() throws SQLException {
        return search("", "", "", "");
    }

    public List<Facility> findBookableFacilitiesWithAvailability(LocalDate date, int slotId, BookingDAO bookingDAO) throws SQLException {
        List<Facility> facilities = findBookableFacilities();
        Map<Integer, Integer> usedCapacity = bookingDAO.findUsedCapacityByFacility(date, slotId);
        for (Facility facility : facilities) {
            int used = usedCapacity.getOrDefault(facility.getFacilityId(), 0);
            facility.setAvailableCapacity(Math.max(0, facility.getCapacity() - used));
        }
        return facilities;
    }

    public Map<Integer, Facility> findAllAsMap() throws SQLException {
        Map<Integer, Facility> byId = new HashMap<>();
        for (Facility facility : findBookableFacilities()) {
            byId.put(facility.getFacilityId(), facility);
        }
        return byId;
    }

    public Facility findById(int facilityId) throws SQLException {
        String sql = "SELECT r.room_id AS facility_id, r.room_name AS name, r.room_type AS type, " +
                "f.floor_name AS building, f.floor_id AS floor_no, r.room_name AS room_no, " +
                "CASE WHEN LOWER(r.room_type) = 'lab' THEN 35 ELSE 80 END AS capacity, " +
                "CONCAT(r.room_type, ' in ', f.floor_name) AS amenities " +
                "FROM rooms r JOIN floors f ON r.floor_id = f.floor_id WHERE r.room_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, facilityId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapFacility(rs);
                }
            }
        }
        return null;
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private Integer parseFloor(String floor) {
        if (floor == null || floor.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(floor.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String normalizeType(String type) {
        if ("laboratory".equalsIgnoreCase(type)) {
            return "Lab";
        }
        return type;
    }

    private Facility mapFacility(ResultSet rs) throws SQLException {
        Facility facility = new Facility();
        facility.setFacilityId(rs.getInt("facility_id"));
        facility.setName(rs.getString("name"));
        facility.setType(rs.getString("type"));
        facility.setBuilding(rs.getString("building"));
        facility.setFloorNo(rs.getInt("floor_no"));
        facility.setRoomNo(rs.getString("room_no"));
        facility.setCapacity(rs.getInt("capacity"));
        facility.setAvailableCapacity(rs.getInt("capacity"));
        facility.setAmenities(rs.getString("amenities"));
        facility.setBookable(true);
        return facility;
    }
}
