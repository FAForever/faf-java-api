package com.faforever.api.data.listeners;

import com.faforever.api.data.domain.Clan;

import jakarta.persistence.PostRemove;
import jakarta.persistence.PostUpdate;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class ClanChangeListener {

  private final EntityCacheEvictor cacheEvictor;

  @PostUpdate
  @PostRemove
  public void clanChanged(Clan clan) {
    log.debug("Clan cache evicted, due to change on Clan with id: {}", clan.getId());
    cacheEvictor.evictClanCache();
  }
}
