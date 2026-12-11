package com.fashionshop.service;

import com.fashionshop.dto.AddressForm;
import com.fashionshop.dto.ProfileForm;
import com.fashionshop.dto.RegisterForm;
import com.fashionshop.exception.BusinessException;
import com.fashionshop.model.Address;
import com.fashionshop.model.Customer;
import com.fashionshop.model.Role;
import com.fashionshop.repository.AddressRepository;
import com.fashionshop.repository.CustomerRepository;
import com.fashionshop.repository.ShipmentRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Регистрация, вход, профил и адреси за доставка. */
@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customers;
    private final AddressRepository addresses;
    private final ShipmentRepository shipments;
    private final PasswordEncoder encoder;

    public CustomerService(CustomerRepository customers, AddressRepository addresses,
                           ShipmentRepository shipments, PasswordEncoder encoder) {
        this.customers = customers;
        this.addresses = addresses;
        this.shipments = shipments;
        this.encoder = encoder;
    }

    public Customer register(RegisterForm form) {
        if (customers.existsByEmailIgnoreCase(form.getEmail().trim())) {
            throw new BusinessException("Вече съществува потребител с този имейл.");
        }
        Customer c = new Customer();
        c.setFirstName(form.getFirstName().trim());
        c.setLastName(form.getLastName().trim());
        c.setEmail(form.getEmail().trim().toLowerCase());
        c.setPhone(form.getPhone());
        c.setPasswordHash(encoder.encode(form.getPassword()));
        c.setRole(Role.CUSTOMER);
        return customers.save(c);
    }

    /** Връща клиента при верни данни за вход, иначе празен резултат. */
    @Transactional(readOnly = true)
    public Optional<Customer> authenticate(String email, String rawPassword) {
        if (email == null || rawPassword == null) return Optional.empty();
        return customers.findByEmailIgnoreCase(email.trim())
                .filter(c -> encoder.matches(rawPassword, c.getPasswordHash()));
    }

    @Transactional(readOnly = true)
    public Optional<Customer> findById(Long id) { return customers.findById(id); }

    public Customer updateProfile(Long customerId, ProfileForm form) {
        Customer c = customers.findById(customerId).orElseThrow(() -> new BusinessException("Потребителят не е намерен."));
        c.setFirstName(form.getFirstName().trim());
        c.setLastName(form.getLastName().trim());
        c.setPhone(form.getPhone());
        if (form.getNewPassword() != null && !form.getNewPassword().isBlank()) {
            if (form.getNewPassword().length() < 6) {
                throw new BusinessException("Новата парола трябва да е поне 6 символа.");
            }
            c.setPasswordHash(encoder.encode(form.getNewPassword()));
        }
        return customers.save(c);
    }

    // ---------------- Адреси ----------------

    @Transactional(readOnly = true)
    public List<Address> addressesOf(Long customerId) {
        return addresses.findByCustomerIdOrderByDefaultAddressDescIdAsc(customerId);
    }

    public Address addAddress(Long customerId, AddressForm form) {
        Customer c = customers.findById(customerId).orElseThrow(() -> new BusinessException("Потребителят не е намерен."));
        boolean first = addresses.findByCustomerIdOrderByDefaultAddressDescIdAsc(customerId).isEmpty();
        Address a = new Address();
        a.setCustomer(c);
        a.setStreet(form.getStreet().trim());
        a.setCity(form.getCity().trim());
        a.setPostalCode(form.getPostalCode().trim());
        a.setCountry(form.getCountry().trim());
        a.setDefaultAddress(false);
        a = addresses.save(a);
        if (first || form.isDefaultAddress()) setDefault(customerId, a.getId());
        return a;
    }

    public void setDefault(Long customerId, Long addressId) {
        for (Address a : addresses.findByCustomerIdOrderByDefaultAddressDescIdAsc(customerId)) {
            a.setDefaultAddress(a.getId().equals(addressId));
        }
    }

    public void deleteAddress(Long customerId, Long addressId) {
        Address a = addresses.findByIdAndCustomerId(addressId, customerId)
                .orElseThrow(() -> new BusinessException("Адресът не е намерен."));
        if (shipments.existsByAddressId(addressId)) {
            throw new BusinessException("Адресът е използван в поръчка и не може да бъде изтрит.");
        }
        a.getCustomer().getAddresses().remove(a);   // синхронизира колекцията (orphanRemoval)
        addresses.delete(a);
    }
}
