package com.faforever.api.data;

import com.faforever.api.AbstractIntegrationTest;
import com.faforever.api.data.domain.GroupPermission;
import com.faforever.api.security.OAuthScope;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.Sql.ExecutionPhase;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/truncateTables.sql")
@Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/prepDefaultData.sql")
@Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/prepModData.sql")
@Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/prepMapVersion.sql")
@Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:sql/prepGameData.sql")
@Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, statements = {
  "INSERT INTO mod_version_review (id, mod_version_id, user_id, score, text) VALUES (1, 1, 1, 5, 'Great mod')",
  "INSERT INTO map_version_review (id, map_version_id, user_id, score, text) VALUES (1, 1, 1, 5, 'Great map')"
})
public class ReviewElideTest extends AbstractIntegrationTest {

  // The review with id 1 of each type is owned by user 1, the caller of the admin tests is user 5.
  private static final String TYPES = """
    gameReview
    modVersionReview
    mapVersionReview""";

  @ParameterizedTest
  @CsvSource(textBlock = TYPES)
  public void moderatorCanDeleteReviewWithScopeAndRole(String type) throws Exception {
    mockMvc.perform(delete("/data/" + type + "/1")
        .with(getOAuthTokenWithActiveUser(OAuthScope._ADMINISTRATIVE_ACTION, GroupPermission.ROLE_ADMIN_REVIEW)))
      .andExpect(status().isNoContent());
  }

  @ParameterizedTest
  @CsvSource(textBlock = TYPES)
  public void cannotDeleteReviewWithoutScope(String type) throws Exception {
    mockMvc.perform(delete("/data/" + type + "/1")
        .with(getOAuthTokenWithActiveUser(NO_SCOPE, GroupPermission.ROLE_ADMIN_REVIEW)))
      .andExpect(status().isForbidden());
  }

  @ParameterizedTest
  @CsvSource(textBlock = TYPES)
  public void cannotDeleteForeignReviewWithoutRole(String type) throws Exception {
    mockMvc.perform(delete("/data/" + type + "/1")
        .with(getOAuthTokenWithActiveUser(OAuthScope._ADMINISTRATIVE_ACTION, NO_AUTHORITIES)))
      .andExpect(status().isForbidden());
  }

  @ParameterizedTest
  @CsvSource(textBlock = TYPES)
  public void ownerCanStillDeleteOwnReview(String type) throws Exception {
    mockMvc.perform(delete("/data/" + type + "/1")
        .with(getOAuthTokenForUserId(1, NO_SCOPE)))
      .andExpect(status().isNoContent());
  }
}
