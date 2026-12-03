package mohammad.development.praxis.modules.workshop;

import lombok.extern.slf4j.Slf4j;
import mohammad.development.praxis.modules.patient.Submission;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Workshop: absichtlich eingebaute Fehler, die einzeln per Umgebungsvariable (application.yml /
 * Helm values "backend.bugs") eingeschaltet werden. Standardmaessig sind alle ausgeschaltet.
 * Teilnehmer finden sie ueber Traces (Tempo), Metriken (Prometheus) und Logs (Loki) und beheben sie im Code.
 */
@Slf4j
@Component
public class WorkshopBugs {

    private final boolean nPlusOneList;
    private final boolean submitNpe;
    private final boolean doneFails;
    private final boolean flakyDetail;
    private final boolean slowUpload;
    private final boolean memoryLeak;

    private final List<Object> recentSubmissions = new ArrayList<>();

    public WorkshopBugs(
            @Value("${app.bugs.n-plus-one-list:false}") boolean nPlusOneList,
            @Value("${app.bugs.submit-npe:false}") boolean submitNpe,
            @Value("${app.bugs.done-fails:false}") boolean doneFails,
            @Value("${app.bugs.flaky-detail:false}") boolean flakyDetail,
            @Value("${app.bugs.slow-upload:false}") boolean slowUpload,
            @Value("${app.bugs.memory-leak:false}") boolean memoryLeak
    ) {
        this.nPlusOneList = nPlusOneList;
        this.submitNpe = submitNpe;
        this.doneFails = doneFails;
        this.flakyDetail = flakyDetail;
        this.slowUpload = slowUpload;
        this.memoryLeak = memoryLeak;
        log.info("Workshop bugs: nPlusOneList={} submitNpe={} doneFails={} flakyDetail={} slowUpload={} memoryLeak={}",
                nPlusOneList, submitNpe, doneFails, flakyDetail, slowUpload, memoryLeak);
    }

    public boolean nPlusOneList() {
        return nPlusOneList;
    }

    public boolean submitNpe() {
        return submitNpe;
    }

    public boolean doneFails() {
        return doneFails;
    }

    public boolean slowUpload() {
        return slowUpload;
    }

    public boolean shouldFailDetail() {
        return flakyDetail && ThreadLocalRandom.current().nextInt(3) == 0;
    }

    public void remember(Submission submission) {
        if (!memoryLeak) return;
        synchronized (recentSubmissions) {
            recentSubmissions.add(submission);
            recentSubmissions.add(new byte[512 * 1024]);
        }
    }
}
