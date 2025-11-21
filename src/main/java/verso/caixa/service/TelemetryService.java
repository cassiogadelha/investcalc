package verso.caixa.service;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.enterprise.context.ApplicationScoped;
import verso.caixa.dto.PeriodDTO;
import verso.caixa.dto.ResponseTelemetryDTO;
import verso.caixa.dto.ServiceTelemetryDTO;
import verso.caixa.utils.ServiceMetric;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@ApplicationScoped
public class TelemetryService {

    private final MeterRegistry meterRegistry;
    private final Map<String, ServiceMetric> customMetrics = new ConcurrentHashMap<>();

    private static final List<String> MONITORED_SERVICES = List.of(
            "simulate-investment",
            "risk-profile"
    );

    public TelemetryService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;

        MONITORED_SERVICES.forEach(service ->
                customMetrics.put(service, new ServiceMetric(service))
        );

        initializeMicrometerMetrics();
    }

    private void initializeMicrometerMetrics() {
        MONITORED_SERVICES.forEach(service -> {
            Timer.builder("service.response_time")
                    .tag("name", service)
                    .register(meterRegistry);
        });
    }

    public void recordServiceCall(String serviceName, long durationMs) {
        Timer timer = meterRegistry.find("service.response_time")
                .tag("name", serviceName)
                .timer();
        if (timer != null) {
            timer.record(durationMs, TimeUnit.MILLISECONDS);
        }

        ServiceMetric metric = customMetrics.get(serviceName);
        if (metric != null) {
            metric.recordCall(durationMs);
        } else {
            customMetrics.put(serviceName, new ServiceMetric(serviceName));
            customMetrics.get(serviceName).recordCall(durationMs);
        }
    }

    public ResponseTelemetryDTO getTelemetryData(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        List<ServiceTelemetryDTO> services = customMetrics.values().stream()
                .map(metric -> getServiceMetricsForPeriod(metric, startDateTime, endDateTime))
                .toList();

        PeriodDTO period = new PeriodDTO(
                startDate.toString(),
                endDate.toString()
        );

        return new ResponseTelemetryDTO(services, period);
    }

    private ServiceTelemetryDTO getServiceMetricsForPeriod(ServiceMetric metric,
                                                           LocalDateTime start,
                                                           LocalDateTime end) {
        Long callCount = metric.getCallCount(start, end);
        Double averageResponseTime = metric.getAverageResponseTime(start, end);

        return new ServiceTelemetryDTO(
                metric.getServiceName(),
                callCount,
                averageResponseTime
        );
    }

    public void recordSimulationCall(long durationMs) {
        recordServiceCall("simulate-investment", durationMs);
    }

    public void recordRiskProfileCall(long durationMs) {
        recordServiceCall("risk-profile", durationMs);
    }
}
