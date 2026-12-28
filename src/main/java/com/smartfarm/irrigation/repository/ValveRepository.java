package com.smartfarm.irrigation.repository;

import com.smartfarm.irrigation.model.Valve;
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
 * JDBC repository for managing water valves in the valves table.
 */
@Repository
public class ValveRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Valve> VALVE_ROW_MAPPER = (rs, rowNum) -> {
        Valve valve = new Valve();
        valve.setValveId(rs.getInt("valve_id"));
        valve.setZoneId(rs.getInt("zone_id"));
        valve.setZoneName(rs.getString("zone_name"));
        valve.setValveName(rs.getString("valve_name"));
        valve.setValveStatus(rs.getString("valve_status"));
        return valve;
    };

    public ValveRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Valve> findAll(Integer zoneId, String status, String search) {
        StringBuilder sql = new StringBuilder(
                "SELECT v.valve_id, v.zone_id, z.zone_name, v.valve_name, v.valve_status " +
                "FROM valves v " +
                "INNER JOIN zones z ON v.zone_id = z.zone_id " +
                "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (zoneId != null) {
            sql.append("AND v.zone_id = ? ");
            params.add(zoneId);
        }
        if (status != null && !status.isBlank()) {
            sql.append("AND UPPER(v.valve_status) = UPPER(?) ");
            params.add(status.trim());
        }
        if (search != null && !search.isBlank()) {
            String pattern = "%" + search.trim().toLowerCase() + "%";
            sql.append("AND (LOWER(v.valve_name) LIKE ? OR LOWER(z.zone_name) LIKE ?) ");
            params.add(pattern);
            params.add(pattern);
        }

        sql.append("ORDER BY v.valve_id DESC");
        return jdbcTemplate.query(sql.toString(), VALVE_ROW_MAPPER, params.toArray());
    }

    public Optional<Valve> findById(Integer valveId) {
        String sql = "SELECT v.valve_id, v.zone_id, z.zone_name, v.valve_name, v.valve_status " +
                "FROM valves v INNER JOIN zones z ON v.zone_id = z.zone_id " +
                "WHERE v.valve_id = ?";
        List<Valve> results = jdbcTemplate.query(sql, VALVE_ROW_MAPPER, valveId);
        return results.stream().findFirst();
    }

    public Valve save(Valve valve) {
        String sql = "INSERT INTO valves (zone_id, valve_name, valve_status) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, valve.getZoneId());
            ps.setString(2, valve.getValveName());
            ps.setString(3, valve.getValveStatus());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            return findById(key.intValue()).orElse(valve);
        }
        return valve;
    }

    public Valve update(Integer valveId, Valve valve) {
        String sql = "UPDATE valves SET zone_id = ?, valve_name = ?, valve_status = ? WHERE valve_id = ?";
        jdbcTemplate.update(sql, valve.getZoneId(), valve.getValveName(), valve.getValveStatus(), valveId);
        return findById(valveId).orElse(valve);
    }

    public Valve updateStatus(Integer valveId, String status) {
        String sql = "UPDATE valves SET valve_status = ? WHERE valve_id = ?";
        jdbcTemplate.update(sql, status, valveId);
        return findById(valveId).orElse(null);
    }

    public int deleteById(Integer valveId) {
        String sql = "DELETE FROM valves WHERE valve_id = ?";
        return jdbcTemplate.update(sql, valveId);
    }

    public int countDependentSchedules(Integer valveId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM irrigation_schedules WHERE valve_id = ?", Integer.class, valveId);
        return count != null ? count : 0;
    }

    public int countTotalValves() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM valves", Integer.class);
        return count != null ? count : 0;
    }

    public int countByStatus(String status) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM valves WHERE valve_status = ?", Integer.class, status);
        return count != null ? count : 0;
    }
}
