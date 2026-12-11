package com.fashionshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AddressForm {

    @NotBlank(message = "Въведете улица и номер.")
    @Size(max = 150)
    private String street;

    @NotBlank(message = "Въведете град.")
    @Size(max = 80)
    private String city;

    @NotBlank(message = "Въведете пощенски код.")
    @Size(max = 20)
    private String postalCode;

    @NotBlank(message = "Въведете държава.")
    @Size(max = 60)
    private String country = "България";

    private boolean defaultAddress;

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public boolean isDefaultAddress() { return defaultAddress; }
    public void setDefaultAddress(boolean defaultAddress) { this.defaultAddress = defaultAddress; }
}
