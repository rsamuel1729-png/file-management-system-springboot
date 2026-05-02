package com.securefiles.models;

import javax.persistence.MappedSuperclass;
import javax.persistence.Id;

@MappedSuperclass
@SuppressWarnings("unused")
public abstract class Person {
    @Id
    protected String personId;
    protected String name;
    protected String contact;
    protected String address;
    protected String nationality;
    protected String gender;
    protected int age;
    protected String qualification;
    protected String department;
    protected String designation;
    protected String joinDate;
    protected String status;
    protected String remarks;
    protected String emergencyContact;
    protected String bloodGroup;
    
    public abstract void displayInfo();

    public String getPersonId() { return personId; }
    public void setPersonId(String personId) { this.personId = personId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}

