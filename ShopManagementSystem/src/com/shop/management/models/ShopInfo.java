package com.shop.management.models;

public class ShopInfo {
    private String shopName;
    private String address;
    private String phone;
    private String footer;

    public ShopInfo() {}

    public ShopInfo(String shopName, String address, String phone, String footer) {
        this.shopName = shopName;
        this.address = address;
        this.phone = phone;
        this.footer = footer;
    }

    public String getShopName() { return shopName; }
    public void setShopName(String shopName) { this.shopName = shopName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getFooter() { return footer; }
    public void setFooter(String footer) { this.footer = footer; }
}
