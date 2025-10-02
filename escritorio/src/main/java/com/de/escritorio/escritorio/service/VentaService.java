package com.de.escritorio.escritorio.service;

import com.de.escritorio.escritorio.exception.ResourceNotFoundException;
import com.de.escritorio.escritorio.exception.StockInsufficientException;
import com.de.escritorio.escritorio.exception.ValidationException;
import com.de.escritorio.escritorio.model.Medicamento;
import com.de.escritorio.escritorio.model.Venta;
import com.de.escritorio.escritorio.model.VentaItem;
import com.de.escritorio.escritorio.repository.MedicamentoRepository;
import com.de.escritorio.escritorio.repository.VentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Servicio profesional para la gestión de ventas
 * Incluye validaciones, cálculos automáticos y control de inventario
 */
@Service
@Transactional
public class VentaService {

    private final VentaRepository ventaRepository;
    private final MedicamentoRepository medicamentoRepository;

    @Autowired
    public VentaService(VentaRepository ventaRepository, MedicamentoRepository medicamentoRepository) {
        this.ventaRepository = ventaRepository;
        this.medicamentoRepository = medicamentoRepository;
    }

    /**
     * Obtiene todas las ventas
     * @return lista de ventas ordenadas por fecha de creación
     */
    @Transactional(readOnly = true)
    public List<Venta> findAll() {
        return ventaRepository.findAllByOrderByCreadoEnDesc();
    }

    /**
     * Obtiene todas las ventas de un rango de fechas
     * @param fechaInicio fecha de inicio
     * @param fechaFin fecha de fin
     * @return lista de ventas en el rango
     */
    @Transactional(readOnly = true)
    public List<Venta> findByFechaRange(LocalDate fechaInicio, LocalDate fechaFin) {
        LocalDateTime inicio = fechaInicio.atStartOfDay();
        LocalDateTime fin = fechaFin.atTime(23, 59, 59);
        return ventaRepository.findByCreadoEnBetween(inicio, fin);
    }

    /**
     * Obtiene todas las ventas de hoy
     * @return lista de ventas del día actual
     */
    @Transactional(readOnly = true)
    public List<Venta> findTodaySales() {
        LocalDate hoy = LocalDate.now();
        return findByFechaRange(hoy, hoy);
    }

    /**
     * Busca una venta por ID
     * @param id ID de la venta
     * @return venta encontrada o vacío
     */
    @Transactional(readOnly = true)
    public Optional<Venta> findById(Long id) {
        if (id == null || id <= 0) {
            throw new ValidationException("ID de venta inválido");
        }
        return ventaRepository.findById(id);
    }

    /**
     * Crea una nueva venta con validaciones y cálculos automáticos
     * @param venta venta a crear
     * @return venta creada
     */
    public Venta create(Venta venta) {
        validateVenta(venta);
        
        // Calcular totales automáticamente
        calculateTotals(venta);
        
        // Validar y actualizar stock
        validateAndUpdateStock(venta);
        
        // Establecer fecha de creación
        venta.setCreadoEn(LocalDateTime.now());
        
        return ventaRepository.save(venta);
    }

    /**
     * Actualiza una venta existente
     * @param id ID de la venta
     * @param ventaDatos datos actualizados
     * @return venta actualizada
     */
    public Venta update(Long id, Venta ventaDatos) {
        Venta ventaExistente = findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta", id));
        
        validateVenta(ventaDatos);
        
        // Restaurar stock de la venta anterior
        restoreStock(ventaExistente);
        
        // Actualizar datos
        ventaExistente.setItems(ventaDatos.getItems());
        ventaExistente.setTasa(ventaDatos.getTasa());
        ventaExistente.setMetodoPago(ventaDatos.getMetodoPago());
        ventaExistente.setRecibidoBs(ventaDatos.getRecibidoBs());
        ventaExistente.setRecibidoUsd(ventaDatos.getRecibidoUsd());
        
        // Recalcular totales
        calculateTotals(ventaExistente);
        
        // Validar y actualizar stock
        validateAndUpdateStock(ventaExistente);
        
        return ventaRepository.save(ventaExistente);
    }

    /**
     * Elimina una venta y restaura el stock
     * @param id ID de la venta
     */
    public void deleteById(Long id) {
        Venta venta = findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta", id));
        
        // Restaurar stock
        restoreStock(venta);
        
        ventaRepository.deleteById(id);
    }

