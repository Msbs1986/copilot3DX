package com.keonys.copilot3DX.service;

import java.net.URLEncoder;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import com.keonys.copilot3DX.config.HttpRequestService;
import com.keonys.copilot3DX.dto.ReferencedDocumentDto;
import com.keonys.copilot3DX.model.ReferencedDocumentInfo;

@Service
public class ReferencedDocumentService {

    private static final String REFERENCED_DOCUMENT_ENDPOINT =
            "/resources/v1/modeler/documents/parentId/";

    @Value("${threedx.space-url}")
    private String space3dsUrlStr;

    @Value("${threedx.security-context}")
    private String secContext;

    private final Service3DXConnexion service3DXConnexion;
    private final HttpRequestService httpRequestService;

    public ReferencedDocumentService(
            Service3DXConnexion service3DXConnexion,
            HttpRequestService httpRequestService) {

        this.service3DXConnexion = service3DXConnexion;
        this.httpRequestService = httpRequestService;
    }

    /**
     * Retrieve the documents referenced by a 3DEXPERIENCE object.
     *
     * The parent object can be, for example:
     *
     * - WorkPlan
     * - Manufacturing Item
     * - Manufacturing Operation
     * - Engineering Item
     * - Any other object supporting the "Reference Document" relationship
     *
     * Endpoint:
     *
     * /resources/v1/modeler/documents/parentId/{parentId}
     * ?parentRelName=Reference%20Document
     */
    public ReferencedDocumentDto getReferencedDocuments(String parentId) throws Exception {

        if (parentId == null || parentId.isBlank()) {
            throw new IllegalArgumentException(
                    "Parent ID must not be null or empty.");
        }

        String effectiveParentId = parentId.trim();

        /*
         * Prepare 3DEXPERIENCE authentication.
         */
        prepareConnection();

        /*
         * Build required security headers.
         */
        Map<String, String> headers = createSecurityHeaders();

        /*
         * Encode physical ID.
         */
        String encodedParentId =
                URLEncoder.encode(
                        effectiveParentId,
                        StandardCharsets.UTF_8);

        /*
         * Build 3DEXPERIENCE URL.
         */
        String url =
                normalizeBaseUrl(space3dsUrlStr)
                        + REFERENCED_DOCUMENT_ENDPOINT
                        + encodedParentId
                        + "?parentRelName=Reference%20Document";

        System.out.println(
                "Loading referenced documents for parent: "
                        + effectiveParentId);

        System.out.println(
                "Referenced Document URL: "
                        + url);

        /*
         * Call 3DEXPERIENCE.
         */
        HttpResponse<String> response =
                httpRequestService.loadUrl(
                        "GET",
                        "",
                        "",
                        url,
                        headers);

        /*
         * Validate response.
         */
        if (response.statusCode() != 200) {

            throw new RuntimeException(
                    "Referenced Document retrieval failed. "
                            + "ParentId=" + effectiveParentId
                            + " Status=" + response.statusCode()
                            + " Response=" + response.body());
        }

        /*
         * Extract referenced documents.
         */
        List<ReferencedDocumentInfo> referencedDocuments =
                extractReferencedDocuments(response.body());

        System.out.println(
                "Referenced Documents found: "
                        + referencedDocuments.size());

        /*
         * Return DTO.
         */
        return new ReferencedDocumentDto(
                true,
                response.statusCode(),
                effectiveParentId,
                referencedDocuments);
    }

    /**
     * Extract referenced documents from the 3DEXPERIENCE response.
     *
     * Expected structure:
     *
     * {
     *   "success": true,
     *   "statusCode": 200,
     *   "items": 1,
     *   "data": [
     *     {
     *       "id": "...",
     *       "type": "Document",
     *       "identifier": "...",
     *       "dataelements": {
     *         "name": "...",
     *         "title": "..."
     *       }
     *     }
     *   ]
     * }
     */
    private List<ReferencedDocumentInfo> extractReferencedDocuments(
            String responseBody) throws Exception {

        JSONParser parser = new JSONParser();

        JSONObject json =
                (JSONObject) parser.parse(responseBody);

        JSONArray dataArray =
                getJsonArray(json, "data");

        List<ReferencedDocumentInfo> result =
                new ArrayList<>();

        /*
         * No referenced document.
         */
        if (dataArray == null || dataArray.isEmpty()) {
            return result;
        }

        /*
         * Extract each referenced Document.
         */
        for (Object object : dataArray) {

            if (!(object instanceof JSONObject)) {
                continue;
            }

            JSONObject documentJson =
                    (JSONObject) object;

            ReferencedDocumentInfo info =
                    extractReferencedDocument(documentJson);

            /*
             * Ignore malformed entries without physical ID.
             */
            if (!info.getId().isBlank()) {
                result.add(info);
            }
        }

        return result;
    }

    /**
     * Extract the information required to identify one referenced Document.
     *
     * Detailed Document information is intentionally NOT extracted here.
     *
     * The existing Document service must be used when complete Document
     * information is required.
     */
    private ReferencedDocumentInfo extractReferencedDocument(
            JSONObject documentJson) {

        ReferencedDocumentInfo info =
                new ReferencedDocumentInfo();

        /*
         * Document root information.
         */
        info.setId(
                getString(documentJson, "id"));

        /*
         * Document dataelements.
         */
        JSONObject dataElements =
                getJsonObject(
                        documentJson,
                        "dataelements");

        info.setName(
                getString(
                        dataElements,
                        "name"));

        info.setTitle(
                getString(
                        dataElements,
                        "title"));

        return info;
    }

    /**
     * Prepare 3DEXPERIENCE authentication.
     */
    private void prepareConnection() throws Exception {

        service3DXConnexion.prepareAuthorizationHeaderValue();

        service3DXConnexion.getCsrfTokenValueBasic();
    }

    /**
     * Build required 3DEXPERIENCE headers.
     */
    private Map<String, String> createSecurityHeaders() {

        Map<String, String> headers =
                new HashMap<>();

        headers.put(
                "SecurityContext",
                secContext);

        headers.put(
                "Accept",
                MediaType.APPLICATION_JSON_VALUE);

        return headers;
    }

    /**
     * Safely retrieve a JSONObject.
     */
    private JSONObject getJsonObject(
            JSONObject json,
            String key) {

        if (json == null) {
            return new JSONObject();
        }

        Object value = json.get(key);

        if (value instanceof JSONObject) {
            return (JSONObject) value;
        }

        return new JSONObject();
    }

    /**
     * Safely retrieve a JSONArray.
     */
    private JSONArray getJsonArray(
            JSONObject json,
            String key) {

        if (json == null) {
            return null;
        }

        Object value = json.get(key);

        if (value instanceof JSONArray) {
            return (JSONArray) value;
        }

        return null;
    }

    /**
     * Safely retrieve a String value.
     */
    private String getString(
            JSONObject json,
            String key) {

        if (json == null) {
            return "";
        }

        Object value = json.get(key);

        return value == null
                ? ""
                : value.toString();
    }

    /**
     * Normalize the configured 3DSpace base URL.
     */
    private String normalizeBaseUrl(
            String baseUrl) {

        if (baseUrl == null || baseUrl.isBlank()) {

            throw new IllegalStateException(
                    "The property threedx.space-url is not configured.");
        }

        String normalizedUrl =
                baseUrl.trim();

        while (normalizedUrl.endsWith("/")) {

            normalizedUrl =
                    normalizedUrl.substring(
                            0,
                            normalizedUrl.length() - 1);
        }

        return normalizedUrl;
    }
}