package com.faforever.api.user;

import com.faforever.api.config.FafApiProperties;
import com.faforever.api.config.FafApiProperties.Steam;
import com.faforever.api.data.domain.AccountLink;
import com.faforever.api.data.domain.LinkedServiceType;
import com.faforever.api.error.ApiException;
import com.faforever.api.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.Map;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class SteamService {
  private final FafApiProperties properties;
  private final AccountLinkRepository accountLinkRepository;

  // The website calls the main API server-to-server. Its callback identifies
  // the browser region even when the API request came through another gateway.
  private String linkDomain(String callbackUrl) {
    for (String region : properties.getRegions()) {
      String domain = region + "." + properties.getDomain();
      if (callbackUrl.startsWith("https://www." + domain + "/")
          || callbackUrl.startsWith("https://clans." + domain + "/")
          || callbackUrl.startsWith("https://" + domain + "/")) {
        return domain;
      }
    }
    return properties.getDomain();
  }

  String buildLoginUrl(String redirectUrl, String callbackUrl) {
    String domain = linkDomain(callbackUrl);
    String realm = properties.getSteam().getRealm().replace("{domain}", domain);
    redirectUrl = redirectUrl.replace("{domain}", domain);
    log.debug("Building steam login url for redirect url: {}", redirectUrl);

    return UriComponentsBuilder.fromUriString(properties.getSteam().getLoginUrlFormat())
      .queryParam("openid.ns", "http://specs.openid.net/auth/2.0")
      .queryParam("openid.mode", "checkid_setup")
      .queryParam("openid.return_to", redirectUrl)
      .queryParam("openid.realm", realm)
      .queryParam("openid.identity", "http://specs.openid.net/auth/2.0/identifier_select")
      .queryParam("openid.claimed_id", "http://specs.openid.net/auth/2.0/identifier_select")
      .toUriString();
  }

  @SneakyThrows
  String parseSteamIdFromLoginRedirect(HttpServletRequest request) {
    log.trace("Parsing steam id from request: {}", request);
    final String openIdIdentityParamName = "openid.identity";
    return Optional.ofNullable(request.getParameter(openIdIdentityParamName))
        .map(identityUrl -> identityUrl.substring(identityUrl.lastIndexOf("/") + 1))
        .orElseThrow(() -> {log.warn("Steam id could not be parsed! The request does not contain ''{}'' parameter.", openIdIdentityParamName);
          return ApiException.of(ErrorCode.STEAM_LOGIN_VALIDATION_FAILED);});
  }

  @SneakyThrows
  boolean ownsForgedAlliance(String steamId) {
    log.debug("Checking whether steamId owns Forged Alliance: {}", steamId);

    Steam steam = properties.getSteam();

    String answer = new RestTemplate().getForObject(steam.getGetOwnedGamesUrlFormat(), String.class, Map.of(
      "key", steam.getApiKey(),
      "steamId", steamId,
      "format", "json",
      "faAppId", steam.getForgedAllianceAppId()
    ));
    JSONObject result = new JSONObject(answer);

    JSONObject response = result.getJSONObject("response");
    return response.has("game_count") && response.getInt("game_count") > 0;
  }

  @SneakyThrows
  void validateSteamRedirect(HttpServletRequest request) {
    log.debug("Checking valid OpenID 2.0 redirect against Steam API, query string: {}", request.getQueryString());

    UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(properties.getSteam().getLoginUrlFormat());
    request.getParameterMap().forEach(builder::queryParam);
    builder.replaceQueryParam("openid.mode", "check_authentication");

    // for some reason the + character doesn't get encoded
    String recodedUri = builder.toUriString().replace("+", "%2B");
    log.debug("Verification uri: {}", recodedUri);

    // the Spring RestTemplate still struggles with the + character, so we use the default Java http client
    HttpResponse<String> steamOpenIdResponse = HttpClient.newHttpClient()
      .send(HttpRequest.newBuilder(new URI(recodedUri)).build(), BodyHandlers.ofString());

    String result = steamOpenIdResponse.body();
    int responseStatusCode = steamOpenIdResponse.statusCode();

    if (result == null || !result.contains("is_valid:true")) {
      handleInvalidOpenIdRedirect(request, result, responseStatusCode);
    } else {
      log.debug("Steam response successfully validated.");
    }
  }

  void handleInvalidOpenIdRedirect(final HttpServletRequest request, final String openIdResponseBody, final int responseStatusCode) {
    final String steamId = parseSteamIdFromLoginRedirect(request);

    if (StringUtils.isNotBlank(steamId)) {
      accountLinkRepository.findOneByServiceIdAndServiceType(steamId, LinkedServiceType.STEAM)
        .map(AccountLink::getUser)
        .ifPresentOrElse(u -> log.warn("Steam redirect could not be validated for user with id: ''{}'' and login: ''{}''. Original OpenID response - status: {}, body:\n {}",
            u.getId(), u.getLogin(), responseStatusCode, openIdResponseBody),
          () -> log.warn("Steam redirect could not be validated! The steam id ''{}'' does not match any account. Original OpenID response - status: {}, body:\n {}",
            StringUtils.deleteWhitespace(steamId).replace("'", ""), // prevent potential log poisoning attack
            responseStatusCode, openIdResponseBody));
    } else {
      log.warn("Steam redirect could not be validated! The steamId from the OpenId redirect is blank. Original OpenID response - status: {}, body:\n {}",
        responseStatusCode, openIdResponseBody);
    }

    throw ApiException.of(ErrorCode.STEAM_LOGIN_VALIDATION_FAILED);
  }
}
