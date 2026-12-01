package com.keonys.copilot3DX.dto;

import java.util.List;

import com.keonys.copilot3DX.model.ReferencedDocumentInfo;

public class ReferencedDocumentDto {

    private boolean success;
    private int statusCode;
    private String parentId;
    private List<ReferencedDocumentInfo> documents;

    public ReferencedDocumentDto() {
    }

    public ReferencedDocumentDto(
            boolean success,
            int statusCode,
            String parentId,
            List<ReferencedDocumentInfo> documents) {

        this.success = success;
        this.statusCode = statusCode;
        this.parentId = parentId;
        this.documents = documents;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public List<ReferencedDocumentInfo> getDocuments() {
        return documents;
    }

    public void setDocuments(
            List<ReferencedDocumentInfo> documents) {

        this.documents = documents;
    }
}