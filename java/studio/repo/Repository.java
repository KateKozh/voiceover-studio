package studio.repo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import studio.model.Entity;

/**
 * Универсальное хранилище сущностей одного типа.
 * Список хранит порядок добавления, HashMap даёт поиск по id за O(1).
 */
public class Repository<T extends Entity> {
    private final List<T> items = new ArrayList<>();
    private final Map<Integer, T> byId = new HashMap<>();
    private int lastId = 0;

    /** Следующий свободный идентификатор. */
    public int nextId() { return lastId + 1; }

    public T add(T item) {
        items.add(item);
        byId.put(item.getId(), item);
        lastId = Math.max(lastId, item.getId());
        return item;
    }

    public Optional<T> findById(int id) { return Optional.ofNullable(byId.get(id)); }

    public boolean exists(int id) { return byId.containsKey(id); }

    /** Все записи (только для чтения). */
    public List<T> all() { return Collections.unmodifiableList(items); }
}
