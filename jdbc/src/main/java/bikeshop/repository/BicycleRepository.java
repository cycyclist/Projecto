package bikeshop.repository;

import bikeshop.model.Bicycle;
import bikeshop.cache.BicycleCache;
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
    private final BicycleCache bicycleCache;

    @Autowired
    public BicycleRepository(JdbcTemplate jdbcTemplate, BicycleCache bicycleCache) {
        this.jdbcTemplate = jdbcTemplate;
        this.bicycleCache = bicycleCache;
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

    public Bicycle save(Bicycle bicycle) {
        Bicycle saved;
        if (bicycle.getId() == null) {
            saved = insert(bicycle);
        } else {
            saved = update(bicycle);
        }
        bicycleCache.clear();
        return saved;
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
    public List<Bicycle> findAll() {
        String sql = "SELECT * FROM bicycles ORDER BY id";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public Optional<Bicycle> findById(Integer id) {
        Bicycle cached = bicycleCache.get(id.longValue());
        if (cached != null) {
            System.out.println("КЕШ: Найден велосипед ID=" + id);
            return Optional.of(cached);
        }

        System.out.println("БД: Загружаю велосипед ID=" + id + " из базы");
        String sql = "SELECT * FROM bicycles WHERE id = ?";
        List<Bicycle> bicycles = jdbcTemplate.query(sql, rowMapper, id);

        Optional<Bicycle> result = bicycles.stream().findFirst();

        result.ifPresent(bike -> {
            bicycleCache.put(bike.getId().longValue(), bike);
            System.out.println("КЕШ: Сохранен велосипед ID=" + id);
        });

        return result;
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


    public int updateStockStatus(Integer id, Boolean inStock) {
        String sql = "UPDATE bicycles SET in_stock = ? WHERE id = ?";
        int result = jdbcTemplate.update(sql, inStock, id);

        bicycleCache.remove(id.longValue());
        System.out.println("КЕШ: Удален велосипед ID=" + id);

        return result;
    }

    public int updatePrice(Integer id, BigDecimal price) {
        String sql = "UPDATE bicycles SET price = ? WHERE id = ?";
        int result = jdbcTemplate.update(sql, price, id);


        bicycleCache.remove(id.longValue());
        System.out.println("КЕШ: Удален велосипед ID=" + id);

        return result;
    }

    public int deleteById(Integer id) {
        String sql = "DELETE FROM bicycles WHERE id = ?";
        int result = jdbcTemplate.update(sql, id);

        bicycleCache.remove(id.longValue());
        System.out.println("КЕШ: Удален велосипед ID=" + id);

        return result;
    }

    public int deleteAll() {
        String sql = "DELETE FROM bicycles";
        int result = jdbcTemplate.update(sql);

        bicycleCache.clear();
        System.out.println("КЕШ: Полностью очищен");

        return result;
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM bicycles";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    public void preloadCache() {
        System.out.println("Загружаю все велосипеды в кеш...");
        List<Bicycle> allBicycles = findAll();
        allBicycles.forEach(bike ->
                bicycleCache.put(bike.getId().longValue(), bike)
        );
        System.out.println("В кеш загружено " + allBicycles.size() + " велосипедов");
    }
}