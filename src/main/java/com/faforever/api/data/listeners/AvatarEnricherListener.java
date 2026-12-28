package com.faforever.api.data.listeners;

import com.faforever.api.config.FafUrls;
import com.faforever.api.data.domain.Avatar;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriUtils;

import jakarta.persistence.PostLoad;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class AvatarEnricherListener {

  private final FafUrls fafUrls;

  @PostLoad
  public void enrich(Avatar avatar) {
    String url = fafUrls.getAvatarUrl(avatar.getFilename());
    avatar.setUrl(UriUtils.encodePath(url, StandardCharsets.UTF_8));
  }

}
