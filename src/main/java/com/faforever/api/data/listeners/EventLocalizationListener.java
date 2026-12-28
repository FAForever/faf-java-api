package com.faforever.api.data.listeners;

import com.faforever.api.data.domain.Event;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.stereotype.Component;

import jakarta.persistence.PostLoad;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventLocalizationListener {

  private final ObjectProvider<MessageSourceAccessor> messageSourceAccessor;

  @PostLoad
  public void translate(Event event) {
    event.setName(messageSourceAccessor.getObject().getMessage(event.getNameKey()));
  }
}
