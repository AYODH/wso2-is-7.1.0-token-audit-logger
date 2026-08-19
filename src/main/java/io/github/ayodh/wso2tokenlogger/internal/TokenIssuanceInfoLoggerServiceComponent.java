package io.github.ayodh.wso2tokenlogger.internal;

import io.github.ayodh.wso2tokenlogger.TokenIssuanceInfoLogger;
import org.osgi.framework.BundleActivator;
import org.osgi.framework.BundleContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.wso2.carbon.identity.oauth.event.OAuthEventInterceptor;

public class TokenIssuanceInfoLoggerServiceComponent implements BundleActivator {

    private static final Logger log = LoggerFactory.getLogger(TokenIssuanceInfoLoggerServiceComponent.class);

    @Override
    public void start(BundleContext context) {
        context.registerService(OAuthEventInterceptor.class, new TokenIssuanceInfoLogger(), null);
        log.info("TokenIssuanceInfoLogger registered as an OAuthEventInterceptor OSGi service.");
    }

    @Override
    public void stop(BundleContext context) {
    }
}
