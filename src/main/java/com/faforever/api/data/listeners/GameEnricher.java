package com.faforever.api.data.listeners;

import com.faforever.api.data.domain.Game;
import com.faforever.api.game.GameService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringEscapeUtils;
import org.springframework.stereotype.Component;

import jakarta.persistence.PostLoad;

@Component
@RequiredArgsConstructor
public class GameEnricher {

  private final GameService gameService;

  @PostLoad
  public void enrich(Game game) {
    game.setReplayUrl(gameService.getReplayDownloadUrl(game.getId()));
    game.setName(StringEscapeUtils.unescapeHtml4(game.getName()));
  }
}
