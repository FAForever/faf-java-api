package com.faforever.api.data.listeners;

import com.faforever.api.data.domain.ClanMembership;

import jakarta.persistence.PostPersist;
import jakarta.persistence.PostRemove;
import jakarta.persistence.PostUpdate;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class ClanMembershipChangeListener {

  private final EntityCacheEvictor cacheEvictor;

  @PostUpdate
  @PostRemove
  @PostPersist
  public void clanMembershipChanged(ClanMembership clanMembership) {
    log.debug("Clan cache evicted, due to change on ClanMembership with id: {}",
      clanMembership.getId());
    cacheEvictor.evictClanCache();
  }
}
