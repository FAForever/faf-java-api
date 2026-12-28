package com.faforever.api.data.listeners;

import com.faforever.api.data.domain.TutorialCategory;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.stereotype.Component;

import jakarta.persistence.PostLoad;

@Component
@RequiredArgsConstructor
public class TutorialCategoryEnricherListener {
  private final ObjectProvider<MessageSourceAccessor> messageSourceAccessor;

  @PostLoad
  public void enrich(TutorialCategory tutorialCategory) {
    tutorialCategory.setCategory(messageSourceAccessor.getObject().getMessage(tutorialCategory.getCategoryKey()));
  }
}
