package org.cyberbooking.model;
import java.time.LocalDateTime;
import java.math.BigDecimal;
public record Booking(long id, long clientId, long computerId, LocalDateTime start, LocalDateTime end, BigDecimal price, BookingStatus status) {
 public Booking withStatus(BookingStatus value){return new Booking(id,clientId,computerId,start,end,price,value);}
}
