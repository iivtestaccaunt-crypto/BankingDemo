package com.example.bankingdemo.mapper;

import com.example.bankingdemo.Entity.Cards;
import com.example.bankingdemo.dto.CardDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CardMapper {

    public CardDto toDto(Cards card) {
        if (card == null) {
            return null;
        }
        return CardDto.builder()
                .id(card.getId())
                .pnfl(card.getPnfl())
                .hisobRaqam(card.getHisobRaqam())
                .customerId(card.getCustomerId() != null ? card.getCustomerId().getId() : null)
                .createdAt(card.getCreatedAt())
                .updatedAt(card.getUpdatedAt())
                .build();
    }

    public List<CardDto> toDtoList(List<Cards> cards) {
        return cards.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Cards toEntity(CardDto cardDto) {
        if (cardDto == null) {
            return null;
        }
        Cards card = new Cards();
        card.setId(cardDto.getId());
        card.setPnfl(cardDto.getPnfl());
        card.setHisobRaqam(cardDto.getHisobRaqam());
        return card;
    }
}
