        package com.eva.akademikev.config;

        import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
        import com.google.api.client.http.javanet.NetHttpTransport;
        import com.google.api.client.json.gson.GsonFactory;
        import org.springframework.beans.factory.annotation.Value;
        import org.springframework.context.annotation.Bean;
        import org.springframework.context.annotation.Configuration;

        import java.util.Arrays;
        import java.util.List;

        @Configuration
        public class GoogleTokenConfig {
            @Value("${app.oauth2.google.client-id.ios}")
            private String iosClientId;

            @Value("${app.oauth2.google.client-id.android}")
            private String androidClientId;

            @Bean
            public GoogleIdTokenVerifier googleIdTokenVerifier() {
                List<String> clientIds = Arrays.asList(
                        iosClientId,
                        androidClientId
                );
                return new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), new GsonFactory())
                        .setAudience(clientIds)
                        .setIssuer("https://accounts.google.com")
                        .build();
            }
        }
