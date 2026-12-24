package com.mycompany.tailoringmanagement;
public class CustomerModel {
 private int id; private String name, phone, address;
 public CustomerModel(int id,String name,String phone,String address){this.id=id;this.name=name;this.phone=phone;this.address=address;}
 public int getId(){return id;} public void setId(int v){id=v;}
 public String getName(){return name;} public void setName(String v){name=v;}
 public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public String getAddress(){return address;} public void setAddress(String v){address=v;}
}
