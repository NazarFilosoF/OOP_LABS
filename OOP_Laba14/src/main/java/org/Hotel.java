package org;

public class Hotel {
    private long id;
    private String name;
    private String city;
    private String address;
    private int stars;
    private int roomsCount;
    private double rating;
    private String hotelCode;
    private String hotelClass; // обогащение

    public Hotel() {}

    public Hotel(long id, String name, String city, String address,
                 int stars, int roomsCount, double rating, String hotelCode) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.address = address;
        this.stars = stars;
        this.roomsCount = roomsCount;
        this.rating = rating;
        this.hotelCode = hotelCode;
    }

    // Геттеры/сеттеры (сокращено для читабельности)
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public int getStars() { return stars; }
    public void setStars(int stars) { this.stars = stars; }
    public int getRoomsCount() { return roomsCount; }
    public void setRoomsCount(int roomsCount) { this.roomsCount = roomsCount; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public String getHotelCode() { return hotelCode; }
    public void setHotelCode(String hotelCode) { this.hotelCode = hotelCode; }
    public String getHotelClass() { return hotelClass; }
    public void setHotelClass(String hotelClass) { this.hotelClass = hotelClass; }
}