package edu.hm.severin.thesis.network.web

import edu.hm.severin.thesis.network.ConfigWebLoad
import edu.hm.severin.thesis.network.ConfigWebSecrets
import edu.hm.severin.thesis.network.ConfigWebUrlProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.EnableWebMvc

@Configuration
@EnableWebMvc
@ComponentScan(basePackages = ["edu.hm.severin.thesis.*"] )
@EnableConfigurationProperties(ConfigWebSecrets::class, ConfigWebUrlProperties::class, ConfigWebLoad::class)
class WebConfigurations