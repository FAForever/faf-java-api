package com.faforever.api.data.listeners;

import com.faforever.api.data.domain.Mod;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.persistence.PostRemove;
import jakarta.persistence.PostUpdate;

@Component
@Slf4j
@RequiredArgsConstructor
public class ModChangeListener {

  private final EntityCacheEvictor cacheEvictor;

  @PostUpdate
  @PostRemove
  public void modChanged(Mod mod) {
    log.debug("Mod and ModVersion cache evicted, due to change on Mod with id: {}", mod.getId());
    cacheEvictor.evictModAndModVersionCaches();
  }
}
