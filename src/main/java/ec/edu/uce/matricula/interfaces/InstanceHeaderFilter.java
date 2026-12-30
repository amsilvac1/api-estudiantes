package ec.edu.uce.matricula.interfaces;

import ec.edu.uce.matricula.infrastructure.InstanceMetadataProvider;
import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

@Provider
public class InstanceHeaderFilter implements ContainerResponseFilter {

    public static final String INSTANCE_HEADER = "X-EC2-Instance";

    @Inject
    InstanceMetadataProvider instanceMetadataProvider;

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
        responseContext.getHeaders().putSingle(INSTANCE_HEADER, instanceMetadataProvider.getInstanceId());
    }
}
