package com.faforever.api.data.listeners;

import com.faforever.api.data.domain.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.persistence.PostRemove;
import jakarta.persistence.PostUpdate;

@Component
@Slf4j
@RequiredArgsConstructor
public class MapChangeListener {

  private final EntityCacheEvictor cacheEvictor;

  @PostUpdate
  @PostRemove
  public void mapChanged(Map map) {
    log.debug("Map and MapVersion cache evicted, due to change on Map with id: {}", map.getId());
    cacheEvictor.evictMapAndMapVersionCaches();
  }
}
