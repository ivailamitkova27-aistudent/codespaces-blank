package com.fashionshop.repository;

import com.fashionshop.model.Address;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findByCustomerIdOrderByDefaultAddressDescIdAsc(Long customerId);
    Optional<Address> findByIdAndCustomerId(Long id, Long customerId);
}
