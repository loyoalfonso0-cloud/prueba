package com.de.escritorio.escritorio.controller;

import com.de.escritorio.escritorio.exception.ResourceNotFoundException;
import com.de.escritorio.escritorio.model.Venta;
import com.de.escritorio.escritorio.model.VentaItem;
import com.de.escritorio.escritorio.payload.FacturaRequest;
import com.de.escritorio.escritorio.service.AuditService;
import com.de.escritorio.escritorio.service.ReportService;
import com.de.escritorio.escritorio.service.VentaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.math.BigDecimal;

/**
 * Controlador para la gestión de ventas
 */
@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    private final VentaService ventaService;
    private final AuditService auditService;
    private final ReportService reportService;

    @Autowired
    public VentaController(VentaService ventaService, AuditService auditService, ReportService reportService) {
        this.ventaService = ventaService;
        this.auditService = auditService;
        this.reportService = reportService;
    }

    /**
     * Obtiene todas las ventas
     * @return lista de ventas
     */
    @GetMapping
    public ResponseEntity<List<Venta>> getAll() {
        List<Venta> ventas = ventaService.findAll();
        auditService.logBusiness("GET_ALL_VENTAS", "Retrieved all sales", null);
        return ResponseEntity.ok(ventas);
    }

    /**
     * Obtiene una venta por ID
     * @param id ID de la venta
     * @return venta encontrada o no encontrada
     */
    @GetMapping("/{id}")
    public ResponseEntity<Venta> getById(@PathVariable Long id) {
        return ventaService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Crea una nueva venta
     * @param venta venta a crear
     * @return venta creada
     */
    @PostMapping
    public ResponseEntity<Venta> create(@Valid @RequestBody Venta venta) {
        Venta ventaCreada = ventaService.create(venta);
        auditService.logVenta("CREATE", ventaCreada.getId(), "New sale created");
        return ResponseEntity.status(HttpStatus.CREATED).body(ventaCreada);
    }

    /**
     * Factura una venta
     * @param req solicitud de facturación
     * @return venta facturada
     */
    @PostMapping("/facturar")
    public ResponseEntity<Venta> facturar(@Valid @RequestBody FacturaRequest req){
        Venta v = new Venta();
        List<VentaItem> items = req.getItems().stream().map(it -> {
            VentaItem vi = new VentaItem();
            vi.setNombre(it.getNombre());
            vi.setPrecio(BigDecimal.valueOf(it.getPrecio()));
            vi.setCantidad(it.getCantidad());
            return vi;
        }).collect(Collectors.toList());
        v.setItems(items);
        v.setTotalBs(BigDecimal.valueOf(req.getTotalBs()));
        v.setTasa(BigDecimal.valueOf(req.getTasa()));
        v.setMetodoPago(req.getMetodoPago());
        v.setRecibidoBs(BigDecimal.valueOf(req.getRecibidoBs()));
        v.setRecibidoUsd(BigDecimal.valueOf(req.getRecibidoUsd()));
        
        Venta ventaFacturada = ventaService.create(v);
        auditService.logVenta("FACTURAR", ventaFacturada.getId(), "Sale invoiced");
        return ResponseEntity.ok(ventaFacturada);
    }

    /**
     * Actualiza una venta
     * @param id ID de la venta
     * @param venta venta a actualizar
     * @return venta actualizada o no encontrada
     */
    @PutMapping("/{id}")
    public ResponseEntity<Venta> update(@PathVariable Long id, @RequestBody Venta venta) {
        return ventaService.findById(id)
                .map(existing -> {
                    venta.setId(id);
                    return ResponseEntity.ok(ventaService.save(venta));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (ventaService.findById(id).isPresent()) {
            ventaService.deleteById(id);
            auditService.logVenta("DELETE", id, "Sale deleted");
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Obtiene ventas de hoy
     * @return lista de ventas del día
     */
    @GetMapping("/hoy")
    public ResponseEntity<List<Venta>> getTodaySales() {
        List<Venta> ventas = ventaService.findTodaySales();
        auditService.logBusiness("GET_TODAY_SALES", "Retrieved today's sales", null);
        return ResponseEntity.ok(ventas);
    }

    /**
     * Obtiene ventas por rango de fechas
     * @param fechaInicio fecha de inicio
     * @param fechaFin fecha de fin
     * @return lista de ventas en el rango
     */
    @GetMapping("/rango")
    public ResponseEntity<List<Venta>> getSalesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        List<Venta> ventas = ventaService.findByFechaRange(fechaInicio, fechaFin);
        auditService.logBusiness("GET_SALES_BY_RANGE", 
                String.format("Retrieved sales from %s to %s", fechaInicio, fechaFin), null);
        return ResponseEntity.ok(ventas);
    }

    /**
     * Obtiene estadísticas del día
     * @return estadísticas del día
     */
    @GetMapping("/estadisticas/hoy")
    public ResponseEntity<Map<String, Object>> getTodayStats() {
        Map<String, Object> stats = reportService.getDailyReport(LocalDate.now());
        return ResponseEntity.ok(stats);
    }

    /**
     * Obtiene resumen ejecutivo
     * @return resumen ejecutivo
     */
    @GetMapping("/resumen-ejecutivo")
    public ResponseEntity<Map<String, Object>> getExecutiveSummary() {
        Map<String, Object> resumen = reportService.getExecutiveSummary();
        auditService.logBusiness("EXECUTIVE_SUMMARY_REQUEST", "Executive summary requested", null);
        return ResponseEntity.ok(resumen);
    }

    /**
     * Obtiene las ventas más recientes
     * @param limit límite de ventas (default: 10)
     * @return lista de ventas recientes
     */
    @GetMapping("/recientes")
    public ResponseEntity<List<Venta>> getRecentSales(
            @RequestParam(defaultValue = "10") int limit) {
        List<Venta> ventas = reportService.getRecentSales(limit);
        return ResponseEntity.ok(ventas);
    }

    /**
     * Obtiene estadísticas por método de pago
     * @param fechaInicio fecha de inicio
     * @param fechaFin fecha de fin
     * @return estadísticas por método de pago
     */
    @GetMapping("/estadisticas/metodo-pago")
    public ResponseEntity<Map<String, Object>> getPaymentMethodStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        Map<String, Object> stats = reportService.getPaymentMethodStats(fechaInicio, fechaFin);
        return ResponseEntity.ok(stats);
    }
}