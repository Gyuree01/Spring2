package com.ksj.demo;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WelcomeController {

    private final OAuth2AuthorizedClientService authorizedClientService;
    private final JwtDecoder jwtDecoder;

    public WelcomeController(OAuth2AuthorizedClientService authorizedClientService,
                             JwtDecoder jwtDecoder) {
        this.authorizedClientService = authorizedClientService;
        this.jwtDecoder = jwtDecoder;
    }

    @GetMapping("/welcome")
    public String welcome(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = null;

        if (authentication instanceof OAuth2AuthenticationToken) {
            // ✅ Keycloak 사용자
            OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;

            OAuth2AuthorizedClient client =
                    authorizedClientService.loadAuthorizedClient(
                            oauthToken.getAuthorizedClientRegistrationId(),
                            oauthToken.getName());

            if (client != null && client.getAccessToken() != null) {
                String accessTokenValue = client.getAccessToken().getTokenValue();

                Jwt jwt = jwtDecoder.decode(accessTokenValue);

                email = jwt.getClaim("email");
                if (email == null) {
                    email = jwt.getClaim("preferred_username");
                }
            }

        } else if (authentication.getPrincipal() instanceof UserDetails) {
            // ✅ 로컬 사용자
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            email = userDetails.getUsername();
        }

        model.addAttribute("email", email != null ? email : "알 수 없음");
        return "welcome";
    }
}
