package top.potatohub.ctrip.backend.controller;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;
import top.potatohub.ctrip.backend.service.OrderService;
import top.potatohub.ctrip.backend.utils.PseudoAlipayApi;

import java.io.IOException;

@RestController
@RequestMapping("/alipay")
public class AlipayController {

    @Autowired
    private OrderService orderService;

    @Value("${app.mock-payment-enabled:false}")
    private boolean mockPaymentEnabled;

    private void requireMockPaymentEnabled() {
        if (!mockPaymentEnabled) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/pay")
    public void pay(@RequestParam String outTradeNo,
                    @RequestParam String subject,
                    @RequestParam String totalAmount,
                    HttpServletResponse response) throws IOException {
        requireMockPaymentEnabled();
        
        String form = PseudoAlipayApi.alipayTradePagePay(outTradeNo, totalAmount);

        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().write(form);
        response.getWriter().flush();
        response.getWriter().close();
    }

    @PostMapping("/callback")
    public void callback(@RequestParam("out_trade_no") String outTradeNo,
                         @RequestParam("total_amount") String totalAmount,
                         HttpServletRequest request, HttpServletResponse response) {
        requireMockPaymentEnabled();
        if (!orderService.confirmMockPayment(outTradeNo, totalAmount)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order or amount no longer valid");
        }
        PseudoAlipayApi.notifyLocal(outTradeNo, totalAmount, request.getLocalPort());
        // Keep the browser on its original Vite origin, including non-default ports.
        response.setStatus(HttpStatus.SEE_OTHER.value());
        response.setHeader("Location", "/user?payment=success");
    }
}
