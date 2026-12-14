package org.cyberbooking.ui;
import org.cyberbooking.model.*;
import org.cyberbooking.service.ClubService;
import org.cyberbooking.exception.BusinessException;
import org.cyberbooking.exception.DataAccessException;
import java.time.*;
import java.time.format.*;
import java.util.*;
public class ConsoleUI {
 private final ClubService service; private final Scanner scanner;
 private final DateTimeFormatter format=DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);
 public ConsoleUI(ClubService service,Scanner scanner){this.service=service;this.scanner=scanner;}
 private String read(String prompt){System.out.print(prompt+": ");return scanner.nextLine().trim();}
 private long id(String prompt){return Long.parseLong(read(prompt));}
 private LocalDateTime date(String prompt){return LocalDateTime.parse(read(prompt+" (дд.мм.гггг чч:мм)"),format);}
 private Category category(){return Category.valueOf(read("Категория (STANDARD/PREMIUM/VIP)").toUpperCase(Locale.ROOT));}
 private void show(List<?> items){if(items.isEmpty())System.out.println("Нет записей");else items.forEach(System.out::println);}
 public void run(){while(true){System.out.println("""
 ===== CyberBooking =====
 1. Клиенты                 2. Добавить клиента
 3. Изменить клиента        4. Удалить клиента
 5. Компьютеры              6. Добавить компьютер
 7. Изменить компьютер      8. Удалить компьютер
 9. Свободные компьютеры   10. Создать бронирование
 11. Все бронирования      12. Отменить бронирование
 13. Завершить сеанс       14. Доход клуба
 0. Выход
 """); if(!scanner.hasNextLine())return;
 try{switch(read("Действие")){
 case "1" -> show(service.clients());
 case "2" -> System.out.println(service.addClient(read("Имя"),read("Телефон")));
 case "3" -> System.out.println(service.editClient(id("ID клиента"),read("Имя"),read("Телефон")));
 case "4" -> {service.deleteClient(id("ID клиента"));System.out.println("Удалено");}
 case "5" -> show(service.computers());
 case "6" -> System.out.println(service.addComputer(read("Название"),category()));
 case "7" -> System.out.println(service.editComputer(id("ID компьютера"),read("Название"),category()));
 case "8" -> {service.deleteComputer(id("ID компьютера"));System.out.println("Удалено");}
 case "9" -> show(service.freeComputers(date("Начало"),date("Конец")));
 case "10" -> System.out.println(service.reserve(id("ID клиента"),id("ID компьютера"),date("Начало"),date("Конец")));
 case "11" -> show(service.bookings());
 case "12" -> System.out.println(service.changeStatus(id("ID бронирования"),BookingStatus.CANCELLED));
 case "13" -> System.out.println(service.changeStatus(id("ID бронирования"),BookingStatus.COMPLETED));
 case "14" -> System.out.println("Доход: "+service.revenue()+" руб.");
 case "0" -> {return;}
 default -> System.out.println("Неизвестная команда");
 }}catch(BusinessException e){System.out.println("Ошибка: "+e.getMessage());}catch(DataAccessException e){System.out.println("Ошибка базы данных: "+e.getMessage());}catch(DateTimeParseException | IllegalArgumentException e){System.out.println("Некорректный формат ввода");}catch(NoSuchElementException e){return;}
 }}
}
