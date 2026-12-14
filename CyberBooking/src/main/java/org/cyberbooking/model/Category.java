package org.cyberbooking.model;
public enum Category { STANDARD(150), PREMIUM(200), VIP(300);
 private final int hourlyPrice; Category(int price){hourlyPrice=price;} public int hourlyPrice(){return hourlyPrice;} }
