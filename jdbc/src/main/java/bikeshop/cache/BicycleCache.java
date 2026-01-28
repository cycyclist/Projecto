package bikeshop.cache;

import bikeshop.model.Bicycle;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class BicycleCache {

    private final Map<Long, Bicycle> cache = new HashMap<>();

    public Bicycle get(Long id) {
        return cache.get(id);
    }

    public void put(Long id, Bicycle bicycle) {
        cache.put(id, bicycle);
    }

    public void remove(Long id) {
        cache.remove(id);
    }

    public void clear() {
        cache.clear();
    }

    public boolean contains(Long id) {
        return cache.containsKey(id);
    }

    public int size() {
        return cache.size();
    }
}