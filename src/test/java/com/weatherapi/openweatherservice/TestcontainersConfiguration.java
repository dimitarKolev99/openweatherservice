package com.weatherapi.openweatherservice;

import org.jetbrains.annotations.NotNull;
import org.springframework.boot.devtools.restart.RestartScope;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.client.discovery.simple.InstanceProperties;
import org.springframework.cloud.client.discovery.simple.SimpleDiscoveryClient;
import org.springframework.cloud.client.discovery.simple.SimpleDiscoveryProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.util.Collections;

@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer(DockerImageName.parse("postgres:latest"));
    }

    @Bean
    public DiscoveryClient testContaiersDiscoveryClient(GenericContainer<?> nameServiceContainer) {
        InstanceProperties instanceProperties = new InstanceProperties();
        instanceProperties.setInstanceId("k8s-workshop-name-service");
        instanceProperties.setServiceId("k8s-workshop-name-service");
        instanceProperties.setHost(nameServiceContainer.getHost());
        instanceProperties.setPort(nameServiceContainer.getMappedPort(8080));
        instanceProperties.setSecure(false);

        SimpleDiscoveryProperties simpleDiscoveryProperties = new SimpleDiscoveryProperties();
        simpleDiscoveryProperties.setInstances(Collections.singletonMap("k8s-workshop-name-service",
                Collections.singletonList(instanceProperties)));

        return new TestContainersDiscoveryClient(simpleDiscoveryProperties);
    }

    @Bean
    @RestartScope
    public GenericContainer<?> nameServiceContainer() {
        return new GenericContainer<>(DockerImageName.parse("ryanjbaxter/k8s-workshop-name-service:latest"))
                .withEnv("EUREKA_CLIENT_ENABLED", "false")
                .withEnv("INSTANCE_HOSTNAME", "localhost")
                .withExposedPorts(8080);
    }

}

// This could be implemented in a much better way but gets the idea across
class TestContainersDiscoveryClient extends SimpleDiscoveryClient implements Ordered {

    @Override
    public int getOrder() {
        return HIGHEST_PRECEDENCE;
    }

    public TestContainersDiscoveryClient(SimpleDiscoveryProperties simpleDiscoveryProperties) {
        super(simpleDiscoveryProperties);
    }

    @Override
    public @NotNull String description() {
        return "TestContainers Discovery Client";
    }
}
