package com.example.bankingdemo.Service;

import com.example.bankingdemo.dto.CustomerDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomerService {

    CustomerDto createCustomer(CustomerDto customerDto);

    CustomerDto getCustomerById(Long id);

    Page<CustomerDto> getAllCustomers(Pageable pageable);

    CustomerDto updateCustomer(Long id, CustomerDto customerDto);

    void deleteCustomer(Long id);

    CustomerDto getCustomerByPnfl(String pnfl);
}
