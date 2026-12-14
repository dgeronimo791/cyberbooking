package org.cyberbooking.repository.inmemory;
import org.cyberbooking.repository.Repository;
import java.util.*;
import java.util.function.ToLongFunction;
public class InMemoryRepository<T> implements Repository<T> {
 private final Map<Long,T> data = new HashMap<>();
 private final ToLongFunction<T> idExtractor;
 private long sequence=0;
 public InMemoryRepository(ToLongFunction<T> idExtractor){this.idExtractor=idExtractor;}
 public long nextId(){return ++sequence;}
 public T save(T entity){data.put(idExtractor.applyAsLong(entity),entity);return entity;}
 public Optional<T> findById(long id){return Optional.ofNullable(data.get(id));}
 public List<T> findAll(){return data.values().stream().sorted(Comparator.comparingLong(idExtractor)).toList();}
 public void deleteById(long id){data.remove(id);}
}
