package gr.reporting.aosd.reporting.service.on.off.operations;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class GracefulShutDownOperation implements ApplicationContextAware {

    private ApplicationContext context;

    void shutdownContext() {
        ((ConfigurableApplicationContext) context).close();
    }

    @Override
    public void setApplicationContext(@NonNull final ApplicationContext ctx) throws BeansException {
        this.context = ctx;
    }
}