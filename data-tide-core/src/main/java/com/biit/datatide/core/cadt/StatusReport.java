package com.biit.datatide.core.cadt;

public class StatusReport {

    private int currentIteration;
    private int total;
    private int success;
    private int failures;
    private String startedBy;

    public StatusReport() {
        reset();
    }

    public void reset() {
        setCurrentIteration(0);
        setTotal(0);
        setSuccess(0);
        setFailures(0);
        setStartedBy(null);
    }

    public int getCurrentIteration() {
        return currentIteration;
    }

    public void setCurrentIteration(int currentIteration) {
        this.currentIteration = currentIteration;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getSuccess() {
        return success;
    }

    public void setSuccess(int success) {
        this.success = success;
    }

    public int getFailures() {
        return failures;
    }

    public void setFailures(int failures) {
        this.failures = failures;
    }

    public String getStartedBy() {
        return startedBy;
    }

    public void setStartedBy(String startedBy) {
        this.startedBy = startedBy;
    }

    public void increaseSuccess() {
        this.success++;
    }

    public void increaseFailures() {
        this.failures++;
    }

    @Override
    public String toString() {
        return "StatusReport{"
                + "currentIteration=" + currentIteration
                + ", total=" + total
                + ", success=" + success
                + ", failures=" + failures
                + ", startedBy='" + startedBy + '\''
                + '}';
    }
}
