package com.faforever.api.data.listeners;

import com.faforever.api.config.FafUrls;
import com.faforever.api.data.domain.Clan;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import jakarta.persistence.PostLoad;

@Component
@RequiredArgsConstructor
public class ClanEnricherListener {

  private final FafUrls fafUrls;

  @PostLoad
  public void enrich(Clan clan) {
    clan.setWebsiteUrl(fafUrls.getClanWebsiteUrl(clan.getId()));
  }
}
