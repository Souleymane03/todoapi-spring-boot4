package org.opendigitalacademy.todoapi;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration
@ImportHttpServices(TodoService.class)
public class HttpClientConfig {
}
