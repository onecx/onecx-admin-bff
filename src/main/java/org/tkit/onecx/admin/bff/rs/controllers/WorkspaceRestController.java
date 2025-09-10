package org.tkit.onecx.admin.bff.rs.controllers;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.resteasy.reactive.ClientWebApplicationException;
import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;
import org.tkit.onecx.admin.bff.rs.mappers.ExceptionMapper;
import org.tkit.onecx.admin.bff.rs.mappers.WorkspaceMapper;
import org.tkit.onecx.admin.bff.rs.services.KeycloakTokenExchange;
import org.tkit.quarkus.log.cdi.LogService;

import gen.org.tkit.onecx.admin.bff.rs.internal.WorkspaceApiService;
import gen.org.tkit.onecx.admin.bff.rs.internal.model.*;
import gen.org.tkit.onecx.workspace.client.api.WorkspaceInternalApi;
import gen.org.tkit.onecx.workspace.client.model.Workspace;
import gen.org.tkit.onecx.workspace.client.model.WorkspacePageResult;
import io.quarkus.logging.Log;
import lombok.extern.slf4j.Slf4j;

@ApplicationScoped
@Transactional(value = Transactional.TxType.NOT_SUPPORTED)
@LogService
@Slf4j
public class WorkspaceRestController implements WorkspaceApiService {

    @Inject
    @RestClient
    WorkspaceInternalApi workspaceApi;

    @Inject
    WorkspaceMapper workspaceMapper;

    @Inject
    ExceptionMapper exceptionMapper;

    @Inject
    KeycloakTokenExchange exchangeService;

    @Override
    public Response createWorkspace(CreateWorkspaceRequestDTO createWorkspaceRequestDTO, String orgId) {
        exchangeService.exchangeToken(orgId);
        try (Response response = workspaceApi.createWorkspace(workspaceMapper.map(createWorkspaceRequestDTO.getResource()))) {
            CreateWorkspaceResponseDTO responseDTO = workspaceMapper.mapToCreate(response.readEntity(Workspace.class));
            return Response.status(response.getStatus()).entity(responseDTO).build();
        }
    }

    @Override
    public Response searchWorkspaces(SearchWorkspacesRequestDTO searchWorkspacesRequestDTO, String orgId) {
        exchangeService.exchangeToken(orgId);
        try (Response response = workspaceApi.searchWorkspace(workspaceMapper.mapSearchRequest(searchWorkspacesRequestDTO))) {
            SearchWorkspacesResponseDTO responseDTO = workspaceMapper
                    .mapPageResult(response.readEntity(WorkspacePageResult.class));
            return Response.status(response.getStatus()).entity(responseDTO).build();
        }
    }

    @ServerExceptionMapper
    public RestResponse<ProblemDetailResponseDTO> constraint(ConstraintViolationException ex) {
        return exceptionMapper.constraint(ex);
    }

    @ServerExceptionMapper
    public Response restException(ClientWebApplicationException ex) {
        return exceptionMapper.clientException(ex);
    }

}
