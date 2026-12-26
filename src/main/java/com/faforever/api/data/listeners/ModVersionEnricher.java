package com.faforever.api.data.listeners;

import com.faforever.api.config.FafUrls;
import com.faforever.api.data.domain.ModVersion;
import org.springframework.stereotype.Component;

import jakarta.inject.Inject;
import jakarta.persistence.PostLoad;

import static com.faforever.api.mod.ModService.MOD_PATH_PREFIX;

@Component
public class ModVersionEnricher {

  private static FafUrls fafUrls;

  @Inject
  public void init(FafUrls fafUrls) {
    ModVersionEnricher.fafUrls = fafUrls;
  }

  @PostLoad
  public void enhance(ModVersion modVersion) {
    String filename = modVersion.getFilename();
    modVersion.setThumbnailUrl(fafUrls.getModPreviewUrl(filename.replace(MOD_PATH_PREFIX, "").replace(".zip", ".png")));
    modVersion.setDownloadUrl(fafUrls.getModDownloadUrl(filename.replace(MOD_PATH_PREFIX, "")));
  }
}
