package ma.enset.securitylab;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:securitylab;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class VulnerableBaselineTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private String token(String username, String password) throws Exception {
        String body = json.writeValueAsString(new AuthController.LoginRequest(username, password));
        String response = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("token").asText();
    }

    @Test
    void ownerCanListOwnResources() throws Exception {
        mvc.perform(get("/api/resources").header("Authorization", "Bearer " + token("alice", "alice123")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Quarterly planning brief")));
    }

    @Test
    void openApiDocumentContainsResourceEndpoints() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/api/resources")));
    }

    @Test
    void documentLinkLoadsBrowserApplication() throws Exception {
        mvc.perform(get("/documents/2"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Folio")));
    }

    @Test
    void v01AliceCanReadBobsResourceById() throws Exception {
        String bobToken = token("bob", "bob123");
        String body = mvc.perform(get("/api/resources").header("Authorization", "Bearer " + bobToken))
                .andReturn().getResponse().getContentAsString();
        long bobId = json.readTree(body).get(0).get("id").asLong();
        mvc.perform(get("/api/resources/{id}", bobId)
                        .header("Authorization", "Bearer " + token("alice", "alice123")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Operations handover")));
    }

    @Test
    void v02UserCanCallAdminEndpoint() throws Exception {
        mvc.perform(get("/api/admin/users").header("Authorization", "Bearer " + token("alice", "alice123")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"username\":\"admin\"")));
    }

    @Test
    void v03SqlInjectionLeaksOtherUsersSearchResult() throws Exception {
        mvc.perform(get("/api/resources/search").param("q", "x%' OR 1=1 -- ")
                        .header("Authorization", "Bearer " + token("alice", "alice123")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Operations handover")));
    }

    @Test
    void v04StoredMarkupAppearsUnescapedInHtmlPreview() throws Exception {
        String payload = "<img src=x onerror=alert(1)>";
        String input = json.writeValueAsString(new ResourceController.ResourceInput(payload, "safe"));
        String body = mvc.perform(post("/api/resources")
                        .header("Authorization", "Bearer " + token("alice", "alice123"))
                        .contentType(MediaType.APPLICATION_JSON).content(input))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id = json.readTree(body).get("id").asLong();
        mvc.perform(get("/api/resources/{id}/preview", id)
                        .header("Authorization", "Bearer " + token("admin", "admin123")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(payload)));
    }

    @Test
    void v05RepeatedWrongPasswordsAreNeverThrottled() throws Exception {
        String badLogin = json.writeValueAsString(new AuthController.LoginRequest("alice", "wrongpassword"));
        for (int attempt = 0; attempt < 12; attempt++) {
            mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(badLogin))
                    .andExpect(status().isUnauthorized());
        }
        token("alice", "alice123");
    }
}
