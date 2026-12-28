package com.faforever.api.data.listeners;

import com.faforever.api.config.FafUrls;
import com.faforever.api.data.domain.CoopMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import jakarta.persistence.PostLoad;

@Component
@RequiredArgsConstructor
public class CoopMapEnricher {

  private final FafUrls fafUrls;

  @PostLoad
  public void enhance(CoopMap coopMap) {
    String filename = coopMap.getFilename();
    coopMap.setFolderName(filename.substring(filename.indexOf('/') + 1, filename.indexOf(".zip")));
    coopMap.setDownloadUrl(fafUrls.getMapDownloadUrl(filename.replace("maps/", "")));
    coopMap.setThumbnailUrlSmall(fafUrls.getSmallMapPreviewUrl(filename.replace("maps/", "").replace(".zip", ".png")));
    coopMap.setThumbnailUrlLarge(fafUrls.getLargeMapPreviewUrl(filename.replace("maps/", "").replace(".zip", ".png")));
  }
}
