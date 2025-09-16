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
import org.tkit.onecx.admin.bff.rs.interceptors.ExchangeToken;
import org.tkit.onecx.admin.bff.rs.mappers.ExceptionMapper;
import org.tkit.onecx.admin.bff.rs.mappers.WorkspaceMapper;
import org.tkit.quarkus.log.cdi.LogService;

import gen.org.tkit.onecx.admin.bff.rs.internal.WorkspaceApiService;
import gen.org.tkit.onecx.admin.bff.rs.internal.model.*;
import gen.org.tkit.onecx.workspace.client.api.WorkspaceAdminApi;
import gen.org.tkit.onecx.workspace.client.model.CreateWorkspaceResponse;
import gen.org.tkit.onecx.workspace.client.model.Workspace;
import gen.org.tkit.onecx.workspace.client.model.WorkspacePageResult;
import lombok.extern.slf4j.Slf4j;

@ApplicationScoped
@Transactional(value = Transactional.TxType.NOT_SUPPORTED)
@LogService
@Slf4j
public class WorkspaceRestController implements WorkspaceApiService {

    @Inject
    @RestClient
    WorkspaceAdminApi workspaceApi;

    @Inject
    WorkspaceMapper workspaceMapper;

    @Inject
    ExceptionMapper exceptionMapper;

    @Override
    @ExchangeToken
    public Response createWorkspace(CreateWorkspaceRequestDTO createWorkspaceRequestDTO, String orgId) {
        try (Response response = workspaceApi.createWorkspace(workspaceMapper.map(createWorkspaceRequestDTO.getResource()))) {
            CreateWorkspaceResponseDTO responseDTO = workspaceMapper
                    .mapToCreate(response.readEntity(CreateWorkspaceResponse.class));
            return Response.status(response.getStatus()).entity(responseDTO).build();
        }
    }

    @Override
    @ExchangeToken
    public Response deleteWorkspace(String id) {
        try (Response response = workspaceApi.deleteWorkspace(id)) {
            return Response.status(response.getStatus()).build();
        }
    }

    @Override
    public Response getWorkspaceById(String id) {
        try (Response response = workspaceApi.getWorkspaceById(id)) {
            return Response.status(response.getStatus()).entity(workspaceMapper.map(response.readEntity(Workspace.class)))
                    .build();
        }
    }

    @Override
    public Response searchWorkspaces(SearchWorkspacesRequestDTO searchWorkspacesRequestDTO, String orgId) {
        try (Response response = workspaceApi
                .searchWorkspacesByCriteria(workspaceMapper.mapSearchRequest(searchWorkspacesRequestDTO))) {
            SearchWorkspacesResponseDTO responseDTO = workspaceMapper
                    .mapPageResult(response.readEntity(WorkspacePageResult.class));
            return Response.status(response.getStatus()).entity(responseDTO).build();
        }
    }

    @Override
    @ExchangeToken
    public Response updateWorkspace(String id, UpdateWorkspaceRequestDTO updateWorkspaceRequestDTO) {
        try (Response response = workspaceApi.updateWorkspace(id, workspaceMapper.mapUpdate(updateWorkspaceRequestDTO))) {
            return Response.status(response.getStatus())
                    .entity(workspaceMapper.mapUpdate(response.readEntity(UpdateWorkspaceResponseDTO.class))).build();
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
