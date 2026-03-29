package com.graspear.conSync.config;

import com.graspear.conSync.auditLog.repository.entity.ActorRole;
import com.graspear.conSync.auditLog.repository.entity.Outcome;
import com.graspear.conSync.auditLog.repository.entity.ServiceName;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

/**
 * Registers read/write converters so Spring Data MongoDB stores enum string values
 * (e.g. "super_admin", "auth", "SUCCESS") instead of the Java constant names
 * (SUPER_ADMIN, AUTH, SUCCESS).
 */
@Configuration
public class MongoConfig {

  @Bean
  public MongoCustomConversions mongoCustomConversions() {
    return new MongoCustomConversions(
        List.of(
            ActorRoleWriteConverter.INSTANCE,
            ActorRoleReadConverter.INSTANCE,
            OutcomeWriteConverter.INSTANCE,
            OutcomeReadConverter.INSTANCE,
            ServiceNameWriteConverter.INSTANCE,
            ServiceNameReadConverter.INSTANCE));
  }

  // ── ActorRole ─────────────────────────────────────────────────────────────

  @WritingConverter
  enum ActorRoleWriteConverter implements Converter<ActorRole, String> {
    INSTANCE;

    @Override
    public String convert(ActorRole source) {
      return source.getValue();
    }
  }

  @ReadingConverter
  enum ActorRoleReadConverter implements Converter<String, ActorRole> {
    INSTANCE;

    @Override
    public ActorRole convert(String source) {
      return ActorRole.fromValue(source);
    }
  }

  // ── Outcome ───────────────────────────────────────────────────────────────

  @WritingConverter
  enum OutcomeWriteConverter implements Converter<Outcome, String> {
    INSTANCE;

    @Override
    public String convert(Outcome source) {
      return source.getValue();
    }
  }

  @ReadingConverter
  enum OutcomeReadConverter implements Converter<String, Outcome> {
    INSTANCE;

    @Override
    public Outcome convert(String source) {
      return Outcome.fromValue(source);
    }
  }

  // ── ServiceName ───────────────────────────────────────────────────────────

  @WritingConverter
  enum ServiceNameWriteConverter implements Converter<ServiceName, String> {
    INSTANCE;

    @Override
    public String convert(ServiceName source) {
      return source.getValue();
    }
  }

  @ReadingConverter
  enum ServiceNameReadConverter implements Converter<String, ServiceName> {
    INSTANCE;

    @Override
    public ServiceName convert(String source) {
      return ServiceName.fromValue(source);
    }
  }
}
