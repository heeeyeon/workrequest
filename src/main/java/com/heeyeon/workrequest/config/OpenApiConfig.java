package com.heeyeon.workrequest.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPIドキュメントの設定。
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("業務依頼管理システム API")
                        .description("依頼の登録・検索・ステータス変更と変更履歴を扱うAPI")
                        .version("v1"));
    }
}