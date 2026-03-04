package com.example.bankingdemo.controller;

import com.example.bankingdemo.Service.CardService;
import com.example.bankingdemo.dto.CardDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cards")
@Tag(name = "Cards", description = "Card management")
public class CardController {

    @Autowired
    private CardService cardService;

    @PostMapping
    @Operation(summary = "Create a new card")
    public ResponseEntity<CardDto> createCard(@Valid @RequestBody CardDto cardDto) {
        CardDto created = cardService.createCard(cardDto);
        return ResponseEntity.accepted().body(created);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get card by ID")
    public ResponseEntity<CardDto> getCardById(@PathVariable Long id) {
        CardDto card = cardService.getCardById(id);
        return ResponseEntity.ok(card);
    }

    @GetMapping("/hisob/{hisobRaqam}")
    @Operation(summary = "Get card by hisob raqam")
    public ResponseEntity<CardDto> getCardByHisobRaqam(@PathVariable String hisobRaqam) {
        CardDto card = cardService.getCardByHisobRaqam(hisobRaqam);
        return ResponseEntity.ok(card);
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get all cards of a customer")
    public ResponseEntity<Page<CardDto>> getCardsByCustomerId(
            @PathVariable Long customerId,
            Pageable pageable) {
        Page<CardDto> cards = cardService.getCardsByCustomerId(customerId, pageable);
        return ResponseEntity.ok(cards);
    }

    @GetMapping
    @Operation(summary = "Get all cards (admin)")
    public ResponseEntity<Page<CardDto>> getAllCards(Pageable pageable) {
        Page<CardDto> cards = cardService.getAllCards(pageable);
        return ResponseEntity.ok(cards);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update card details")
    public ResponseEntity<CardDto> updateCard(
            @PathVariable Long id,
            @RequestBody CardDto cardDto) {
        CardDto updated = cardService.updateCard(id, cardDto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete card (soft delete)")
    public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
        cardService.deleteCard(id);
        return ResponseEntity.noContent().build();
    }
}
