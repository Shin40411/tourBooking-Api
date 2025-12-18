package Config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfiguration {

    @Bean
    public OpenAPI Swagger(){

        return new OpenAPI()
                .info(new Info()
                        .title("API")
                        .version("1.0.0")
                        .description("API Tutorial")
                        .contact(new Contact()
                                .name("API Tutorial")
                                .email("khanglam707@gmail.com")
                                .url("https:baodev.com")
                        )
                );
    }
}
