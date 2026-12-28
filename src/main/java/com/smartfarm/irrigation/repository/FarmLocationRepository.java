 
package com.smartfarm.irrigation.repository;

import com.smartfarm.irrigation.model.UserFarmLocation;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

/**
 * JDBC repository for managing user-selected farm locations.
 */
@Repository
public class FarmLocationRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<UserFarmLocation> LOCATION_ROW_MAPPER =
            (rs, rowNum) -> {
                UserFarmLocation location = new UserFarmLocation();

                location.setLocationId(rs.getInt("location_id"));
                location.setUserId(rs.getInt("user_id"));
                location.setLocationName(rs.getString("location_name"));
                location.setLatitude(rs.getBigDecimal("latitude"));
                location.setLongitude(rs.getBigDecimal("longitude"));

                Timestamp ts = rs.getTimestamp("created_at");

                if (ts != null) {
                    location.setCreatedAt(ts.toLocalDateTime());
                }

                return location;
            };

    public FarmLocationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Get all locations belonging to a user
    public List<UserFarmLocation> findByUserId(Integer userId) {

        String sql = "SELECT location_id, user_id, location_name, latitude, longitude, created_at "
                + "FROM user_farm_locations "
                + "WHERE user_id = ? "
                + "ORDER BY created_at DESC, location_id DESC";

        return jdbcTemplate.query(sql, LOCATION_ROW_MAPPER, userId);
    }

    // Get the latest location of a user
    public Optional<UserFarmLocation> findLatestByUserId(Integer userId) {

        String sql = "SELECT location_id, user_id, location_name, latitude, longitude, created_at "
                + "FROM user_farm_locations "
                + "WHERE user_id = ? "
                + "ORDER BY created_at DESC, location_id DESC LIMIT 1";

        List<UserFarmLocation> results =
                jdbcTemplate.query(sql, LOCATION_ROW_MAPPER, userId);

        return results.stream().findFirst();
    }

    // Find a location using location ID and user ID
    public Optional<UserFarmLocation> findByIdAndUserId(
            Integer locationId, Integer userId) {

        String sql = "SELECT location_id, user_id, location_name, latitude, longitude, created_at "
                + "FROM user_farm_locations "
                + "WHERE location_id = ? AND user_id = ?";

        List<UserFarmLocation> results =
                jdbcTemplate.query(sql, LOCATION_ROW_MAPPER, locationId, userId);

        return results.stream().findFirst();
    }

    // Save a new farm location
    public UserFarmLocation save(UserFarmLocation location) {

        String sql = "INSERT INTO user_farm_locations "
                + "(user_id, location_name, latitude, longitude) "
                + "VALUES (?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS);

            ps.setInt(1, location.getUserId());
            ps.setString(2, location.getLocationName());
            ps.setBigDecimal(3, location.getLatitude());
            ps.setBigDecimal(4, location.getLongitude());

            return ps;

        }, keyHolder);

        Number key = keyHolder.getKey();

        if (key != null) {
            return findByIdAndUserId(
                    key.intValue(), location.getUserId()
            ).orElse(location);
        }

        return location;
    }

    // Update an existing farm location
    public UserFarmLocation update(
            Integer locationId,
            Integer userId,
            UserFarmLocation location) {

        String sql = "UPDATE user_farm_locations "
                + "SET location_name = ?, latitude = ?, longitude = ? "
                + "WHERE location_id = ? AND user_id = ?";

        jdbcTemplate.update(
                sql,
                location.getLocationName(),
                location.getLatitude(),
                location.getLongitude(),
                locationId,
                userId
        );

        return findByIdAndUserId(locationId, userId)
                .orElse(location);
    }

    // Delete a farm location
    public int deleteByIdAndUserId(
            Integer locationId, Integer userId) {

        String sql = "DELETE FROM user_farm_locations "
                + "WHERE location_id = ? AND user_id = ?";

        return jdbcTemplate.update(sql, locationId, userId);
    }
}
