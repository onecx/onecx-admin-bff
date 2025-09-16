package org.tkit.onecx.admin.bff.rs.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.tkit.quarkus.rs.mappers.OffsetDateTimeMapper;

import gen.org.tkit.onecx.admin.bff.rs.internal.model.*;
import gen.org.tkit.onecx.workspace.client.model.*;

@Mapper(uses = OffsetDateTimeMapper.class)
public interface WorkspaceMapper {
    CreateWorkspaceRequest map(WorkspaceDTO resource);

    WorkspaceDTO map(Workspace workspace);

    CreateWorkspaceResponseDTO mapToCreate(CreateWorkspaceResponse workspace);

    WorkspaceSearchCriteria mapSearchRequest(SearchWorkspacesRequestDTO searchWorkspacesRequestDTO);

    @Mapping(target = "removeStreamItem", ignore = true)
    SearchWorkspacesResponseDTO mapPageResult(WorkspacePageResult workspacePageResult);

    UpdateWorkspaceRequest mapUpdate(UpdateWorkspaceRequestDTO updateWorkspaceRequestDTO);

    UpdateWorkspaceResponse mapUpdate(UpdateWorkspaceResponseDTO updateWorkspaceResponseDTO);
}
