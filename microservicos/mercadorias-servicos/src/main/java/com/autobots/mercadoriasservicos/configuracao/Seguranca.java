package com.autobots.mercadoriasservicos.configuracao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.autobots.mercadoriasservicos.excecoes.RespostaSeguranca;
import com.autobots.mercadoriasservicos.filtros.Autorizador;
import com.autobots.mercadoriasservicos.jwt.ProvedorJwt;
import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class Seguranca extends WebSecurityConfigurerAdapter {

    @Autowired
    private ProvedorJwt provedorJwt;
    @Autowired
    private ObjectMapper mapeador;

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        RespostaSeguranca resposta = new RespostaSeguranca(mapeador);
        http.csrf().disable()
                .httpBasic().disable()
                .formLogin().disable()
                .logout().disable()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and().exceptionHandling().authenticationEntryPoint(resposta).accessDeniedHandler(resposta)
                .and().authorizeRequests()
                .antMatchers("/error", "/error/**").permitAll()
                .anyRequest().authenticated()
                .and().addFilterBefore(new Autorizador(provedorJwt), UsernamePasswordAuthenticationFilter.class);
    }
}
