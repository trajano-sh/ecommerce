package br.com.erp.ecommerce.core.security;

import br.com.erp.ecommerce.core.exception.BusinessException;
import br.com.erp.ecommerce.modules.user.domain.User;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Service
public class TokenService {
    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    public String generatetoken(User user) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            Date expirationToken = Date.from(Instant.now().plusMillis(expiration));
            String token = JWT.create().withIssuer("erp-ecommerce").withSubject(user.getEmail()).withExpiresAt(expirationToken).sign(algorithm);
            return token;
        } catch (JWTCreationException ex) {
            throw new BusinessException(String.format("Erro ao gerar o token: ", ex.getMessage()), HttpStatus.FORBIDDEN);
        }
    }

    public String validateToken(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            return JWT.require(algorithm).withIssuer("erp-ecommerce").build().verify(token).getSubject();
        } catch (JWTVerificationException ex) {
            return "";
        }
    }

    private Instant genExpirationDate() {
        return Instant.now().plus(Duration.ofHours(2));
    }
}
