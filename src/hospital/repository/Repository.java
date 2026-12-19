package hospital.repository;

import hospital.exception.StorageException;
import java.util.List;

//data access layer
public interface Repository<T> {
    void save(T entity) throws StorageException;
    T findById(String id);          // null when not found
    List<T> findAll();
    void delete(String id) throws StorageException;
}
