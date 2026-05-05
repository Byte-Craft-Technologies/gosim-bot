package fr.gosim.bot.api.feature.bot.application.core.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateBotRequest(@NotBlank String name) {}
