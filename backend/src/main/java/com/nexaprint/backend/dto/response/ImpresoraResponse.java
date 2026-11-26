package com.nexaprint.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImpresoraResponse {
    private Long id;
    private String nombre;
    private String modelo;
    private String descripcion;
    private String tipo;
    private String estado;
}