    /**
     * Obtiene el total de ventas del día
     * @return total en Bs
     */
    @Transactional(readOnly = true)
    public BigDecimal getTodayTotal() {
        return findTodaySales().stream()
                .map(Venta::getTotalBs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Obtiene el total de ventas en un rango de fechas
     * @param fechaInicio fecha de inicio
     * @param fechaFin fecha de fin
     * @return total en Bs
     */
    @Transactional(readOnly = true)
    public BigDecimal getTotalByDateRange(LocalDate fechaInicio, LocalDate fechaFin) {
        return findByFechaRange(fechaInicio, fechaFin).stream()
                .map(Venta::getTotalBs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Obtiene estadísticas de ventas del día
     * @return array con [totalBs, totalUsd, cantidadVentas]
     */
    @Transactional(readOnly = true)
    public Object[] getTodayStats() {
        List<Venta> ventasHoy = findTodaySales();
        
        BigDecimal totalBs = ventasHoy.stream()
                .map(Venta::getTotalBs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalUsd = ventasHoy.stream()
                .map(v -> v.getTotalBs().divide(v.getTasa(), 2, RoundingMode.HALF_UP))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        int cantidadVentas = ventasHoy.size();
        
        return new Object[]{totalBs, totalUsd, cantidadVentas};
    }

    /**
     * Valida los datos de una venta
     * @param venta venta a validar
     */
    private void validateVenta(Venta venta) {
        if (venta == null) {
            throw new ValidationException("Venta no puede ser nula");
        }
        
        if (venta.getItems() == null || venta.getItems().isEmpty()) {
            throw new ValidationException("La venta debe tener al menos un item");
        }
        
        if (venta.getTasa() == null || venta.getTasa().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("La tasa de cambio debe ser mayor a 0");
        }
        
        if (venta.getMetodoPago() == null) {
            throw new ValidationException("El método de pago es requerido");
        }
        
        // Validar items
        for (VentaItem item : venta.getItems()) {
            if (item.getCantidad() == null || item.getCantidad() <= 0) {
                throw new ValidationException("cantidad", "La cantidad debe ser mayor a 0");
            }
            if (item.getPrecio() == null || item.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ValidationException("precio", "El precio debe ser mayor a 0");
            }
            if (item.getNombre() == null || item.getNombre().trim().isEmpty()) {
                throw new ValidationException("nombre", "El nombre del item es requerido");
            }
        }
    }

    /**
     * Calcula los totales de la venta automáticamente
     * @param venta venta a calcular
     */
    private void calculateTotals(Venta venta) {
        BigDecimal subtotal = venta.getItems().stream()
                .map(item -> item.getPrecio().multiply(BigDecimal.valueOf(item.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        venta.setTotalBs(subtotal);
    }

    /**
     * Valida el stock y lo actualiza
     * @param venta venta a procesar
     */
    private void validateAndUpdateStock(Venta venta) {
        for (VentaItem item : venta.getItems()) {
            // Buscar medicamento por nombre (asumiendo que el nombre es único)
            Optional<Medicamento> medicamentoOpt = medicamentoRepository.findByNombre(item.getNombre());
            
            if (medicamentoOpt.isPresent()) {
                Medicamento medicamento = medicamentoOpt.get();
                
                if (!medicamento.isActivo()) {
                    throw new IllegalStateException("El medicamento " + item.getNombre() + " no está activo");
                }
                
                if (medicamento.getStock() < item.getCantidad()) {
                    throw new StockInsufficientException(item.getNombre(), medicamento.getStock(), item.getCantidad());
                }
                
                // Actualizar stock
                medicamento.setStock(medicamento.getStock() - item.getCantidad());
                medicamentoRepository.save(medicamento);
            } else {
                // Si no es un medicamento registrado, solo registrar la venta
                // (para productos no medicamentos)
            }
        }
    }

    /**
     * Restaura el stock de una venta
     * @param venta venta a procesar
     */
    private void restoreStock(Venta venta) {
        for (VentaItem item : venta.getItems()) {
            Optional<Medicamento> medicamentoOpt = medicamentoRepository.findByNombre(item.getNombre());
            
            if (medicamentoOpt.isPresent()) {
                Medicamento medicamento = medicamentoOpt.get();
                medicamento.setStock(medicamento.getStock() + item.getCantidad());
                medicamentoRepository.save(medicamento);
            }
        }
    }

    /**
     * Verifica si una venta existe
     * @param id ID de la venta
     * @return true si existe, false en caso contrario
     */
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return id != null && id > 0 && ventaRepository.existsById(id);
    }

    /**
     * Cuenta el total de ventas
     * @return número de ventas
     */
    @Transactional(readOnly = true)
    public long count() {
        return ventaRepository.count();
    }

    /**
     * Guarda una venta (método simple para compatibilidad)
     * @param venta venta a guardar
     * @return venta guardada
     */
    public Venta save(Venta venta) {
        return ventaRepository.save(venta);
    }
}