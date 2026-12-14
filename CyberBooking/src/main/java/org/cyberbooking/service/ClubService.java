package org.cyberbooking.service;
import org.cyberbooking.model.*;
import org.cyberbooking.repository.Repository;
import org.cyberbooking.exception.BusinessException;
import java.time.*;
import java.math.*;
import java.util.*;
public class ClubService {
 private final Repository<Client> clients;
 private final Repository<Computer> computers;
 private final Repository<Booking> bookings;
 public ClubService(Repository<Client> clients, Repository<Computer> computers, Repository<Booking> bookings){this.clients=clients;this.computers=computers;this.bookings=bookings;}
 private static String required(String value){if(value==null || value.isBlank())throw new BusinessException("Поле не может быть пустым");return value.trim();}
 private Client client(long id){return clients.findById(id).orElseThrow(()->new BusinessException("Клиент не найден"));}
 private Computer computer(long id){return computers.findById(id).orElseThrow(()->new BusinessException("Компьютер не найден"));}
 public Client addClient(String name,String phone){return clients.save(new Client(clients.nextId(),required(name),required(phone)));}
 public Client editClient(long id,String name,String phone){client(id);return clients.save(new Client(id,required(name),required(phone)));}
 public void deleteClient(long id){client(id);if(bookings.findAll().stream().anyMatch(b->b.clientId()==id))throw new BusinessException("У клиента есть история бронирований");clients.deleteById(id);}
 public Computer addComputer(String name,Category category){return computers.save(new Computer(computers.nextId(),required(name),Objects.requireNonNull(category)));}
 public Computer editComputer(long id,String name,Category category){computer(id);return computers.save(new Computer(id,required(name),Objects.requireNonNull(category)));}
 public void deleteComputer(long id){computer(id);if(bookings.findAll().stream().anyMatch(b->b.computerId()==id))throw new BusinessException("У компьютера есть история бронирований");computers.deleteById(id);}
 private void validatePeriod(LocalDateTime start,LocalDateTime end){if(!end.isAfter(start))throw new BusinessException("Конец должен быть позже начала");if(start.getSecond()!=0||end.getSecond()!=0||start.getNano()!=0||end.getNano()!=0)throw new BusinessException("Укажите время с точностью до минуты");}
 private boolean available(long id,LocalDateTime start,LocalDateTime end){return bookings.findAll().stream().noneMatch(b->b.computerId()==id && b.status()!=BookingStatus.CANCELLED && start.isBefore(b.end()) && end.isAfter(b.start()));}
 public List<Computer> freeComputers(LocalDateTime start,LocalDateTime end){validatePeriod(start,end);return computers.findAll().stream().filter(c->available(c.id(),start,end)).toList();}
 public Booking reserve(long clientId,long computerId,LocalDateTime start,LocalDateTime end){client(clientId);Computer c=computer(computerId);validatePeriod(start,end);if(start.isBefore(LocalDateTime.now().withSecond(0).withNano(0)))throw new BusinessException("Нельзя бронировать в прошлом");if(!available(computerId,start,end))throw new BusinessException("Компьютер уже забронирован");BigDecimal price=BigDecimal.valueOf(Duration.between(start,end).toMinutes()).multiply(BigDecimal.valueOf(c.category().hourlyPrice())).divide(BigDecimal.valueOf(60),2,RoundingMode.HALF_UP);return bookings.save(new Booking(bookings.nextId(),clientId,computerId,start,end,price,BookingStatus.RESERVED));}
 public Booking changeStatus(long id,BookingStatus status){Booking b=bookings.findById(id).orElseThrow(()->new BusinessException("Бронирование не найдено"));if(b.status()!=BookingStatus.RESERVED || status==BookingStatus.RESERVED || status==null)throw new BusinessException("Недопустимый переход статуса");return bookings.save(b.withStatus(status));}
 public List<Client> clients(){return clients.findAll();} public List<Computer> computers(){return computers.findAll();} public List<Booking> bookings(){return bookings.findAll();}
 public BigDecimal revenue(){return bookings.findAll().stream().filter(b->b.status()==BookingStatus.COMPLETED).map(Booking::price).reduce(BigDecimal.ZERO,BigDecimal::add);}
}

//  && LocalDateTime.now().isBefore(b.end()))throw new BusinessException("Сеанс ещё не завершился")
