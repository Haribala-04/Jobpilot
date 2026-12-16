package com.jobpilot.ai;

import java.util.List;

/**
 * Provider-independent boundary for the future Personal AI Career Assistant (NOT implemented in the MVP).
 * A Spring AI (or any other) implementation can be added later without changing controllers or services.
 * Requirements for that implementation: API keys stay on the backend, every call is authenticated and rate limited,
 * usage and conversations are stored per user, and answers may only use data returned by {@link CareerTools}.
 */
public interface AiProvider {

    record Message(String role, String content) {}

    String complete(List<Message> conversation, CareerTools tools, Long userId);
}
