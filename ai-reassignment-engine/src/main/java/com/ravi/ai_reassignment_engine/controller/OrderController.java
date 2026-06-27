package com.ravi.ai_reassignment_engine.controller;

import com.ravi.ai_reassignment_engine.domain.OrderStatus;
import com.ravi.ai_reassignment_engine.domain.TriggerReason;
import com.ravi.ai_reassignment_engine.dto.request.CreateOrderRequest;
import com.ravi.ai_reassignment_engine.dto.response.OrderResponse;
import com.ravi.ai_reassignment_engine.dto.response.SuggestionResponse;
import com.ravi.ai_reassignment_engine.service.OrderService;
import com.ravi.ai_reassignment_engine.service.SuggestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final SuggestionService suggestionService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(request));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> findAll(
            @RequestParam(required = false) OrderStatus status) {
        return ResponseEntity.ok(orderService.findAll(status));
    }

    @PostMapping("/{id}/suggest")
    public ResponseEntity<SuggestionResponse> suggest(@PathVariable String id) {
        var order = orderService.findById(id);
        SuggestionResponse response = suggestionService.generateAndSave(order, TriggerReason.INITIAL);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
