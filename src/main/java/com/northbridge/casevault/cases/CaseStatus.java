package com.northbridge.casevault.cases;

public enum CaseStatus { OPEN, IN_PROGRESS, RESOLVED, CLOSED;

    // Says which status a case may move to next; CLOSED is final.
    public boolean canMoveTo(CaseStatus next) {
        if (this == OPEN) {
            return next == IN_PROGRESS;
        } else if (this == IN_PROGRESS) {
            return next == RESOLVED;
        } else if (this == RESOLVED) {
            return next == CLOSED || next == IN_PROGRESS;   // close it, or reopen it
        } else {
            return false;   // CLOSED can't change
        }
    }
}

