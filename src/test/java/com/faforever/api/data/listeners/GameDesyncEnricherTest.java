package com.faforever.api.data.listeners;

import com.faforever.api.data.domain.Game;
import com.faforever.api.data.domain.GameDesync;
import com.faforever.api.data.domain.Player;
import com.faforever.api.desync.DesyncReportService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameDesyncEnricherTest {

  @Mock
  private DesyncReportService desyncReportService;
  @Mock
  private ObjectProvider<DesyncReportService> desyncReportServiceProvider;

  @Test
  void enrichSetsReportFileName() {
    Game game = new Game();
    game.setId(1234);
    Player player = new Player();
    player.setId(42);
    GameDesync gameDesync = new GameDesync();
    gameDesync.setGame(game);
    gameDesync.setPlayer(player);

    when(desyncReportService.getReportFileName(1234, 42)).thenReturn("1234/42.zip");
    when(desyncReportServiceProvider.getObject()).thenReturn(desyncReportService);
    GameDesyncEnricher enricher = new GameDesyncEnricher(desyncReportServiceProvider);

    enricher.enrich(gameDesync);

    assertThat(gameDesync.getReportFileName(), is("1234/42.zip"));
  }
}
