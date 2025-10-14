package org.tkit.onecx.admin.bff.rs.services;

import static io.restassured.RestAssured.given;
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockserver.client.MockServerClient;
import org.mockserver.model.JsonBody;
import org.mockserver.model.MediaType;
import org.tkit.onecx.admin.bff.rs.AbstractTest;
import org.tkit.onecx.admin.bff.rs.config.AdminConfig;

import gen.org.tkit.onecx.admin.bff.rs.internal.model.CreateWorkspaceRequestDTO;
import gen.org.tkit.onecx.admin.bff.rs.internal.model.CreateWorkspaceResponseDTO;
import gen.org.tkit.onecx.admin.bff.rs.internal.model.WorkspaceDTO;
import gen.org.tkit.onecx.workspace.client.model.CreateWorkspaceRequest;
import gen.org.tkit.onecx.workspace.client.model.CreateWorkspaceResponse;
import gen.org.tkit.onecx.workspace.client.model.Workspace;
import io.quarkiverse.mockserver.test.InjectMockServerClient;
import io.quarkus.test.InjectMock;
import io.quarkus.test.Mock;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.keycloak.client.KeycloakTestClient;
import io.smallrye.config.SmallRyeConfig;

@QuarkusTest
class TokenExchangeTest extends AbstractTest {

    @Inject
    TokenExchange tokenExchange;

    @InjectMock
    AdminConfig adminConfig;

    @Inject
    Config config;

    KeycloakTestClient keycloakClient = new KeycloakTestClient();

    @InjectMockServerClient
    MockServerClient mockServerClient;

    static final String MOCK_ID = "MOCK";

    public static class ConfigProducer {

        @Inject
        Config config;

        @Produces
        @ApplicationScoped
        @Mock
        AdminConfig config() {
            return config.unwrap(SmallRyeConfig.class).getConfigMapping(AdminConfig.class);
        }
    }

    @BeforeEach
    void beforeEach() {
        var tmp = config.unwrap(SmallRyeConfig.class).getConfigMapping(AdminConfig.class);

        Mockito.when(adminConfig.tokenExchange()).thenReturn(new AdminConfig.TokenExchangeConfig() {
            @Override
            public boolean exchangeEnabled() {
                return false;
            }
        });
    }

    @Test
    void overwriteTokenTest() {
        var token = createIdToken("test", "test");
        Assertions.assertNotNull(tokenExchange.overwriteToken(token, "test2"));

        Assertions.assertThrows(TokenException.class, () -> tokenExchange.overwriteToken("token", "test2"));
    }

    @Test
    void createWorkspaceWithFallbackTokenTest() {
        var token = createIdToken("alice", "4000");

        CreateWorkspaceRequest request = new CreateWorkspaceRequest();
        request.setName("test");
        request.setCompanyName("company1");
        request.setDescription("description1");

        CreateWorkspaceResponse response = new CreateWorkspaceResponse();
        Workspace workspace = new Workspace();
        workspace.setName("test");
        workspace.setDisplayName("testdisplay");
        workspace.setDescription("description1");
        workspace.setCompanyName("company1");

        response.setResource(workspace);
        mockServerClient
                .when(request().withPath("/admin/v1/workspaces")
                        .withMethod(HttpMethod.POST)
                        .withBody(JsonBody.json(request)))
                .withId(MOCK_ID)
                .respond(httpRequest -> response().withStatusCode(Response.Status.CREATED.getStatusCode())
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(JsonBody.json(response)));

        CreateWorkspaceRequestDTO input = new CreateWorkspaceRequestDTO();
        WorkspaceDTO dto = new WorkspaceDTO();
        dto.setDescription("description1");
        dto.setCompanyName("company1");
        dto.setName("test");
        dto.setDisplayName("testdisplay");
        dto.setModificationCount(0);
        input.setResource(dto);
        var output = given()
                .when()
                .auth().oauth2(keycloakClient.getAccessToken(ADMIN))
                .header(APM_HEADER_PARAM, token)
                .header("orgId", "4000")
                .contentType(APPLICATION_JSON)
                .body(input)
                .post("/workspaces")
                .then()
                .statusCode(Response.Status.CREATED.getStatusCode())
                .contentType(APPLICATION_JSON)
                .extract().as(CreateWorkspaceResponseDTO.class);

        Assertions.assertNotNull(output.getResource());
        Assertions.assertEquals(request.getName(), output.getResource().getName());
        Assertions.assertEquals(request.getDescription(), output.getResource().getDescription());
        Assertions.assertEquals(request.getCompanyName(), output.getResource().getCompanyName());
    }

}
