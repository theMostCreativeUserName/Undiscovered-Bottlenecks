package edu.hm.severin.thesis.network.grafana

import edu.hm.severin.thesis.network.ConfigGrafanaUrlProperties
import edu.hm.severin.thesis.network.ConfigSecretProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.EnableWebMvc

@Configuration
@EnableWebMvc
@ComponentScan(basePackages = ["edu.hm.severin.thesis.*"] )
@EnableConfigurationProperties(ConfigSecretProperties::class, ConfigGrafanaUrlProperties::class)
class GrafanaConfigurations