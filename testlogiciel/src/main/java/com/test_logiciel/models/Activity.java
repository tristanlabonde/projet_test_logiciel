package com.test_logiciel.models;

import java.util.Date;

public class Activity {
    private String address;

    private Date date;

    private ActivityCategories activityCategorie;

    private Integer price;

    public Activity(String address, Date date, ActivityCategories activityCategories, Integer price){
        this.setAddress(address);
        this.setDate(date);
        this.setActivityCategorie(activityCategories);
        this.setPrice(price);
    }

    public Integer getPrice() {
        return price;
    }
    public void setPrice(Integer price) {
        this.price = price;
    }
    public String getAddress() {
        return address;
    }
    public void setAddress(String address) {
        this.address = address;
    }
    public Date getDate() {
        return date;
    }
    public void setDate(Date date) {
        this.date = date;
    }
    public ActivityCategories getActivityCategorie() {
        return activityCategorie;
    }
    public void setActivityCategorie(ActivityCategories activityCategorie) {
        this.activityCategorie = activityCategorie;
    }
}
