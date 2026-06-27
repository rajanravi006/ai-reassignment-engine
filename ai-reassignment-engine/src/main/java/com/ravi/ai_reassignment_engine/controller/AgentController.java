package com.ravi.ai_reassignment_engine.controller;

import com.ravi.ai_reassignment_engine.dto.request.UpdateAgentStatusRequest;
import com.ravi.ai_reassignment_engine.dto.response.AgentResponse;
import com.ravi.ai_reassignment_engine.service.AgentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/agents")
@RequiredArgsConstructor
public class AgentController {

    private final AgentService agentService;

    @GetMapping
    public ResponseEntity<List<AgentResponse>> findAll() {
        return ResponseEntity.ok(agentService.findAll());
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<AgentResponse> updateStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateAgentStatusRequest request) {
        return ResponseEntity.ok(agentService.updateStatus(id, request));
    }
}
