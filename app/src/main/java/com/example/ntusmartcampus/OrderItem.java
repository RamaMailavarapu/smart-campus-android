package com.example.ntusmartcampus;

import java.util.ArrayList;
import java.util.HashMap;

public class OrderItem {
    public String id;
    public String userId;
    public String orderDate;
    public String status;
    public double totalPrice;
    public long totalItems;
    public long orderTime;
    public ArrayList<HashMap<String, Object>> items;

    public OrderItem() {
    }
}