package org;

public class Hotel {
    private long id;
    private String name;
    private String city;
    private int stars;
    private int roomsCount;
    private double rating;
    private String hotelCode;

    public Hotel() {}

    public Hotel(long id, String name, String city, int stars,
                 int roomsCount, double rating, String hotelCode) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.stars = stars;
        this.roomsCount = roomsCount;
        this.rating = rating;
        this.hotelCode = hotelCode;
    }

    // геттеры/сеттеры
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public String getCity() { return city; }
    public int getStars() { return stars; }
    public int getRoomsCount() { return roomsCount; }
    public double getRating() { return rating; }
    public String getHotelCode() { return hotelCode; }

    @Override
    public String toString() {
        return String.format("Hotel{id=%d, name='%s', city='%s', stars=%d, rooms=%d, rating=%.1f, code='%s'}",
                id, name, city, stars, roomsCount, rating, hotelCode);
    }
}