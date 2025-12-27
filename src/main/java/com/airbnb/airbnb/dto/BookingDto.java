package com.airbnb.airbnb.dto;

public class BookingDto {

    private long bookindId;

    public long getBookindId() {
        return bookindId;
    }

    public void setBookindId(long bookindId) {
        this.bookindId = bookindId;
    }

    public String getGuestName() {
        return guestName;
    }

    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public int getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(int totalPrice) {
        this.totalPrice = totalPrice;
    }

    private String guestName;

    private int price;
    private int totalPrice;
}
