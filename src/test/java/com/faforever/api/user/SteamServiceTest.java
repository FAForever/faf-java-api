package com.faforever.api.user;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.faforever.api.config.FafApiProperties;
import com.faforever.api.data.domain.AccountLink;
import com.faforever.api.data.domain.LinkedServiceType;
import com.faforever.api.data.domain.User;
import com.faforever.api.error.ApiException;
import com.faforever.api.error.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SteamServiceTest {

  private static final String IDENTITY_NAME_PARAM = "openid.identity";
  private static final String DUMMY_URL = "valid.url.domain/login/123";
  private static final String DUMMY_RESPONSE = "dummy response";
  private static final int BAD_REQUEST_CODE = 400;
  @Mock
  private AccountLinkRepository accountLinkRepositoryMock;
  @Mock
  private HttpServletRequest requestMock;
  @InjectMocks
  private SteamService beanUnderTest;

  @ParameterizedTest
  @CsvSource({
    "www.ru.faforever.xyz, ru.faforever.xyz",
    "clans.eu.faforever.xyz, eu.faforever.xyz",
    "ru.faforever.xyz, ru.faforever.xyz",
    "www.faforever.xyz, faforever.xyz",
    "www.ru.faforever.xyz.example.org, faforever.xyz",
    "www.unknown.faforever.xyz, faforever.xyz"
  })
  void steamLinkUsesConfiguredRegion(String host, String domain) {
    FafApiProperties properties = new FafApiProperties();
    properties.setDomain("faforever.xyz");
    properties.setRegions(List.of("ru", "eu"));
    properties.getSteam().setRealm("https://api.{domain}");
    SteamService service = new SteamService(properties, accountLinkRepositoryMock);

    String url = service.buildLoginUrl("https://api.{domain}/users/linkToSteam?token=abc",
        "https://" + host + "/account/link?done");
    String query = URLDecoder.decode(url, StandardCharsets.UTF_8);
    assertTrue(query.contains("openid.realm=https://api." + domain + "&"));
    assertTrue(query.contains("openid.return_to=https://api." + domain + "/users/linkToSteam?token=abc&"));
  }

  @Test
  void testHandleInvalidOpenIdRedirect() {
    when(requestMock.getParameter(IDENTITY_NAME_PARAM)).thenReturn(DUMMY_URL);

    ApiException thrownException = assertThrows(ApiException.class,
        () -> beanUnderTest.handleInvalidOpenIdRedirect(requestMock, DUMMY_RESPONSE, BAD_REQUEST_CODE));
    assertEquals(ErrorCode.STEAM_LOGIN_VALIDATION_FAILED,
        thrownException.getErrors()[0].getErrorCode());
  }

  @Test
  void testHandleInvalidOpenIdRedirectBlankIdentityParam() {
    final String blankDummyUrl = "";
    when(requestMock.getParameter(IDENTITY_NAME_PARAM)).thenReturn(blankDummyUrl);

    ApiException thrownException = assertThrows(ApiException.class,
        () -> beanUnderTest.handleInvalidOpenIdRedirect(requestMock, DUMMY_RESPONSE, BAD_REQUEST_CODE));
    assertEquals(ErrorCode.STEAM_LOGIN_VALIDATION_FAILED,
        thrownException.getErrors()[0].getErrorCode());
  }

  @Test
  void testHandleInvalidOpenIdRedirectNoIdentityInRequest() {
    ApiException thrownException = assertThrows(ApiException.class,
        () -> beanUnderTest.handleInvalidOpenIdRedirect(requestMock, DUMMY_RESPONSE, BAD_REQUEST_CODE));
    assertEquals(ErrorCode.STEAM_LOGIN_VALIDATION_FAILED,
        thrownException.getErrors()[0].getErrorCode());
  }

  @Test
  void testHandleInvalidOpenIdRedirectLinkedAccountExists() {
    User userMock = Mockito.mock(User.class);
    when(userMock.getId()).thenReturn(1);
    when(userMock.getLogin()).thenReturn("dummyLogin");
    AccountLink accountLinkMock = Mockito.mock(AccountLink.class);
    when(accountLinkMock.getUser()).thenReturn(userMock);
    when(requestMock.getParameter(IDENTITY_NAME_PARAM)).thenReturn(DUMMY_URL);
    when(accountLinkRepositoryMock.findOneByServiceIdAndServiceType(anyString(),
        any(LinkedServiceType.class))).thenReturn(
        Optional.of(accountLinkMock));

    ApiException thrownException = assertThrows(ApiException.class,
        () -> beanUnderTest.handleInvalidOpenIdRedirect(requestMock, DUMMY_RESPONSE, BAD_REQUEST_CODE));
    assertEquals(ErrorCode.STEAM_LOGIN_VALIDATION_FAILED,
        thrownException.getErrors()[0].getErrorCode());
  }

}
