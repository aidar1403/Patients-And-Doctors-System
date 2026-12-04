package org.example.model;

public class DoctorAccount extends User{

    public DoctorAccount(String login, String passwordHash) {
        super(login,passwordHash,Role.DOCTOR);
    }
}
