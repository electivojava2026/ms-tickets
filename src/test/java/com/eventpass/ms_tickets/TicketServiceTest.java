package com.eventpass.ms_tickets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.eventpass.ms_tickets.dto.TicketResponse;
import com.eventpass.ms_tickets.service.TicketService;

@SpringBootTest
@Transactional
class TicketServiceTest {

    @Autowired
    private TicketService ticketService;

    @Test
    void generaTicketConNumeroYEstadoGenerado() {
        TicketResponse ticket = ticketService.generateTicket(1L, 10L);

        assertNotNull(ticket.id());
        assertTrue(ticket.ticketNumber().startsWith("TKT-"));
        assertEquals("GENERADO", ticket.status());
        assertEquals(1L, ticket.eventId());
        assertEquals(10L, ticket.orderId());
    }

    @Test
    void buscaLosTicketsDeUnaOrden() {
        ticketService.generateTicket(1L, 20L);
        ticketService.generateTicket(1L, 20L);
        ticketService.generateTicket(1L, 21L);

        List<TicketResponse> deLaOrden = ticketService.findByOrderId(20L);

        assertEquals(2, deLaOrden.size());
    }
}
