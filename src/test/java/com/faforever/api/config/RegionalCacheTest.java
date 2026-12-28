package com.faforever.api.config;

import com.faforever.api.data.DataController;
import com.faforever.api.featuredmods.FeaturedModFile;
import com.faforever.api.featuredmods.FeaturedModRepository;
import com.faforever.api.featuredmods.FeaturedModService;
import com.faforever.api.featuredmods.LegacyFeaturedModFileRepository;
import com.yahoo.elide.ElideResponse;
import com.yahoo.elide.jsonapi.JsonApi;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.HandlerMapping;

import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The integration tests run without caching, so this one checks the cache keys with the caches of production.
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = RegionalCacheTest.TestConfig.class)
@WebAppConfiguration
@ActiveProfiles(ApplicationProfile.PRODUCTION)
class RegionalCacheTest {
  private static final String MAIN = "api.faforever.com";
  private static final String REGIONAL = "api.ru.faforever.com";

  @Autowired
  private FeaturedModService featuredModService;
  @Autowired
  private LegacyFeaturedModFileRepository featuredModFileRepository;
  @Autowired
  private DataController dataController;
  @Autowired
  private JsonApi jsonApi;
  @Autowired
  private FafUrls fafUrls;

  @AfterEach
  void tearDown() {
    RequestContextHolder.resetRequestAttributes();
  }

  private MockHttpServletRequest requestTo(String host) {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.setServerName(host);
    request.setAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE, "/data/mapVersion");
    request.setAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE, Map.of("entity", "mapVersion"));
    RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    return request;
  }

  private String getFeaturedModFileUrl(String host) {
    requestTo(host);
    return featuredModService.getFiles("faf", null).getFirst().getUrl();
  }

  private String getEntities(String host) {
    MockHttpServletRequest request = requestTo(host);
    return dataController.get(new LinkedMultiValueMap<>(), request, new TestingAuthenticationToken("user", "")).getBody();
  }

  @Test
  void featuredModFilesAreCachedPerRegion() {
    when(featuredModFileRepository.getFiles("faf", null)).thenAnswer(invocation -> {
      FeaturedModFile file = new FeaturedModFile();
      file.setUrl("https://content." + fafUrls.getDomain() + "/a");
      return List.of(file);
    });

    for (int i = 0; i < 2; i++) {
      assertThat(getFeaturedModFileUrl(REGIONAL), is("https://content.ru.faforever.com/a"));
      assertThat(getFeaturedModFileUrl(MAIN), is("https://content.faforever.com/a"));
    }
    verify(featuredModFileRepository, times(2)).getFiles("faf", null);
  }

  /**
   * Deployments load the files in the background.
   */
  @Test
  void featuredModFilesOutsideOfRequestsAreOnTheMainDomain() {
    RequestContextHolder.resetRequestAttributes();

    featuredModService.getFiles("fafbeta", null);

    assertThat(fafUrls.getDomain(), is("faforever.com"));
    verify(featuredModFileRepository).getFiles("fafbeta", null);
  }

  @Test
  void entitiesAreCachedPerRegion() {
    when(jsonApi.get(any(), any(), any())).thenAnswer(invocation ->
      ElideResponse.status(200).body("https://content." + fafUrls.getDomain() + "/a"));

    for (int i = 0; i < 2; i++) {
      assertThat(getEntities(REGIONAL), is("https://content.ru.faforever.com/a"));
      assertThat(getEntities(MAIN), is("https://content.faforever.com/a"));
    }
    verify(jsonApi, times(2)).get(any(), any(), any());
  }

  @Configuration
  @Import({CacheConfig.class, FafUrls.class, FeaturedModService.class, DataController.class})
  static class TestConfig {
    @Bean
    FafApiProperties fafApiProperties() {
      FafApiProperties properties = new FafApiProperties();
      properties.setDomain("faforever.com");
      properties.setRegions(List.of("ru"));
      return properties;
    }

    @Bean
    FeaturedModRepository featuredModRepository() {
      return mock(FeaturedModRepository.class);
    }

    @Bean
    LegacyFeaturedModFileRepository legacyFeaturedModFileRepository() {
      return mock(LegacyFeaturedModFileRepository.class);
    }

    @Bean
    JsonApi jsonApi() {
      return mock(JsonApi.class, Answers.RETURNS_DEEP_STUBS);
    }
  }
}
