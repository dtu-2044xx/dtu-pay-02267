package userService.dto;

import userService.entities.Merchant;

public record MerchantMsg(CorrelationId correlationId, Merchant merchant) {}
