package cameron_winter.getting_killed.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AppConfig implements WebMvcConfigurer {

	@Value("${llm.base-url:https://openrouter.ai/api/v1}")
	private String llmBaseUrl;

	@Bean
	RestClient llmRestClient() {
		return RestClient.builder()
				.baseUrl(llmBaseUrl)
				.build();
	}

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/api/**")
				.allowedOrigins("*")
				.allowedMethods("GET", "POST", "OPTIONS");
	}
}
