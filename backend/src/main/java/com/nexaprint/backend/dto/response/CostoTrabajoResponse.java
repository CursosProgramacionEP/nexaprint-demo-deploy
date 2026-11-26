package com.nexaprint.backend.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record CostoTrabajoResponse(
        List<CostoMaterialResponse> materiales,
        BigDecimal total) {
}
