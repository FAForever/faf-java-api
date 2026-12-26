package com.faforever.api.config;

import com.faforever.api.AbstractIntegrationTest;
import com.faforever.api.security.OAuthScope;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.Sql.ExecutionPhase;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.net.URI;
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/truncateTables.sql")
@Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/prepDefaultData.sql")
@Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/prepMapVersion.sql")
@Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/prepFeaturedMods.sql")
@Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/prepModData.sql")
@Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/prepAvatarData.sql")
@Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/prepClanData.sql")
@Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/prepTutorialData.sql")
@Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/prepGameData.sql")
public class RegionalUrlsIntegrationTest extends AbstractIntegrationTest {
  private static final String MAIN = "localhost";
  private static final String REGIONAL = "ru.localhost";

  @Autowired
  private EntityManager entityManager;

  private MockHttpServletRequestBuilder getFrom(String domain, String path) {
    return get(URI.create("https://api." + domain + path))
      .with(getOAuthTokenWithActiveUser(OAuthScope._LOBBY, NO_AUTHORITIES));
  }

  @ParameterizedTest
  @CsvSource({
    "mapVersion/1,downloadUrl,/faf/vault/maps/ghb.zip",
    "modVersion/1,downloadUrl,/mod/download-url/maps/scmp_001.v0001.zip",
    "modVersion/1,thumbnailUrl,/mod/preview-url/maps/scmp_001.v0001.png",
    "avatar/1,url,/faf/avatars/avatar1.png",
    "clan/1,websiteUrl,/clan/1",
    "tutorial/1,imageUrl,/faf/tutorials/image.png/xyz",
    "game/1,replayUrl,/replays/0/0/0/0/1.fafreplay",
  })
  void entityUrlsAreOnTheDomainOfTheRequest(String entity, String attribute, String expectedPath) throws Exception {
    for (String domain : List.of(MAIN, REGIONAL)) {
      // The requests of a test share one session, without this the second one would reuse the entity of the first
      entityManager.clear();
      mockMvc.perform(getFrom(domain, "/data/" + entity))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.attributes." + attribute, is("http://" + domain + expectedPath)));
    }
  }

  @ParameterizedTest
  @ValueSource(strings = {MAIN, REGIONAL})
  void featuredModFileUrlsAreOnTheDomainOfTheRequest(String domain) throws Exception {
    mockMvc.perform(getFrom(domain, "/featuredMods/0/files/latest"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.data[0].attributes.cacheableUrl",
        is("http://" + domain + "/files/updates_faf_files/ForgedAlliance.3706.exe")));
  }

  @ParameterizedTest
  @ValueSource(strings = {MAIN, REGIONAL})
  void replayRedirectsAreOnTheDomainOfTheRequest(String domain) throws Exception {
    mockMvc.perform(getFrom(domain, "/game/1/replay"))
      .andExpect(status().isFound())
      .andExpect(redirectedUrl("http://" + domain + "/replays/0/0/0/0/1.fafreplay"));
  }
}
