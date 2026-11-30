package com.eventpass.ms_tickets;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TicketSeguridadTest {

    private static final String GENERAR = "/api/v1/tickets/generate?eventId=1&orderId=5";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void sinTokenDevuelve401() throws Exception {
        mockMvc.perform(post(GENERAR)).andExpect(status().isUnauthorized());
    }

    @Test
    void compradorYStaffPuedenGenerar() throws Exception {
        mockMvc.perform(post(GENERAR).with(user("u").roles("USER"))).andExpect(status().isCreated());
        mockMvc.perform(post(GENERAR).with(user("s").roles("STAFF"))).andExpect(status().isCreated());
    }

    @Test
    void cuentaDeServicioPuedeGenerarYListarPorOrden() throws Exception {
        mockMvc.perform(post(GENERAR).with(user("svc").roles("SERVICE"))).andExpect(status().isCreated());
        mockMvc.perform(get("/api/v1/tickets/order/5").with(user("svc").roles("SERVICE")))
                .andExpect(status().isOk());
    }

    @Test
    void compradorNoPuedeListarPorOrden() throws Exception {
        mockMvc.perform(get("/api/v1/tickets/order/5").with(user("u").roles("USER")))
                .andExpect(status().isForbidden());
    }
}
