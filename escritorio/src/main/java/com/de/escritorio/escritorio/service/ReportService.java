package com.de.escritorio.escritorio.service;

import com.de.escritorio.escritorio.model.Venta;
import com.de.escritorio.escritorio.repository.VentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Servicio para generar reportes y estadísticas
 */
@Service
@Transactional(readOnly = true)
public class ReportService {

    private final VentaRepository ventaRepository;
    private final AuditService auditService;

    @Autowired
    public ReportService(VentaRepository ventaRepository, AuditService auditService) {
        this.ventaRepository = ventaRepository;
        this.auditService = auditService;
    }

    /**
     * Genera reporte de ventas del día
     */
    public Map<String, Object> getDailyReport(LocalDate fecha) {
        LocalDateTime inicio = fecha.atStartOfDay();
        LocalDateTime fin = fecha.atTime(23, 59, 59);
        
        List<Venta> ventas = ventaRepository.findByCreadoEnBetween(inicio, fin);
        
        Map<String, Object> reporte = new HashMap<>();
        reporte.put("fecha", fecha);
        reporte.put("totalVentas", ventas.size());
        
        BigDecimal totalBs = ventas.stream()
                .map(Venta::getTotalBs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        reporte.put("totalBs", totalBs);
        
        BigDecimal totalUsd = ventas.stream()
                .map(v -> v.getTotalBs().divide(v.getTasa(), 2, RoundingMode.HALF_UP))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        reporte.put("totalUsd", totalUsd);
        
        // Promedio por venta
        if (!ventas.isEmpty()) {
            BigDecimal promedioBs = totalBs.divide(BigDecimal.valueOf(ventas.size()), 2, RoundingMode.HALF_UP);
            reporte.put("promedioBs", promedioBs);
        } else {
            reporte.put("promedioBs", BigDecimal.ZERO);
        }
        
        auditService.logBusiness("DAILY_REPORT", "Generated daily report for " + fecha, null);
        
        return reporte;
    }

    /**
     * Genera reporte de ventas por rango de fechas
     */
    public Map<String, Object> getDateRangeReport(LocalDate fechaInicio, LocalDate fechaFin) {
        LocalDateTime inicio = fechaInicio.atStartOfDay();
        LocalDateTime fin = fechaFin.atTime(23, 59, 59);
        
        List<Venta> ventas = ventaRepository.findByCreadoEnBetween(inicio, fin);
        
        Map<String, Object> reporte = new HashMap<>();
        reporte.put("fechaInicio", fechaInicio);
        reporte.put("fechaFin", fechaFin);
        reporte.put("totalVentas", ventas.size());
        
        BigDecimal totalBs = ventas.stream()
                .map(Venta::getTotalBs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        reporte.put("totalBs", totalBs);
        
        BigDecimal totalUsd = ventas.stream()
                .map(v -> v.getTotalBs().divide(v.getTasa(), 2, RoundingMode.HALF_UP))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        reporte.put("totalUsd", totalUsd);
        
        // Promedio diario
        long dias = ChronoUnit.DAYS.between(fechaInicio, fechaFin) + 1;
        if (dias > 0) {
            BigDecimal promedioDiario = totalBs.divide(BigDecimal.valueOf(dias), 2, RoundingMode.HALF_UP);
            reporte.put("promedioDiario", promedioDiario);
        }
        
        auditService.logBusiness("DATE_RANGE_REPORT", 
                String.format("Generated report from %s to %s", fechaInicio, fechaFin), null);
        
        return reporte;
    }

    /**
     * Genera estadísticas de ventas por método de pago
     */
    public Map<String, Object> getPaymentMethodStats(LocalDate fechaInicio, LocalDate fechaFin) {
        LocalDateTime inicio = fechaInicio.atStartOfDay();
        LocalDateTime fin = fechaFin.atTime(23, 59, 59);
        
        List<Venta> ventas = ventaRepository.findByCreadoEnBetween(inicio, fin);
        
        Map<String, Object> stats = new HashMap<>();
        Map<String, BigDecimal> porMetodo = new HashMap<>();
        Map<String, Integer> cantidadPorMetodo = new HashMap<>();
        
        for (Venta venta : ventas) {
            String metodo = venta.getMetodoPago().toString();
            BigDecimal total = venta.getTotalBs();
            
            porMetodo.merge(metodo, total, BigDecimal::add);
            cantidadPorMetodo.merge(metodo, 1, Integer::sum);
        }
        
        stats.put("porMetodo", porMetodo);
        stats.put("cantidadPorMetodo", cantidadPorMetodo);
        stats.put("fechaInicio", fechaInicio);
        stats.put("fechaFin", fechaFin);
        
        auditService.logBusiness("PAYMENT_METHOD_STATS", 
                String.format("Generated payment method stats from %s to %s", fechaInicio, fechaFin), null);
        
        return stats;
    }

    /**
     * Genera resumen ejecutivo
     */
    public Map<String, Object> getExecutiveSummary() {
        LocalDate hoy = LocalDate.now();
        LocalDate inicioMes = hoy.withDayOfMonth(1);
        LocalDate inicioSemana = hoy.minusDays(7);
        
        Map<String, Object> resumen = new HashMap<>();
        
        // Ventas de hoy
        Map<String, Object> ventasHoy = getDailyReport(hoy);
        resumen.put("hoy", ventasHoy);
        
        // Ventas de la semana
        Map<String, Object> ventasSemana = getDateRangeReport(inicioSemana, hoy);
        resumen.put("semana", ventasSemana);
        
        // Ventas del mes
        Map<String, Object> ventasMes = getDateRangeReport(inicioMes, hoy);
        resumen.put("mes", ventasMes);
        
        // Comparación con día anterior
        Map<String, Object> ventasAyer = getDailyReport(hoy.minusDays(1));
        BigDecimal crecimiento = ((BigDecimal) ventasHoy.get("totalBs"))
                .subtract((BigDecimal) ventasAyer.get("totalBs"));
        resumen.put("crecimientoDiario", crecimiento);
        
        auditService.logBusiness("EXECUTIVE_SUMMARY", "Generated executive summary", null);
        
        return resumen;
    }

    /**
     * Obtiene las ventas más recientes
     */
    public List<Venta> getRecentSales(int limit) {
        List<Venta> ventas = ventaRepository.findAllByOrderByCreadoEnDesc();
        return ventas.stream()
                .limit(limit)
                .toList();
    }

    /**
     * Calcula el crecimiento porcentual entre dos períodos
     */
    public BigDecimal calculateGrowthPercentage(BigDecimal valorAnterior, BigDecimal valorActual) {
        if (valorAnterior.compareTo(BigDecimal.ZERO) == 0) {
            return valorActual.compareTo(BigDecimal.ZERO) > 0 ? BigDecimal.valueOf(100) : BigDecimal.ZERO;
        }
        
        return valorActual.subtract(valorAnterior)
                .divide(valorAnterior, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }
}
