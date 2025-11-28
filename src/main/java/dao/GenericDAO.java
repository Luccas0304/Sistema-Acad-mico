package dao;

import java.util.List;

public interface GenericDAO<T> {
    void create(T obj);
    void update(T obj);
    void delete(T obj);
    T findById(Long id);
    List<T> findAll();
}
//.