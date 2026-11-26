package com.nexaprint.backend.dto.request;

import jakarta.validation.constraints.*;

public record PasswordRecoveryRequest(@NotBlank @Email @Size(max = 254) String email) {}
