package com.example.bankingdemo.Service;
import com.example.bankingdemo.Entity.Cards;
import com.example.bankingdemo.dto.CardDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CardService {

    CardDto createCard(CardDto cardDto);

    CardDto getCardById(Long id);

    CardDto getCardByHisobRaqam(String hisobRaqam);

    Page<CardDto> getCardsByCustomerId(Long customerId, Pageable pageable);

    Page<CardDto> getAllCards(Pageable pageable);

    CardDto updateCard(Long id, CardDto cardDto);

    void deleteCard(Long id);

    Cards getCardEntityById(Long id); // For internal use
}
