package com.arcoymetal.arcobackend.payroll.internal.infrastructure.scheduling;

import java.util.List;
import java.util.UUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.arcoymetal.arcobackend.payroll.internal.application.command.RecalculatePayrollRunCommand;
import com.arcoymetal.arcobackend.payroll.internal.application.port.in.RecalculatePayrollRunUseCase;
import com.arcoymetal.arcobackend.payroll.internal.application.port.out.PayrollRunRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@ConditionalOnProperty(
        prefix = "arco.payroll.recalculation",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
@RequiredArgsConstructor
public class DailyDraftPayrollRecalculationJob {

    private final PayrollRunRepository payrollRunRepository;
    private final RecalculatePayrollRunUseCase recalculatePayrollRunUseCase;

    @Scheduled(
            cron = "${arco.payroll.recalculation.cron:0 0 2 * * *}",
            zone = "America/El_Salvador"
    )
    public void recalculateDraftPayrollRuns() {
        List<UUID> draftRunIds = payrollRunRepository.findDraftRunIds();
        if (draftRunIds.isEmpty()) {
            log.debug("No DRAFT payroll runs found for daily recalculation.");
            return;
        }

        log.info("Starting daily recalculation for {} DRAFT payroll run(s).", draftRunIds.size());
        int succeeded = 0;
        for (UUID runId : draftRunIds) {
            try {
                recalculatePayrollRunUseCase.recalculate(new RecalculatePayrollRunCommand(runId));
                succeeded++;
            } catch (Exception ex) {
                log.error("Failed to recalculate DRAFT payroll run {}", runId, ex);
            }
        }
        log.info("Completed daily DRAFT payroll recalculation: {}/{} succeeded.", succeeded, draftRunIds.size());
    }
}
