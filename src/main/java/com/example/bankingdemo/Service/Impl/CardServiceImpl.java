package com.example.bankingdemo.Service.Impl;

import com.example.bankingdemo.Entity.Cards;
import com.example.bankingdemo.Entity.Customers;
import com.example.bankingdemo.Service.CardService;
import com.example.bankingdemo.Service.CustomerService;
import com.example.bankingdemo.dto.CardDto;
import com.example.bankingdemo.dto.CustomerDto;
import com.example.bankingdemo.mapper.CardMapper;
import com.example.bankingdemo.repository.CardRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// ✅ FIXED: removed all org.apache.kafka.common.errors.ResourceNotFoundException imports
// Replaced with jakarta.persistence.EntityNotFoundException
@Service
public class CardServiceImpl implements CardService {

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private CardMapper cardMapper;

    @Autowired
    private CustomerService customerService;

    @Transactional
    @Override
    public CardDto createCard(CardDto cardDto) {
        if (cardRepository.existsByHisobRaqam(cardDto.getHisobRaqam())) {
            throw new IllegalArgumentException("Card with this Hisob Raqam already exists");
        }

        Cards card = cardMapper.toEntity(cardDto);

        if (cardDto.getCustomerId() != null) {
            CustomerDto customerDto = customerService.getCustomerById(cardDto.getCustomerId());
            Customers customer = new Customers();
            customer.setId(customerDto.getId());
            card.setCustomerId(customer);
        }

        card = cardRepository.save(card);
        return cardMapper.toDto(card);
    }

    @Transactional(readOnly = true)
    @Override
    public CardDto getCardById(Long id) {
        return cardMapper.toDto(getCardEntityById(id));
    }

    @Transactional(readOnly = true)
    @Override
    public CardDto getCardByHisobRaqam(String hisobRaqam) {
        Cards card = cardRepository.findByHisobRaqam(hisobRaqam)
                .orElseThrow(() -> new EntityNotFoundException("Card not found with Hisob Raqam: " + hisobRaqam));
        return cardMapper.toDto(card);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<CardDto> getCardsByCustomerId(Long customerId, Pageable pageable) {
        // ✅ FIXED: was returning ALL cards (findAll), ignoring customerId completely
        return cardRepository.findByCustomerId_Id(customerId, pageable)
                .map(cardMapper::toDto);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<CardDto> getAllCards(Pageable pageable) {
        return cardRepository.findAll(pageable).map(cardMapper::toDto);
    }

    @Transactional
    @Override
    public CardDto updateCard(Long id, CardDto cardDto) {
        Cards card = getCardEntityById(id);

        if (cardDto.getCustomerId() != null) {
            CustomerDto customerDto = customerService.getCustomerById(cardDto.getCustomerId());
            Customers customer = new Customers();
            customer.setId(customerDto.getId());
            card.setCustomerId(customer);
        }

        card.setPnfl(cardDto.getPnfl());
        card.setHisobRaqam(cardDto.getHisobRaqam());
        card = cardRepository.save(card);
        return cardMapper.toDto(card);
    }

    @Transactional
    @Override
    public void deleteCard(Long id) {
        if (!cardRepository.existsActiveById(id)) {
            throw new EntityNotFoundException("Card not found with id: " + id);
        }
        cardRepository.softDeleteById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Cards getCardEntityById(Long id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Card not found with id: " + id));
    }
}
