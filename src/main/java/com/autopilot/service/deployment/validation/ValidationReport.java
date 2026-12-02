package com.autopilot.service.deployment.validation;

import java.util.ArrayList;
import java.util.List;

public class ValidationReport {
    private final List<Finding> findings = new ArrayList<>();

    public void addFinding(Finding finding) {
        this.findings.add(finding);
    }

    public List<Finding> getFindings() {
        return findings;
    }

    public boolean hasErrors() {
        return findings.stream().anyMatch(f -> f.getSeverity() == Severity.ERROR);
    }

    public enum Severity {
        ERROR,
        WARNING,
        INFO
    }

    public enum Category {
        CONFIGURATION,
        SECURITY,
        DATABASE,
        INFRASTRUCTURE,
        GENERIC
    }

    public static class Finding {
        private final Severity severity;
        private final Category category;
        private final String problem;
        private final String suggestedFix;
        private final String affectedFile;
        private final Integer affectedLine;
        private final String documentation;

        public Finding(Severity severity, Category category, String problem, String suggestedFix, String affectedFile, Integer affectedLine, String documentation) {
            this.severity = severity;
            this.category = category;
            this.problem = problem;
            this.suggestedFix = suggestedFix;
            this.affectedFile = affectedFile;
            this.affectedLine = affectedLine;
            this.documentation = documentation;
        }

        public Severity getSeverity() { return severity; }
        public Category getCategory() { return category; }
        public String getProblem() { return problem; }
        public String getSuggestedFix() { return suggestedFix; }
        public String getAffectedFile() { return affectedFile; }
        public Integer getAffectedLine() { return affectedLine; }
        public String getDocumentation() { return documentation; }
    }
}
