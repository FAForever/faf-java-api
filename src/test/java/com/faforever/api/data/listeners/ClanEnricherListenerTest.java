package com.faforever.api.data.listeners;

import com.faforever.api.clan.ClanFactory;
import com.faforever.api.config.FafUrls;
import com.faforever.api.data.domain.Clan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ClanEnricherListenerTest {
  private ClanEnricherListener instance;

  @BeforeEach
  void setUp() throws Exception {
    instance = new ClanEnricherListener();

    FafUrls fafUrls = mock(FafUrls.class);
    when(fafUrls.getClanWebsiteUrl(54)).thenReturn("http://example.com/54");
    instance.init(fafUrls);
  }

  @Test
  void enrich() throws Exception {
    Clan clan = ClanFactory.builder().id(54).build();

    instance.enrich(clan);

    assertThat(clan.getWebsiteUrl(), is("http://example.com/54"));
  }
}
