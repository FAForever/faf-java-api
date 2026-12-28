package com.faforever.api.data.listeners;

import com.faforever.api.config.FafUrls;
import com.faforever.api.data.domain.CoopMap;
import org.springframework.stereotype.Component;

import jakarta.inject.Inject;
import jakarta.persistence.PostLoad;

@Component
public class CoopMapEnricher {

  private static FafUrls fafUrls;

  @Inject
  public void init(FafUrls fafUrls) {
    CoopMapEnricher.fafUrls = fafUrls;
  }

  @PostLoad
  public void enhance(CoopMap coopMap) {
    String filename = coopMap.getFilename();
    coopMap.setFolderName(filename.substring(filename.indexOf('/') + 1, filename.indexOf(".zip")));
    coopMap.setDownloadUrl(fafUrls.getMapDownloadUrl(filename.replace("maps/", "")));
    coopMap.setThumbnailUrlSmall(fafUrls.getSmallMapPreviewUrl(filename.replace("maps/", "").replace(".zip", ".png")));
    coopMap.setThumbnailUrlLarge(fafUrls.getLargeMapPreviewUrl(filename.replace("maps/", "").replace(".zip", ".png")));
  }
}
