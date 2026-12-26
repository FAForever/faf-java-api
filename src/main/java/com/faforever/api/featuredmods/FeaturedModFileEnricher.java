package com.faforever.api.featuredmods;

import com.faforever.api.cloudflare.CloudflareService;
import com.faforever.api.config.FafApiProperties;
import com.faforever.api.config.RegionalUrls;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import jakarta.inject.Inject;
import jakarta.persistence.PostLoad;

@Component
public class FeaturedModFileEnricher {

  private FafApiProperties fafApiProperties;
  private CloudflareService cloudflareService;
  private RegionalUrls regionalUrls;

  @Inject
  public void init(FafApiProperties fafApiProperties, CloudflareService cloudflareService, RegionalUrls regionalUrls) {
    this.fafApiProperties = fafApiProperties;
    this.cloudflareService = cloudflareService;
    this.regionalUrls = regionalUrls;
  }

  @PostLoad
  public void enhance(FeaturedModFile featuredModFile) {
    String folder = featuredModFile.getFolderName();
    String urlFormat = fafApiProperties.getFeaturedMod().getFileUrlFormat();
    String urlString = regionalUrls.localize(urlFormat.formatted(folder, featuredModFile.getOriginalFileName()));

    String hmacToken = cloudflareService.generateCloudFlareHmacToken(urlString);
    String hmacParam = fafApiProperties.getCloudflare().getHmacParam();

    featuredModFile.setUrl(UriComponentsBuilder.fromUriString(urlString).queryParam(hmacParam, hmacToken).build().toString());
    featuredModFile.setCacheableUrl(urlString);
    featuredModFile.setHmacToken(hmacToken);
    featuredModFile.setHmacParameter(hmacParam);
  }
}
