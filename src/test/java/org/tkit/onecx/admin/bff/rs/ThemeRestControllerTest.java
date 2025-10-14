package org.tkit.onecx.admin.bff.rs;

import static io.restassured.RestAssured.given;
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;
import static org.tkit.onecx.admin.bff.rs.AbstractTest.ADMIN;
import static org.tkit.onecx.admin.bff.rs.AbstractTest.APM_HEADER_PARAM;

import java.util.List;

import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.core.Response;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockserver.client.MockServerClient;
import org.mockserver.model.JsonBody;
import org.mockserver.model.MediaType;
import org.tkit.onecx.admin.bff.rs.controllers.ThemeRestController;
import org.tkit.quarkus.log.cdi.LogService;

import gen.org.tkit.onecx.admin.bff.rs.internal.model.*;
import gen.org.tkit.onecx.theme.client.model.*;
import io.quarkiverse.mockserver.test.InjectMockServerClient;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.keycloak.client.KeycloakTestClient;

@QuarkusTest
@LogService
@TestHTTPEndpoint(ThemeRestController.class)
public class ThemeRestControllerTest extends AbstractTest {

    KeycloakTestClient keycloakClient = new KeycloakTestClient();

    @InjectMockServerClient
    MockServerClient mockServerClient;

    static final String MOCK_ID = "MOCK";

    @BeforeEach
    void resetExpectation() {
        try {
            mockServerClient.clear(MOCK_ID);
        } catch (Exception ex) {
            //  mockId not existing
        }
    }

    @Test
    void getThemeByIdTest() {
        Theme data = new Theme();
        data.setId("test-id-1");
        data.setName("test-name");
        data.setDescription("this is a test theme");

        // create mock rest endpoint
        mockServerClient.when(request().withPath("/admin/v1/themes/" + data.getId()).withMethod(HttpMethod.GET))
                .withId(MOCK_ID)
                .respond(httpRequest -> response().withStatusCode(Response.Status.OK.getStatusCode())
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(JsonBody.json(data)));

        var output = given()
                .when()
                .auth().oauth2(keycloakClient.getAccessToken(ADMIN))
                .header(APM_HEADER_PARAM, ADMIN)
                .contentType(APPLICATION_JSON)
                .pathParam("id", data.getId())
                .get("/{id}")
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .contentType(APPLICATION_JSON)
                .extract().as(ThemeDTO.class);

        Assertions.assertNotNull(output);
        Assertions.assertEquals(data.getId(), output.getId());
        Assertions.assertEquals(data.getName(), output.getName());
    }

    @Test
    void deleteThemeTest() {

        String id = "test-id-1";

        // create mock rest endpoint
        mockServerClient.when(request().withPath("/admin/v1/themes/" + id).withMethod(HttpMethod.DELETE))
                .withId(MOCK_ID)
                .respond(httpRequest -> response().withStatusCode(Response.Status.NO_CONTENT.getStatusCode())
                        .withContentType(MediaType.APPLICATION_JSON));

        given()
                .when()
                .auth().oauth2(keycloakClient.getAccessToken(ADMIN))
                .header(APM_HEADER_PARAM, ADMIN)
                .header("orgId", "4000")
                .contentType(APPLICATION_JSON)
                .pathParam("id", id)
                .delete("/{id}")
                .then()
                .statusCode(Response.Status.NO_CONTENT.getStatusCode());
    }

    @Test
    void createThemeTest() {
        CreateThemeRequest data = new CreateThemeRequest();
        CreateTheme createTheme = new CreateTheme();
        createTheme.setName("value1");
        createTheme.setDisplayName("displayName");
        data.setResource(createTheme);

        CreateThemeResponse createThemeResponse = new CreateThemeResponse();
        Theme theme = new Theme();
        theme.setName("value1");
        theme.setDisplayName("displayName");
        createThemeResponse.setResource(theme);

        // create mock rest endpoint
        mockServerClient
                .when(request().withPath("/admin/v1/themes").withMethod(HttpMethod.POST)
                        .withHeader("apm-principal-token", "updatedToken")
                        .withBody(JsonBody.json(data)))
                .withId(MOCK_ID)
                .respond(httpRequest -> response().withStatusCode(Response.Status.CREATED.getStatusCode())
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(JsonBody.json(createThemeResponse)));

        CreateThemeRequestDTO input = new CreateThemeRequestDTO();
        CreateThemeDTO createDTO = new CreateThemeDTO();
        createDTO.setName("value1");
        createDTO.setDisplayName("displayName");
        input.setResource(createDTO);

        var output = given()
                .when()
                .auth().oauth2(keycloakClient.getAccessToken(ADMIN))
                .header(APM_HEADER_PARAM, ADMIN)
                .header("orgId", "4000")
                .contentType(APPLICATION_JSON)
                .body(input)
                .post()
                .then()
                .statusCode(Response.Status.CREATED.getStatusCode())
                .contentType(APPLICATION_JSON)
                .extract().as(CreateThemeResponseDTO.class);

        Assertions.assertNotNull(output.getResource());
        Assertions.assertEquals(data.getResource().getName(), output.getResource().getName());
    }

