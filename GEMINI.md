# Project Overview
This repository contains the backend service for a system consisting of an admin panel (back-office) and a customer-facing frontend. It exposes REST APIs configured via OpenAPI.

# Development Guidelines for Gemini

This document provides critical guidelines for future iterations on this codebase. Gemini must adhere to these rules when implementing new features or modifying existing APIs.

## 1. API-First Workflow (OpenAPI)
*   **Before writing code**: Any new endpoints, modifications to request/response schemas, or routing changes must be defined first in [openapi.yaml](src/main/resources/api/openapi.yaml).
*   **Generate Code**: After modifying the spec, run `./gradlew openApiGenerate` to generate updated Kotlin interfaces and DTOs.
*   **Implementation**: Implement the generated interface inside controllers (do not modify generated files manually).

## 2. Testing Requirements
For every new endpoint or feature, the following tests must be implemented:
*   **Unit Tests**: Test core business logic and helper functions in isolation. Use mocks (`io.mockk:mockk` or Mockito) to stub dependencies (e.g., service or repository interfaces).
*   **Integration Tests**:
    *   **Controller Tests**: Use `@WebMvcTest` to verify HTTP endpoints, request validations, serializations, and response status codes.
    *   **Data JPA / DB Tests**: Verify repository queries and database interactions.
    *   **End-to-End/SpringBoot Tests**: Use `@SpringBootTest` with a running context where needed to verify complete flow integration.
