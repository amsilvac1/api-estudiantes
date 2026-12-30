package ec.edu.uce.matricula.infrastructure;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Optional;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class InstanceMetadataProvider {

    @ConfigProperty(name = "app.instance.id")
    Optional<String> configuredInstanceId;

    private String instanceId;

    @PostConstruct
    void init() {
        if (configuredInstanceId != null && configuredInstanceId.isPresent()
                && !configuredInstanceId.get().isBlank()) {
            this.instanceId = configuredInstanceId.get().trim();
            return;
        }

        String envInstance = System.getenv("EC2_INSTANCE_ID");
        if (envInstance != null && !envInstance.isBlank()) {
            this.instanceId = envInstance.trim();
            return;
        }

        try {
            InetAddress localHost = InetAddress.getLocalHost();
            this.instanceId = localHost.getHostName() + " (" + localHost.getHostAddress() + ")";
        } catch (UnknownHostException e) {
            this.instanceId = "local-instance";
        }
    }

    public String getInstanceId() {
        return this.instanceId;
    }
}
