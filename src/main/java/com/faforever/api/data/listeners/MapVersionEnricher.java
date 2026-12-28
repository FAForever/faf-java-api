package com.faforever.api.data.listeners;

import com.faforever.api.config.FafUrls;
import com.faforever.api.data.domain.MapVersion;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.inject.Inject;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostRemove;
import jakarta.persistence.PostUpdate;

@Component
@Slf4j
public class MapVersionEnricher {

  private static FafUrls fafUrls;
  private static EntityCacheEvictor cacheEvictor;

  @Inject
  public void init(FafUrls fafUrls, EntityCacheEvictor cacheEvictor) {
    MapVersionEnricher.fafUrls = fafUrls;
    MapVersionEnricher.cacheEvictor = cacheEvictor;
  }

  @PostLoad
  public void enhance(MapVersion mapVersion) {
    String folderName = mapVersion.getFolderName();
    mapVersion.setDownloadUrl(fafUrls.getMapDownloadUrl(folderName + ".zip"));
    mapVersion.setThumbnailUrlLarge(fafUrls.getLargeMapPreviewUrl(folderName + ".png"));
    mapVersion.setThumbnailUrlSmall(fafUrls.getSmallMapPreviewUrl(folderName + ".png"));
  }

  @PostUpdate
  @PostRemove
  public void mapVersionChanged(MapVersion mapVersion) {
    log.debug("Map and MapVersion cache evicted, due to change on MapVersion with id: {}", mapVersion.getId());
    cacheEvictor.evictMapAndMapVersionCaches();
  }
}
