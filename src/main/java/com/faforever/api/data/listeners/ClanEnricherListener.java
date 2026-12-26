package com.faforever.api.data.listeners;

import com.faforever.api.config.FafApiProperties;
import com.faforever.api.config.RegionalUrls;
import com.faforever.api.data.domain.Clan;
import org.springframework.stereotype.Component;

import jakarta.inject.Inject;
import jakarta.persistence.PostLoad;

@Component
public class ClanEnricherListener {

  private static FafApiProperties fafApiProperties;
  private static RegionalUrls regionalUrls;

  @Inject
  public void init(FafApiProperties fafApiProperties, RegionalUrls regionalUrls) {
    ClanEnricherListener.fafApiProperties = fafApiProperties;
    ClanEnricherListener.regionalUrls = regionalUrls;
  }

  @PostLoad
  public void enrich(Clan clan) {
    clan.setWebsiteUrl(regionalUrls.localize(String.format(fafApiProperties.getClan().getWebsiteUrlFormat(), clan.getId())));
  }
}
