package com.biit.datatide.core.cadt;

/*-
 * #%L
 * BiiT Data Tide Server (Core)
 * %%
 * Copyright (C) 2022 - 2025 BiiT Sourcing Solutions S.L.
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * #L%
 */

public class StatusReport {

    private int currentIteration;
    private int total;
    private int success;
    private int failures;
    private String startedBy;
    private Status status;

    public StatusReport() {
        reset();
    }

    public void reset() {
        setCurrentIteration(0);
        setTotal(0);
        setSuccess(0);
        setFailures(0);
        setStartedBy(null);
        setStatus(Status.STOPPED);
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

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "StatusReport{"
                + "currentIteration=" + currentIteration
                + ", total=" + total
                + ", success=" + success
                + ", failures=" + failures
                + ", startedBy='" + startedBy + '\''
                + ", status='" + status + '\''
                + '}';
    }
}
