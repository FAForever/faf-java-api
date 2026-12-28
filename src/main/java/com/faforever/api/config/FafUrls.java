package com.faforever.api.config;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;

import java.util.Locale;

/**
 * The URLs we hand out to players. Players who use a regional host name get URLs of their region, callers don't have to
 * care about that. Only a cache that holds such URLs has to: {@link #getDomain()} must be part of its key.
 */
@Component("fafUrls")
@RequiredArgsConstructor
public class FafUrls {
  private final FafApiProperties properties;
  /**
   * Injected as a proxy, which always leads to the current request
   */
  private final HttpServletRequest request;

  /**
   * @return the regional domain the current request came in on, for instance {@code ru.faforever.com} for
   * {@code api.ru.faforever.com} if {@code ru} is a configured region, otherwise the main domain
   */
  public String getDomain() {
    if (RequestContextHolder.getRequestAttributes() == null) {
      // For instance a deployment, it loads the featured mod files in the background
      return properties.getDomain();
    }

    String host = request.getServerName().toLowerCase(Locale.ROOT);
    return properties.getRegions().stream()
      .map(region -> region + "." + properties.getDomain())
      .filter(regionalDomain -> host.endsWith("." + regionalDomain))
      .findFirst()
      .orElse(properties.getDomain());
  }

  public String getMapDownloadUrl(String fileName) {
    return format(properties.getMap().getDownloadUrlFormat(), fileName);
  }

  public String getSmallMapPreviewUrl(String fileName) {
    return format(properties.getMap().getSmallPreviewsUrlFormat(), fileName);
  }

  public String getLargeMapPreviewUrl(String fileName) {
    return format(properties.getMap().getLargePreviewsUrlFormat(), fileName);
  }

  public String getModDownloadUrl(String fileName) {
    return format(properties.getMod().getDownloadUrlFormat(), fileName);
  }

  public String getModPreviewUrl(String fileName) {
    return format(properties.getMod().getPreviewUrlFormat(), fileName);
  }

  public String getFeaturedModFileUrl(String folderName, String fileName) {
    return format(properties.getFeaturedMod().getFileUrlFormat(), folderName, fileName);
  }

  public String getReplayDownloadUrl(String filePath) {
    return format(properties.getReplay().getDownloadUrlFormat(), filePath);
  }

  public String getAvatarUrl(String fileName) {
    return format(properties.getAvatar().getDownloadUrlFormat(), fileName);
  }

  public String getClanWebsiteUrl(int clanId) {
    return format(properties.getClan().getWebsiteUrlFormat(), clanId);
  }

  public String getTutorialThumbnailUrl(String fileName) {
    return format(properties.getTutorial().getThumbnailUrlFormat(), fileName);
  }

  private String format(String urlFormat, Object... args) {
    return urlFormat.replace("{domain}", getDomain()).formatted(args);
  }
}
