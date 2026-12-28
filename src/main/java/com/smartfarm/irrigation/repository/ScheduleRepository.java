package com.smartfarm.irrigation.repository;

import com.smartfarm.irrigation.model.IrrigationSchedule;
import com.smartfarm.irrigation.model.dto.AnalyticsResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC repository for managing irrigation schedules in irrigation_schedules.
 */
@Repository
public class ScheduleRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<IrrigationSchedule> SCHEDULE_ROW_MAPPER = (rs, rowNum) -> {
        IrrigationSchedule schedule = new IrrigationSchedule();
        schedule.setScheduleId(rs.getInt("schedule_id"));
        schedule.setZoneId(rs.getInt("zone_id"));
        schedule.setZoneName(rs.getString("zone_name"));
        schedule.setValveId(rs.getInt("valve_id"));
        schedule.setValveName(rs.getString("valve_name"));
        schedule.setValveStatus(rs.getString("valve_status"));
        Time startTime = rs.getTime("start_time");
        if (startTime != null) {
            schedule.setStartTime(startTime.toLocalTime());
        }
        schedule.setDuration(rs.getInt("duration"));
        Date scheduleDate = rs.getDate("schedule_date");
        if (scheduleDate != null) {
            schedule.setScheduleDate(scheduleDate.toLocalDate());
        }
        return schedule;
    };

    public ScheduleRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<IrrigationSchedule> findAll(LocalDate date, Integer zoneId, Integer valveId, String search, String scope) {
        StringBuilder sql = new StringBuilder(
                "SELECT s.schedule_id, s.zone_id, z.zone_name, s.valve_id, v.valve_name, v.valve_status, " +
                "s.start_time, s.duration, s.schedule_date " +
                "FROM irrigation_schedules s " +
                "INNER JOIN zones z ON s.zone_id = z.zone_id " +
                "INNER JOIN valves v ON s.valve_id = v.valve_id " +
                "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (date != null) {
            sql.append("AND s.schedule_date = ? ");
            params.add(Date.valueOf(date));
        }
        if (zoneId != null) {
            sql.append("AND s.zone_id = ? ");
            params.add(zoneId);
        }
        if (valveId != null) {
            sql.append("AND s.valve_id = ? ");
            params.add(valveId);
        }
        if (search != null && !search.isBlank()) {
            String pattern = "%" + search.trim().toLowerCase() + "%";
            sql.append("AND (LOWER(z.zone_name) LIKE ? OR LOWER(v.valve_name) LIKE ?) ");
            params.add(pattern);
            params.add(pattern);
        }
        if ("today".equalsIgnoreCase(scope)) {
            sql.append("AND s.schedule_date = CURDATE() ");
        } else if ("upcoming".equalsIgnoreCase(scope)) {
            sql.append("AND (s.schedule_date > CURDATE() OR (s.schedule_date = CURDATE() AND s.start_time >= CURTIME())) ");
        }

        sql.append("ORDER BY s.schedule_date ASC, s.start_time ASC");
        return jdbcTemplate.query(sql.toString(), SCHEDULE_ROW_MAPPER, params.toArray());
    }

    public Optional<IrrigationSchedule> findById(Integer scheduleId) {
        String sql = "SELECT s.schedule_id, s.zone_id, z.zone_name, s.valve_id, v.valve_name, v.valve_status, " +
                "s.start_time, s.duration, s.schedule_date " +
                "FROM irrigation_schedules s " +
                "INNER JOIN zones z ON s.zone_id = z.zone_id " +
                "INNER JOIN valves v ON s.valve_id = v.valve_id " +
                "WHERE s.schedule_id = ?";
        List<IrrigationSchedule> results = jdbcTemplate.query(sql, SCHEDULE_ROW_MAPPER, scheduleId);
        return results.stream().findFirst();
    }

    public IrrigationSchedule save(IrrigationSchedule schedule) {
        String sql = "INSERT INTO irrigation_schedules (zone_id, valve_id, start_time, duration, schedule_date) " +
                "VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, schedule.getZoneId());
            ps.setInt(2, schedule.getValveId());
            ps.setTime(3, Time.valueOf(schedule.getStartTime()));
            ps.setInt(4, schedule.getDuration());
            ps.setDate(5, Date.valueOf(schedule.getScheduleDate()));
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            return findById(key.intValue()).orElse(schedule);
        }
        return schedule;
    }

    public IrrigationSchedule update(Integer scheduleId, IrrigationSchedule schedule) {
        String sql = "UPDATE irrigation_schedules SET zone_id = ?, valve_id = ?, start_time = ?, duration = ?, schedule_date = ? " +
                "WHERE schedule_id = ?";
        jdbcTemplate.update(sql,
                schedule.getZoneId(),
                schedule.getValveId(),
                Time.valueOf(schedule.getStartTime()),
                schedule.getDuration(),
                Date.valueOf(schedule.getScheduleDate()),
                scheduleId);
        return findById(scheduleId).orElse(schedule);
    }

    public int deleteById(Integer scheduleId) {
        String sql = "DELETE FROM irrigation_schedules WHERE schedule_id = ?";
        return jdbcTemplate.update(sql, scheduleId);
    }

    public int countTotalSchedules() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM irrigation_schedules", Integer.class);
        return count != null ? count : 0;
    }

    public int countTodaySchedules() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM irrigation_schedules WHERE schedule_date = CURDATE()", Integer.class);
        return count != null ? count : 0;
    }

    public int sumTotalDurationMinutes() {
        Integer sum = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(duration), 0) FROM irrigation_schedules", Integer.class);
        return sum != null ? sum : 0;
    }

    public List<IrrigationSchedule> findUpcomingSchedules(int limit) {
        String sql = "SELECT s.schedule_id, s.zone_id, z.zone_name, s.valve_id, v.valve_name, v.valve_status, " +
                "s.start_time, s.duration, s.schedule_date " +
                "FROM irrigation_schedules s " +
                "INNER JOIN zones z ON s.zone_id = z.zone_id " +
                "INNER JOIN valves v ON s.valve_id = v.valve_id " +
                "WHERE s.schedule_date > CURDATE() OR (s.schedule_date = CURDATE() AND s.start_time >= CURTIME()) " +
                "ORDER BY s.schedule_date ASC, s.start_time ASC LIMIT ?";
        return jdbcTemplate.query(sql, SCHEDULE_ROW_MAPPER, limit);
    }

    public List<IrrigationSchedule> findRecentSchedules(int limit) {
        String sql = "SELECT s.schedule_id, s.zone_id, z.zone_name, s.valve_id, v.valve_name, v.valve_status, " +
                "s.start_time, s.duration, s.schedule_date " +
                "FROM irrigation_schedules s " +
                "INNER JOIN zones z ON s.zone_id = z.zone_id " +
                "INNER JOIN valves v ON s.valve_id = v.valve_id " +
                "ORDER BY s.schedule_id DESC LIMIT ?";
        return jdbcTemplate.query(sql, SCHEDULE_ROW_MAPPER, limit);
    }

    public List<AnalyticsResponse.DailySummary> findDailySummaries() {
        String sql = "SELECT DATE_FORMAT(schedule_date, '%Y-%m-%d') AS day_label, " +
                "COUNT(*) AS schedule_count, COALESCE(SUM(duration), 0) AS total_minutes " +
                "FROM irrigation_schedules " +
                "GROUP BY DATE_FORMAT(schedule_date, '%Y-%m-%d') " +
                "ORDER BY day_label ASC LIMIT 30";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            AnalyticsResponse.DailySummary summary = new AnalyticsResponse.DailySummary();
            summary.setScheduleDate(rs.getString("day_label"));
            summary.setScheduleCount(rs.getInt("schedule_count"));
            summary.setTotalDurationMinutes(rs.getInt("total_minutes"));
            return summary;
        });
    }

    public List<AnalyticsResponse.MonthlySummary> findMonthlySummaries() {
        String sql = "SELECT DATE_FORMAT(schedule_date, '%Y-%m') AS month_label, " +
                "COUNT(*) AS schedule_count, COALESCE(SUM(duration), 0) AS total_minutes " +
                "FROM irrigation_schedules " +
                "GROUP BY DATE_FORMAT(schedule_date, '%Y-%m') " +
                "ORDER BY month_label ASC LIMIT 12";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            AnalyticsResponse.MonthlySummary summary = new AnalyticsResponse.MonthlySummary();
            summary.setScheduleMonth(rs.getString("month_label"));
            summary.setScheduleCount(rs.getInt("schedule_count"));
            summary.setTotalDurationMinutes(rs.getInt("total_minutes"));
            return summary;
        });
    }
}
