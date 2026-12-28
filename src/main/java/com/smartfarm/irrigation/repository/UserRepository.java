 
package com.smartfarm.irrigation.repository;

import com.smartfarm.irrigation.model.User;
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

@Repository
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<User> USER_ROW_MAPPER = (rs, rowNum) -> {
        User user = new User();

        user.setUserId(rs.getInt("id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password_hash"));

        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            user.setCreatedAt(ts.toLocalDateTime());
        }

        return user;
    };

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<User> findByUsernameOrEmail(String email) {
        String sql = "SELECT id, full_name, email, password_hash, created_at " +
                     "FROM users WHERE LOWER(email) = LOWER(?) LIMIT 1";

        List<User> results = jdbcTemplate.query(
                sql, USER_ROW_MAPPER, email
        );

        return results.stream().findFirst();
    }

    public Optional<User> findById(Integer userId) {
        String sql = "SELECT id, full_name, email, password_hash, created_at " +
                     "FROM users WHERE id = ?";

        List<User> results = jdbcTemplate.query(
                sql, USER_ROW_MAPPER, userId
        );

        return results.stream().findFirst();
    }

    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE LOWER(email) = LOWER(?)";

        Integer count = jdbcTemplate.queryForObject(
                sql, Integer.class, email
        );

        return count != null && count > 0;
    }

    public User save(User user) {
        String sql = "INSERT INTO users (full_name, email, password_hash) " +
                     "VALUES (?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS
            );

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());

            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();

        if (key != null) {
            return findById(key.intValue()).orElse(user);
        }

        return user;
    }

    public int updatePassword(Integer userId, String encodedPassword) {
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";

        return jdbcTemplate.update(sql, encodedPassword, userId);
    }
}
