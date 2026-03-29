package com.graspear.conSync.config;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Configuration for MinIO client and bucket initialisation. */
@Slf4j
@Configuration
@EnableConfigurationProperties(MinioProperties.class)
@RequiredArgsConstructor
public class MinioConfig {

  private final MinioProperties properties;

  /** Creates and configures the MinIO client bean. */
  @Bean
  public MinioClient minioClient() {
    return MinioClient.builder()
        .endpoint(properties.url())
        .credentials(properties.accessKey(), properties.secretKey())
        .build();
  }

  /** Ensures the configured bucket exists after the application context is fully loaded. */
  @Bean
  public ApplicationRunner bucketInit(MinioClient minioClient) {
    return args -> {
      try {
        boolean exists =
            minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(properties.bucket()).build());
        if (!exists) {
          minioClient.makeBucket(MakeBucketArgs.builder().bucket(properties.bucket()).build());
        }
        log.info("MinIO bucket ready: {}", properties.bucket());
      } catch (Exception ex) {
        log.error("Failed to initialise MinIO bucket: {}", ex.getMessage(), ex);
      }
    };
  }

  /** Exposes MinIO connectivity as a Spring Boot health indicator. */
  @Bean
  public HealthIndicator minioHealthIndicator(MinioClient minioClient) {
    return () -> {
      try {
        minioClient.listBuckets();
        return Health.up().withDetail("bucket", properties.bucket()).build();
      } catch (Exception ex) {
        return Health.down().withDetail("error", ex.getMessage()).build();
      }
    };
  }
}
