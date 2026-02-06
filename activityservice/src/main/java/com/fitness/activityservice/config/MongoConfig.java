package com.fitness.activityservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@Configuration
@EnableMongoAuditing
//to enable auto created columns in mongo db like createdAt and updatedAt
public class MongoConfig {
}
