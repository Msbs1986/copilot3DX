package com.keonys.copilot3DX.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.keonys.copilot3DX.dto.ReferencedDocumentDto;
import com.keonys.copilot3DX.service.ReferencedDocumentService;

@RestController
@RequestMapping("/referenced-documents")
public class ReferencedDocumentController {

    private final ReferencedDocumentService referencedDocumentService;

    public ReferencedDocumentController(
            ReferencedDocumentService referencedDocumentService) {

        this.referencedDocumentService = referencedDocumentService;
    }

    /**
     * Retrieve the documents referenced by a 3DEXPERIENCE object.
     *
     * The parentId can correspond to:
     *
     * - WorkPlan
     * - Manufacturing Item
     * - Manufacturing Operation
     * - Engineering Item
     * - Any other object supporting the Reference Document relationship
     *
     * Example:
     *
     * GET /api/referenced-documents/4FDD90C2616020006B0E92FA00003FB7
     */
    @GetMapping("/{parentId}")
    public ResponseEntity<ReferencedDocumentDto> getReferencedDocuments(
            @PathVariable String parentId) throws Exception {

        ReferencedDocumentDto result =
                referencedDocumentService.getReferencedDocuments(parentId);

        return ResponseEntity.ok(result);
    }
}