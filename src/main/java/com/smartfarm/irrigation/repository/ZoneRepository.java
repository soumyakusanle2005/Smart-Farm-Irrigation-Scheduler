package com.smartfarm.irrigation.repository;

import com.smartfarm.irrigation.model.Zone;
import com.smartfarm.irrigation.model.dto.AnalyticsResponse;
import com.smartfarm.irrigation.model.dto.DashboardResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC repository for managing farm zones in the zones table.
 */
@Repository
public class ZoneRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Zone> ZONE_ROW_MAPPER = (rs, rowNum) -> {
        Zone zone = new Zone();
        zone.setZoneId(rs.getInt("zone_id"));
        zone.setZoneName(rs.getString("zone_name"));
        zone.setSoilType(rs.getString("soil_type"));
        zone.setCropName(rs.getString("crop_name"));
        zone.setValveCount(rs.getInt("valve_count"));
        zone.setScheduleCount(rs.getInt("schedule_count"));
        return zone;
    };

    public ZoneRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Zone> findAll(String search, String soilType, String cropName) {
        StringBuilder sql = new StringBuilder(
                "SELECT z.zone_id, z.zone_name, z.soil_type, z.crop_name, " +
                "COUNT(DISTINCT v.valve_id) AS valve_count, " +
                "COUNT(DISTINCT s.schedule_id) AS schedule_count " +
                "FROM zones z " +
                "LEFT JOIN valves v ON z.zone_id = v.zone_id " +
                "LEFT JOIN irrigation_schedules s ON z.zone_id = s.zone_id " +
                "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            String pattern = "%" + search.trim().toLowerCase() + "%";
            sql.append("AND (LOWER(z.zone_name) LIKE ? OR LOWER(z.soil_type) LIKE ? OR LOWER(z.crop_name) LIKE ?) ");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (soilType != null && !soilType.isBlank()) {
            sql.append("AND LOWER(z.soil_type) = LOWER(?) ");
            params.add(soilType.trim());
        }
        if (cropName != null && !cropName.isBlank()) {
            sql.append("AND LOWER(z.crop_name) = LOWER(?) ");
            params.add(cropName.trim());
        }

        sql.append("GROUP BY z.zone_id, z.zone_name, z.soil_type, z.crop_name ORDER BY z.zone_id DESC");
        return jdbcTemplate.query(sql.toString(), ZONE_ROW_MAPPER, params.toArray());
    }

    public Optional<Zone> findById(Integer zoneId) {
        String sql = "SELECT z.zone_id, z.zone_name, z.soil_type, z.crop_name, " +
                "COUNT(DISTINCT v.valve_id) AS valve_count, " +
                "COUNT(DISTINCT s.schedule_id) AS schedule_count " +
                "FROM zones z " +
                "LEFT JOIN valves v ON z.zone_id = v.zone_id " +
                "LEFT JOIN irrigation_schedules s ON z.zone_id = s.zone_id " +
                "WHERE z.zone_id = ? " +
                "GROUP BY z.zone_id, z.zone_name, z.soil_type, z.crop_name";
        List<Zone> results = jdbcTemplate.query(sql, ZONE_ROW_MAPPER, zoneId);
        return results.stream().findFirst();
    }

    public boolean existsById(Integer zoneId) {
        String sql = "SELECT COUNT(*) FROM zones WHERE zone_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, zoneId);
        return count != null && count > 0;
    }

    public Zone save(Zone zone) {
        String sql = "INSERT INTO zones (zone_name, soil_type, crop_name) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, zone.getZoneName());
            ps.setString(2, zone.getSoilType());
            ps.setString(3, zone.getCropName());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            return findById(key.intValue()).orElse(zone);
        }
        return zone;
    }

    public Zone update(Integer zoneId, Zone zone) {
        String sql = "UPDATE zones SET zone_name = ?, soil_type = ?, crop_name = ? WHERE zone_id = ?";
        jdbcTemplate.update(sql, zone.getZoneName(), zone.getSoilType(), zone.getCropName(), zoneId);
        return findById(zoneId).orElse(zone);
    }

    public int deleteById(Integer zoneId) {
        String sql = "DELETE FROM zones WHERE zone_id = ?";
        return jdbcTemplate.update(sql, zoneId);
    }

    public int countTotalZones() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM zones", Integer.class);
        return count != null ? count : 0;
    }

    public int countDependentValves(Integer zoneId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM valves WHERE zone_id = ?", Integer.class, zoneId);
        return count != null ? count : 0;
    }

    public int countDependentSchedules(Integer zoneId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM irrigation_schedules WHERE zone_id = ?", Integer.class, zoneId);
        return count != null ? count : 0;
    }

    public List<DashboardResponse.ZoneStat> findDashboardZoneStatistics() {
        String sql = "SELECT z.zone_id, z.zone_name, z.soil_type, z.crop_name, " +
                "COUNT(DISTINCT v.valve_id) AS valve_count, " +
                "COUNT(DISTINCT CASE WHEN v.valve_status = 'ON' THEN v.valve_id END) AS active_valve_count, " +
                "COUNT(DISTINCT s.schedule_id) AS schedule_count " +
                "FROM zones z " +
                "LEFT JOIN valves v ON z.zone_id = v.zone_id " +
                "LEFT JOIN irrigation_schedules s ON z.zone_id = s.zone_id " +
                "GROUP BY z.zone_id, z.zone_name, z.soil_type, z.crop_name " +
                "ORDER BY z.zone_id ASC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            DashboardResponse.ZoneStat stat = new DashboardResponse.ZoneStat();
            stat.setZoneId(rs.getInt("zone_id"));
            stat.setZoneName(rs.getString("zone_name"));
            stat.setSoilType(rs.getString("soil_type"));
            stat.setCropName(rs.getString("crop_name"));
            stat.setValveCount(rs.getInt("valve_count"));
            stat.setActiveValveCount(rs.getInt("active_valve_count"));
            stat.setScheduleCount(rs.getInt("schedule_count"));
            return stat;
        });
    }

    public List<AnalyticsResponse.LabelCountItem> findSoilTypeDistribution() {
        String sql = "SELECT soil_type, COUNT(*) AS cnt FROM zones GROUP BY soil_type ORDER BY cnt DESC";
        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new AnalyticsResponse.LabelCountItem(rs.getString("soil_type"), rs.getInt("cnt")));
    }

    public List<AnalyticsResponse.ZoneScheduleStat> findZoneScheduleStats() {
        String sql = "SELECT z.zone_id, z.zone_name, z.crop_name, " +
                "COUNT(DISTINCT v.valve_id) AS valve_count, " +
                "COUNT(DISTINCT s.schedule_id) AS schedule_count, " +
                "COALESCE((SELECT SUM(s2.duration) FROM irrigation_schedules s2 WHERE s2.zone_id = z.zone_id), 0) AS total_minutes " +
                "FROM zones z " +
                "LEFT JOIN valves v ON z.zone_id = v.zone_id " +
                "LEFT JOIN irrigation_schedules s ON z.zone_id = s.zone_id " +
                "GROUP BY z.zone_id, z.zone_name, z.crop_name " +
                "ORDER BY schedule_count DESC, z.zone_name ASC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            AnalyticsResponse.ZoneScheduleStat stat = new AnalyticsResponse.ZoneScheduleStat();
            stat.setZoneId(rs.getInt("zone_id"));
            stat.setZoneName(rs.getString("zone_name"));
            stat.setCropName(rs.getString("crop_name"));
            stat.setValveCount(rs.getInt("valve_count"));
            stat.setScheduleCount(rs.getInt("schedule_count"));
            stat.setTotalDurationMinutes(rs.getInt("total_minutes"));
            return stat;
        });
    }
}
