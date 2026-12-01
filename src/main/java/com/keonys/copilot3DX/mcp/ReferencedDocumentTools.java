package com.keonys.copilot3DX.mcp;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.keonys.copilot3DX.dto.ReferencedDocumentDto;
import com.keonys.copilot3DX.service.ReferencedDocumentService;

@Component
public class ReferencedDocumentTools {

	private final ReferencedDocumentService referencedDocumentService;

	public ReferencedDocumentTools(ReferencedDocumentService referencedDocumentService) {

		this.referencedDocumentService = referencedDocumentService;
	}

	@Tool(name = "getReferencedDocuments", description = "Get the referenced documents, attached documents, or linked documents of a 3DEXPERIENCE object using its physical identifier. "
			+ "The object can be a Manufacturing Item, WorkPlan, Manufacturing Operation, Engineering Item, or another 3DEXPERIENCE object supporting referenced documents.")
	public ReferencedDocumentDto getReferencedDocuments(

			@ToolParam(description = "Physical identifier of the 3DEXPERIENCE object for which referenced, attached, or linked documents must be retrieved") String parentId

	) throws Exception {

		return referencedDocumentService.getReferencedDocuments(parentId);
	}
}