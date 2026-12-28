package com.faforever.api.data.listeners;

import com.faforever.api.data.domain.Achievement;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.stereotype.Component;

import jakarta.persistence.PostLoad;

@Slf4j
@Component
@RequiredArgsConstructor
public class AchievementLocalizationListener {

  private final ObjectProvider<MessageSourceAccessor> messageSourceAccessor;

  @PostLoad
  public void translate(Achievement achievement) {
    achievement.setName(messageSourceAccessor.getObject().getMessage(achievement.getNameKey()));
    achievement.setDescription(messageSourceAccessor.getObject().getMessage(achievement.getDescriptionKey()));
  }
}
