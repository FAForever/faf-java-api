package com.faforever.api.data.listeners;

import com.faforever.api.data.domain.VotingAnswer;
import com.faforever.api.data.domain.VotingChoice;
import com.google.common.base.Strings;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.stereotype.Component;

import jakarta.persistence.PostLoad;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class VotingChoiceEnricher {
  private final ObjectProvider<MessageSourceAccessor> messageSourceAccessor;

  @PostLoad
  public void enhance(VotingChoice votingChoice) {
    Boolean revealWinner = votingChoice.getVotingQuestion().getVotingSubject().getRevealWinner();
    Set<VotingAnswer> votingAnswers = votingChoice.getVotingAnswers();
    votingChoice.setNumberOfAnswers(revealWinner && votingAnswers != null ? votingAnswers.size() : 0);
    votingChoice.setChoiceText(messageSourceAccessor.getObject().getMessage(votingChoice.getChoiceTextKey()));
    if (!Strings.isNullOrEmpty(votingChoice.getDescriptionKey())) {
      votingChoice.setDescription(messageSourceAccessor.getObject().getMessage(votingChoice.getDescriptionKey()));
    }
  }


}
