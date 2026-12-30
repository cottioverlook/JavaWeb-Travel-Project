package top.potatohub.ctrip.backend.utils;

import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StreamUtils;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;
import java.util.concurrent.CompletableFuture;
import org.springframework.web.util.HtmlUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class PseudoAlipayApi {
    // The demo sends its duplicate notification only to this local service.
    public static void notifyLocal(String id, String amount, int port) {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("trade_status", "TRADE_SUCCESS");
        params.add("out_trade_no", id);
        params.add("total_amount", amount);
        CompletableFuture.runAsync(() -> {
            try {
                new RestTemplate().postForEntity("http://127.0.0.1:" + port + "/alipay/notify", params, String.class);
            } catch (RestClientException ignored) {
                // The synchronous callback already persisted the result.
            }
        });
    }

    public static String alipayTradePagePay(String orderId, String amount) throws IOException {
        ClassPathResource resource = new ClassPathResource("templates/alipay_pay.html");
        try (InputStream input = resource.getInputStream()) {
            return StreamUtils.copyToString(input, StandardCharsets.UTF_8)
                    .replace("{{ amount }}", HtmlUtils.htmlEscape(amount))
                    .replace("{{ out_trade_no }}", HtmlUtils.htmlEscape(orderId));
        }
    }
}
