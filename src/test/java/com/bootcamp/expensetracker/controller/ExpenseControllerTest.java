package com.bootcamp.expensetracker.controller;

import com.bootcamp.expensetracker.service.CategoryService;
import com.bootcamp.expensetracker.service.ExpenseService;
import com.bootcamp.expensetracker.service.TagService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.MessageSource;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Controller slice test: only the web layer for ExpenseController is loaded
 * (no service/repository beans, no database) — its collaborators are mocked.
 */
@WebMvcTest(ExpenseController.class)
class ExpenseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ExpenseService expenseService;

    @MockBean
    private CategoryService categoryService;

    @MockBean
    private TagService tagService;

    @MockBean
    private MessageSource messageSource;

    @Test
    @WithMockUser(username = "alice")
    void listPage_returnsOkAndExpensesListView() throws Exception {
        when(expenseService.search(eq("alice"), any(), any())).thenReturn(List.of());
        when(categoryService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/expenses"))
                .andExpect(status().isOk())
                .andExpect(view().name("expenses/list"));
    }

    @Test
    @WithMockUser(username = "alice")
    void newExpenseForm_returnsOkAndFormView() throws Exception {
        when(categoryService.findAll()).thenReturn(List.of());
        when(tagService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/expenses/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("expenses/form"));
    }

    @Test
    void list_withoutAuthentication_isRejected() throws Exception {
        // Note: this slice test only loads the ExpenseController's own web
        // layer, not the app's real SecurityConfig (form login redirecting
        // to /auth/login) — that full behaviour is exercised by the app
        // itself, not reproducible here. Spring's default fallback security
        // for an unauthenticated request in a bare @WebMvcTest slice is an
        // HTTP 401 challenge rather than a redirect.
        mockMvc.perform(get("/expenses"))
                .andExpect(status().isUnauthorized());
    }
}
