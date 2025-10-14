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
import org.tkit.onecx.admin.bff.rs.mappers.ThemeMapper;
import org.tkit.quarkus.log.cdi.LogService;

import gen.org.tkit.onecx.admin.bff.rs.internal.ThemeApiService;
import gen.org.tkit.onecx.admin.bff.rs.internal.model.*;
import gen.org.tkit.onecx.theme.client.api.ThemesAdminApi;
import gen.org.tkit.onecx.theme.client.model.CreateThemeResponse;
import gen.org.tkit.onecx.theme.client.model.Theme;
import gen.org.tkit.onecx.theme.client.model.ThemePageResult;
import lombok.extern.slf4j.Slf4j;

@ApplicationScoped
@Transactional(value = Transactional.TxType.NOT_SUPPORTED)
@LogService
@Slf4j
public class ThemeRestController implements ThemeApiService {

    @Inject
    @RestClient
    ThemesAdminApi themeApi;

    @Inject
    ThemeMapper themeMapper;

    @Inject
    ExceptionMapper exceptionMapper;

    @Override
    @ExchangeToken
    public Response createNewTheme(CreateThemeRequestDTO createThemeRequestDTO) {
        try (Response response = themeApi.createNewTheme(themeMapper.map(createThemeRequestDTO))) {
            CreateThemeResponseDTO responseDTO = themeMapper.mapToCreate(response.readEntity(CreateThemeResponse.class));
            return Response.status(response.getStatus()).entity(responseDTO).build();
        }
    }

    @Override
    @ExchangeToken
    public Response deleteTheme(String id) {
        try (Response response = themeApi.deleteTheme(id)) {
            return Response.status(response.getStatus()).build();
        }
    }

    @Override
    public Response getThemeById(String id) {
        try (Response response = themeApi.getThemeById(id)) {
            return Response.status(response.getStatus()).entity(themeMapper.map(response.readEntity(Theme.class)))
                    .build();
        }
    }

    @Override
    public Response searchThemes(ThemeSearchCriteriaDTO themeSearchCriteriaDTO) {
        try (Response response = themeApi
                .searchThemes(themeMapper.mapSearchRequest(themeSearchCriteriaDTO))) {
            ThemePageResultDTO responseDTO = themeMapper
                    .mapPageResult(response.readEntity(ThemePageResult.class));
            return Response.status(response.getStatus()).entity(responseDTO).build();
        }
    }

    @Override
    @ExchangeToken
    public Response updateTheme(String id, UpdateThemeRequestDTO updateThemeRequestDTO) {
        try (Response response = themeApi.updateTheme(id, themeMapper.mapUpdate(updateThemeRequestDTO))) {
            return Response.status(response.getStatus()).build();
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
