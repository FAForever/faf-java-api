package com.faforever.api.data.listeners;

import com.faforever.api.config.FafUrls;
import com.faforever.api.data.domain.Tutorial;
import com.google.common.base.Strings;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.stereotype.Component;

import jakarta.inject.Inject;
import jakarta.persistence.PostLoad;

@Component
public class TutorialEnricherListener {
  private static FafUrls fafUrls;
  private static MessageSourceAccessor messageSourceAccessor;

  @Inject
  public void init(FafUrls fafUrls, MessageSourceAccessor messageSourceAccessor) {
    TutorialEnricherListener.fafUrls = fafUrls;
    TutorialEnricherListener.messageSourceAccessor = messageSourceAccessor;
  }

  @PostLoad
  public void enrich(Tutorial tutorial) {
    if (!Strings.isNullOrEmpty(tutorial.getImage())) {
      tutorial.setImageUrl(fafUrls.getTutorialThumbnailUrl(tutorial.getImage()));
    }
    tutorial.setTitle(messageSourceAccessor.getMessage(tutorial.getTitleKey()));
    if (!Strings.isNullOrEmpty(tutorial.getDescriptionKey())) {
      tutorial.setDescription(messageSourceAccessor.getMessage(tutorial.getDescriptionKey()));
    }
  }
}
