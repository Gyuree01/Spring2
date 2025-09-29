package com.ksj.demo;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import java.util.Map;

@RestController
public class UserInfoController {

    @GetMapping("/userinfo")
    public Object userInfo(
            @RegisteredOAuth2AuthorizedClient("keycloak") OAuth2AuthorizedClient client,
            @AuthenticationPrincipal OidcUser user
    ) {
        String accessToken = client.getAccessToken().getTokenValue();

        // Keycloak UserInfo 엔드포인트
        String userInfoEndpoint = "http://localhost:9091/realms/spring-test/protocol/openid-connect/userinfo";

        // Authorization 헤더 추가
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);

        HttpEntity<String> entity = new HttpEntity<>(headers);
        RestTemplate rest = new RestTemplate();

        // GET 요청으로 userinfo 호출
        ResponseEntity<Map> response = rest.exchange(
                userInfoEndpoint,
                HttpMethod.GET,
                entity,
                Map.class
        );

        Map<?, ?> userInfo = response.getBody();

        return Map.of(
                "access_token", accessToken,
                "id_token", user.getIdToken().getTokenValue(),
                "userinfo", userInfo
        );
    }
}
