package com.example.tawsila;

import android.os.Parcel;
import android.os.Parcelable;

public class Covoiturage implements Parcelable {
    private long id;
    private String depart;
    private String destination;
    private String phone;
    private int price;
    private int place;
    private String bagage;
    private String description;
    private String date;
    private long driver;
    private String heureDepart;
    private String heureArrive;

    public Covoiturage() {}

    public Covoiturage(long id, String depart, String destination, String phone, int price,
                       int place, String bagage, String description, String date,
                       long driver, String heureDepart, String heureArrive) {
        this.id = id;
        this.depart = depart;
        this.destination = destination;
        this.phone = phone;
        this.price = price;
        this.place = place;
        this.bagage = bagage;
        this.description = description;
        this.date = date;
        this.driver = driver;
        this.heureDepart = heureDepart;
        this.heureArrive = heureArrive;
    }

    protected Covoiturage(Parcel in) {
        id = in.readLong();
        depart = in.readString();
        destination = in.readString();
        phone = in.readString();
        price = in.readInt();
        place = in.readInt();
        bagage = in.readString();
        description = in.readString();
        date = in.readString();
        driver = in.readLong();
        heureDepart = in.readString();
        heureArrive = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeString(depart);
        dest.writeString(destination);
        dest.writeString(phone);
        dest.writeInt(price);
        dest.writeInt(place);
        dest.writeString(bagage);
        dest.writeString(description);
        dest.writeString(date);
        dest.writeLong(driver);
        dest.writeString(heureDepart);
        dest.writeString(heureArrive);
    }

    @Override
    public int describeContents() { return 0; }

    public static final Creator<Covoiturage> CREATOR = new Creator<Covoiturage>() {
        @Override
        public Covoiturage createFromParcel(Parcel in) { return new Covoiturage(in); }
        @Override
        public Covoiturage[] newArray(int size) { return new Covoiturage[size]; }
    };

    public long getId() { return id; }
    public String getDepart() { return depart; }
    public String getDestination() { return destination; }
    public String getPhone() { return phone; }
    public int getPrice() { return price; }
    public int getPlace() { return place; }
    public String getBagage() { return bagage; }
    public String getDescription() { return description; }
    public String getDate() { return date; }
    public long getDriver() { return driver; }
    public String getHeureDepart() { return heureDepart; }
    public String getHeureArrive() { return heureArrive; }

    public void setId(long id) { this.id = id; }
    public void setDepart(String depart) { this.depart = depart; }
    public void setDestination(String destination) { this.destination = destination; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setPrice(int price) { this.price = price; }
    public void setPlace(int place) { this.place = place; }
    public void setBagage(String bagage) { this.bagage = bagage; }
    public void setDescription(String description) { this.description = description; }
    public void setDate(String date) { this.date = date; }
    public void setDriver(long driver) { this.driver = driver; }
    public void setHeureDepart(String heureDepart) { this.heureDepart = heureDepart; }
    public void setHeureArrive(String heureArrive) { this.heureArrive = heureArrive; }
}
