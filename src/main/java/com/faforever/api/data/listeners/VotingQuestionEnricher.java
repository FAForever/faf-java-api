package com.faforever.api.data.listeners;

import com.faforever.api.data.domain.VotingQuestion;
import com.google.common.base.Strings;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.stereotype.Component;

import jakarta.persistence.PostLoad;

@Component
@RequiredArgsConstructor
public class VotingQuestionEnricher {
  private final ObjectProvider<MessageSourceAccessor> messageSourceAccessor;

  @PostLoad
  public void enhance(VotingQuestion votingQuestion) {
    if (votingQuestion.getVotingChoices() != null) {
      int numberOfAnswers = votingQuestion.getVotingChoices().stream()
        .mapToInt(votingChoice -> {
          if (votingChoice.getVotingAnswers() == null) {
            return 0;
          }
          return votingChoice.getVotingAnswers().size();
        })
        .sum();
      votingQuestion.setNumberOfAnswers(numberOfAnswers);
    }
    votingQuestion.setQuestion(messageSourceAccessor.getObject().getMessage(votingQuestion.getQuestionKey()));
    if (!Strings.isNullOrEmpty(votingQuestion.getDescriptionKey())) {
      votingQuestion.setDescription(messageSourceAccessor.getObject().getMessage(votingQuestion.getDescriptionKey()));
    }
  }

}
