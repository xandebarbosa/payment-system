package com.alexandre.paymentservice.integration;

import com.alexandre.paymentservice.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PaymentIntegrationTest {

    /* @Autowired - Faz a injeção de dependência para a classe do
       MockMvc que nos habilitará a executar as requisições HTTP */
    @Autowired
    protected MockMvc mockMvc;

    /* Faz @Autowired a injeção de dependência do repository para que
       possamos executar as operações do banco de dados.*/
    @Autowired
    protected PaymentRepository paymentRepository;
}
