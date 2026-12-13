package com.todolist;

import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ReadOnlyDemoFilterTest {

    @Test
    void blocksMutationsOutsideLocalProfile() throws Exception {
        ReadOnlyDemoFilter filter = new ReadOnlyDemoFilter(new MockEnvironment());
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/taskList/add");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertEquals(HttpServletResponse.SC_FORBIDDEN, response.getStatus());
        assertNull(chain.getRequest());
    }
}
