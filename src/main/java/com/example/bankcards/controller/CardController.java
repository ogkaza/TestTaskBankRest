package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.TransferDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }


    @Operation(summary = "Create a new card for the authenticated user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Card created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    @PostMapping("/cards")
    public ResponseEntity<CardDto> createCard(@RequestBody CardDto cardDto,
                                              @AuthenticationPrincipal User user) {
        CardDto createdCard = cardService.createCard(cardDto, user);
        return ResponseEntity.ok(createdCard);
    }

    @Operation(summary = "Transfer money between user's cards")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transfer successful"),
            @ApiResponse(responseCode = "400", description = "Invalid input or insufficient balance"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/cards/transfer")
    public ResponseEntity<String> transfer(@RequestBody TransferDto transferDto,
                                           @AuthenticationPrincipal User user){
        cardService.transfer(transferDto, user);
        return ResponseEntity.ok("Transfer successful");
    }

    @Operation(summary = "Get paginated list of user's cards")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of cards returned"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @GetMapping("/cards")
    public ResponseEntity<Page<CardDto>> getUserCards(@AuthenticationPrincipal User user, Pageable pageable) {
        Page<CardDto> cards = cardService.getUserCards(user, pageable);
        return ResponseEntity.ok(cards);
    }

    @Operation(summary = "Get a card by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Card found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Card not found")
    })
    @GetMapping("/cards/{id}")
    public ResponseEntity<CardDto> getCardById(@PathVariable Long id, @AuthenticationPrincipal User user) {
        CardDto card = cardService.getCardById(id, user);
        return ResponseEntity.ok(card);
    }

    @Operation(summary = "Block a card (user)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Card blocked successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Card not found")
    })
    @PostMapping("/cards/{id}/block")
    public ResponseEntity<String> blockCard(@PathVariable Long id, @AuthenticationPrincipal User user) {
        cardService.blockCard(id, user);
        return ResponseEntity.ok("Card blocked successfully");
    }

    @Operation(summary = "Create a card for a specific user (admin)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Card created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/admin/cards")
    public ResponseEntity<CardDto> createCardForUser(@RequestBody CardDto cardDto, @RequestParam Long userId) {
        CardDto createdCard = cardService.createCardForUser(cardDto, userId);
        return ResponseEntity.ok(createdCard);
    }

    @Operation(summary = "Get paginated list of all cards (admin)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of cards returned"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @GetMapping("/admin/cards")
    public ResponseEntity<Page<CardDto>> getAllCards(Pageable pageable) {
        Page<CardDto> cards = cardService.getAllCards(pageable);
        return ResponseEntity.ok(cards);
    }

    @Operation(summary = "Block a card (admin)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Card blocked successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Card not found")
    })
    @PostMapping("/admin/cards/{id}/block")
    public ResponseEntity<String> blockCardAdmin(@PathVariable Long id) {
        cardService.blockCardAdmin(id);
        return ResponseEntity.ok("Card blocked successfully");
    }

    @Operation(summary = "Activate a card (admin)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Card activated successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Card not found")
    })
    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> activateCard(@PathVariable Long id) {
        cardService.activateCard(id);
        return ResponseEntity.ok("Card activated successfully");
    }

    @Operation(summary = "Delete a card (admin)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Card deleted successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Card not found")
    })
    @DeleteMapping("/admin/cards/{id}")
    public ResponseEntity<String> deleteCardAdmin(@PathVariable Long id) {
        cardService.deleteCardAdmin(id);
        return ResponseEntity.ok("Card deleted successfully");
    }

    @Operation(summary = "Search user's cards by card number or status")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of cards returned"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @GetMapping("/cards/search")
    public ResponseEntity<Page<CardDto>> searchUserCards(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) String cardNumber,
            @RequestParam(required = false) String status,
            Pageable pageable) {
        Page<CardDto> cards = cardService.searchUserCards(user, cardNumber, status, pageable);
        return ResponseEntity.ok(cards);
    }
}
