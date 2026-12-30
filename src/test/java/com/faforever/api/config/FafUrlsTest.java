package com.faforever.api.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Uses the URL formats of the shipped application.yml.
 */
class FafUrlsTest {
  private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
    .withInitializer(new ConfigDataApplicationContextInitializer())
    .withUserConfiguration(TestConfig.class)
    .withPropertyValues(
      // The tests have their own application.yml
      "spring.config.location=file:src/main/resources/config/application.yml",
      "API_PROFILE=prod",
      "FAF_DOMAIN=faforever.com",
      "FAF_REGIONS=eu,ru"
    );

  private static void requestTo(String host) {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.setServerName(host);
    RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
  }

  @BeforeEach
  void setUp() {
    requestTo("api.ru.faforever.com");
  }

  @AfterEach
  void tearDown() {
    RequestContextHolder.resetRequestAttributes();
  }

  @Test
  void urlsAreOnTheDomainOfTheRequest() {
    contextRunner.run(context -> {
      FafUrls instance = context.getBean(FafUrls.class);
      FafApiProperties.Steam steam = context.getBean(FafApiProperties.class).getSteam();
      assertThat(steam.getRealm(), is("https://api.{domain}"));
      assertThat(steam.getLinkToSteamRedirectUrlFormat(), is("https://api.{domain}/users/linkToSteam?token=%s"));

      assertThat(instance.getMapDownloadUrl("a.zip"), is("https://content.ru.faforever.com/maps/a.zip"));
      assertThat(instance.getSmallMapPreviewUrl("a.png"), is("https://content.ru.faforever.com/maps/previews/small/a.png"));
      assertThat(instance.getLargeMapPreviewUrl("a.png"), is("https://content.ru.faforever.com/maps/previews/large/a.png"));
      assertThat(instance.getModDownloadUrl("a.zip"), is("https://content.ru.faforever.com/mods/a.zip"));
      assertThat(instance.getModPreviewUrl("a.png"), is("https://content.ru.faforever.com/mods/thumbs/a.png"));
      assertThat(instance.getFeaturedModFileUrl("updates_faf_files", "a.nx2"), is("https://content.ru.faforever.com/legacy-featured-mod-files/updates_faf_files/a.nx2"));
      assertThat(instance.getReplayDownloadUrl("0/1.fafreplay"), is("https://replay.ru.faforever.com/0/1.fafreplay"));
      assertThat(instance.getAvatarUrl("a.png"), is("https://content.ru.faforever.com/faf/avatars/a.png"));
      assertThat(instance.getClanWebsiteUrl(1), is("https://clans.ru.faforever.com/clan/1"));
      assertThat(instance.getTutorialThumbnailUrl("a.png"), is("https://content.ru.faforever.com/faf/tutorials/thumbs/a.png"));
    });
  }

  @ParameterizedTest
  @CsvSource({
    "api.ru.faforever.com,ru.faforever.com",
    "API.RU.faforever.com,ru.faforever.com",
    "api.faforever.com,faforever.com",
    "api.xx.faforever.com,faforever.com",
    "api.ru.example.org,faforever.com",
    "api.ru.faforever.com.example.org,faforever.com",
    "localhost,faforever.com",
  })
  void theDomainFollowsTheHostOfTheRequest(String host, String expectedDomain) {
    requestTo(host);

    contextRunner.run(context -> assertThat(context.getBean(FafUrls.class).getDomain(), is(expectedDomain)));
  }

  @Test
  void urlsAreOnTheMainDomainWithoutARequest() {
    RequestContextHolder.resetRequestAttributes();

    contextRunner.run(context ->
      assertThat(context.getBean(FafUrls.class).getMapDownloadUrl("a.zip"), is("https://content.faforever.com/maps/a.zip")));
  }

  @Test
  void urlsAreOnTheMainDomainWithoutRegions() {
    contextRunner.withPropertyValues("FAF_REGIONS=").run(context ->
      assertThat(context.getBean(FafUrls.class).getMapDownloadUrl("a.zip"), is("https://content.faforever.com/maps/a.zip")));
  }

  @Test
  void aFormatWithoutTheDomainStaysValid() {
    contextRunner.withPropertyValues("REPLAY_DOWNLOAD_URL_FORMAT=https://content.faforever.com/replays/%s").run(context ->
      assertThat(context.getBean(FafUrls.class).getReplayDownloadUrl("0/1.fafreplay"), is("https://content.faforever.com/replays/0/1.fafreplay")));
  }

  @EnableConfigurationProperties(FafApiProperties.class)
  @Import(FafUrls.class)
  static class TestConfig {
  }
}
