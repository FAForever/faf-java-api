package com.faforever.api.data.listeners;

import com.faforever.api.config.FafUrls;
import com.faforever.api.data.domain.Tutorial;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.support.MessageSourceAccessor;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TutorialEnricherTest {
  private TutorialEnricherListener instance;

  @Mock
  private FafUrls fafUrls;
  @Mock
  private MessageSourceAccessor messageSourceAccessor;

  @BeforeEach
  public void setUp() {
    when(fafUrls.getTutorialThumbnailUrl("abc.png")).thenReturn("http://example.com/abc.png");
    instance = new TutorialEnricherListener();
    instance.init(fafUrls, messageSourceAccessor);
  }

  @Test
  public void enrich() {
    Tutorial tutorial = new Tutorial();
    tutorial.setImage("abc.png");

    instance.enrich(tutorial);

    assertThat(tutorial.getImageUrl(), is("http://example.com/abc.png"));
  }

}
