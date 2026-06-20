package com.example.springclient.model;

public class Customer {

  public Customer(){}
  private int id;
  private String firstName;
  private String lastName;
  private String email;
  private String phoneNumber;
  private int age;

  public String getFirstName() { return firstName; }
  public String getLastName() { return lastName; }
  public String getEmail() { return email; }
  public String getPhoneNumber() { return phoneNumber; }
  public int getAge() { return age; }

  public void setFirstName(String firstName) { this.firstName = firstName; }
  public void setLastName(String lastName) { this.lastName = lastName; }
  public void setEmail(String email) { this.email = email; }
  public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
  public void setAge(int age) { this.age = age; }
}