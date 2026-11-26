package com.nexaprint.backend.service.impl;

import com.nexaprint.backend.dto.request.InsumoRequest;
import com.nexaprint.backend.dto.response.InsumoResponse;
import com.nexaprint.backend.entity.Insumo;
import com.nexaprint.backend.enums.CategoriaInsumo;
import com.nexaprint.backend.enums.EstadoInsumo;
import com.nexaprint.backend.exception.InsumoYaExisteException;
import com.nexaprint.backend.exception.ResourceNotFoundException;
import com.nexaprint.backend.repository.InsumoRepository;
import com.nexaprint.backend.service.InsumoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@org.springframework.transaction.annotation.Transactional
@RequiredArgsConstructor
public class InsumoServiceImpl implements InsumoService {

    private final InsumoRepository insumoRepository;
    private final com.nexaprint.backend.service.MovimientoService movimientos;

    /**
     * Valida y registra un insumo, dejando trazabilidad de su stock inicial.
     *
     * @param request datos validados de la operación
     * @return insumo creado con el estado de stock calculado
     * @throws InsumoYaExisteException si otro insumo utiliza el mismo nombre
     * @throws IllegalArgumentException si el stock o el mínimo exceden los límites permitidos
     * @author Grupo 07
     */
    @Override
    public InsumoResponse crear(InsumoRequest request) {
        validarStock(request.getStockActual(), request.getStockMinimo(), request.getCapacidadMaxima());
        if (insumoRepository.existsByNombreIgnoreCase(request.getNombre())) {
            throw new InsumoYaExisteException("Ya existe un insumo con el nombre: " + request.getNombre());
        }

        Insumo insumo = Insumo.builder()
                .nombre(request.getNombre())
                .categoria(request.getCategoria())
                .unidadMedida(request.getUnidadMedida())
                .stockActual(request.getStockActual())
                .stockMinimo(request.getStockMinimo())
                .capacidadMaxima(request.getCapacidadMaxima())
                .costoUnitario(request.getCostoUnitario())
                .build();

        insumoRepository.save(insumo);
        movimientos.registrar(insumo, 0, insumo.getStockActual(), "ALTA", "Registro inicial del insumo");
        return mapToResponse(insumo);
    }

