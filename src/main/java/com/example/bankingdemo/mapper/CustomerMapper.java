package com.example.bankingdemo.mapper;
import com.example.bankingdemo.Entity.Customers;
import com.example.bankingdemo.dto.CustomerDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CustomerMapper {

    public CustomerDto toDto(Customers customer) {
        if (customer == null) {
            return null;
        }
        return CustomerDto.builder()
                .id(customer.getId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .pnfl(customer.getPnfl())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }

    public List<CustomerDto> toDtoList(List<Customers> customers) {
        return customers.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Customers toEntity(CustomerDto customerDto) {
        if (customerDto == null) {
            return null;
        }
        Customers customer = new Customers();
        customer.setId(customerDto.getId());
        customer.setFirstName(customerDto.getFirstName());
        customer.setLastName(customerDto.getLastName());
        customer.setPnfl(customerDto.getPnfl());
        return customer;
    }
}
