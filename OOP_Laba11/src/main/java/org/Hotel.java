package org;

import java.util.Objects;

public class Hotel {
    private long id;
    private String name;
    private String city;
    private int stars;
    private int roomsCount;
    private double rating;
    private String phone;

    public Hotel() {}

    public Hotel(long id, String name, String city, int stars,
                 int roomsCount, double rating, String phone) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.stars = stars;
        this.roomsCount = roomsCount;
        this.rating = rating;
        this.phone = phone;
    }

    // геттеры/сеттеры
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public int getStars() { return stars; }
    public void setStars(int stars) { this.stars = stars; }
    public int getRoomsCount() { return roomsCount; }
    public void setRoomsCount(int roomsCount) { this.roomsCount = roomsCount; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Hotel)) return false;
        return id == ((Hotel) o).id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return String.format("Hotel{id=%d, name='%s', city='%s', stars=%d, rooms=%d, rating=%.1f, phone='%s'}",
                id, name, city, stars, roomsCount, rating, phone);
    }
}