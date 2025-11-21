package verso.caixa.utils;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ServiceMetric {
    private String serviceName;
    private List<MetricRecord> records = new ArrayList<>();

    public ServiceMetric(String serviceName) {
        this.serviceName = serviceName;
        this.records = new ArrayList<>();
    }

    public void recordCall(Long responseTimeMs) {
        MetricRecord record = new MetricRecord(responseTimeMs, LocalDateTime.now());
        records.add(record);

        cleanupOldRecords();
    }

    public Long getCallCount(LocalDateTime start, LocalDateTime end) {
        return records.stream()
                .filter(record -> !record.getTimestamp().isBefore(start))
                .filter(record -> !record.getTimestamp().isAfter(end))
                .count();
    }

    public Double getAverageResponseTime(LocalDateTime start, LocalDateTime end) {
        List<MetricRecord> filteredRecords = records.stream()
                .filter(record -> !record.getTimestamp().isBefore(start))
                .filter(record -> !record.getTimestamp().isAfter(end))
                .toList();

        if (filteredRecords.isEmpty()) {
            return 0.0;
        }

        double total = filteredRecords.stream()
                .mapToLong(MetricRecord::getResponseTimeMs)
                .sum();

        return Math.round((total / filteredRecords.size()) * 100.0) / 100.0;
    }

    public Long getCallCount() {
        return (long) records.size();
    }

    public Double getAverageResponseTime() {
        if (records.isEmpty()) {
            return 0.0;
        }
        double total = records.stream()
                .mapToLong(MetricRecord::getResponseTimeMs)
                .sum();
        return total / records.size();
    }

    private void cleanupOldRecords() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(60);
        records.removeIf(record -> record.getTimestamp().isBefore(cutoff));
    }

    @Getter
    @AllArgsConstructor
    public static class MetricRecord {
        private Long responseTimeMs;
        private LocalDateTime timestamp;
    }
}
