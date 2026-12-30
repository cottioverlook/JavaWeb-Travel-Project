package top.potatohub.ctrip.backend;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import top.potatohub.ctrip.backend.controller.AlipayController;
import top.potatohub.ctrip.backend.controller.AlipayNotifyController;
import top.potatohub.ctrip.backend.entities.Order;
import top.potatohub.ctrip.backend.mapper.OrderMapper;
import top.potatohub.ctrip.backend.service.OrderServiceV1;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TicketPaymentTests {
    private final OrderMapper mapper = mock(OrderMapper.class);
    private final OrderServiceV1 service = new OrderServiceV1();
    private final Order ticket = new Order();

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(service, "orderMapper", mapper);
        ticket.setId("ticket");
        ticket.setUserId("buyer");
        ticket.setAmount(new BigDecimal("128.00"));
        ticket.setStatus("Pending");
        when(mapper.getOrderById("ticket")).thenReturn(ticket);
        when(mapper.getOrderByIdAndUserId("ticket", "buyer")).thenReturn(ticket);
    }

    @Test
    void newOrderStartsPending() {
        ticket.setStatus("Paid");
        service.createOrder(ticket);
        assertEquals("Pending", ticket.getStatus());
        assertNotEquals("ticket", ticket.getId());
    }

    @Test
    void mockPaymentChecksAmountAndOrder() {
        assertFalse(service.confirmMockPayment("absent", "128"));
        assertFalse(service.confirmMockPayment("ticket", "127"));
        assertFalse(service.confirmMockPayment("ticket", null));
        assertFalse(service.confirmMockPayment("ticket", "invalid"));
        when(mapper.updateOrderStatusForUser("ticket", "buyer", "Pending", "Paid")).thenReturn(1);
        assertTrue(service.confirmMockPayment("ticket", "128.0"));
        verify(mapper).updateOrderStatusForUser("ticket", "buyer", "Pending", "Paid");
    }

    @Test
    void repeatedNotificationCannotRestoreTerminalOrder() {
        ticket.setStatus("Paid");
        assertTrue(service.confirmMockPayment("ticket", "128"));
        for (String status : new String[]{"Cancelled", "Refunded"}) {
            ticket.setStatus(status);
            assertFalse(service.confirmMockPayment("ticket", "128"));
            assertThrows(RuntimeException.class, () -> service.cancelOrder("ticket", "buyer"));
        }
        verify(mapper, never()).updateOrderStatusForUser(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void cancelChecksOriginalStateAndOwner() {
        when(mapper.updateOrderStatusForUser("ticket", "buyer", "Pending", "Cancelled")).thenReturn(1);
        service.cancelOrder("ticket", "buyer");
        assertThrows(RuntimeException.class, () -> service.cancelOrder("ticket", "other"));
        ticket.setStatus("Paid");
        when(mapper.updateOrderStatusForUser("ticket", "buyer", "Paid", "Refunded")).thenReturn(1);
        service.cancelOrder("ticket", "buyer");
    }

    @Test
    void concurrentChangeDoesNotReportSuccess() {
        assertThrows(RuntimeException.class, () -> service.cancelOrder("ticket", "buyer"));
        assertFalse(service.confirmMockPayment("ticket", "128"));
    }

    @Test
    void disabledDemoRejectsAllThreeRoutes() {
        AlipayController controller = new AlipayController();
        MockHttpServletResponse response = new MockHttpServletResponse();
        assertEquals(404, assertThrows(ResponseStatusException.class,
                () -> controller.pay("ticket", "train", "128", response)).getRawStatusCode());
        assertEquals(404, assertThrows(ResponseStatusException.class,
                () -> controller.callback("ticket", "128", new MockHttpServletRequest(), response)).getRawStatusCode());
        assertEquals(404, assertThrows(ResponseStatusException.class,
                () -> new AlipayNotifyController().notify(Collections.emptyMap())).getRawStatusCode());
    }
}
