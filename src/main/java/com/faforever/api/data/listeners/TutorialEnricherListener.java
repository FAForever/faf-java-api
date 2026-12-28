package com.faforever.api.data.listeners;

import com.faforever.api.config.FafUrls;
import com.faforever.api.data.domain.Tutorial;
import com.google.common.base.Strings;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.stereotype.Component;

import jakarta.persistence.PostLoad;

@Component
@RequiredArgsConstructor
public class TutorialEnricherListener {
  private final FafUrls fafUrls;
  private final ObjectProvider<MessageSourceAccessor> messageSourceAccessor;

  @PostLoad
  public void enrich(Tutorial tutorial) {
    if (!Strings.isNullOrEmpty(tutorial.getImage())) {
      tutorial.setImageUrl(fafUrls.getTutorialThumbnailUrl(tutorial.getImage()));
    }
    tutorial.setTitle(messageSourceAccessor.getObject().getMessage(tutorial.getTitleKey()));
    if (!Strings.isNullOrEmpty(tutorial.getDescriptionKey())) {
      tutorial.setDescription(messageSourceAccessor.getObject().getMessage(tutorial.getDescriptionKey()));
    }
  }
}
