package com.lv.rc.service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public interface MovieExcelImportService {

    byte[] buildTemplate();

    ImportResult importExcel(InputStream inputStream);

    class ImportResult {
        private int totalRows;
        private int insertedCount;
        private int updatedCount;
        private int failedCount;
        private boolean neo4jSyncTriggered;
        private String neo4jSyncStatus;
        private final List<RowError> errors = new ArrayList<>();

        public int getTotalRows() {
            return totalRows;
        }

        public void setTotalRows(int totalRows) {
            this.totalRows = totalRows;
        }

        public int getInsertedCount() {
            return insertedCount;
        }

        public void setInsertedCount(int insertedCount) {
            this.insertedCount = insertedCount;
        }

        public int getUpdatedCount() {
            return updatedCount;
        }

        public void setUpdatedCount(int updatedCount) {
            this.updatedCount = updatedCount;
        }

        public int getFailedCount() {
            return failedCount;
        }

        public void setFailedCount(int failedCount) {
            this.failedCount = failedCount;
        }

        public boolean isNeo4jSyncTriggered() {
            return neo4jSyncTriggered;
        }

        public void setNeo4jSyncTriggered(boolean neo4jSyncTriggered) {
            this.neo4jSyncTriggered = neo4jSyncTriggered;
        }

        public String getNeo4jSyncStatus() {
            return neo4jSyncStatus;
        }

        public void setNeo4jSyncStatus(String neo4jSyncStatus) {
            this.neo4jSyncStatus = neo4jSyncStatus;
        }

        public List<RowError> getErrors() {
            return errors;
        }
    }

    class RowError {
        private int rowNumber;
        private String reason;

        public RowError() {
        }

        public RowError(int rowNumber, String reason) {
            this.rowNumber = rowNumber;
            this.reason = reason;
        }

        public int getRowNumber() {
            return rowNumber;
        }

        public void setRowNumber(int rowNumber) {
            this.rowNumber = rowNumber;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }
}
