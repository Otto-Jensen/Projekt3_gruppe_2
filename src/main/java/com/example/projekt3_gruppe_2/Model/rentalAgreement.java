package com.example.projekt3_gruppe_2.Model;

import java.util.Date;

public class rentalAgreement {
    private int id;
    private Date startDato;
    private Date endDate;
    private int price;
    private Location location;
    private Integer costumerId;



    public rentalAgreement(int id, Date startDato, Date endDate, int price,Location location, Integer costumerId){
        this.id=id;
        this.startDato=startDato;
        this.endDate=endDate;
        this.price=price;
        this.location=location;
        this.costumerId=costumerId;
    }

    public rentalAgreement(){

    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Integer getCostumerId() {
        return costumerId;
    }

    public void setCostumerId(Integer costumerId) {
        this.costumerId = costumerId;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price=price;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public Date getStartDato() {
        return startDato;
    }

    public void setStartDato(Date startDato) {
        this.startDato = startDato;
    }
}
