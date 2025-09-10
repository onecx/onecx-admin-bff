package org.tkit.onecx.admin.bff.rs.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.tkit.quarkus.rs.mappers.OffsetDateTimeMapper;

import gen.org.tkit.onecx.admin.bff.rs.internal.model.CreateWorkspaceResponseDTO;
import gen.org.tkit.onecx.admin.bff.rs.internal.model.SearchWorkspacesRequestDTO;
import gen.org.tkit.onecx.admin.bff.rs.internal.model.SearchWorkspacesResponseDTO;
import gen.org.tkit.onecx.admin.bff.rs.internal.model.WorkspaceDTO;
import gen.org.tkit.onecx.workspace.client.model.CreateWorkspaceRequest;
import gen.org.tkit.onecx.workspace.client.model.Workspace;
import gen.org.tkit.onecx.workspace.client.model.WorkspacePageResult;
import gen.org.tkit.onecx.workspace.client.model.WorkspaceSearchCriteria;

@Mapper(uses = OffsetDateTimeMapper.class)
public interface WorkspaceMapper {
    CreateWorkspaceRequest map(WorkspaceDTO resource);

    @Mapping(source = "workspace", target = "resource")
    CreateWorkspaceResponseDTO mapToCreate(Workspace workspace);

    WorkspaceSearchCriteria mapSearchRequest(SearchWorkspacesRequestDTO searchWorkspacesRequestDTO);

    @Mapping(target = "removeStreamItem", ignore = true)
    SearchWorkspacesResponseDTO mapPageResult(WorkspacePageResult workspacePageResult);
}
