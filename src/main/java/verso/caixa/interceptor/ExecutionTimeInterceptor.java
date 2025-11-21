package verso.caixa.interceptor;

import jakarta.annotation.Priority;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import verso.caixa.service.TelemetryService;

@Interceptor
@Priority(1)
@MeasureExecutionTime
public class ExecutionTimeInterceptor {

    private final TelemetryService telemetryService;

    public ExecutionTimeInterceptor(TelemetryService telemetryService) {
        this.telemetryService = telemetryService;
    }

    @AroundInvoke
    public Object measureTime(InvocationContext context) throws Exception {
        long startTime = System.currentTimeMillis();
        try {
            return context.proceed();
        } finally {
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            String methodName = context.getMethod().getName();
            String serviceName = mapMethodToServiceName(methodName);

            telemetryService.recordServiceCall(serviceName, duration);
        }
    }

    private String mapMethodToServiceName(String methodName) {
        return switch (methodName) {
            case "getInvestmentSimulation" -> "simulate-investment";
            case "getRiskProfile" -> "risk-profile";
            default -> methodName;
        };
    }
}

