package com.faforever.api.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

class RegionalUrlsTest {
  private static final String URL = "https://content.faforever.com/maps/a.zip";

  private RegionalUrls instance;

  @BeforeEach
  void setUp() {
    FafApiProperties properties = new FafApiProperties();
    properties.setRegions(List.of("ru"));
    instance = new RegionalUrls(properties);
  }

  @AfterEach
  void tearDown() {
    RequestContextHolder.resetRequestAttributes();
  }

  private void requestTo(String host) {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.setServerName(host);
    RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
  }

  @ParameterizedTest
  @CsvSource({
    "https://content.faforever.com/maps/a.zip,https://content.ru.faforever.com/maps/a.zip",
    "https://content.faforever.com:443/a?b=c.d,https://content.ru.faforever.com:443/a?b=c.d",
    "https://replay.faforever.com,https://replay.ru.faforever.com",
  })
  void urlsOfARegionalRequestAreRegional(String url, String expected) {
    requestTo("API.ru.faforever.com");

    assertThat(instance.localize(url), is(expected));
    assertThat(instance.getRequestDomain(), is("ru.faforever.com"));
  }

  @ParameterizedTest
  @ValueSource(strings = {
    "https://content.ru.faforever.com/a.zip",
    "https://content.faforever.xyz/a.zip",
    "https://content.faforever.com.example.org/a.zip",
    "https://example.org/content.faforever.com/a.zip",
    "https://localhost/content.faforever.com/a.zip",
    "http://localhost/replays/1.fafreplay",
    "file://updates_faf_files/a.nx2",
    "",
  })
  void otherUrlsOfARegionalRequestStay(String url) {
    requestTo("api.ru.faforever.com");

    assertThat(instance.localize(url), is(url));
  }

  @ParameterizedTest
  @ValueSource(strings = {"api.faforever.com", "api.xx.faforever.com", "localhost", "127.0.0.1", "ru.faforever.com"})
  void urlsOfOtherRequestsStay(String host) {
    requestTo(host);

    assertThat(instance.localize(URL), is(URL));
    assertThat(instance.getRequestDomain(), is(""));
  }

  @Test
  void aForeignHostChangesNothing() {
    requestTo("api.ru.example.org");

    assertThat(instance.localize(URL), is(URL));
  }

  @Test
  void urlsOutsideOfRequestsStay() {
    assertThat(instance.localize(URL), is(URL));
    assertThat(instance.getRequestDomain(), is(""));
  }
}
