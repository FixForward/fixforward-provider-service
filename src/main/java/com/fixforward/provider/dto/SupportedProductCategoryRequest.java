package com.fixforward.provider.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record SupportedProductCategoryRequest(@NotNull UUID productCategoryId) {}