    /**
     * Consulta todos los insumos registrados y convierte las entidades en respuestas de API.
     *
     * @return registros consultados, o una lista vacía si no hay resultados
     * @author Grupo 07
     */
    @Override
    public List<InsumoResponse> listarTodos() {
        return insumoRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Consulta los insumos de una categoría del catálogo.
     *
     * @param categoria categoría del catálogo por la que se filtra
     * @return registros consultados, o una lista vacía si no hay resultados
     * @throws IllegalArgumentException si la categoría no existe
     * @author Grupo 07
     */
    @Override
    public List<InsumoResponse> listarPorCategoria(String categoria) {
        CategoriaInsumo categoriaEnum = CategoriaInsumo.valueOf(categoria.toUpperCase());
        return insumoRepository.findByCategoria(categoriaEnum).stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Obtiene un insumo por identificador.
     *
     * @param id identificador del recurso solicitado
     * @return datos resultantes de la operación
     * @throws ResourceNotFoundException si no existe el insumo
     * @author Grupo 07
     */
    @Override
    public InsumoResponse obtenerPorId(Long id) {
        Insumo insumo = buscarPorId(id);
        return mapToResponse(insumo);
    }

    /**
     * Actualiza un insumo y registra un ajuste cuando cambia su cantidad disponible.
     *
     * @param id identificador del recurso solicitado
     * @param request datos validados de la operación
     * @return datos resultantes de la operación
     * @throws InsumoYaExisteException si el nuevo nombre ya está registrado
     * @throws IllegalArgumentException si las cantidades incumplen los límites de stock
     * @author Grupo 07
     */
    @Override
    public InsumoResponse actualizar(Long id, InsumoRequest request) {
        validarStock(request.getStockActual(), request.getStockMinimo(), request.getCapacidadMaxima());
        Insumo insumo = buscarPorId(id);
        double anterior = insumo.getStockActual();
        if (!insumo.getNombre().equalsIgnoreCase(request.getNombre())
                && insumoRepository.existsByNombreIgnoreCase(request.getNombre()))
            throw new InsumoYaExisteException("Ya existe un insumo con ese nombre");

        insumo.setNombre(request.getNombre());
        insumo.setCategoria(request.getCategoria());
        insumo.setUnidadMedida(request.getUnidadMedida());
        insumo.setStockActual(request.getStockActual());
        insumo.setStockMinimo(request.getStockMinimo());
        insumo.setCapacidadMaxima(request.getCapacidadMaxima());
        insumo.setCostoUnitario(request.getCostoUnitario());
        insumo.calcularEstado();
        if (Double.compare(anterior, insumo.getStockActual()) != 0)
            movimientos.registrar(insumo, anterior, insumo.getStockActual(), "AJUSTE", "Edicion administrativa del stock");

        insumoRepository.save(insumo);
        return mapToResponse(insumo);
    }

    /**
     * Registra la baja del stock y elimina el insumo conservando el historial de movimientos.
     *
     * @param id identificador del recurso solicitado
     * @author Grupo 07
     */
    @Override
    public void eliminar(Long id) {
        Insumo insumo = buscarPorId(id);
        movimientos.registrar(insumo, insumo.getStockActual(), 0, "BAJA", "Baja administrativa del insumo");
        insumoRepository.delete(insumo);
    }

    /**
     * Consulta los insumos sin stock o cuyo stock está en el mínimo o por debajo.
     *
     * @return registros consultados, o una lista vacía si no hay resultados
     * @author Grupo 07
     */
    @Override
    public List<InsumoResponse> listarAlertas() {
        return insumoRepository.findByEstadoIn(List.of(EstadoInsumo.STOCK_BAJO, EstadoInsumo.SIN_STOCK)).stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Obtiene el insumo con bloqueo de escritura para serializar cambios de stock.
     *
     * @param id identificador del recurso solicitado
     * @return datos resultantes de la operación
     * @throws ResourceNotFoundException si no existe el insumo
     * @author Grupo 07
     */
    private Insumo buscarPorId(Long id) {
        return insumoRepository.bloquearPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Insumo no encontrado con id: " + id));
    }

    /**
     * Convierte un insumo en su representación pública, incluyendo cantidades, estado y fechas.
     *
     * @param insumo insumo al que corresponde la operación
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    private InsumoResponse mapToResponse(Insumo insumo) {
        return InsumoResponse.builder()
                .id(insumo.getId())
                .nombre(insumo.getNombre())
                .categoria(insumo.getCategoria().name())
                .unidadMedida(insumo.getUnidadMedida().name())
                .stockActual(insumo.getStockActual())
                .stockMinimo(insumo.getStockMinimo())
                .capacidadMaxima(insumo.getCapacidadMaxima())
                .costoUnitario(insumo.getCostoUnitario())
                .estado(insumo.getEstado().name())
                .fechaCreacion(insumo.getFechaCreacion())
                .fechaActualizacion(insumo.getFechaActualizacion())
                .build();
    }

    /**
     * Aplica una entrada o salida de stock bajo bloqueo y registra cantidad, usuario, fecha y motivo.
     *
     * @param id identificador del recurso solicitado
     * @param request datos validados de la operación
     * @return insumo actualizado después del movimiento
     * @throws ResourceNotFoundException si no existe el insumo
     * @throws IllegalArgumentException si la cantidad es cero, no es finita o deja el stock fuera de capacidad
     * @author Grupo 07
     */
    public InsumoResponse mover(Long id, com.nexaprint.backend.dto.request.MovimientoRequest request) {
        if (!Double.isFinite(request.cantidad()) || request.cantidad() == 0)
            throw new IllegalArgumentException("La cantidad debe ser distinta de cero y finita");
        Insumo insumo = buscarPorId(id);
        double anterior = insumo.getStockActual();
        double posterior = anterior + request.cantidad();
        validarStock(posterior, insumo.getStockMinimo(), insumo.getCapacidadMaxima());
        insumo.setStockActual(posterior);
        insumo.calcularEstado();
        movimientos.registrar(insumo, anterior, posterior,
            request.cantidad() > 0 ? "ENTRADA" : "SALIDA", request.motivo());
        return mapToResponse(insumoRepository.save(insumo));
    }

    /**
     * Comprueba que stock y mínimo sean finitos, no negativos y no excedan la capacidad.
     *
     * @param stock cantidad disponible que se valida
     * @param minimo umbral de reposición
     * @param capacidad capacidad máxima permitida
     * @throws IllegalArgumentException si alguna cantidad incumple esos límites
     * @author Grupo 07
     */
    private void validarStock(double stock, double minimo, double capacidad) {
        if (!Double.isFinite(stock) || !Double.isFinite(minimo) || !Double.isFinite(capacidad)
                || stock < 0 || minimo < 0 || capacidad < 0 || stock > capacidad || minimo > capacidad)
            throw new IllegalArgumentException("Stock y minimo deben estar entre cero y la capacidad maxima");
    }
}
