package com.faforever.api.featuredmods;

import com.faforever.api.cloudflare.CloudflareService;
import com.faforever.api.config.FafApiProperties;
import com.faforever.api.config.FafUrls;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import jakarta.persistence.PostLoad;

@Component
@RequiredArgsConstructor
public class FeaturedModFileEnricher {

  private final FafApiProperties fafApiProperties;
  private final CloudflareService cloudflareService;
  private final FafUrls fafUrls;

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
