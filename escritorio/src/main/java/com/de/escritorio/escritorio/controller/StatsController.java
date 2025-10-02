package com.de.escritorio.escritorio.controller;

import com.de.escritorio.escritorio.service.AuditService;
import com.de.escritorio.escritorio.service.ReportService;
import com.de.escritorio.escritorio.service.UsuarioService;
import com.de.escritorio.escritorio.service.VentaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Controlador para estadísticas y reportes
 */
@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final ReportService reportService;
    private final VentaService ventaService;
    private final UsuarioService usuarioService;
    private final AuditService auditService;

    @Autowired
    public StatsController(ReportService reportService, VentaService ventaService, 
                          UsuarioService usuarioService, AuditService auditService) {
        this.reportService = reportService;
        this.ventaService = ventaService;
        this.usuarioService = usuarioService;
        this.auditService = auditService;
    }

    /**
     * Obtiene el dashboard principal con estadísticas generales
     */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        Map<String, Object> dashboard = new HashMap<>();
        
        // Estadísticas de ventas
        Map<String, Object> ventasHoy = reportService.getDailyReport(LocalDate.now());
        dashboard.put("ventasHoy", ventasHoy);
        
        // Estadísticas de usuarios
        long totalUsuarios = usuarioService.countActiveUsers();
        dashboard.put("totalUsuarios", totalUsuarios);
        
        // Estadísticas de ventas
        long totalVentas = ventaService.count();
        dashboard.put("totalVentas", totalVentas);
        
        // Ventas recientes
        dashboard.put("ventasRecientes", reportService.getRecentSales(5));
        
        auditService.logBusiness("DASHBOARD_ACCESS", "Dashboard accessed", null);
        
        return ResponseEntity.ok(dashboard);
    }

    /**
     * Obtiene estadísticas de ventas por día
     */
    @GetMapping("/ventas/diario")
    public ResponseEntity<Map<String, Object>> getDailySalesStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        Map<String, Object> stats = reportService.getDailyReport(fecha);
        auditService.logBusiness("DAILY_STATS", "Daily sales stats requested for " + fecha, null);
        return ResponseEntity.ok(stats);
    }

    /**
     * Obtiene estadísticas de ventas por rango de fechas
     */
    @GetMapping("/ventas/rango")
    public ResponseEntity<Map<String, Object>> getDateRangeStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        Map<String, Object> stats = reportService.getDateRangeReport(fechaInicio, fechaFin);
        auditService.logBusiness("RANGE_STATS", 
                String.format("Range stats requested from %s to %s", fechaInicio, fechaFin), null);
        return ResponseEntity.ok(stats);
    }

    /**
     * Obtiene estadísticas por método de pago
     */
    @GetMapping("/ventas/metodo-pago")
    public ResponseEntity<Map<String, Object>> getPaymentMethodStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        Map<String, Object> stats = reportService.getPaymentMethodStats(fechaInicio, fechaFin);
        return ResponseEntity.ok(stats);
    }

    /**
     * Obtiene resumen ejecutivo
     */
    @GetMapping("/resumen-ejecutivo")
    public ResponseEntity<Map<String, Object>> getExecutiveSummary() {
        Map<String, Object> resumen = reportService.getExecutiveSummary();
        auditService.logBusiness("EXECUTIVE_SUMMARY", "Executive summary requested", null);
        return ResponseEntity.ok(resumen);
    }

    /**
     * Obtiene estadísticas de crecimiento
     */
    @GetMapping("/crecimiento")
    public ResponseEntity<Map<String, Object>> getGrowthStats() {
        Map<String, Object> stats = new HashMap<>();
        
        LocalDate hoy = LocalDate.now();
        LocalDate ayer = hoy.minusDays(1);
        LocalDate semanaPasada = hoy.minusDays(7);
        LocalDate mesPasado = hoy.minusDays(30);
        
        // Crecimiento diario
        Map<String, Object> ventasHoy = reportService.getDailyReport(hoy);
        Map<String, Object> ventasAyer = reportService.getDailyReport(ayer);
        
        BigDecimal totalHoy = (BigDecimal) ventasHoy.get("totalBs");
        BigDecimal totalAyer = (BigDecimal) ventasAyer.get("totalBs");
        BigDecimal crecimientoDiario = reportService.calculateGrowthPercentage(totalAyer, totalHoy);
        
        stats.put("crecimientoDiario", crecimientoDiario);
        stats.put("ventasHoy", totalHoy);
        stats.put("ventasAyer", totalAyer);
        
        // Crecimiento semanal
        Map<String, Object> ventasSemana = reportService.getDateRangeReport(semanaPasada, hoy);
        Map<String, Object> ventasSemanaAnterior = reportService.getDateRangeReport(
                semanaPasada.minusDays(7), semanaPasada.minusDays(1));
        
        BigDecimal totalSemana = (BigDecimal) ventasSemana.get("totalBs");
        BigDecimal totalSemanaAnterior = (BigDecimal) ventasSemanaAnterior.get("totalBs");
        BigDecimal crecimientoSemanal = reportService.calculateGrowthPercentage(totalSemanaAnterior, totalSemana);
        
        stats.put("crecimientoSemanal", crecimientoSemanal);
        stats.put("ventasSemana", totalSemana);
        stats.put("ventasSemanaAnterior", totalSemanaAnterior);
        
        auditService.logBusiness("GROWTH_STATS", "Growth statistics requested", null);
        
        return ResponseEntity.ok(stats);
    }

    /**
     * Obtiene estadísticas de rendimiento del sistema
     */
    @GetMapping("/rendimiento")
    public ResponseEntity<Map<String, Object>> getPerformanceStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // Estadísticas básicas
        stats.put("totalUsuarios", usuarioService.countActiveUsers());
        stats.put("totalVentas", ventaService.count());
        
        // Estadísticas de hoy
        Map<String, Object> ventasHoy = reportService.getDailyReport(LocalDate.now());
        stats.put("ventasHoy", ventasHoy);
        
        // Promedio de ventas por día en los últimos 30 días
        LocalDate inicio = LocalDate.now().minusDays(30);
        LocalDate fin = LocalDate.now();
        Map<String, Object> ventas30Dias = reportService.getDateRangeReport(inicio, fin);
        
        BigDecimal total30Dias = (BigDecimal) ventas30Dias.get("totalBs");
        BigDecimal promedioDiario = total30Dias.divide(BigDecimal.valueOf(30), 2, java.math.RoundingMode.HALF_UP);
        stats.put("promedioDiario30Dias", promedioDiario);
        
        auditService.logBusiness("PERFORMANCE_STATS", "Performance statistics requested", null);
        
        return ResponseEntity.ok(stats);
    }
}
