package com.ravi.ai_reassignment_engine.exception;

public class SuggestionNotFoundException extends RuntimeException {
    public SuggestionNotFoundException(Long suggestionId) {
        super("Suggestion not found: " + suggestionId);
    }
}
