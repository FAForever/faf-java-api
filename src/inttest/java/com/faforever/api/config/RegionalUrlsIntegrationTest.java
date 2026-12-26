package com.faforever.api.config;

import com.faforever.api.AbstractIntegrationTest;
import com.faforever.api.security.OAuthScope;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
public class RegionalUrlsIntegrationTest extends AbstractIntegrationTest {
  private static final String MAIN = "faforever.com";
  private static final String REGIONAL = "ru.faforever.com";

  @Autowired
  private FafApiProperties properties;
  @Autowired
  private EntityManager entityManager;

  private String mapUrlFormat;
  private String replayUrlFormat;
  private String featuredModUrlFormat;

  @BeforeEach
  void setUpRegion() {
    mapUrlFormat = properties.getMap().getDownloadUrlFormat();
    replayUrlFormat = properties.getReplay().getDownloadUrlFormat();
    featuredModUrlFormat = properties.getFeaturedMod().getFileUrlFormat();
    properties.setRegions(List.of("ru"));
    properties.getMap().setDownloadUrlFormat("https://content.faforever.com/maps/%s");
    properties.getReplay().setDownloadUrlFormat("https://content.faforever.com/replays/%s");
    properties.getFeaturedMod().setFileUrlFormat("https://content.faforever.com/files/%s/%s");
  }

  @AfterEach
  void tearDownRegion() {
    properties.setRegions(List.of());
    properties.getMap().setDownloadUrlFormat(mapUrlFormat);
    properties.getReplay().setDownloadUrlFormat(replayUrlFormat);
    properties.getFeaturedMod().setFileUrlFormat(featuredModUrlFormat);
  }

  /**
   * All requests of a test share one transaction, so without this the second one would reuse the entities of the first.
   */
  private MockHttpServletRequestBuilder getFrom(String domain, String path) {
    entityManager.clear();
    return get(URI.create("https://api." + domain + path))
      .with(getOAuthTokenWithActiveUser(OAuthScope._LOBBY, NO_AUTHORITIES));
  }

  private void expectMapUrl(String domain) throws Exception {
    mockMvc.perform(getFrom(domain, "/data/mapVersion/1"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.data.attributes.downloadUrl", is("https://content." + domain + "/maps/ghb.zip")));
  }

  private void expectFeaturedModFileUrl(String domain) throws Exception {
    mockMvc.perform(getFrom(domain, "/featuredMods/0/files/latest"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.data[0].attributes.cacheableUrl",
        is("https://content." + domain + "/files/updates_faf_files/ForgedAlliance.3706.exe")));
  }

  @Test
  void entityUrlsAreInTheRegionOfTheRequest() throws Exception {
    expectMapUrl(MAIN);
    expectMapUrl(REGIONAL);
  }

  @Test
  void featuredModFileUrlsAreInTheRegionOfTheRequest() throws Exception {
    expectFeaturedModFileUrl(MAIN);
    expectFeaturedModFileUrl(REGIONAL);
  }

  @Test
  void replayRedirectStaysInTheRegion() throws Exception {
    mockMvc.perform(getFrom(REGIONAL, "/game/1/replay"))
      .andExpect(status().isFound())
      .andExpect(redirectedUrl("https://content.ru.faforever.com/replays/0/0/0/0/1.fafreplay"));
    mockMvc.perform(getFrom(MAIN, "/game/1/replay"))
      .andExpect(redirectedUrl("https://content.faforever.com/replays/0/0/0/0/1.fafreplay"));
  }
}
