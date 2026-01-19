package main.java.bikeshop.repository;

import main.java.bikeshop.model.Bicycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class BicycleRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public BicycleRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Bicycle> rowMapper = (rs, rowNum) -> {
        Bicycle bicycle = new Bicycle();
        bicycle.setId(rs.getInt("id"));
        bicycle.setManufacturer(rs.getString("manufacturer"));
        bicycle.setModel(rs.getString("model"));
        bicycle.setYear(rs.getInt("year"));
        bicycle.setType(rs.getString("type"));
        bicycle.setPrice(rs.getBigDecimal("price"));
        bicycle.setInStock(rs.getBoolean("in_stock"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            bicycle.setCreatedAt(createdAt.toLocalDateTime());
        }

        return bicycle;
    };

    // CREATE
    public Bicycle save(Bicycle bicycle) {
        if (bicycle.getId() == null) {
            return insert(bicycle);
        } else {
            return update(bicycle);
        }
    }

    private Bicycle insert(Bicycle bicycle) {
        String sql = "INSERT INTO bicycles (manufacturer, model, year, type, price, in_stock) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, bicycle.getManufacturer());
            ps.setString(2, bicycle.getModel());
            ps.setInt(3, bicycle.getYear());
            ps.setString(4, bicycle.getType());
            ps.setBigDecimal(5, bicycle.getPrice());
            ps.setBoolean(6, bicycle.getInStock());
            return ps;
        }, keyHolder);

        bicycle.setId(keyHolder.getKey().intValue());
        return bicycle;
    }

    private Bicycle update(Bicycle bicycle) {
        String sql = "UPDATE bicycles SET manufacturer = ?, model = ?, year = ?, " +
                "type = ?, price = ?, in_stock = ? WHERE id = ?";

        jdbcTemplate.update(sql,
                bicycle.getManufacturer(),
                bicycle.getModel(),
                bicycle.getYear(),
                bicycle.getType(),
                bicycle.getPrice(),
                bicycle.getInStock(),
                bicycle.getId());

        return bicycle;
    }

    // READ
    public List<Bicycle> findAll() {
        String sql = "SELECT * FROM bicycles ORDER BY id";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public Optional<Bicycle> findById(Integer id) {
        String sql = "SELECT * FROM bicycles WHERE id = ?";
        List<Bicycle> bicycles = jdbcTemplate.query(sql, rowMapper, id);
        return bicycles.stream().findFirst();
    }

    public List<Bicycle> findByManufacturer(String manufacturer) {
        String sql = "SELECT * FROM bicycles WHERE manufacturer LIKE ? ORDER BY id";
        return jdbcTemplate.query(sql, rowMapper, "%" + manufacturer + "%");
    }

    public List<Bicycle> findByType(String type) {
        String sql = "SELECT * FROM bicycles WHERE type = ? ORDER BY id";
        return jdbcTemplate.query(sql, rowMapper, type);
    }

    public List<Bicycle> findInStock() {
        String sql = "SELECT * FROM bicycles WHERE in_stock = TRUE ORDER BY id";
        return jdbcTemplate.query(sql, rowMapper);
    }

    // UPDATE
    public int updateStockStatus(Integer id, Boolean inStock) {
        String sql = "UPDATE bicycles SET in_stock = ? WHERE id = ?";
        return jdbcTemplate.update(sql, inStock, id);
    }

    public int updatePrice(Integer id, BigDecimal price) {
        String sql = "UPDATE bicycles SET price = ? WHERE id = ?";
        return jdbcTemplate.update(sql, price, id);
    }

    // DELETE
    public int deleteById(Integer id) {
        String sql = "DELETE FROM bicycles WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }

    public int deleteAll() {
        String sql = "DELETE FROM bicycles";
        return jdbcTemplate.update(sql);
    }

    // COUNT
    public int count() {
        String sql = "SELECT COUNT(*) FROM bicycles";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }
}