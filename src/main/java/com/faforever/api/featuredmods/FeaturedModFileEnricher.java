package com.faforever.api.featuredmods;

import com.faforever.api.cloudflare.CloudflareService;
import com.faforever.api.config.FafApiProperties;
import com.faforever.api.config.FafUrls;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import jakarta.inject.Inject;
import jakarta.persistence.PostLoad;

@Component
public class FeaturedModFileEnricher {

  private FafApiProperties fafApiProperties;
  private CloudflareService cloudflareService;
  private FafUrls fafUrls;

  @Inject
  public void init(FafApiProperties fafApiProperties, CloudflareService cloudflareService, FafUrls fafUrls) {
    this.fafApiProperties = fafApiProperties;
    this.cloudflareService = cloudflareService;
    this.fafUrls = fafUrls;
  }

  @PostLoad
  public void enhance(FeaturedModFile featuredModFile) {
    String folder = featuredModFile.getFolderName();
    String urlString = fafUrls.getFeaturedModFileUrl(folder, featuredModFile.getOriginalFileName());

    String hmacToken = cloudflareService.generateCloudFlareHmacToken(urlString);
    String hmacParam = fafApiProperties.getCloudflare().getHmacParam();

    featuredModFile.setUrl(UriComponentsBuilder.fromUriString(urlString).queryParam(hmacParam, hmacToken).build().toString());
    featuredModFile.setCacheableUrl(urlString);
    featuredModFile.setHmacToken(hmacToken);
    featuredModFile.setHmacParameter(hmacParam);
  }
}
