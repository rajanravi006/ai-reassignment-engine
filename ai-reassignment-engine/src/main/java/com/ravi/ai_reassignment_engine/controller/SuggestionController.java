package com.ravi.ai_reassignment_engine.controller;

import com.ravi.ai_reassignment_engine.domain.SuggestionStatus;
import com.ravi.ai_reassignment_engine.dto.response.SuggestionResponse;
import com.ravi.ai_reassignment_engine.service.SuggestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/suggestions")
@RequiredArgsConstructor
public class SuggestionController {

    private final SuggestionService suggestionService;

    @GetMapping
    public ResponseEntity<List<SuggestionResponse>> findAll(
            @RequestParam(required = false) SuggestionStatus status) {
        return ResponseEntity.ok(suggestionService.findAll(status));
    }

    @PatchMapping("/{id}/accept")
    public ResponseEntity<SuggestionResponse> accept(@PathVariable Long id) {
        return ResponseEntity.ok(suggestionService.acceptSuggestion(id));
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<SuggestionResponse> reject(@PathVariable Long id) {
        return ResponseEntity.ok(suggestionService.rejectSuggestion(id));
    }
}