    @Test
    void createThemeMissingOrgIdTest() {
        CreateThemeRequest data = new CreateThemeRequest();
        CreateTheme createTheme = new CreateTheme();
        createTheme.setName("value1");
        createTheme.setDisplayName("displayName");
        data.setResource(createTheme);

        CreateThemeResponse createThemeResponse = new CreateThemeResponse();
        Theme theme = new Theme();
        theme.setName("value1");
        theme.setDisplayName("displayName");
        createThemeResponse.setResource(theme);

        // create mock rest endpoint
        mockServerClient
                .when(request().withPath("/admin/v1/themes").withMethod(HttpMethod.POST)
                        .withHeader("apm-principal-token", "updatedToken")
                        .withBody(JsonBody.json(data)))
                .withId(MOCK_ID)
                .respond(httpRequest -> response().withStatusCode(Response.Status.CREATED.getStatusCode())
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(JsonBody.json(createThemeResponse)));

        CreateThemeRequestDTO input = new CreateThemeRequestDTO();
        CreateThemeDTO createDTO = new CreateThemeDTO();
        createDTO.setName("value1");
        createDTO.setDisplayName("displayName");
        input.setResource(createDTO);

        var output = given()
                .when()
                .auth().oauth2(keycloakClient.getAccessToken(ADMIN))
                .header(APM_HEADER_PARAM, ADMIN)
                .contentType(APPLICATION_JSON)
                .body(input)
                .post()
                .then()
                .statusCode(Response.Status.NOT_FOUND.getStatusCode());
    }

    @Test
    void createThemeWrongOrgIdTest() {

        CreateThemeRequestDTO input = new CreateThemeRequestDTO();
        CreateThemeDTO createDTO = new CreateThemeDTO();
        createDTO.setName("value1");
        createDTO.setDisplayName("displayName");
        input.setResource(createDTO);

        given()
                .when()
                .auth().oauth2(keycloakClient.getAccessToken(ADMIN))
                .header(APM_HEADER_PARAM, ADMIN)
                .header("orgId", "5000")
                .contentType(APPLICATION_JSON)
                .body(input)
                .post()
                .then()
                .statusCode(Response.Status.BAD_REQUEST.getStatusCode());
    }

    @Test
    void searchThemeByCriteriaTest() {
        ThemeSearchCriteria criteria = new ThemeSearchCriteria();
        criteria.setPageNumber(1);
        criteria.setName("test");
        criteria.setPageSize(1);

        Theme t1 = new Theme();
        t1.setId("1");
        t1.setName("test");

        ThemePageResult data = new ThemePageResult();
        data.setNumber(1);
        data.setSize(1);
        data.setTotalElements(1L);
        data.setTotalPages(1L);
        data.setStream(List.of(t1));

        ThemeSearchCriteriaDTO searchThemeRequestDTO = new ThemeSearchCriteriaDTO();
        searchThemeRequestDTO.setPageNumber(1);
        searchThemeRequestDTO.setPageSize(1);
        searchThemeRequestDTO.setName("test");

        // create mock rest endpoint
        mockServerClient.when(request().withPath("/admin/v1/themes/search").withMethod(HttpMethod.POST)
                .withBody(JsonBody.json(criteria)))
                .withId(MOCK_ID)
                .respond(httpRequest -> response().withStatusCode(Response.Status.OK.getStatusCode())
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(JsonBody.json(data)));

        var output = given()
                .when()
                .auth().oauth2(keycloakClient.getAccessToken(ADMIN))
                .header(APM_HEADER_PARAM, ADMIN)
                .contentType(APPLICATION_JSON)
                .body(searchThemeRequestDTO)
                .post("/search")
                .then()
                .statusCode(Response.Status.OK.getStatusCode())
                .contentType(APPLICATION_JSON)
                .extract().as(ThemePageResultDTO.class);

        Assertions.assertNotNull(output);
        Assertions.assertEquals(data.getSize(), output.getSize());
        Assertions.assertEquals(data.getStream().size(), output.getStream().size());
        Assertions.assertEquals(data.getStream().get(0).getName(), output.getStream().get(0).getName());
    }

    @Test
    void searchThemeByMissingCriteriaTest() {

        given()
                .when()
                .auth().oauth2(keycloakClient.getAccessToken(ADMIN))
                .header(APM_HEADER_PARAM, ADMIN)
                .contentType(APPLICATION_JSON)
                .post("/search")
                .then()
                .statusCode(Response.Status.BAD_REQUEST.getStatusCode());
    }

    @Test
    void updateThemeTest() {

        UpdateThemeRequest updateThemeRequest = new UpdateThemeRequest();
        String testId = "testId";
        UpdateTheme updateTheme = new UpdateTheme();
        updateTheme.setName("test-name");
        updateTheme.setModificationCount(1);
        updateTheme.setDisplayName("displayName");
        updateThemeRequest.setResource(updateTheme);

        // create mock rest endpoint
        mockServerClient
                .when(request().withPath("/admin/v1/themes/" + testId).withMethod(HttpMethod.PUT)
                        .withHeader("apm-principal-token", "updatedToken")
                        .withBody(JsonBody.json(updateThemeRequest)))
                .withId(MOCK_ID)
                .respond(httpRequest -> response().withStatusCode(Response.Status.NO_CONTENT.getStatusCode())
                        .withContentType(MediaType.APPLICATION_JSON));

        UpdateThemeRequestDTO requestDTO = new UpdateThemeRequestDTO();
        UpdateThemeDTO updateDTO = new UpdateThemeDTO();
        updateDTO.setName("test-name");
        updateDTO.setDisplayName("displayName");
        updateDTO.setModificationCount(1);
        requestDTO.setResource(updateDTO);

        var output = given()
                .when()
                .auth().oauth2(keycloakClient.getAccessToken(ADMIN))
                .header(APM_HEADER_PARAM, ADMIN)
                .header("orgId", "4000")
                .contentType(APPLICATION_JSON)
                .pathParam("id", testId)
                .body(requestDTO)
                .put("/{id}")
                .then()
                .statusCode(Response.Status.NO_CONTENT.getStatusCode());

        Assertions.assertNotNull(output);
    }
}
