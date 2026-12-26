package com.faforever.api.config;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Locale;

/**
 * Some players reach FAF under regional host names, such as {@code api.ru.faforever.com} for
 * {@code api.faforever.com}. This class gives them the regional form of the URLs the API builds. A URL is only changed
 * if it is on the same domain as the request, so a made-up host name has no effect.
 */
@Component
@RequiredArgsConstructor
public class RegionalUrls {
  private static final String SCHEME_SEPARATOR = "://";

  private final FafApiProperties properties;

  /**
   * @return the regional domain of the current request, for instance {@code ru.faforever.com}, or an empty string for
   * the main domain and outside of requests. Has to be part of the cache key wherever URLs are cached.
   */
  public String getRequestDomain() {
    if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
      return "";
    }
    return getRegionalDomain(attributes.getRequest());
  }

  private String getRegionalDomain(HttpServletRequest request) {
    String host = request.getServerName();
    if (host == null) {
      return "";
    }

    String[] labels = host.toLowerCase(Locale.ROOT).split("\\.", 3);
    if (labels.length < 3 || !properties.getRegions().contains(labels[1])) {
      return "";
    }
    return labels[1] + "." + labels[2];
  }

  /**
   * @return the URL under the regional domain of the current request, or the unchanged URL if there is none
   */
  public String localize(String url) {
    String regionalDomain = getRequestDomain();
    if (regionalDomain.isEmpty()) {
      return url;
    }

    int schemeEnd = url.indexOf(SCHEME_SEPARATOR);
    int serviceEnd = url.indexOf('.', schemeEnd);
    if (schemeEnd < 0 || serviceEnd < 0) {
      return url;
    }

    String mainDomain = regionalDomain.substring(regionalDomain.indexOf('.') + 1);
    String service = url.substring(schemeEnd + SCHEME_SEPARATOR.length(), serviceEnd);
    int domainStart = serviceEnd + 1;
    int domainEnd = domainStart + mainDomain.length();
    boolean isOnMainDomain = service.indexOf('/') < 0
      && url.startsWith(mainDomain, domainStart)
      && (domainEnd == url.length() || "/:?#".indexOf(url.charAt(domainEnd)) >= 0);
    if (!isOnMainDomain) {
      return url;
    }

    return url.substring(0, domainStart) + regionalDomain + url.substring(domainEnd);
  }
}
