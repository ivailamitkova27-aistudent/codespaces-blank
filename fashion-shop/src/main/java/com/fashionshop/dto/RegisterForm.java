package com.fashionshop.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterForm {

    @NotBlank(message = "Въведете име.")
    @Size(max = 60)
    private String firstName;

    @NotBlank(message = "Въведете фамилия.")
    @Size(max = 60)
    private String lastName;

    @NotBlank(message = "Въведете имейл.")
    @Email(message = "Невалиден имейл адрес.")
    private String email;

    @NotBlank(message = "Въведете парола.")
    @Size(min = 6, max = 60, message = "Паролата трябва да е поне 6 символа.")
    private String password;

    @Size(max = 30)
    private String phone;

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
