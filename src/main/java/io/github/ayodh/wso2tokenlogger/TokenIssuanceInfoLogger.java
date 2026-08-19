package io.github.ayodh.wso2tokenlogger;

import org.wso2.carbon.CarbonConstants;
import org.wso2.carbon.identity.oauth.event.AbstractOAuthEventInterceptor;
import org.wso2.carbon.identity.oauth2.IdentityOAuth2Exception;
import org.wso2.carbon.identity.oauth2.dto.OAuth2AccessTokenReqDTO;
import org.wso2.carbon.identity.oauth2.dto.OAuth2AccessTokenRespDTO;
import org.wso2.carbon.identity.oauth2.token.OAuthTokenReqMessageContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class TokenIssuanceInfoLogger extends AbstractOAuthEventInterceptor {

    private static final Logger log = LoggerFactory.getLogger(TokenIssuanceInfoLogger.class);
    private static final String AUDIT_ACTION = "issue-access-token";

    @Override
    public void onPostTokenIssue(OAuth2AccessTokenReqDTO tokenReqDTO,
                                  OAuth2AccessTokenRespDTO tokenRespDTO,
                                  OAuthTokenReqMessageContext tokReqMsgCtx,
                                  Map<String, Object> params) throws IdentityOAuth2Exception {
        logTokenEvent(tokenReqDTO.getClientId(), tokenReqDTO.getGrantType());
    }

    @Override
    public void onPostTokenRenewal(OAuth2AccessTokenReqDTO tokenReqDTO,
                                    OAuth2AccessTokenRespDTO tokenRespDTO,
                                    OAuthTokenReqMessageContext tokReqMsgCtx,
                                    Map<String, Object> params) throws IdentityOAuth2Exception {
        logTokenEvent(tokenReqDTO.getClientId(), tokenReqDTO.getGrantType());
    }

    private void logTokenEvent(String clientId, String grantType) {
        log.info("Token issued | clientId={} grantType={}", clientId, grantType);

        String data = "Client Id : " + clientId + ", Grant Type : " + grantType;
        CarbonConstants.AUDIT_LOG.info(String.format(
                CarbonConstants.AUDIT_MESSAGE, clientId, AUDIT_ACTION, clientId, data, "Success"));
    }

    @Override
    public String getName() {
        return "TokenIssuanceInfoLogger";
    }
}
