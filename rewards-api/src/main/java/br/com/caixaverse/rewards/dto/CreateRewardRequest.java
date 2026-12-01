package br.com.caixaverse.rewards.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateRewardRequest(
        @NotBlank @Size(max = 255) String name,
        @Positive int points
) {}
