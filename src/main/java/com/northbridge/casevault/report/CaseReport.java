package com.northbridge.casevault.report;

import java.util.List;

//this class only hold fields that are safe to put in the report
public class CaseReport {

        private final String title;
        private final String category;
        private final String severity;
        private final String status;
        private final List<String> remediationActions;

        //fills in the report once and there are no setters so it can't be changed after
        public CaseReport(String title, String category, String severity, String status,
                          List<String> remediationActions) {
            this.title = title;
            this.category = category;
            this.severity = severity;
            this.status = status;
            this.remediationActions = List.copyOf(remediationActions);
        }

        //getters
        public String getTitle() { return title; }
        public String getCategory() { return category; }
        public String getSeverity() { return severity; }
        public String getStatus() { return status; }
        public List<String> getRemediationActions() { return remediationActions; }
}
