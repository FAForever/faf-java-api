package com.faforever.api.data.listeners;

import com.faforever.api.config.FafUrls;
import com.faforever.api.desync.DesyncReportService;
import com.faforever.api.i18n.RepositoryMessageSource;
import lombok.RequiredArgsConstructor;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

/**
 * Hands their dependencies to the entity listeners whose dependencies use JPA repositories.
 * <p>
 * These listeners must not declare injection points themselves: Hibernate creates them while the
 * EntityManagerFactory is being built and Spring autowires those instances. The JPA repositories
 * behind MessageSourceAccessor, RepositoryMessageSource and DesyncReportService would close a cycle back
 * to the EntityManagerFactory.
 */
@Component
@RequiredArgsConstructor
public class EntityListenerInitializer {
  private final FafUrls fafUrls;
  private final MessageSourceAccessor messageSourceAccessor;
  private final RepositoryMessageSource repositoryMessageSource;
  private final DesyncReportService desyncReportService;

  private final AchievementLocalizationListener achievementLocalizationListener;
  private final EventLocalizationListener eventLocalizationListener;
  private final GameDesyncEnricher gameDesyncEnricher;
  private final MessageReloadListener messageReloadListener;
  private final TutorialCategoryEnricherListener tutorialCategoryEnricherListener;
  private final TutorialEnricherListener tutorialEnricherListener;
  private final VotingChoiceEnricher votingChoiceEnricher;
  private final VotingQuestionEnricher votingQuestionEnricher;
  private final VotingSubjectEnricher votingSubjectEnricher;

  @PostConstruct
  public void init() {
    achievementLocalizationListener.init(messageSourceAccessor);
    eventLocalizationListener.init(messageSourceAccessor);
    gameDesyncEnricher.init(desyncReportService);
    messageReloadListener.init(repositoryMessageSource);
    tutorialCategoryEnricherListener.init(messageSourceAccessor);
    tutorialEnricherListener.init(fafUrls, messageSourceAccessor);
    votingChoiceEnricher.init(messageSourceAccessor);
    votingQuestionEnricher.init(messageSourceAccessor);
    votingSubjectEnricher.init(messageSourceAccessor);
  }
}
