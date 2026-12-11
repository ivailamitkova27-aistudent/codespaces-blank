package com.fashionshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ProfileForm {

    @NotBlank(message = "Въведете име.")
    @Size(max = 60)
    private String firstName;

    @NotBlank(message = "Въведете фамилия.")
    @Size(max = 60)
    private String lastName;

    @Size(max = 30)
    private String phone;

    /** По желание: нова парола (празно = без промяна). */
    @Size(max = 60)
    private String newPassword;

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
}
