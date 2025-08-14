package edu.hm.severin.thesis.repo.database


import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.Configuration
import org.springframework.data.jpa.repository.config.EnableJpaRepositories


@Configuration
@EnableJpaRepositories("edu.hm.severin.thesis.*")
@ComponentScan(basePackages = ["edu.hm.severin.thesis.*"] )
@EntityScan("edu.hm.severin.thesis.*")
class DatabaseConfigurations