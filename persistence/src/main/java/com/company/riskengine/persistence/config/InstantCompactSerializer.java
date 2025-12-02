package com.company.riskengine.persistence.config;

import com.hazelcast.nio.serialization.compact.CompactReader;
import com.hazelcast.nio.serialization.compact.CompactSerializer;
import com.hazelcast.nio.serialization.compact.CompactWriter;
import java.time.Instant;

/**
 * Serializer necessary for proper handling of Instant data for Hazelcast
 */
public class InstantCompactSerializer implements CompactSerializer<Instant> {

  public static final String EPOCH_SECOND = "epochSecond";

  @Override
  public void write(CompactWriter writer, Instant instant) {
    writer.writeInt64(EPOCH_SECOND, instant.toEpochMilli());
  }

  @Override
  public Instant read(CompactReader reader) {
    long epochSecond = reader.readInt64(EPOCH_SECOND);
    return Instant.ofEpochMilli(epochSecond);
  }

  @Override
  public String getTypeName() {
    return "java.time.Instant";
  }

  @Override
  public Class<Instant> getCompactClass() {
    return Instant.class;
  }
}
