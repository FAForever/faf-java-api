package com.faforever.api.data.listeners;

import com.faforever.api.config.FafUrls;
import com.faforever.api.data.domain.Clan;
import org.springframework.stereotype.Component;

import jakarta.inject.Inject;
import jakarta.persistence.PostLoad;

@Component
public class ClanEnricherListener {

  private static FafUrls fafUrls;

  @Inject
  public void init(FafUrls fafUrls) {
    ClanEnricherListener.fafUrls = fafUrls;
  }

  @PostLoad
  public void enrich(Clan clan) {
    clan.setWebsiteUrl(fafUrls.getClanWebsiteUrl(clan.getId()));
  }
}
