package com.northbridge.casevault.report;

import java.util.UUID;
import com.northbridge.casevault.user.CurrentUserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

//this class will show the report page and pass the work to ReportService
@Controller
public class ReportController {

    private final ReportService reports;
    private final CurrentUserService currentUser;

    public ReportController(ReportService reports, CurrentUserService currentUser) {
        this.reports = reports;
        this.currentUser = currentUser;
    }

    //shows the report for one case eg /cases/1234/report
    @GetMapping("/cases/{id}/report")
    public String report(@PathVariable UUID id, Model model) {
        model.addAttribute("report", reports.buildReport(id, currentUser.get()));
        model.addAttribute("caseId", id);
        return "report/view";
    }
}