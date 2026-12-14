package org.cyberbooking.repository;
import java.util.*;
public interface Repository<T> {
 T save(T entity); Optional<T> findById(long id); List<T> findAll(); void deleteById(long id); long nextId();
}
