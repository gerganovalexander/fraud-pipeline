package com.company.riskengine.persistence.config;

import static com.company.riskengine.persistence.config.SharedConstants.*;

import com.hazelcast.config.*;
import com.hazelcast.core.Hazelcast;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.spring.cache.HazelcastCacheManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableCaching
public class HazelcastConfig {

  private static final int MAX_MAP_SIZE = 10_000;
  private static final String HAZELCAST_INSTANCE_NAME = "fraud-hazelcast";
  private static final String LOCALHOST = "localhost";

  @Value("${cache.rules.recent-locations.ttl:1800}")
  private int recentLocationsTtl;

  @Value("${cache.rules.recent-countries.ttl:600}")
  private int recentCountriesTtl;

  @Value("${cache.rules.blacklisted-countries.ttl:0}")
  private int blacklistedCountriesTtl;

  @Bean
  public HazelcastInstance hazelcastInstance() {
    Config config = new Config();
    config.setInstanceName(HAZELCAST_INSTANCE_NAME);

    NetworkConfig network = config.getNetworkConfig();
    JoinConfig join = network.getJoin();

    join.getMulticastConfig().setEnabled(false);
    join.getTcpIpConfig().setEnabled(true).addMember(LOCALHOST);

    CompactSerializationConfig compactConfig =
        config.getSerializationConfig().getCompactSerializationConfig();
    compactConfig.addSerializer(new InstantCompactSerializer());

    config.addMapConfig(createMapConfig(CACHE_RECENT_LOCATIONS, recentLocationsTtl));
    config.addMapConfig(createMapConfig(CACHE_RECENT_COUNTRIES, recentCountriesTtl));
    config.addMapConfig(createMapConfig(CACHE_BLACKLISTED_COUNTRIES, blacklistedCountriesTtl));

    return Hazelcast.newHazelcastInstance(config);
  }

  @Bean
  public CacheManager cacheManager(HazelcastInstance hazelcastInstance) {
    return new HazelcastCacheManager(hazelcastInstance);
  }

  private MapConfig createMapConfig(String name, int ttlSeconds) {
    MapConfig mapConfig = new MapConfig(name);
    mapConfig.setTimeToLiveSeconds(ttlSeconds);
    mapConfig.setMaxIdleSeconds(ttlSeconds);
    mapConfig.setEvictionConfig(new EvictionConfig()
        .setEvictionPolicy(EvictionPolicy.LRU)
        .setMaxSizePolicy(MaxSizePolicy.PER_NODE)
        .setSize(MAX_MAP_SIZE));
    return mapConfig;
  }
}
