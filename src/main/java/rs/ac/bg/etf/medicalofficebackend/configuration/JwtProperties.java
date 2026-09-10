package rs.ac.bg.etf.medicalofficebackend.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("jwt")
public record JwtProperties (
    String key,
    long accessTokenExpiration,
    long refreshTokenExpiration
) {

}
